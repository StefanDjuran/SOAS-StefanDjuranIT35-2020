package soas.util.exceptions;

import org.springframework.http.HttpStatus;

public class InvalidTradeRequestException extends ApiException {
	private static final long serialVersionUID = 1L;

	public InvalidTradeRequestException(String message) {
		super(HttpStatus.BAD_REQUEST, message);
	}
}
