package soas.users.implementation;

import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;

import soas.library.dto.MessageDto;
import soas.library.dto.UserAuthDto;
import soas.library.dto.UserDto;
import soas.library.proxies.BankAccountProxy;
import soas.library.proxies.CryptoWalletProxy;
import soas.library.services.UsersService;
import soas.library.util.Roles;
import soas.users.model.UserModel;
import soas.users.repository.UserRepository;
import soas.util.exceptions.DuplicateEmailException;
import soas.util.exceptions.ForbiddenActionException;
import soas.util.exceptions.InvalidRoleException;
import soas.util.exceptions.InvalidUserDataException;
import soas.util.exceptions.OwnerAlreadyExistsException;
import soas.util.exceptions.RemoteServiceException;
import soas.util.exceptions.UserNotFoundException;
import soas.util.security.AccessGuard;

@RestController
public class UsersServiceImplementation implements UsersService {
	private static final String EMAIL_REGEX = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

	private final UserRepository repository;
	private final BCryptPasswordEncoder encoder;
	private final BankAccountProxy bankAccountProxy;
	private final CryptoWalletProxy cryptoWalletProxy;

	public UsersServiceImplementation(UserRepository repository, BCryptPasswordEncoder encoder,
			BankAccountProxy bankAccountProxy, CryptoWalletProxy cryptoWalletProxy) {
		this.repository = repository;
		this.encoder = encoder;
		this.bankAccountProxy = bankAccountProxy;
		this.cryptoWalletProxy = cryptoWalletProxy;
	}

	@Override
	public List<UserDto> getAllUsers(String requesterRole) {
		AccessGuard.requireRole(requesterRole, Roles.OWNER, Roles.ADMIN);
		return repository.findAll().stream().map(this::toDto).toList();
	}

	@Override
	public UserDto getUserById(Long id, String requesterRole) {
		AccessGuard.requireRole(requesterRole, Roles.OWNER, Roles.ADMIN);
		return toDto(findById(id));
	}

	@Override
	@Transactional
	public ResponseEntity<UserDto> createUser(UserDto user, String requesterRole) {
		AccessGuard.requireRole(requesterRole, Roles.OWNER, Roles.ADMIN);
		if (user == null) {
			throw new InvalidUserDataException("Podaci o korisniku nisu prosledjeni");
		}

		String email = validateEmail(user.email());
		String role = validateRole(user.role());
		validatePassword(user.password());

		if (Roles.ADMIN.equals(requesterRole) && !Roles.USER.equals(role)) {
			throw new ForbiddenActionException("ADMIN moze da dodaje samo korisnike sa ulogom USER");
		}
		if (Roles.OWNER.equals(role) && repository.existsByRole(Roles.OWNER)) {
			throw new OwnerAlreadyExistsException("U sistemu vec postoji korisnik sa ulogom OWNER (dozvoljen je samo jedan)");
		}
		if (repository.existsByEmailIgnoreCase(email)) {
			throw new DuplicateEmailException("Korisnik sa email adresom " + email + " vec postoji");
		}

		UserModel saved = repository.save(new UserModel(email, encoder.encode(user.password()), role));

		if (Roles.USER.equals(role)) {
			createAccountsFor(email);
		}
		return ResponseEntity.status(HttpStatus.CREATED).body(toDto(saved));
	}

	@Override
	@Transactional
	public UserDto updateUser(Long id, UserDto user, String requesterRole) {
		AccessGuard.requireRole(requesterRole, Roles.OWNER, Roles.ADMIN);
		if (user == null) {
			throw new InvalidUserDataException("Podaci o korisniku nisu prosledjeni");
		}
		UserModel existing = findById(id);

		String oldEmail = existing.getEmail();
		String oldRole = existing.getRole();
		String newEmail = user.email() == null || user.email().isBlank() ? oldEmail : validateEmail(user.email());
		String newRole = user.role() == null || user.role().isBlank() ? oldRole : validateRole(user.role());

		if (Roles.ADMIN.equals(requesterRole)) {
			if (!Roles.USER.equals(oldRole)) {
				throw new ForbiddenActionException("ADMIN moze da azurira samo korisnike sa ulogom USER");
			}
			if (!Roles.USER.equals(newRole)) {
				throw new ForbiddenActionException("ADMIN ne moze korisniku da dodeli ulogu " + newRole);
			}
		}
		if (Roles.OWNER.equals(oldRole) && !Roles.OWNER.equals(newRole)) {
			throw new InvalidRoleException("Uloga OWNER se ne moze promeniti - sistem mora imati jednog OWNER-a");
		}
		if (!Roles.OWNER.equals(oldRole) && Roles.OWNER.equals(newRole)) {
			throw new OwnerAlreadyExistsException("U sistemu vec postoji korisnik sa ulogom OWNER (dozvoljen je samo jedan)");
		}
		if (!newEmail.equalsIgnoreCase(oldEmail) && repository.existsByEmailIgnoreCase(newEmail)) {
			throw new DuplicateEmailException("Korisnik sa email adresom " + newEmail + " vec postoji");
		}
		if (user.password() != null && !user.password().isBlank()) {
			validatePassword(user.password());
			existing.setPassword(encoder.encode(user.password()));
		}

		existing.setEmail(newEmail);
		existing.setRole(newRole);
		UserModel saved = repository.save(existing);

		boolean wasUser = Roles.USER.equals(oldRole);
		boolean isUser = Roles.USER.equals(newRole);
		if (wasUser && !isUser) {
			deleteAccountsFor(oldEmail);
		} else if (!wasUser && isUser) {
			createAccountsFor(newEmail);
		} else if (wasUser && !newEmail.equalsIgnoreCase(oldEmail)) {
			bankAccountProxy.changeEmail(oldEmail, newEmail);
			cryptoWalletProxy.changeEmail(oldEmail, newEmail);
		}
		return toDto(saved);
	}

