package soas.util.exceptions;

import org.springframework.http.HttpStatus;

public class AccountNotFoundException extends ApiException {
	private static final long serialVersionUID = 1L;

	public AccountNotFoundException(String message) {
		super(HttpStatus.NOT_FOUND, message);
	}
}
