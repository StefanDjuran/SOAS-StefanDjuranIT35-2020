package soas.util.exceptions;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import feign.Response;
import feign.codec.ErrorDecoder;

@Component
public class FeignErrorDecoder implements ErrorDecoder {
	private final ObjectMapper mapper = new ObjectMapper();

	@Override
	public Exception decode(String methodKey, Response response) {
		HttpStatus status = HttpStatus.resolve(response.status());
		if (status == null) {
			status = HttpStatus.SERVICE_UNAVAILABLE;
		}

		String target = response.request() != null ? response.request().url() : methodKey;
		boolean external = target.contains("open.er-api.com") || target.contains("coinbase.com");

		String body = readBody(response);
		String message = extractMessage(body);

		if (external) {
			if (status == HttpStatus.NOT_FOUND || status == HttpStatus.BAD_REQUEST) {
				return new InvalidCurrencyException("Eksterni API ne podrzava trazenu valutu");
			}
			return new ExternalApiException("Eksterni API za kurseve trenutno nije dostupan (status "
					+ response.status() + ")");
		}

		if (message == null) {
			if (status == HttpStatus.SERVICE_UNAVAILABLE) {
				message = "Trazeni mikroservis trenutno nije dostupan (nije registrovan na Eureka serveru)";
			} else {
				message = "Greska u komunikaciji sa drugim servisom (status " + response.status() + ")";
			}
		}
		return new RemoteServiceException(status, message);
	}

	private String readBody(Response response) {
		if (response.body() == null) {
			return null;
		}
		try (InputStream is = response.body().asInputStream()) {
			return new String(is.readAllBytes(), StandardCharsets.UTF_8);
		} catch (Exception e) {
			return null;
		}
	}

	private String extractMessage(String body) {
		if (body == null || body.isBlank()) {
			return null;
		}
		try {
			JsonNode node = mapper.readTree(body);
			if (node.hasNonNull("message")) {
				return node.get("message").asText();
			}
		} catch (Exception ignored) {
		}
		return null;
	}
}
