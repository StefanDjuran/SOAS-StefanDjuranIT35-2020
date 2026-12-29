package soas.util.exceptions;

import org.springframework.http.HttpStatus;

public class InvalidCurrencyException extends ApiException {
	private static final long serialVersionUID = 1L;

	public InvalidCurrencyException(String message) {
		super(HttpStatus.BAD_REQUEST, message);
	}
}
