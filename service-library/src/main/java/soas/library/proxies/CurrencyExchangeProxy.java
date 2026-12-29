package soas.library.proxies;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import soas.library.dto.ExchangeRateDto;

@FeignClient(name = "currency-exchange")
public interface CurrencyExchangeProxy {
	@GetMapping("/currency-exchange")
	ExchangeRateDto getExchangeRate(@RequestParam("from") String from, @RequestParam("to") String to);
}
