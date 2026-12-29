package soas.util.exceptions;

import org.springframework.http.HttpStatus;

public class ForbiddenActionException extends ApiException {
	private static final long serialVersionUID = 1L;

	public ForbiddenActionException(String message) {
		super(HttpStatus.FORBIDDEN, message);
	}
}
