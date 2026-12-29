package soas.trade.implementation;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RestController;

import soas.library.dto.BankAccountDto;
import soas.library.dto.ConversionResultDto;
import soas.library.dto.CryptoWalletDto;
import soas.library.dto.TradeResultDto;
import soas.library.proxies.BankAccountProxy;
import soas.library.proxies.CryptoWalletProxy;
import soas.library.proxies.CurrencyConversionProxy;
import soas.library.services.TradeService;
import soas.library.util.Currencies;
import soas.library.util.Roles;
import soas.util.exceptions.InsufficientFundsException;
import soas.util.exceptions.InvalidCurrencyException;
import soas.util.exceptions.InvalidQuantityException;
import soas.util.exceptions.InvalidTradeRequestException;
import soas.util.security.AccessGuard;

@RestController
public class TradeServiceImplementation implements TradeService {
	private static final Logger log = LoggerFactory.getLogger(TradeServiceImplementation.class);

	private static final String BRIDGE_FIAT = "EUR";
	private static final int FIAT_SCALE = 2;
	private static final int CRYPTO_SCALE = 8;

	private final BankAccountProxy bankAccountProxy;
	private final CryptoWalletProxy cryptoWalletProxy;
	private final CurrencyConversionProxy currencyConversionProxy;
	private final CryptoRateClient cryptoRateClient;

	public TradeServiceImplementation(BankAccountProxy bankAccountProxy, CryptoWalletProxy cryptoWalletProxy,
			CurrencyConversionProxy currencyConversionProxy, CryptoRateClient cryptoRateClient) {
		this.bankAccountProxy = bankAccountProxy;
		this.cryptoWalletProxy = cryptoWalletProxy;
		this.currencyConversionProxy = currencyConversionProxy;
		this.cryptoRateClient = cryptoRateClient;
	}

	@Override
	public TradeResultDto trade(String from, String to, BigDecimal quantity, String requesterEmail,
			String requesterRole) {
		AccessGuard.requireRole(requesterRole, Roles.USER);
		String email = AccessGuard.requireEmail(requesterEmail);

		String fromCode = Currencies.normalize(from);
		String toCode = Currencies.normalize(to);
		if (fromCode == null || fromCode.isBlank() || toCode == null || toCode.isBlank()) {
			throw new InvalidTradeRequestException("Parametri 'from' i 'to' su obavezni");
		}
		if (fromCode.equals(toCode)) {
			throw new InvalidTradeRequestException("Valute za razmenu moraju biti razlicite");
		}
		if (quantity == null || quantity.signum() <= 0) {
			throw new InvalidQuantityException("Kolicina za razmenu mora biti veca od nule");
		}

		boolean fromCrypto = Currencies.isCrypto(fromCode);
		boolean toCrypto = Currencies.isCrypto(toCode);

		if (fromCrypto && toCrypto) {
			return cryptoToCrypto(email, fromCode, toCode, quantity);
		}
		if (!fromCrypto && toCrypto) {
			requireFiat(fromCode);
			return fiatToCrypto(email, fromCode, toCode, quantity);
		}
		if (fromCrypto) {
			requireFiat(toCode);
			return cryptoToFiat(email, fromCode, toCode, quantity);
		}
		throw new InvalidTradeRequestException("Trade servis menja crypto valute (bar jedna valuta mora biti crypto: "
				+ String.join(", ", Currencies.CRYPTO) + "). Za razmenu fiat u fiat koristite currency-conversion");
	}

	private TradeResultDto cryptoToCrypto(String email, String from, String to, BigDecimal quantity) {
		BigDecimal amount = cryptoScale(quantity);
		requireWalletFunds(email, from, amount);

		BigDecimal rate = cryptoRateClient.getRate(from, to);
		BigDecimal received = cryptoScale(amount.multiply(rate));
		requirePositive(received, to);

		CryptoWalletDto wallet = cryptoWalletProxy.exchange(email, from, amount, to, received);
		String message = "Uspesno je izvrsena razmena " + from + ": " + plain(amount) + " za " + to + ": "
				+ plain(received);
		return new TradeResultDto(message, null, wallet);
	}

	private TradeResultDto fiatToCrypto(String email, String from, String to, BigDecimal quantity) {
		BigDecimal amount = fiatScale(quantity);
		requirePositive(amount, from);

		String baseFiat = Currencies.CRYPTO_TRADE_FIAT.contains(from) ? from : BRIDGE_FIAT;
		requireBankFunds(email, from, amount);

		BigDecimal rate = cryptoRateClient.getRate(baseFiat, to);

		BigDecimal baseAmount = amount;
		String conversionNote = "";
		if (!from.equals(baseFiat)) {
			ConversionResultDto conversion = currencyConversionProxy.convert(from, baseFiat, amount, email, Roles.USER);
			baseAmount = conversion.receivedAmount();
			conversionNote = " (" + from + " je prvo zamenjen kroz currency-conversion: " + conversion.message() + ")";
		}

		BigDecimal received = cryptoScale(baseAmount.multiply(rate));
		requirePositive(received, to);

		bankAccountProxy.changeBalance(email, baseFiat, baseAmount.negate());
		CryptoWalletDto wallet;
		try {
			wallet = cryptoWalletProxy.changeBalance(email, to, received);
		} catch (RuntimeException e) {
			log.warn("Dodavanje crypto valute nije uspelo - vracam {} {} na racun", baseAmount, baseFiat);
			bankAccountProxy.changeBalance(email, baseFiat, baseAmount);
			throw e;
		}

		String message = "Uspesno je izvrsena razmena " + from + ": " + plain(amount) + " za " + to + ": "
				+ plain(received) + conversionNote;
		return new TradeResultDto(message, null, wallet);
	}

