package soas.cryptowallet;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import soas.cryptowallet.model.CryptoWalletModel;
import soas.cryptowallet.repository.CryptoWalletRepository;

@Component
public class DataSeeder implements CommandLineRunner {
	private final CryptoWalletRepository repository;

	public DataSeeder(CryptoWalletRepository repository) {
		this.repository = repository;
	}

	@Override
	public void run(String... args) {
		if (repository.count() > 0) {
			return;
		}
		CryptoWalletModel user1 = new CryptoWalletModel("user1@soas.com");
		user1.getBalances().put("ETH", new BigDecimal("1.00000000"));
		user1.getBalances().put("BTC", new BigDecimal("0.05000000"));
		repository.save(user1);

		CryptoWalletModel user2 = new CryptoWalletModel("user2@soas.com");
		user2.getBalances().put("ETH", new BigDecimal("0.00000000"));
		repository.save(user2);
	}
}
