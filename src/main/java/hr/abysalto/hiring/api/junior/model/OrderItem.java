package hr.abysalto.hiring.api.junior.model;

import java.math.BigDecimal;

import lombok.Data;

/**
 * A line of an {@link Order}. It is part of the order aggregate: it is saved and loaded
 * together with its order, and its position in the order is stored in ITEM_NR.
 */
@Data
public class OrderItem {
	private String name;
	private Integer quantity;
	private BigDecimal price;
}
