package soas.cryptowallet.implementation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;

import soas.cryptowallet.model.CryptoWalletModel;
import soas.cryptowallet.repository.CryptoWalletRepository;
import soas.library.dto.CryptoWalletDto;
import soas.library.dto.MessageDto;
import soas.library.dto.UserDto;
import soas.library.proxies.UsersServiceProxy;
import soas.library.services.CryptoWalletService;
import soas.library.util.Currencies;
import soas.library.util.Roles;
import soas.util.exceptions.WalletNotFoundException;
import soas.util.exceptions.DuplicateAccountException;
import soas.util.exceptions.ForbiddenActionException;
import soas.util.exceptions.InsufficientFundsException;
import soas.util.exceptions.InvalidAccountDataException;
import soas.util.exceptions.InvalidCurrencyException;
import soas.util.exceptions.InvalidQuantityException;
import soas.util.exceptions.RemoteServiceException;
import soas.util.security.AccessGuard;

@RestController
public class CryptoWalletServiceImplementation implements CryptoWalletService {
	private static final int SCALE = 8;

	private final CryptoWalletRepository repository;
	private final UsersServiceProxy usersProxy;

	public CryptoWalletServiceImplementation(CryptoWalletRepository repository, UsersServiceProxy usersProxy) {
		this.repository = repository;
		this.usersProxy = usersProxy;
	}

