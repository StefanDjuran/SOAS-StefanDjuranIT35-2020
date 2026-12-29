package soas.library.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import soas.library.dto.BankAccountDto;
import soas.library.dto.MessageDto;
import soas.library.util.AppHeaders;

public interface BankAccountService {
	@GetMapping("/bank-account")
	List<BankAccountDto> getAllAccounts(
			@RequestHeader(value = AppHeaders.USER_ROLE, required = false) String requesterRole);

	@GetMapping("/bank-account/me")
	BankAccountDto getMyAccount(@RequestHeader(value = AppHeaders.USER_EMAIL, required = false) String requesterEmail,
			@RequestHeader(value = AppHeaders.USER_ROLE, required = false) String requesterRole);

	@GetMapping("/bank-account/{email}")
	BankAccountDto getAccount(@PathVariable("email") String email,
			@RequestHeader(value = AppHeaders.USER_EMAIL, required = false) String requesterEmail,
			@RequestHeader(value = AppHeaders.USER_ROLE, required = false) String requesterRole);

	@PostMapping("/bank-account")
	ResponseEntity<BankAccountDto> createAccount(@RequestBody BankAccountDto account,
			@RequestHeader(value = AppHeaders.USER_ROLE, required = false) String requesterRole);

	@PutMapping("/bank-account/{email}")
	BankAccountDto updateAccount(@PathVariable("email") String email, @RequestBody BankAccountDto account,
			@RequestHeader(value = AppHeaders.USER_ROLE, required = false) String requesterRole);

	@GetMapping("/bank-account/internal/{email}")
	BankAccountDto getAccountInternal(@PathVariable("email") String email);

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
