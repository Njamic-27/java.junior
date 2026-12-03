package hr.abysalto.hiring.api.junior.model;

import java.math.BigDecimal;

import lombok.Value;

/**
 * An immutable line of an {@link Order}. It is part of the order aggregate: it is saved and loaded
 * together with its order, and its position in the order is stored in ITEM_NR.
 */
@Value
public class OrderItem {
	String name;
	int quantity;
	BigDecimal price;

	public BigDecimal lineTotal() {
		return this.price.multiply(BigDecimal.valueOf(this.quantity));
	}
}
