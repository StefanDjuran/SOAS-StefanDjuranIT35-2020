package soas.currencyconversion.implementation;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.web.bind.annotation.RestController;

import soas.library.dto.BankAccountDto;
import soas.library.dto.ConversionResultDto;
import soas.library.dto.ExchangeRateDto;
import soas.library.proxies.BankAccountProxy;
import soas.library.proxies.CurrencyExchangeProxy;
import soas.library.services.CurrencyConversionService;
import soas.library.util.Currencies;
import soas.library.util.Roles;
import soas.util.exceptions.InsufficientFundsException;
import soas.util.exceptions.InvalidCurrencyException;
import soas.util.exceptions.InvalidQuantityException;
import soas.util.security.AccessGuard;

@RestController
public class CurrencyConversionServiceImplementation implements CurrencyConversionService {
	private final CurrencyExchangeProxy exchangeProxy;
	private final BankAccountProxy bankAccountProxy;

	public CurrencyConversionServiceImplementation(CurrencyExchangeProxy exchangeProxy,
			BankAccountProxy bankAccountProxy) {
		this.exchangeProxy = exchangeProxy;
		this.bankAccountProxy = bankAccountProxy;
	}

	@Override
	public ConversionResultDto convert(String from, String to, BigDecimal quantity, String requesterEmail,
			String requesterRole) {
		AccessGuard.requireRole(requesterRole, Roles.USER);
		String email = AccessGuard.requireEmail(requesterEmail);

		String fromCode = validateCurrency(from);
		String toCode = validateCurrency(to);
		if (fromCode.equals(toCode)) {
			throw new InvalidCurrencyException("Valute za razmenu moraju biti razlicite");
		}
		if (quantity == null || quantity.signum() <= 0) {
			throw new InvalidQuantityException("Kolicina za razmenu mora biti veca od nule");
		}
		BigDecimal amount = quantity.setScale(2, RoundingMode.HALF_UP);
		if (amount.signum() <= 0) {
			throw new InvalidQuantityException("Kolicina za razmenu mora biti najmanje 0.01");
		}

		BankAccountDto account = bankAccountProxy.getAccount(email);
		BigDecimal available = account.balances().get(fromCode);
		if (available == null) {
			throw new InsufficientFundsException("Na vasem racunu ne postoji valuta " + fromCode);
		}
		if (available.compareTo(amount) < 0) {
			throw new InsufficientFundsException("Nemate dovoljno sredstava: trazeno " + fromCode + " " + amount
					+ ", a dostupno je " + fromCode + " " + available);
		}

		ExchangeRateDto rate = exchangeProxy.getExchangeRate(fromCode, toCode);
		BigDecimal received = amount.multiply(rate.conversionMultiple()).setScale(2, RoundingMode.HALF_UP);
		if (received.signum() <= 0) {
			throw new InvalidQuantityException("Kolicina je premala - nakon razmene bi se dobilo 0 " + toCode);
		}

		BankAccountDto updated = bankAccountProxy.exchange(email, fromCode, amount, toCode, received);

		String message = "Uspesno je izvrsena razmena " + fromCode + ": " + amount.stripTrailingZeros().toPlainString()
				+ " za " + toCode + ": " + received.toPlainString();
		return new ConversionResultDto(message, fromCode, amount, toCode, received, updated);
	}

	private String validateCurrency(String code) {
		if (!Currencies.looksLikeFiat(code)) {
			throw new InvalidCurrencyException("'" + code
					+ "' nije ispravan kod fiat valute (ocekuje se 3 slova, npr. EUR, USD, RSD)");
		}
		return Currencies.normalize(code);
	}
}
