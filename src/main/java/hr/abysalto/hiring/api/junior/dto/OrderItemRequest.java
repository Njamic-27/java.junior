package hr.abysalto.hiring.api.junior.dto;

import java.math.BigDecimal;

import hr.abysalto.hiring.api.junior.model.OrderItem;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record OrderItemRequest(
		@NotBlank @Size(max = 100) String name,
		@Positive int quantity,
		@NotNull(message = "must be entered") @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal price) {

	public OrderItem toOrderItem() {
		return new OrderItem(this.name, this.quantity, this.price);
	}
}
