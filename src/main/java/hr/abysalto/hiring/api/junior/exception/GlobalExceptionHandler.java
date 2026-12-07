package hr.abysalto.hiring.api.junior.exception;

import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Turns errors of REST controllers into RFC 9457 problem details ({@code application/problem+json}).
 * Standard Spring MVC errors (malformed JSON, wrong parameter types, ...) are handled by the base class.
 */
@RestControllerAdvice(annotations = RestController.class)
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(ResourceNotFoundException.class)
	public ProblemDetail handleNotFound(ResourceNotFoundException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problem.setTitle("Resource not found");
		return problem;
	}

	@ExceptionHandler(InvalidStatusTransitionException.class)
	public ProblemDetail handleInvalidStatusTransition(InvalidStatusTransitionException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		problem.setTitle("Invalid status change");
		return problem;
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		ProblemDetail problem = ex.getBody();
		problem.setDetail("Request validation failed");
		problem.setProperty("errors", fieldErrors(ex));
		return handleExceptionInternal(ex, problem, headers, status, request);
	}

	private static Map<String, String> fieldErrors(MethodArgumentNotValidException ex) {
		return ex.getBindingResult().getFieldErrors().stream()
				.collect(Collectors.toMap(
						FieldError::getField,
						GlobalExceptionHandler::message,
						(first, second) -> first,
						TreeMap::new));
	}

	/**
	 * A value that could not be converted (e.g. an unknown enum constant) gets a short message
	 * instead of the conversion exception text.
	 */
	private static String message(FieldError error) {
		if (error.isBindingFailure()) {
			return "invalid value '" + error.getRejectedValue() + "'";
		}
		return Objects.requireNonNullElse(error.getDefaultMessage(), "is invalid");
	}
}
