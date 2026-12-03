package hr.abysalto.hiring.api.junior.dto;

import java.math.BigDecimal;

import hr.abysalto.hiring.api.junior.model.OrderItem;

public record OrderItemRequest(String name, int quantity, BigDecimal price) {

	public OrderItem toOrderItem() {
		return new OrderItem(this.name, this.quantity, this.price);
	}
}
