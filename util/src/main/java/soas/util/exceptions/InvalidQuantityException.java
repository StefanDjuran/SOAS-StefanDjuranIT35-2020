package soas.util.exceptions;

import org.springframework.http.HttpStatus;

public class InvalidQuantityException extends ApiException {
	private static final long serialVersionUID = 1L;

	public InvalidQuantityException(String message) {
		super(HttpStatus.BAD_REQUEST, message);
	}
}
