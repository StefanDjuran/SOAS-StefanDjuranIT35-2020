package soas.bankaccount.implementation;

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

import soas.bankaccount.model.BankAccountModel;
import soas.bankaccount.repository.BankAccountRepository;
import soas.library.dto.BankAccountDto;
import soas.library.dto.MessageDto;
import soas.library.dto.UserDto;
import soas.library.proxies.UsersServiceProxy;
import soas.library.services.BankAccountService;
import soas.library.util.Currencies;
import soas.library.util.Roles;
import soas.util.exceptions.AccountNotFoundException;
import soas.util.exceptions.DuplicateAccountException;
import soas.util.exceptions.ForbiddenActionException;
import soas.util.exceptions.InsufficientFundsException;
import soas.util.exceptions.InvalidAccountDataException;
import soas.util.exceptions.InvalidCurrencyException;
import soas.util.exceptions.InvalidQuantityException;
import soas.util.exceptions.RemoteServiceException;
import soas.util.security.AccessGuard;

@RestController
public class BankAccountServiceImplementation implements BankAccountService {
	private static final int SCALE = 2;

	private final BankAccountRepository repository;
	private final UsersServiceProxy usersProxy;

	public BankAccountServiceImplementation(BankAccountRepository repository, UsersServiceProxy usersProxy) {
		this.repository = repository;
		this.usersProxy = usersProxy;
	}

