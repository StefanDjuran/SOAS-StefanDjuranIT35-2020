package soas.util.exceptions;

import org.springframework.http.HttpStatus;

public class ServiceUnavailableException extends ApiException {
	private static final long serialVersionUID = 1L;

	public ServiceUnavailableException(String message) {
		super(HttpStatus.SERVICE_UNAVAILABLE, message);
	}
}
