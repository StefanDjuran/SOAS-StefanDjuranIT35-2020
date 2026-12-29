package soas.util.exceptions;

import org.springframework.http.HttpStatus;

public class RemoteServiceException extends ApiException {
	private static final long serialVersionUID = 1L;

	public RemoteServiceException(HttpStatus status, String message) {
		super(status, message);
	}
}
