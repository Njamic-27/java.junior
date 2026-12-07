package hr.abysalto.hiring.api.junior.exception;

import hr.abysalto.hiring.api.junior.model.OrderStatus;
import lombok.Getter;

@Getter
public class InvalidStatusTransitionException extends RuntimeException {
	private final OrderStatus currentStatus;
	private final OrderStatus newStatus;

	public InvalidStatusTransitionException(OrderStatus currentStatus, OrderStatus newStatus) {
		super("Order status cannot change from " + currentStatus + " to " + newStatus);
		this.currentStatus = currentStatus;
		this.newStatus = newStatus;
	}
}
