package soas.library.proxies.external;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import soas.library.dto.external.ExchangeRateApiResponse;

@FeignClient(name = "exchange-rate-api", url = "${external.exchange-rate-api.url:https://open.er-api.com}")
public interface ExchangeRateApiProxy {
	@GetMapping("/v6/latest/{base}")
	ExchangeRateApiResponse getLatestRates(@PathVariable("base") String base);
}