	@Override
	@Transactional(readOnly = true)
	public List<BankAccountDto> getAllAccounts(String requesterRole) {
		AccessGuard.requireRole(requesterRole, Roles.ADMIN);
		return repository.findAll().stream().map(this::toDto).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public BankAccountDto getMyAccount(String requesterEmail, String requesterRole) {
		AccessGuard.requireRole(requesterRole, Roles.USER);
		return toDto(find(AccessGuard.requireEmail(requesterEmail)));
	}

	@Override
	@Transactional(readOnly = true)
	public BankAccountDto getAccount(String email, String requesterEmail, String requesterRole) {
		AccessGuard.requireRole(requesterRole, Roles.ADMIN, Roles.USER);
		if (Roles.USER.equals(requesterRole) && !email.equalsIgnoreCase(AccessGuard.requireEmail(requesterEmail))) {
			throw new ForbiddenActionException("Korisnik sa ulogom USER moze da pregleda samo svoj bankovni racun");
		}
		return toDto(find(email));
	}

	@Override
	@Transactional
	public ResponseEntity<BankAccountDto> createAccount(BankAccountDto account, String requesterRole) {
		AccessGuard.requireRole(requesterRole, Roles.ADMIN);
		if (account == null || account.email() == null || account.email().isBlank()) {
			throw new InvalidAccountDataException("Email vlasnika racuna je obavezan");
		}
		String email = account.email().trim().toLowerCase(Locale.ROOT);

		UserDto user = findUserInUsersService(email);
		if (!Roles.USER.equals(user.role())) {
			throw new InvalidAccountDataException(
					"Bankovni racuni su dozvoljeni samo za korisnike sa ulogom USER (" + email + " je " + user.role() + ")");
		}
		if (repository.existsByEmailIgnoreCase(email)) {
			throw new DuplicateAccountException("Bankovni racun za " + email + " vec postoji");
		}

		BankAccountModel model = new BankAccountModel(email);
		Map<String, BigDecimal> balances = validateBalances(account.balances());
		if (balances.isEmpty()) {
			balances.put(Currencies.DEFAULT_FIAT, BigDecimal.ZERO.setScale(SCALE));
		}
		model.setBalances(balances);
		return ResponseEntity.status(HttpStatus.CREATED).body(toDto(repository.save(model)));
	}

	@Override
	@Transactional
	public BankAccountDto updateAccount(String email, BankAccountDto account, String requesterRole) {
		AccessGuard.requireRole(requesterRole, Roles.ADMIN);
		if (account == null || account.balances() == null || account.balances().isEmpty()) {
			throw new InvalidAccountDataException("Potrebno je proslediti stanje racuna (balances) sa bar jednom valutom");
		}
		BankAccountModel model = find(email);
		Map<String, BigDecimal> balances = validateBalances(account.balances());
		model.getBalances().clear();
		model.getBalances().putAll(balances);
		return toDto(repository.save(model));
	}

	@Override
	@Transactional(readOnly = true)
	public BankAccountDto getAccountInternal(String email) {
		return toDto(find(email));
	}

	@Override
	@Transactional
	public BankAccountDto createDefaultAccount(String email) {
		String normalized = email.trim().toLowerCase(Locale.ROOT);
		return repository.findByEmailIgnoreCase(normalized).map(this::toDto).orElseGet(() -> {
			BankAccountModel model = new BankAccountModel(normalized);
			model.getBalances().put(Currencies.DEFAULT_FIAT, BigDecimal.ZERO.setScale(SCALE));
			return toDto(repository.save(model));
		});
	}

	@Override
	@Transactional
	public MessageDto deleteAccount(String email) {
		BankAccountModel model = find(email);
		repository.delete(model);
		return new MessageDto("Bankovni racun za " + model.getEmail() + " je obrisan");
	}

	@Override
	@Transactional
	public BankAccountDto changeEmail(String email, String newEmail) {
		BankAccountModel model = find(email);
		String normalized = newEmail.trim().toLowerCase(Locale.ROOT);
		if (!normalized.equalsIgnoreCase(model.getEmail()) && repository.existsByEmailIgnoreCase(normalized)) {
			throw new DuplicateAccountException("Bankovni racun za " + normalized + " vec postoji");
		}
		model.setEmail(normalized);
		return toDto(repository.save(model));
	}

	@Override
	@Transactional
	public BankAccountDto changeBalance(String email, String currency, BigDecimal amount) {
		BankAccountModel model = find(email);
		String code = validateCurrency(currency);
		if (amount == null || amount.signum() == 0) {
			throw new InvalidQuantityException("Iznos promene stanja mora biti razlicit od nule");
		}
		applyChange(model, code, amount);
		return toDto(repository.save(model));
	}

	@Override
	@Transactional
	public BankAccountDto exchange(String email, String from, BigDecimal fromAmount, String to,
			BigDecimal toAmount) {
		BankAccountModel model = find(email);
		String fromCode = validateCurrency(from);
		String toCode = validateCurrency(to);
		if (fromAmount == null || fromAmount.signum() <= 0 || toAmount == null || toAmount.signum() < 0) {
			throw new InvalidQuantityException("Iznosi za razmenu moraju biti pozitivni");
		}
		applyChange(model, fromCode, fromAmount.negate());
		applyChange(model, toCode, toAmount);
		return toDto(repository.save(model));
	}

	private void applyChange(BankAccountModel model, String currency, BigDecimal delta) {
		BigDecimal current = model.getBalances().getOrDefault(currency, BigDecimal.ZERO);
		BigDecimal result = current.add(delta).setScale(SCALE, RoundingMode.HALF_UP);
		if (result.signum() < 0) {
			throw new InsufficientFundsException("Nemate dovoljno sredstava na racunu: potrebno " + currency + " "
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
		if (!Currencies.looksLikeFiat(currency)) {
			throw new InvalidCurrencyException("'" + currency
					+ "' nije ispravan kod fiat valute (ocekuje se 3 slova, npr. EUR, USD, RSD)");
		}
		return Currencies.normalize(currency);
	}

	private BankAccountModel find(String email) {
		return repository.findByEmailIgnoreCase(email.trim())
				.orElseThrow(() -> new AccountNotFoundException("Bankovni racun za " + email + " ne postoji"));
	}

	private BankAccountDto toDto(BankAccountModel model) {
		return new BankAccountDto(model.getId(), model.getEmail(), new TreeMap<>(model.getBalances()));
	}
}
