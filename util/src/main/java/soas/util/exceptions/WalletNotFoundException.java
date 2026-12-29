package soas.util.exceptions;

import org.springframework.http.HttpStatus;

public class WalletNotFoundException extends ApiException {
	private static final long serialVersionUID = 1L;

	public WalletNotFoundException(String message) {
		super(HttpStatus.NOT_FOUND, message);
	}
}
