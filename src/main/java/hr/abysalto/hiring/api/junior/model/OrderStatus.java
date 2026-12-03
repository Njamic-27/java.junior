package hr.abysalto.hiring.api.junior.model;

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
}
