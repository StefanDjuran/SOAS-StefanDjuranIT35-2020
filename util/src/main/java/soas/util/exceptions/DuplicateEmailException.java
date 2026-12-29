package soas.util.exceptions;

import org.springframework.http.HttpStatus;

public class DuplicateEmailException extends ApiException {
	private static final long serialVersionUID = 1L;

	public DuplicateEmailException(String message) {
		super(HttpStatus.CONFLICT, message);
	}
}
