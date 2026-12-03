package hr.abysalto.hiring.api.junior.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Aggregate root of a restaurant order. Items can only be added through {@link #addItem(OrderItem)},
 * which keeps the total price in sync with the items.
 */
@Getter
@Setter
@Table("ORDERS")
public class Order {
	@Id
	private Long orderNr;
	private Long buyerId;
	private OrderStatus orderStatus;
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

	public List<OrderItem> getItems() {
		return Collections.unmodifiableList(this.items);
	}

	public void addItem(OrderItem item) {
		this.items.add(item);
		calculateTotal();
	}

	public BigDecimal calculateTotal() {
		this.totalPrice = this.items.stream()
				.map(OrderItem::lineTotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		return this.totalPrice;
	}
}
