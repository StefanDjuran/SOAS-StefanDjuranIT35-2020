package soas.currencyexchange;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

import soas.library.proxies.external.ExchangeRateApiProxy;

@SpringBootApplication(scanBasePackages = { "soas.currencyexchange", "soas.util" })
@EnableFeignClients(clients = { ExchangeRateApiProxy.class })
public class CurrencyExchangeApplication {
	public static void main(String[] args) {
		SpringApplication.run(CurrencyExchangeApplication.class, args);
	}
}
