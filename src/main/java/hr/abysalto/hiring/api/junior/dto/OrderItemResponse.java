package hr.abysalto.hiring.api.junior.dto;

import java.math.BigDecimal;

import hr.abysalto.hiring.api.junior.model.OrderItem;

public record OrderItemResponse(String name, int quantity, BigDecimal price, BigDecimal lineTotal) {

	public static OrderItemResponse from(OrderItem item) {
		return new OrderItemResponse(item.getName(), item.getQuantity(), item.getPrice(), item.lineTotal());
	}
}
