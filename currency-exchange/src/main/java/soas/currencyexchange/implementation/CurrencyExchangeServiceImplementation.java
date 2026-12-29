package soas.currencyexchange.implementation;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.RestController;

import soas.library.dto.ExchangeRateDto;
import soas.library.dto.external.ExchangeRateApiResponse;
import soas.library.proxies.external.ExchangeRateApiProxy;
import soas.library.services.CurrencyExchangeService;
import soas.library.util.Currencies;
import soas.util.exceptions.ExternalApiException;
import soas.util.exceptions.InvalidCurrencyException;

@RestController
public class CurrencyExchangeServiceImplementation implements CurrencyExchangeService {
	private static final Duration CACHE_DURATION = Duration.ofMinutes(10);

	private final ExchangeRateApiProxy apiProxy;
	private final Environment environment;
	private final Map<String, CachedRates> cache = new ConcurrentHashMap<>();

	public CurrencyExchangeServiceImplementation(ExchangeRateApiProxy apiProxy, Environment environment) {
		this.apiProxy = apiProxy;
		this.environment = environment;
	}

	@Override
	public ExchangeRateDto getExchangeRate(String from, String to) {
		String fromCode = validate(from);
		String toCode = validate(to);

		BigDecimal rate;
		if (fromCode.equals(toCode)) {
			rate = BigDecimal.ONE;
		} else {
			rate = getRates(fromCode).get(toCode);
			if (rate == null) {
				throw new InvalidCurrencyException("Valuta " + toCode + " nije dostupna na eksternom API-ju");
			}
		}
		return new ExchangeRateDto(fromCode, toCode, rate, environment.getProperty("local.server.port"));
	}

	@Override
	public List<String> getSupportedCurrencies() {
		return getRates(Currencies.DEFAULT_FIAT).keySet().stream().sorted().toList();
	}

	private Map<String, BigDecimal> getRates(String base) {
		CachedRates cached = cache.get(base);
		if (cached != null && cached.fetchedAt().plus(CACHE_DURATION).isAfter(Instant.now())) {
			return cached.rates();
		}
		ExchangeRateApiResponse response = apiProxy.getLatestRates(base);
		if (response == null || !"success".equalsIgnoreCase(response.result()) || response.rates() == null) {
			if (response != null && "error".equalsIgnoreCase(response.result())) {
				throw new InvalidCurrencyException("Valuta " + base + " nije dostupna na eksternom API-ju");
			}
			throw new ExternalApiException("Eksterni API za kurseve fiat valuta nije vratio ispravan odgovor");
		}
		cache.put(base, new CachedRates(response.rates(), Instant.now()));
		return response.rates();
	}

	private String validate(String code) {
		if (!Currencies.looksLikeFiat(code)) {
			throw new InvalidCurrencyException("'" + code
					+ "' nije ispravan kod fiat valute (ocekuje se 3 slova, npr. EUR, USD, RSD)");
		}
		return Currencies.normalize(code);
	}

	private record CachedRates(Map<String, BigDecimal> rates, Instant fetchedAt) {
	}
}
