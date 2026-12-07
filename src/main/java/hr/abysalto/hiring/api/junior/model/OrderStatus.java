package hr.abysalto.hiring.api.junior.model;

import java.util.Arrays;
import java.util.List;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Lifecycle of an order. An order moves forward one step at a time:
 * WAITING_FOR_CONFIRMATION -> PREPARING -> DONE.
 * The API and the database use the constant names, the pages show the label.
 */
@Getter
@RequiredArgsConstructor
public enum OrderStatus {
	WAITING_FOR_CONFIRMATION("Waiting for confirmation"),
	PREPARING("Preparing"),
	DONE("Done");

	private final String label;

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
