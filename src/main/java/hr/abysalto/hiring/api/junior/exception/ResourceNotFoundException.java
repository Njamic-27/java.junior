package hr.abysalto.hiring.api.junior.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * The REST API turns it into a problem detail in GlobalExceptionHandler; for the Thymeleaf pages
 * {@code @ResponseStatus} shows the standard 404 error page.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException(String resourceName, Object id) {
		super(resourceName + " " + id + " not found");
	}
}
