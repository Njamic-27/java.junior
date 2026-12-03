package hr.abysalto.hiring.api.junior.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

import hr.abysalto.hiring.api.junior.model.PaymentOption;
import lombok.Data;
import org.springframework.util.StringUtils;

/**
 * Backing object of the "new order" page. It is converted to a {@link CreateOrderRequest},
 * so the page and the REST API share the same validation rules and manager call.
 */
@Data
public class OrderForm {
	public static final int ITEM_ROWS = 5;

	private Long buyerId;
	private PaymentOption paymentOption;
	private String city;
	private String street;
	private String homeNumber;
	private String contactNumber;
	private String note;
	private String currency = "EUR";
	private List<OrderItemForm> items = new ArrayList<>(Stream.generate(OrderItemForm::new).limit(ITEM_ROWS).toList());

	/**
	 * Converts the form to an API request. Item rows left completely empty are ignored.
	 */
	public CreateOrderRequest toRequest() {
		return new CreateOrderRequest(
				this.buyerId,
				this.paymentOption,
				new AddressRequest(this.city, this.street, emptyToNull(this.homeNumber)),
				this.contactNumber,
				emptyToNull(this.note),
				this.currency,
				this.items.stream()
						.filter(Predicate.not(OrderItemForm::isEmpty))
						.map(OrderItemForm::toRequest)
						.toList());
	}

	private static String emptyToNull(String value) {
		return StringUtils.hasText(value) ? value : null;
	}
}
