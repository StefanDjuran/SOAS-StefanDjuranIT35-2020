package soas.util.exceptions;

import org.springframework.http.HttpStatus;

public class InsufficientFundsException extends ApiException {
	private static final long serialVersionUID = 1L;

	public InsufficientFundsException(String message) {
		super(HttpStatus.BAD_REQUEST, message);
	}
}
