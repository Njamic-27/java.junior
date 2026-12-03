package hr.abysalto.hiring.api.junior.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class OrderItemTest {

	@Test
	void lineTotalIsPriceMultipliedByQuantity() {
		OrderItem item = new OrderItem("Margherita pizza", 3, new BigDecimal("8.50"));

		assertThat(item.lineTotal()).isEqualByComparingTo("25.50");
	}
}
