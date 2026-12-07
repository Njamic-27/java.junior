package hr.abysalto.hiring.api.junior.dto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

import java.math.BigDecimal;
import java.util.List;

import hr.abysalto.hiring.api.junior.model.OrderStatus;
import org.junit.jupiter.api.Test;

class OrderSummaryTest {

	@Test
	void countsOrdersPerStatusIncludingStatusesWithoutOrders() {
		OrderSummary summary = OrderSummary.from(List.of(
				order(OrderStatus.PREPARING, "10.00", "EUR"),
				order(OrderStatus.PREPARING, "5.50", "EUR"),
				order(OrderStatus.DONE, "1.00", "EUR")));

		assertThat(summary.count(OrderStatus.WAITING_FOR_CONFIRMATION)).isZero();
		assertThat(summary.count(OrderStatus.PREPARING)).isEqualTo(2);
		assertThat(summary.count(OrderStatus.DONE)).isEqualTo(1);
	}

	@Test
	void addsTotalsPerCurrency() {
		OrderSummary summary = OrderSummary.from(List.of(
				order(OrderStatus.DONE, "10.00", "EUR"),
				order(OrderStatus.DONE, "5.50", "EUR"),
				order(OrderStatus.DONE, "7.00", "USD")));

		assertThat(summary.totalByCurrency()).containsExactly(
				entry("EUR", new BigDecimal("15.50")),
				entry("USD", new BigDecimal("7.00")));
	}

	@Test
	void emptyListHasNoTotals() {
		OrderSummary summary = OrderSummary.from(List.of());

		assertThat(summary.totalByCurrency()).isEmpty();
		assertThat(summary.countByStatus()).hasSize(OrderStatus.values().length).containsValue(0L);
	}

	private static OrderResponse order(OrderStatus status, String total, String currency) {
		return new OrderResponse(1L, "Leia Organa", status, null, null, null, null, null, List.of(), 0,
				new BigDecimal(total), currency);
	}
}
