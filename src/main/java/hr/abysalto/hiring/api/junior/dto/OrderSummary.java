package hr.abysalto.hiring.api.junior.dto;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import hr.abysalto.hiring.api.junior.model.OrderStatus;

/**
 * Numbers shown above the order list: how many of the listed orders have each status and what they
 * add up to. Totals are kept per currency, because amounts in different currencies cannot be added.
 */
public record OrderSummary(Map<OrderStatus, Long> countByStatus, Map<String, BigDecimal> totalByCurrency) {

	public static OrderSummary from(List<OrderResponse> orders) {
		Map<OrderStatus, Long> counts = new EnumMap<>(OrderStatus.class);
		for (OrderStatus status : OrderStatus.values()) {
			counts.put(status, 0L);
		}
		Map<String, BigDecimal> totals = new TreeMap<>();
		for (OrderResponse order : orders) {
			counts.merge(order.status(), 1L, Long::sum);
			totals.merge(order.currency(), order.totalPrice(), BigDecimal::add);
		}
		return new OrderSummary(Collections.unmodifiableMap(counts), Collections.unmodifiableMap(totals));
	}

	public long count(OrderStatus status) {
		return this.countByStatus.get(status);
	}
}
