package hr.abysalto.hiring.api.junior.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import hr.abysalto.hiring.api.junior.model.Order;
import hr.abysalto.hiring.api.junior.model.OrderItem;
import hr.abysalto.hiring.api.junior.model.OrderStatus;
import hr.abysalto.hiring.api.junior.model.PaymentOption;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.data.domain.Sort;

@DataJdbcTest
class OrderRepositoryTest {

	@Autowired
	private OrderRepository orderRepository;

	@Test
	void loadsSeededOrderWithAllFieldsAndItems() {
		Order order = this.orderRepository.findById(3L).orElseThrow();

		assertThat(order.getBuyerId()).isEqualTo(5L);
		assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.WAITING_FOR_CONFIRMATION);
		assertThat(order.getPaymentOption()).isEqualTo(PaymentOption.CARD_ON_DELIVERY);
		assertThat(order.getOrderTime()).isEqualTo(LocalDateTime.of(2026, 12, 2, 19, 45));
		assertThat(order.getDeliveryAddressId()).isEqualTo(3L);
		assertThat(order.getNote()).isEqualTo("Ring the bell twice.");
		assertThat(order.getCurrency()).isEqualTo("EUR");
		assertThat(order.getTotalPrice()).isEqualByComparingTo("53.60");
		assertThat(order.getItems())
				.extracting(OrderItem::getName)
				.containsExactly("Caesar salad", "Grilled salmon", "Mineral water");
	}

	@Test
	void savesOrderTogetherWithItsItems() {
		Order order = new Order();
		order.setBuyerId(2L);
		order.changeStatus(OrderStatus.PREPARING);
		order.setOrderTime(LocalDateTime.of(2026, 12, 3, 12, 0));
		order.setPaymentOption(PaymentOption.CARD_UPFRONT);
		order.setDeliveryAddressId(2L);
		order.setContactNumber("+385955555555");
		order.setCurrency("EUR");
		order.addItem(new OrderItem("Cevapi", 2, new BigDecimal("9.90")));

		Long orderNr = this.orderRepository.save(order).getOrderNr();
		Order loaded = this.orderRepository.findById(orderNr).orElseThrow();

		assertThat(loaded.getOrderStatus()).isEqualTo(OrderStatus.PREPARING);
		assertThat(loaded.getTotalPrice()).isEqualByComparingTo("19.80");
		assertThat(loaded.getItems()).singleElement().satisfies(item -> {
			assertThat(item.getName()).isEqualTo("Cevapi");
			assertThat(item.getQuantity()).isEqualTo(2);
			assertThat(item.getPrice()).isEqualByComparingTo("9.90");
		});
	}

	@Test
	void findsOrdersWithStatusSortedByTotal() {
		List<Order> orders = this.orderRepository.findByOrderStatus(
				OrderStatus.WAITING_FOR_CONFIRMATION, Sort.by(Sort.Direction.DESC, "totalPrice"));

		assertThat(orders).extracting(Order::getOrderNr).containsExactly(9L, 3L, 7L, 4L);
	}

	@Test
	void knowsWhichBuyersHaveOrders() {
		assertThat(this.orderRepository.existsByBuyerId(1L)).isTrue();
		assertThat(this.orderRepository.existsByBuyerId(3L)).isFalse();
	}

	@Test
	void sortsOrdersByTotalPriceAscending() {
		List<Order> orders = this.orderRepository.findAll(Sort.by(Sort.Direction.ASC, "totalPrice"));

		assertThat(orders).extracting(Order::getTotalPrice).isSortedAccordingTo(BigDecimal::compareTo);
	}

	@Test
	void sortsOrdersByTotalPriceDescending() {
		List<Order> orders = this.orderRepository.findAll(Sort.by(Sort.Direction.DESC, "totalPrice"));

		assertThat(orders).extracting(Order::getOrderNr).containsExactly(9L, 3L, 7L, 1L, 6L, 8L, 5L, 2L, 4L, 10L);
	}
}
