package soas.library.dto.external;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CoinbaseRatesResponse(Data data) {
	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Data(String currency, Map<String, String> rates) {
	}
}
