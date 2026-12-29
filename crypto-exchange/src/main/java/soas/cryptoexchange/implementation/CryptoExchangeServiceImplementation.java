package soas.cryptoexchange.implementation;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.RestController;

import soas.library.dto.ExchangeRateDto;
import soas.library.dto.external.CoinbaseRatesResponse;
import soas.library.proxies.external.CoinbaseApiProxy;
import soas.library.services.CryptoExchangeService;
import soas.library.util.Currencies;
import soas.util.exceptions.ExternalApiException;
import soas.util.exceptions.InvalidCurrencyException;

@RestController
public class CryptoExchangeServiceImplementation implements CryptoExchangeService {
	private static final Duration CACHE_DURATION = Duration.ofSeconds(30);

	private final CoinbaseApiProxy coinbaseProxy;
	private final Environment environment;
	private final Map<String, CachedRates> cache = new ConcurrentHashMap<>();

	public CryptoExchangeServiceImplementation(CoinbaseApiProxy coinbaseProxy, Environment environment) {
		this.coinbaseProxy = coinbaseProxy;
		this.environment = environment;
	}

	@Override
	public ExchangeRateDto getExchangeRate(String from, String to) {
		String fromCode = Currencies.normalize(from);
		String toCode = Currencies.normalize(to);
		validatePair(fromCode, toCode);

		BigDecimal rate;
		if (fromCode.equals(toCode)) {
			rate = BigDecimal.ONE;
		} else {
			String value = getRates(fromCode).get(toCode);
			if (value == null) {
				throw new InvalidCurrencyException("Eksterni API ne nudi kurs za par " + fromCode + " -> " + toCode);
			}
			rate = new BigDecimal(value);
		}
		return new ExchangeRateDto(fromCode, toCode, rate, environment.getProperty("local.server.port"));
	}

	@Override
	public List<String> getSupportedCurrencies() {
		return Currencies.CRYPTO;
	}

	private void validatePair(String from, String to) {
		if (from == null || from.isBlank() || to == null || to.isBlank()) {
			throw new InvalidCurrencyException("Parametri 'from' i 'to' su obavezni");
		}
		boolean fromCrypto = Currencies.isCrypto(from);
		boolean toCrypto = Currencies.isCrypto(to);
		if (!fromCrypto && !toCrypto) {
			throw new InvalidCurrencyException("Bar jedna od valuta mora biti crypto valuta (podrzane su: "
					+ String.join(", ", Currencies.CRYPTO) + ")");
		}
		String other = fromCrypto ? to : from;
		if (!Currencies.isCrypto(other) && !Currencies.CRYPTO_TRADE_FIAT.contains(other)) {
			throw new InvalidCurrencyException("Valuta '" + other
					+ "' nije podrzana - crypto valute se mogu menjati samo za druge crypto valute, USD ili EUR");
		}
	}

	private Map<String, String> getRates(String base) {
		CachedRates cached = cache.get(base);
		if (cached != null && cached.fetchedAt().plus(CACHE_DURATION).isAfter(Instant.now())) {
			return cached.rates();
		}
		CoinbaseRatesResponse response = coinbaseProxy.getRates(base);
		if (response == null || response.data() == null || response.data().rates() == null) {
			throw new ExternalApiException("Eksterni API za kurseve crypto valuta nije vratio ispravan odgovor");
		}
		cache.put(base, new CachedRates(response.data().rates(), Instant.now()));
		return response.data().rates();
	}

	private record CachedRates(Map<String, String> rates, Instant fetchedAt) {
	}
}
