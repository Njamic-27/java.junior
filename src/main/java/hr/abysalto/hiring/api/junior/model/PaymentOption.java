package hr.abysalto.hiring.api.junior.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * How an order is paid. The API and the database use the constant names, the pages show the label.
 */
@Getter
@RequiredArgsConstructor
public enum PaymentOption {
	CASH("Cash"),
	CARD_UPFRONT("Card (paid upfront)"),
	CARD_ON_DELIVERY("Card on delivery");

	private final String label;
}
