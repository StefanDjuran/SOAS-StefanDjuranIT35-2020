package soas.util.exceptions;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import feign.FeignException;
import feign.RetryableException;

@RestControllerAdvice
public class GlobalExceptionHandler {
	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(ApiException.class)
	public ResponseEntity<ErrorResponse> handleApiException(ApiException ex, WebRequest request) {
		return build(ex.getStatus(), ex.getMessage(), request);
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ErrorResponse> handleMissingParam(MissingServletRequestParameterException ex,
			WebRequest request) {
		return build(HttpStatus.BAD_REQUEST, "Nedostaje obavezan parametar zahteva: '" + ex.getParameterName() + "'",
				request);
	}

	@ExceptionHandler(MissingRequestHeaderException.class)
	public ResponseEntity<ErrorResponse> handleMissingHeader(MissingRequestHeaderException ex, WebRequest request) {
		return build(HttpStatus.UNAUTHORIZED,
				"Nedostaje header '" + ex.getHeaderName() + "' - zahtev mora proci kroz API Gateway", request);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
			WebRequest request) {
		return build(HttpStatus.BAD_REQUEST, "Parametar '" + ex.getName() + "' ima neispravnu vrednost: '"
				+ ex.getValue() + "'", request);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex,
			WebRequest request) {
		return build(HttpStatus.BAD_REQUEST, "Telo zahteva (JSON) nedostaje ili nije u ispravnom formatu", request);
	}

	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
			WebRequest request) {
		return build(HttpStatus.METHOD_NOT_ALLOWED,
				"HTTP metoda '" + ex.getMethod() + "' nije podrzana za ovu putanju", request);
	}

	@ExceptionHandler(HttpMediaTypeNotSupportedException.class)
	public ResponseEntity<ErrorResponse> handleMediaType(HttpMediaTypeNotSupportedException ex, WebRequest request) {
		return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Content-Type mora biti application/json", request);
	}

	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException ex, WebRequest request) {
		return build(HttpStatus.NOT_FOUND, "Trazena putanja ne postoji", request);
	}

	@ExceptionHandler(RetryableException.class)
	public ResponseEntity<ErrorResponse> handleFeignConnection(RetryableException ex, WebRequest request) {
		log.warn("Feign - servis nedostupan: {}", ex.getMessage());
		return build(HttpStatus.SERVICE_UNAVAILABLE,
				"Servis sa kojim se komunicira trenutno nije dostupan, pokusajte ponovo kasnije", request);
	}

	@ExceptionHandler(FeignException.class)
	public ResponseEntity<ErrorResponse> handleFeign(FeignException ex, WebRequest request) {
		log.warn("Feign greska: {}", ex.getMessage());
		HttpStatus status = HttpStatus.resolve(ex.status());
		if (status == null || status.is2xxSuccessful()) {
			status = HttpStatus.SERVICE_UNAVAILABLE;
		}
		return build(status, "Greska u komunikaciji sa drugim servisom", request);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, WebRequest request) {
		log.error("Neocekivana greska", ex);
		return build(HttpStatus.INTERNAL_SERVER_ERROR,
				"Doslo je do neocekivane greske na serveru: " + ex.getClass().getSimpleName(), request);
	}

	private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, WebRequest request) {
		String path = request instanceof ServletWebRequest swr ? swr.getRequest().getRequestURI() : "";
		ErrorResponse body = new ErrorResponse(LocalDateTime.now(), status.value(), status.getReasonPhrase(), message,
				path);
		return ResponseEntity.status(status).body(body);
	}
}
