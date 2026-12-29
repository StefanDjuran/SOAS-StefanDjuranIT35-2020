package soas.library.services;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import soas.library.dto.ExchangeRateDto;

public interface CurrencyExchangeService {
	@GetMapping("/currency-exchange")
	ExchangeRateDto getExchangeRate(@RequestParam("from") String from, @RequestParam("to") String to);

	@GetMapping("/currency-exchange/currencies")
	List<String> getSupportedCurrencies();
}
