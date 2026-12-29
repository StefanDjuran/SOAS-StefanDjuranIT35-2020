package soas.library.services;

import java.math.BigDecimal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import soas.library.dto.ConversionResultDto;
import soas.library.util.AppHeaders;

public interface CurrencyConversionService {
	@GetMapping("/currency-conversion")
	ConversionResultDto convert(@RequestParam("from") String from, @RequestParam("to") String to,
			@RequestParam("quantity") BigDecimal quantity,
			@RequestHeader(value = AppHeaders.USER_EMAIL, required = false) String requesterEmail,
			@RequestHeader(value = AppHeaders.USER_ROLE, required = false) String requesterRole);
}
