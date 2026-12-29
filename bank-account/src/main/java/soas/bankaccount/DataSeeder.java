package soas.bankaccount;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import soas.bankaccount.model.BankAccountModel;
import soas.bankaccount.repository.BankAccountRepository;

@Component
public class DataSeeder implements CommandLineRunner {
	private final BankAccountRepository repository;

	public DataSeeder(BankAccountRepository repository) {
		this.repository = repository;
	}

	@Override
	public void run(String... args) {
		if (repository.count() > 0) {
			return;
		}
		BankAccountModel user1 = new BankAccountModel("user1@soas.com");
		user1.getBalances().put("EUR", new BigDecimal("1000.00"));
		user1.getBalances().put("USD", new BigDecimal("500.00"));
		user1.getBalances().put("RSD", new BigDecimal("50000.00"));
		repository.save(user1);

		BankAccountModel user2 = new BankAccountModel("user2@soas.com");
		user2.getBalances().put("EUR", new BigDecimal("200.00"));
		repository.save(user2);
	}
}
