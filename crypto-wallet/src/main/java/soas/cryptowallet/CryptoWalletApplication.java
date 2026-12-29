package soas.cryptowallet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

import soas.library.proxies.UsersServiceProxy;

@SpringBootApplication(scanBasePackages = { "soas.cryptowallet", "soas.util" })
@EnableFeignClients(clients = { UsersServiceProxy.class })
public class CryptoWalletApplication {
	public static void main(String[] args) {
		SpringApplication.run(CryptoWalletApplication.class, args);
	}
}
