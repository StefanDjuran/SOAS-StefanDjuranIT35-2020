package soas.library.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TradeResultDto(String message, BankAccountDto bankAccount, CryptoWalletDto cryptoWallet) {
}
