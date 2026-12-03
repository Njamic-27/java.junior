package hr.abysalto.hiring.api.junior.exception;

import hr.abysalto.hiring.api.junior.model.OrderStatus;

public class InvalidStatusTransitionException extends RuntimeException {

	public InvalidStatusTransitionException(OrderStatus currentStatus, OrderStatus newStatus) {
		super("Order status cannot change from " + currentStatus + " to " + newStatus);
	}
}
