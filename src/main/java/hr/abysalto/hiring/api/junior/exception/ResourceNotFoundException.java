package hr.abysalto.hiring.api.junior.exception;

public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException(String resourceName, Object id) {
		super(resourceName + " " + id + " not found");
	}
}
