package com.ema.api.web;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail validation(MethodArgumentNotValidException ex) {
		ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
		pd.setTitle("Validation failed");
		pd.setDetail("Request body validation failed");

		List<Map<String, String>> errors = ex.getBindingResult()
				.getFieldErrors()
				.stream()
				.map(ApiExceptionHandler::toError)
				.toList();
		pd.setProperty("errors", errors);
		return pd;
	}

	@ExceptionHandler({ IllegalArgumentException.class, BadCredentialsException.class, UsernameNotFoundException.class })
	public ProblemDetail unauthorized(RuntimeException ex) {
		ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.UNAUTHORIZED);
		pd.setTitle("Unauthorized");
		pd.setDetail(ex.getMessage());
		return pd;
	}

	private static Map<String, String> toError(FieldError fe) {
		String message = fe.getDefaultMessage();
		if (message == null || message.isBlank()) {
			message = "Invalid value";
		}
		return Map.of(
				"field", fe.getField(),
				"message", message);
	}
}
