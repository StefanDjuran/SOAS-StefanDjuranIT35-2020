package soas.util.exceptions;

import org.springframework.http.HttpStatus;

public class MissingUserContextException extends ApiException {
	private static final long serialVersionUID = 1L;

	public MissingUserContextException(String message) {
		super(HttpStatus.UNAUTHORIZED, message);
	}
}
