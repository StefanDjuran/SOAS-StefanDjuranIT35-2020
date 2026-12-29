package soas.util.exceptions;

import org.springframework.http.HttpStatus;

public class InvalidUserDataException extends ApiException {
	private static final long serialVersionUID = 1L;

	public InvalidUserDataException(String message) {
		super(HttpStatus.BAD_REQUEST, message);
	}
}
