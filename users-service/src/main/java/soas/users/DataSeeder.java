package soas.users;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import soas.library.util.Roles;
import soas.users.model.UserModel;
import soas.users.repository.UserRepository;

@Component
public class DataSeeder implements CommandLineRunner {
	private final UserRepository repository;
	private final BCryptPasswordEncoder encoder;

	public DataSeeder(UserRepository repository, BCryptPasswordEncoder encoder) {
		this.repository = repository;
		this.encoder = encoder;
	}

	@Override
	public void run(String... args) {
		if (repository.count() > 0) {
			return;
		}
		repository.save(new UserModel("owner@soas.com", encoder.encode("owner123"), Roles.OWNER));
		repository.save(new UserModel("admin@soas.com", encoder.encode("admin123"), Roles.ADMIN));
		repository.save(new UserModel("user1@soas.com", encoder.encode("user123"), Roles.USER));
		repository.save(new UserModel("user2@soas.com", encoder.encode("user123"), Roles.USER));
	}
}
