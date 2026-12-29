package soas.users;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import soas.library.proxies.BankAccountProxy;
import soas.library.proxies.CryptoWalletProxy;

@SpringBootApplication(scanBasePackages = { "soas.users", "soas.util" })
@EnableFeignClients(clients = { BankAccountProxy.class, CryptoWalletProxy.class })
public class UsersServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(UsersServiceApplication.class, args);
	}

	@Bean
	BCryptPasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