	@Override
	@Transactional
	public MessageDto deleteUser(Long id, String requesterRole) {
		AccessGuard.requireRole(requesterRole, Roles.OWNER);
		UserModel existing = findById(id);

		if (Roles.OWNER.equals(existing.getRole())) {
			throw new ForbiddenActionException("Korisnik sa ulogom OWNER ne moze biti obrisan");
		}
		if (Roles.USER.equals(existing.getRole())) {
			deleteAccountsFor(existing.getEmail());
		}
		repository.delete(existing);
		return new MessageDto("Korisnik " + existing.getEmail() + " je uspesno obrisan"
				+ (Roles.USER.equals(existing.getRole()) ? " (zajedno sa bankovnim racunom i crypto novcanikom)" : ""));
	}

	@Override
	public UserDto getUserByEmail(String email) {
		return toDto(findByEmail(email));
	}

	@Override
	public UserAuthDto getAuthData(String email) {
		UserModel user = findByEmail(email);
		return new UserAuthDto(user.getEmail(), user.getPassword(), user.getRole());
	}

	private void createAccountsFor(String email) {
		bankAccountProxy.createDefaultAccount(email);
		try {
			cryptoWalletProxy.createDefaultWallet(email);
		} catch (RuntimeException e) {
			ignoreNotFound(() -> bankAccountProxy.deleteAccount(email));
			throw e;
		}
	}

	private void deleteAccountsFor(String email) {
		ignoreNotFound(() -> bankAccountProxy.deleteAccount(email));
		ignoreNotFound(() -> cryptoWalletProxy.deleteWallet(email));
	}

	private void ignoreNotFound(Runnable action) {
		try {
			action.run();
		} catch (RemoteServiceException e) {
			if (e.getStatus() != HttpStatus.NOT_FOUND) {
				throw e;
			}
		}
	}

	private UserModel findById(Long id) {
		return repository.findById(id)
				.orElseThrow(() -> new UserNotFoundException("Korisnik sa ID-jem " + id + " ne postoji"));
	}

	private UserModel findByEmail(String email) {
		if (email == null || email.isBlank()) {
			throw new InvalidUserDataException("Email nije prosledjen");
		}
		return repository.findByEmailIgnoreCase(email.trim())
				.orElseThrow(() -> new UserNotFoundException("Korisnik sa email adresom " + email + " ne postoji"));
	}

	private String validateEmail(String email) {
		if (email == null || email.isBlank()) {
			throw new InvalidUserDataException("Email adresa je obavezna");
		}
		String normalized = email.trim().toLowerCase(Locale.ROOT);
		if (!normalized.matches(EMAIL_REGEX)) {
			throw new InvalidUserDataException("Email adresa '" + email + "' nije u ispravnom formatu");
		}
		return normalized;
	}

	private String validateRole(String role) {
		if (role == null || role.isBlank()) {
			throw new InvalidRoleException("Uloga je obavezna (OWNER, ADMIN ili USER)");
		}
		String normalized = role.trim().toUpperCase(Locale.ROOT);
		if (!Roles.isValid(normalized)) {
			throw new InvalidRoleException("Uloga '" + role + "' ne postoji - dozvoljene su: OWNER, ADMIN, USER");
		}
		return normalized;
	}

	private void validatePassword(String password) {
		if (password == null || password.isBlank()) {
			throw new InvalidUserDataException("Lozinka je obavezna");
		}
		if (password.length() < 4) {
			throw new InvalidUserDataException("Lozinka mora imati najmanje 4 karaktera");
		}
	}

	private UserDto toDto(UserModel model) {
		return new UserDto(model.getId(), model.getEmail(), null, model.getRole());
	}
}
