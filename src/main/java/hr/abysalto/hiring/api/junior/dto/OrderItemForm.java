package hr.abysalto.hiring.api.junior.dto;

import java.math.BigDecimal;

import lombok.Data;
import org.springframework.util.StringUtils;

@Data
public class OrderItemForm {
	private String name;
	private Integer quantity;
	private BigDecimal price;

	public boolean isEmpty() {
		return !StringUtils.hasText(this.name) && this.quantity == null && this.price == null;
	}

	public OrderItemRequest toRequest() {
		return new OrderItemRequest(this.name, this.quantity == null ? 0 : this.quantity, this.price);
	}
}
