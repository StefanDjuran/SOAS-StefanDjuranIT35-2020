package soas.cryptoexchange;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

import soas.library.proxies.external.CoinbaseApiProxy;

@SpringBootApplication(scanBasePackages = { "soas.cryptoexchange", "soas.util" })
@EnableFeignClients(clients = { CoinbaseApiProxy.class })
public class CryptoExchangeApplication {
	public static void main(String[] args) {
		SpringApplication.run(CryptoExchangeApplication.class, args);
	}
}
