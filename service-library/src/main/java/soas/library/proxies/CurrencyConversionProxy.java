package soas.library.proxies;

import java.math.BigDecimal;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import soas.library.dto.ConversionResultDto;
import soas.library.util.AppHeaders;

@FeignClient(name = "currency-conversion")
public interface CurrencyConversionProxy {
	@GetMapping("/currency-conversion")
	ConversionResultDto convert(@RequestParam("from") String from, @RequestParam("to") String to,
			@RequestParam("quantity") BigDecimal quantity,
			@RequestHeader(AppHeaders.USER_EMAIL) String requesterEmail,
			@RequestHeader(AppHeaders.USER_ROLE) String requesterRole);
}
