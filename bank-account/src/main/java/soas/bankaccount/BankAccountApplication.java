package soas.bankaccount;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

import soas.library.proxies.UsersServiceProxy;

@SpringBootApplication(scanBasePackages = { "soas.bankaccount", "soas.util" })
@EnableFeignClients(clients = { UsersServiceProxy.class })
public class BankAccountApplication {
	public static void main(String[] args) {
		SpringApplication.run(BankAccountApplication.class, args);
	}
}
