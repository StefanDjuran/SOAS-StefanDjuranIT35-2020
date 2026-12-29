package soas.library.proxies.external;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import soas.library.dto.external.CoinbaseRatesResponse;

@FeignClient(name = "coinbase-api", url = "${external.coinbase.url:https://api.coinbase.com}")
public interface CoinbaseApiProxy {
	@GetMapping("/v2/exchange-rates")
	CoinbaseRatesResponse getRates(@RequestParam("currency") String currency);
}
