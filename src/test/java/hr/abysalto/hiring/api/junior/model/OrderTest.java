package hr.abysalto.hiring.api.junior.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class OrderTest {

	@Test
	void newOrderHasZeroTotal() {
		Order order = new Order();

		assertThat(order.getTotalPrice()).isEqualByComparingTo("0");
		assertThat(order.calculateTotal()).isEqualByComparingTo("0");
	}

	@Test
	void addingItemsKeepsTotalInSync() {
		Order order = new Order();

		order.addItem(new OrderItem("Margherita pizza", 3, new BigDecimal("8.50")));
		assertThat(order.getTotalPrice()).isEqualByComparingTo("25.50");

		order.addItem(new OrderItem("Tiramisu", 2, new BigDecimal("4.50")));
		assertThat(order.getTotalPrice()).isEqualByComparingTo("34.50");
	}

	@Test
	void calculateTotalSumsAllLineTotals() {
		Order order = new Order();
		order.addItem(new OrderItem("Caesar salad", 2, new BigDecimal("7.80")));
		order.addItem(new OrderItem("Grilled salmon", 2, new BigDecimal("16.90")));
		order.addItem(new OrderItem("Mineral water", 2, new BigDecimal("2.10")));

		assertThat(order.calculateTotal()).isEqualByComparingTo("53.60");
	}

	@Test
	void itemsCannotBeChangedBypassingTheOrder() {
		Order order = new Order();

		assertThatThrownBy(() -> order.getItems().add(new OrderItem("Burger", 1, new BigDecimal("11.50"))))
				.isInstanceOf(UnsupportedOperationException.class);
	}
}
