package hr.abysalto.hiring.api.junior.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Data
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
	private String currency;
	private BigDecimal totalPrice;
}
