package soas.trade.implementation;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import soas.library.proxies.CryptoExchangeProxy;
import soas.util.exceptions.ApiException;
import soas.util.exceptions.RemoteServiceException;
import soas.util.exceptions.ServiceUnavailableException;

@Component
public class CryptoRateClient {
	private static final Logger log = LoggerFactory.getLogger(CryptoRateClient.class);
	private static final String NAME = "cryptoExchange";

	private final CryptoExchangeProxy cryptoExchangeProxy;

	public CryptoRateClient(CryptoExchangeProxy cryptoExchangeProxy) {
		this.cryptoExchangeProxy = cryptoExchangeProxy;
	}

	@Retry(name = NAME, fallbackMethod = "rateFallback")
	@CircuitBreaker(name = NAME)
	public BigDecimal getRate(String from, String to) {
		log.info("Poziv crypto-exchange servisa: {} -> {}", from, to);
		try {
			return cryptoExchangeProxy.getExchangeRate(from, to).conversionMultiple();
		} catch (RemoteServiceException e) {
			if (e.getStatus().is5xxServerError()) {
				throw new TemporaryServiceFailure(e.getMessage());
			}
			throw e;
		}
	}

	@SuppressWarnings("unused")
	private BigDecimal rateFallback(String from, String to, Throwable t) {
		if (t instanceof ApiException apiException) {
			throw apiException;
		}
		if (t instanceof CallNotPermittedException) {
			throw new ServiceUnavailableException("Crypto-exchange servis je privremeno nedostupan (circuit breaker je "
					+ "otvoren nakon vise neuspelih poziva). Pokusajte ponovo za 20 sekundi.");
		}
		log.warn("crypto-exchange nedostupan nakon svih pokusaja: {}", t.toString());
		throw new ServiceUnavailableException(
				"Crypto-exchange servis trenutno nije dostupan (neuspesno nakon 3 pokusaja). Pokusajte ponovo kasnije.");
	}

	static class TemporaryServiceFailure extends RuntimeException {
		private static final long serialVersionUID = 1L;

		TemporaryServiceFailure(String message) {
			super(message);
		}
	}
}
