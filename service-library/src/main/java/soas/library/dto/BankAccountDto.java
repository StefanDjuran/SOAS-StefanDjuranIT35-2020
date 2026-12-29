package soas.library.dto;

import java.math.BigDecimal;
import java.util.Map;

public record BankAccountDto(Long id, String email, Map<String, BigDecimal> balances) {
}
