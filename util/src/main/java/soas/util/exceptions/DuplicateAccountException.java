package soas.util.exceptions;

import org.springframework.http.HttpStatus;

public class DuplicateAccountException extends ApiException {
	private static final long serialVersionUID = 1L;

	public DuplicateAccountException(String message) {
		super(HttpStatus.CONFLICT, message);
	}
}
