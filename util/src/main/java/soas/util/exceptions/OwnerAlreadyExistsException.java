package soas.util.exceptions;

import org.springframework.http.HttpStatus;

public class OwnerAlreadyExistsException extends ApiException {
	private static final long serialVersionUID = 1L;

	public OwnerAlreadyExistsException(String message) {
		super(HttpStatus.CONFLICT, message);
	}
}
