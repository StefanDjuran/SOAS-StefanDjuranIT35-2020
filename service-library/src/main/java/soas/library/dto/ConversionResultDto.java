package soas.library.dto;

import java.math.BigDecimal;

public record ConversionResultDto(String message, String from, BigDecimal quantity, String to,
		BigDecimal receivedAmount, BankAccountDto bankAccount) {
}
