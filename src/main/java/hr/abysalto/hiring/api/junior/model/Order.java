package hr.abysalto.hiring.api.junior.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import hr.abysalto.hiring.api.junior.exception.InvalidStatusTransitionException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Aggregate root of a restaurant order. A new order waits for confirmation. Items can only be added
 * through {@link #addItem(OrderItem)}, which keeps the total price in sync with the items, and the
 * status can only be changed through {@link #changeStatus(OrderStatus)}, following the allowed
 * transitions of {@link OrderStatus}.
 */
@Getter
@Setter
@Table("ORDERS")
public class Order {
	@Id
	private Long orderNr;
	private Long buyerId;
	@Setter(AccessLevel.NONE)
	private OrderStatus orderStatus = OrderStatus.WAITING_FOR_CONFIRMATION;
	private LocalDateTime orderTime;
	private PaymentOption paymentOption;
	private Long deliveryAddressId;
	private String contactNumber;
	private String note;
	private String currency;
	@Setter(AccessLevel.NONE)
	private BigDecimal totalPrice = BigDecimal.ZERO;
	@Setter(AccessLevel.NONE)
	@MappedCollection(idColumn = "ORDER_NR", keyColumn = "ITEM_NR")
	private List<OrderItem> items = new ArrayList<>();

	public void changeStatus(OrderStatus newStatus) {
		Objects.requireNonNull(newStatus, "Order status must not be null");
		if (!this.orderStatus.canChangeTo(newStatus)) {
			throw new InvalidStatusTransitionException(this.orderStatus, newStatus);
		}
		this.orderStatus = newStatus;
	}

	public List<OrderItem> getItems() {
		return Collections.unmodifiableList(this.items);
	}

	public void addItem(OrderItem item) {
		this.items.add(item);
		calculateTotal();
	}

	/**
	 * Total number of pieces ordered, e.g. 2 pizzas and 3 lemonades are 5 items.
	 */
	public int itemCount() {
		return this.items.stream().mapToInt(OrderItem::getQuantity).sum();
	}

	public BigDecimal calculateTotal() {
		this.totalPrice = this.items.stream()
				.map(OrderItem::lineTotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		return this.totalPrice;
	}
}
