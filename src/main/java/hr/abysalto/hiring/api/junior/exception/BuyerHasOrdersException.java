package hr.abysalto.hiring.api.junior.exception;

public class BuyerHasOrdersException extends RuntimeException {

	public BuyerHasOrdersException(Long buyerId) {
		super("Buyer " + buyerId + " has orders and cannot be deleted");
	}
}
