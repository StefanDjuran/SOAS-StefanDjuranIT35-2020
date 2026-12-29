package soas.library.dto;

import java.math.BigDecimal;
import java.util.Map;

public record CryptoWalletDto(Long id, String email, Map<String, BigDecimal> balances) {
}
