package soas.library.proxies;

import java.math.BigDecimal;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import soas.library.dto.BankAccountDto;
import soas.library.dto.MessageDto;

@FeignClient(name = "bank-account")
public interface BankAccountProxy {
	@GetMapping("/bank-account/internal/{email}")
	BankAccountDto getAccount(@PathVariable("email") String email);

	@PostMapping("/bank-account/internal/{email}")
	BankAccountDto createDefaultAccount(@PathVariable("email") String email);

	@DeleteMapping("/bank-account/internal/{email}")
	MessageDto deleteAccount(@PathVariable("email") String email);

	@PutMapping("/bank-account/internal/{email}/email")
	BankAccountDto changeEmail(@PathVariable("email") String email, @RequestParam("newEmail") String newEmail);

	@PutMapping("/bank-account/internal/{email}/balance")
	BankAccountDto changeBalance(@PathVariable("email") String email, @RequestParam("currency") String currency,
			@RequestParam("amount") BigDecimal amount);

	@PutMapping("/bank-account/internal/{email}/exchange")
	BankAccountDto exchange(@PathVariable("email") String email, @RequestParam("from") String from,
			@RequestParam("fromAmount") BigDecimal fromAmount, @RequestParam("to") String to,
			@RequestParam("toAmount") BigDecimal toAmount);
}
