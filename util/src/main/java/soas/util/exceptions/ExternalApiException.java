package soas.util.exceptions;

import org.springframework.http.HttpStatus;

public class ExternalApiException extends ApiException {
	private static final long serialVersionUID = 1L;

	public ExternalApiException(String message) {
		super(HttpStatus.BAD_GATEWAY, message);
	}
}