	@Override
	@Transactional(readOnly = true)
	public List<CryptoWalletDto> getAllWallets(String requesterRole) {
		AccessGuard.requireRole(requesterRole, Roles.ADMIN);
		return repository.findAll().stream().map(this::toDto).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public CryptoWalletDto getMyWallet(String requesterEmail, String requesterRole) {
		AccessGuard.requireRole(requesterRole, Roles.USER);
		return toDto(find(AccessGuard.requireEmail(requesterEmail)));
	}

	@Override
	@Transactional(readOnly = true)
	public CryptoWalletDto getWallet(String email, String requesterEmail, String requesterRole) {
		AccessGuard.requireRole(requesterRole, Roles.ADMIN, Roles.USER);
		if (Roles.USER.equals(requesterRole) && !email.equalsIgnoreCase(AccessGuard.requireEmail(requesterEmail))) {
			throw new ForbiddenActionException("Korisnik sa ulogom USER moze da pregleda samo svoj crypto novcanik");
		}
		return toDto(find(email));
	}

	@Override
	@Transactional
	public ResponseEntity<CryptoWalletDto> createWallet(CryptoWalletDto account, String requesterRole) {
		AccessGuard.requireRole(requesterRole, Roles.ADMIN);
		if (account == null || account.email() == null || account.email().isBlank()) {
			throw new InvalidAccountDataException("Email vlasnika novcanika je obavezan");
		}
		String email = account.email().trim().toLowerCase(Locale.ROOT);

		UserDto user = findUserInUsersService(email);
		if (!Roles.USER.equals(user.role())) {
			throw new InvalidAccountDataException(
					"Crypto novcanici su dozvoljeni samo za korisnike sa ulogom USER (" + email + " je " + user.role() + ")");
		}
		if (repository.existsByEmailIgnoreCase(email)) {
			throw new DuplicateAccountException("Crypto novcanik za " + email + " vec postoji");
		}

		CryptoWalletModel model = new CryptoWalletModel(email);
		Map<String, BigDecimal> balances = validateBalances(account.balances());
		if (balances.isEmpty()) {
			balances.put(Currencies.DEFAULT_CRYPTO, BigDecimal.ZERO.setScale(SCALE));
		}
		model.setBalances(balances);
		return ResponseEntity.status(HttpStatus.CREATED).body(toDto(repository.save(model)));
	}

	@Override
	@Transactional
	public CryptoWalletDto updateWallet(String email, CryptoWalletDto account, String requesterRole) {
		AccessGuard.requireRole(requesterRole, Roles.ADMIN);
		if (account == null || account.balances() == null || account.balances().isEmpty()) {
			throw new InvalidAccountDataException("Potrebno je proslediti stanje novcanika (balances) sa bar jednom valutom");
		}
		CryptoWalletModel model = find(email);
		Map<String, BigDecimal> balances = validateBalances(account.balances());
		model.getBalances().clear();
		model.getBalances().putAll(balances);
		return toDto(repository.save(model));
	}

	@Override
	@Transactional(readOnly = true)
	public CryptoWalletDto getWalletInternal(String email) {
		return toDto(find(email));
	}

	@Override
	@Transactional
	public CryptoWalletDto createDefaultWallet(String email) {
		String normalized = email.trim().toLowerCase(Locale.ROOT);
		return repository.findByEmailIgnoreCase(normalized).map(this::toDto).orElseGet(() -> {
			CryptoWalletModel model = new CryptoWalletModel(normalized);
			model.getBalances().put(Currencies.DEFAULT_CRYPTO, BigDecimal.ZERO.setScale(SCALE));
			return toDto(repository.save(model));
		});
	}

	@Override
	@Transactional
	public MessageDto deleteWallet(String email) {
		CryptoWalletModel model = find(email);
		repository.delete(model);
		return new MessageDto("Crypto novcanik za " + model.getEmail() + " je obrisan");
	}

	@Override
	@Transactional
	public CryptoWalletDto changeEmail(String email, String newEmail) {
		CryptoWalletModel model = find(email);
		String normalized = newEmail.trim().toLowerCase(Locale.ROOT);
		if (!normalized.equalsIgnoreCase(model.getEmail()) && repository.existsByEmailIgnoreCase(normalized)) {
			throw new DuplicateAccountException("Crypto novcanik za " + normalized + " vec postoji");
		}
		model.setEmail(normalized);
		return toDto(repository.save(model));
	}

	@Override
	@Transactional
	public CryptoWalletDto changeBalance(String email, String currency, BigDecimal amount) {
		CryptoWalletModel model = find(email);
		String code = validateCurrency(currency);
		if (amount == null || amount.signum() == 0) {
			throw new InvalidQuantityException("Iznos promene stanja mora biti razlicit od nule");
		}
		applyChange(model, code, amount);
		return toDto(repository.save(model));
	}

	@Override
	@Transactional
	public CryptoWalletDto exchange(String email, String from, BigDecimal fromAmount, String to,
			BigDecimal toAmount) {
		CryptoWalletModel model = find(email);
		String fromCode = validateCurrency(from);
		String toCode = validateCurrency(to);
		if (fromAmount == null || fromAmount.signum() <= 0 || toAmount == null || toAmount.signum() < 0) {
			throw new InvalidQuantityException("Iznosi za razmenu moraju biti pozitivni");
		}
		applyChange(model, fromCode, fromAmount.negate());
		applyChange(model, toCode, toAmount);
		return toDto(repository.save(model));
	}

	private void applyChange(CryptoWalletModel model, String currency, BigDecimal delta) {
		BigDecimal current = model.getBalances().getOrDefault(currency, BigDecimal.ZERO);
		BigDecimal result = current.add(delta).setScale(SCALE, RoundingMode.HALF_UP);
		if (result.signum() < 0) {
			throw new InsufficientFundsException("Nemate dovoljno sredstava u novcaniku: potrebno " + currency + " "
					+ delta.abs().setScale(SCALE, RoundingMode.HALF_UP) + ", a dostupno je " + currency + " "
					+ current.setScale(SCALE, RoundingMode.HALF_UP));
		}
		model.getBalances().put(currency, result);
	}

	private UserDto findUserInUsersService(String email) {
		try {
			return usersProxy.getUserByEmail(email);
		} catch (RemoteServiceException e) {
			if (e.getStatus() == HttpStatus.NOT_FOUND) {
				throw new InvalidAccountDataException(
						"Korisnik sa email adresom " + email + " ne postoji u users-service-u");
			}
			throw e;
		}
	}

	private Map<String, BigDecimal> validateBalances(Map<String, BigDecimal> balances) {
		Map<String, BigDecimal> result = new HashMap<>();
		if (balances == null) {
			return result;
		}
		balances.forEach((currency, amount) -> {
			String code = validateCurrency(currency);
			if (amount == null || amount.signum() < 0) {
				throw new InvalidQuantityException("Kolicina valute " + code + " ne sme biti negativna");
			}
			result.put(code, amount.setScale(SCALE, RoundingMode.HALF_UP));
		});
		return result;
	}

	private String validateCurrency(String currency) {
		if (!Currencies.isCrypto(currency)) {
			throw new InvalidCurrencyException("'" + currency + "' nije podrzana crypto valuta (podrzane su: "
					+ String.join(", ", Currencies.CRYPTO) + ")");
		}
		return Currencies.normalize(currency);
	}

	private CryptoWalletModel find(String email) {
		return repository.findByEmailIgnoreCase(email.trim())
				.orElseThrow(() -> new WalletNotFoundException("Crypto novcanik za " + email + " ne postoji"));
	}

	private CryptoWalletDto toDto(CryptoWalletModel model) {
		return new CryptoWalletDto(model.getId(), model.getEmail(), new TreeMap<>(model.getBalances()));
	}
}
