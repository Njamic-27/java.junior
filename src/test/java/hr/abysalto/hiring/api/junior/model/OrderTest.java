package hr.abysalto.hiring.api.junior.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import hr.abysalto.hiring.api.junior.exception.InvalidStatusTransitionException;

import org.junit.jupiter.api.Test;

class OrderTest {

	@Test
	void newOrderWaitsForConfirmation() {
		assertThat(new Order().getOrderStatus()).isEqualTo(OrderStatus.WAITING_FOR_CONFIRMATION);
	}

	@Test
	void changeStatusUpdatesStatus() {
		Order order = new Order();

		order.changeStatus(OrderStatus.PREPARING);

		assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.PREPARING);
	}

	@Test
	void orderGoesThroughAllStatusesInOrder() {
		Order order = new Order();

		order.changeStatus(OrderStatus.PREPARING);
		order.changeStatus(OrderStatus.DONE);

		assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.DONE);
	}

	@Test
	void changeStatusRejectsInvalidTransitionAndKeepsStatus() {
		Order order = new Order();

		assertThatThrownBy(() -> order.changeStatus(OrderStatus.DONE))
				.isInstanceOf(InvalidStatusTransitionException.class)
				.hasMessage("Order status cannot change from WAITING_FOR_CONFIRMATION to DONE");
		assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.WAITING_FOR_CONFIRMATION);
	}

	@Test
	void changeStatusRejectsNull() {
		Order order = new Order();

		assertThatThrownBy(() -> order.changeStatus(null)).isInstanceOf(NullPointerException.class);
		assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.WAITING_FOR_CONFIRMATION);
	}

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
	void itemCountIsTheTotalQuantityOfAllItems() {
		Order order = new Order();
		assertThat(order.itemCount()).isZero();

		order.addItem(new OrderItem("Margherita pizza", 2, new BigDecimal("8.50")));
		order.addItem(new OrderItem("Lemonade", 3, new BigDecimal("3.20")));

		assertThat(order.itemCount()).isEqualTo(5);
	}

	@Test
	void itemsCannotBeChangedBypassingTheOrder() {
		Order order = new Order();

		assertThatThrownBy(() -> order.getItems().add(new OrderItem("Burger", 1, new BigDecimal("11.50"))))
				.isInstanceOf(UnsupportedOperationException.class);
	}
}
