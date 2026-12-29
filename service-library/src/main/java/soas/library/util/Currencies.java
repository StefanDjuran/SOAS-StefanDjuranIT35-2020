package soas.library.util;

import java.util.List;
import java.util.Locale;

public final class Currencies {
	public static final List<String> CRYPTO = List.of("BTC", "ETH", "USDT", "BNB", "SOL", "XRP", "ADA", "DOGE",
			"LTC", "DOT");

	public static final List<String> CRYPTO_TRADE_FIAT = List.of("USD", "EUR");

	public static final String DEFAULT_FIAT = "EUR";

	public static final String DEFAULT_CRYPTO = "ETH";

	private Currencies() {
	}

	public static String normalize(String code) {
		return code == null ? null : code.trim().toUpperCase(Locale.ROOT);
	}

	public static boolean isCrypto(String code) {
		return code != null && CRYPTO.contains(normalize(code));
	}

	public static boolean looksLikeFiat(String code) {
		String c = normalize(code);
		return c != null && c.matches("[A-Z]{3}") && !isCrypto(c);
	}
}
