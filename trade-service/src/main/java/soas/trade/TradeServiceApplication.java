package soas.trade;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

import soas.library.proxies.BankAccountProxy;
import soas.library.proxies.CryptoExchangeProxy;
import soas.library.proxies.CryptoWalletProxy;
import soas.library.proxies.CurrencyConversionProxy;

@SpringBootApplication(scanBasePackages = { "soas.trade", "soas.util" })
@EnableFeignClients(clients = { BankAccountProxy.class, CryptoWalletProxy.class, CryptoExchangeProxy.class,
		CurrencyConversionProxy.class })
public class TradeServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(TradeServiceApplication.class, args);
	}
}