	private TradeResultDto cryptoToFiat(String email, String from, String to, BigDecimal quantity) {
		BigDecimal amount = cryptoScale(quantity);
		requireWalletFunds(email, from, amount);

		String baseFiat = Currencies.CRYPTO_TRADE_FIAT.contains(to) ? to : BRIDGE_FIAT;
		BigDecimal rate = cryptoRateClient.getRate(from, baseFiat);
		BigDecimal baseAmount = fiatScale(amount.multiply(rate));
		requirePositive(baseAmount, baseFiat);

		cryptoWalletProxy.changeBalance(email, from, amount.negate());
		BankAccountDto account;
		try {
			account = bankAccountProxy.changeBalance(email, baseFiat, baseAmount);
		} catch (RuntimeException e) {
			log.warn("Dodavanje fiat valute nije uspelo - vracam {} {} u novcanik", amount, from);
			cryptoWalletProxy.changeBalance(email, from, amount);
			throw e;
		}

		if (to.equals(baseFiat)) {
			String message = "Uspesno je izvrsena razmena " + from + ": " + plain(amount) + " za " + to + ": "
					+ plain(baseAmount);
			return new TradeResultDto(message, account, null);
		}

		ConversionResultDto conversion;
		try {
			conversion = currencyConversionProxy.convert(baseFiat, to, baseAmount, email, Roles.USER);
		} catch (RuntimeException e) {
			log.warn("Konverzija {} -> {} nije uspela - ponistavam celu transakciju", baseFiat, to);
			bankAccountProxy.changeBalance(email, baseFiat, baseAmount.negate());
			cryptoWalletProxy.changeBalance(email, from, amount);
			throw e;
		}

		String message = "Uspesno je izvrsena razmena " + from + ": " + plain(amount) + " za " + to + ": "
				+ plain(conversion.receivedAmount()) + " (" + from + " je prvo prodat za " + baseFiat + ": "
				+ plain(baseAmount) + ", pa je kroz currency-conversion zamenjen u " + to + ")";
		return new TradeResultDto(message, conversion.bankAccount(), null);
	}

	private void requireFiat(String code) {
		if (!Currencies.looksLikeFiat(code)) {
			throw new InvalidCurrencyException("'" + code + "' nije ni podrzana crypto valuta (" + String.join(", ",
					Currencies.CRYPTO) + ") ni ispravan kod fiat valute");
		}
	}

	private void requireWalletFunds(String email, String currency, BigDecimal amount) {
		requirePositive(amount, currency);
		CryptoWalletDto wallet = cryptoWalletProxy.getWallet(email);
		BigDecimal available = wallet.balances().get(currency);
		if (available == null) {
			throw new InsufficientFundsException("U vasem crypto novcaniku ne postoji valuta " + currency);
		}
		if (available.compareTo(amount) < 0) {
			throw new InsufficientFundsException("Nemate dovoljno sredstava u novcaniku: trazeno " + currency + " "
					+ plain(amount) + ", a dostupno je " + currency + " " + plain(available));
		}
	}

	private void requireBankFunds(String email, String currency, BigDecimal amount) {
		BankAccountDto account = bankAccountProxy.getAccount(email);
		BigDecimal available = account.balances().get(currency);
		if (available == null) {
			throw new InsufficientFundsException("Na vasem bankovnom racunu ne postoji valuta " + currency);
		}
		if (available.compareTo(amount) < 0) {
			throw new InsufficientFundsException("Nemate dovoljno sredstava na racunu: trazeno " + currency + " "
					+ plain(amount) + ", a dostupno je " + currency + " " + plain(available));
		}
	}

	private void requirePositive(BigDecimal amount, String currency) {
		if (amount.signum() <= 0) {
			throw new InvalidQuantityException("Kolicina je premala - iznos u valuti " + currency + " bi bio 0");
		}
	}

	private static BigDecimal fiatScale(BigDecimal value) {
		return value.setScale(FIAT_SCALE, RoundingMode.HALF_UP);
	}

	private static BigDecimal cryptoScale(BigDecimal value) {
		return value.setScale(CRYPTO_SCALE, RoundingMode.HALF_DOWN);
	}

	private static String plain(BigDecimal value) {
		return value.stripTrailingZeros().toPlainString();
	}
}
