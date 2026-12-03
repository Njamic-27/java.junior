package hr.abysalto.hiring.api.junior.model;

import java.util.Arrays;
import java.util.List;

/**
 * Lifecycle of an order. An order moves forward one step at a time:
 * WAITING_FOR_CONFIRMATION -> PREPARING -> DONE.
 */
public enum OrderStatus {
	WAITING_FOR_CONFIRMATION,
	PREPARING,
	DONE;

	public boolean canChangeTo(OrderStatus newStatus) {
		return switch (this) {
			case WAITING_FOR_CONFIRMATION -> newStatus == PREPARING;
			case PREPARING -> newStatus == DONE;
			case DONE -> false;
		};
	}

	public List<OrderStatus> nextStatuses() {
		return Arrays.stream(values()).filter(this::canChangeTo).toList();
	}
}
