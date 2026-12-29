package soas.library.dto;

import java.math.BigDecimal;

public record ExchangeRateDto(String from, String to, BigDecimal conversionMultiple, String environment) {
}
