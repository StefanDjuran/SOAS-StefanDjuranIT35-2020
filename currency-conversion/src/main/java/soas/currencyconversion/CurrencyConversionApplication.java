package soas.currencyconversion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

import soas.library.proxies.BankAccountProxy;
import soas.library.proxies.CurrencyExchangeProxy;

@SpringBootApplication(scanBasePackages = { "soas.currencyconversion", "soas.util" })
@EnableFeignClients(clients = { CurrencyExchangeProxy.class, BankAccountProxy.class })
public class CurrencyConversionApplication {
	public static void main(String[] args) {
		SpringApplication.run(CurrencyConversionApplication.class, args);
	}
}
