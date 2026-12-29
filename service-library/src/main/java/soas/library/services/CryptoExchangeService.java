package soas.library.services;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import soas.library.dto.ExchangeRateDto;

public interface CryptoExchangeService {
	@GetMapping("/crypto-exchange")
	ExchangeRateDto getExchangeRate(@RequestParam("from") String from, @RequestParam("to") String to);

	@GetMapping("/crypto-exchange/currencies")
	List<String> getSupportedCurrencies();
}
