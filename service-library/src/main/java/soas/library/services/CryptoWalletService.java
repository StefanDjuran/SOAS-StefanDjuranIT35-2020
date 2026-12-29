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

import soas.library.dto.CryptoWalletDto;
import soas.library.dto.MessageDto;
import soas.library.util.AppHeaders;

public interface CryptoWalletService {
	@GetMapping("/crypto-wallet")
	List<CryptoWalletDto> getAllWallets(
			@RequestHeader(value = AppHeaders.USER_ROLE, required = false) String requesterRole);

	@GetMapping("/crypto-wallet/me")
	CryptoWalletDto getMyWallet(@RequestHeader(value = AppHeaders.USER_EMAIL, required = false) String requesterEmail,
			@RequestHeader(value = AppHeaders.USER_ROLE, required = false) String requesterRole);

	@GetMapping("/crypto-wallet/{email}")
	CryptoWalletDto getWallet(@PathVariable("email") String email,
			@RequestHeader(value = AppHeaders.USER_EMAIL, required = false) String requesterEmail,
			@RequestHeader(value = AppHeaders.USER_ROLE, required = false) String requesterRole);

	@PostMapping("/crypto-wallet")
	ResponseEntity<CryptoWalletDto> createWallet(@RequestBody CryptoWalletDto wallet,
			@RequestHeader(value = AppHeaders.USER_ROLE, required = false) String requesterRole);

	@PutMapping("/crypto-wallet/{email}")
	CryptoWalletDto updateWallet(@PathVariable("email") String email, @RequestBody CryptoWalletDto wallet,
			@RequestHeader(value = AppHeaders.USER_ROLE, required = false) String requesterRole);

	@GetMapping("/crypto-wallet/internal/{email}")
	CryptoWalletDto getWalletInternal(@PathVariable("email") String email);

	@PostMapping("/crypto-wallet/internal/{email}")
	CryptoWalletDto createDefaultWallet(@PathVariable("email") String email);

	@DeleteMapping("/crypto-wallet/internal/{email}")
	MessageDto deleteWallet(@PathVariable("email") String email);

	@PutMapping("/crypto-wallet/internal/{email}/email")
	CryptoWalletDto changeEmail(@PathVariable("email") String email, @RequestParam("newEmail") String newEmail);

	@PutMapping("/crypto-wallet/internal/{email}/balance")
	CryptoWalletDto changeBalance(@PathVariable("email") String email, @RequestParam("currency") String currency,
			@RequestParam("amount") BigDecimal amount);

	@PutMapping("/crypto-wallet/internal/{email}/exchange")
	CryptoWalletDto exchange(@PathVariable("email") String email, @RequestParam("from") String from,
			@RequestParam("fromAmount") BigDecimal fromAmount, @RequestParam("to") String to,
			@RequestParam("toAmount") BigDecimal toAmount);
}
