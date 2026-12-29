package soas.util.exceptions;

import org.springframework.http.HttpStatus;

public class InvalidAccountDataException extends ApiException {
	private static final long serialVersionUID = 1L;

	public InvalidAccountDataException(String message) {
		super(HttpStatus.BAD_REQUEST, message);
	}
}
