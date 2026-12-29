package soas.library.proxies;

import java.math.BigDecimal;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import soas.library.dto.CryptoWalletDto;
import soas.library.dto.MessageDto;

@FeignClient(name = "crypto-wallet")
public interface CryptoWalletProxy {
	@GetMapping("/crypto-wallet/internal/{email}")
	CryptoWalletDto getWallet(@PathVariable("email") String email);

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
