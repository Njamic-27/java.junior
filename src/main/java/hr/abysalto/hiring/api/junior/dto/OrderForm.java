package hr.abysalto.hiring.api.junior.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

import hr.abysalto.hiring.api.junior.model.PaymentOption;
import lombok.Data;
import org.springframework.util.StringUtils;

/**
 * Backing object of the "new order" page. It is converted to a {@link CreateOrderRequest},
 * so the page and the REST API share the same validation rules and manager call.
 */
@Data
public class OrderForm {
	private static final String ADDRESS_PREFIX = "deliveryAddress.";
	private static final Pattern ITEM_PATH = Pattern.compile("^items\\[(\\d+)](.*)$");

	private Long buyerId;
	private PaymentOption paymentOption;
	private String city;
	private String street;
	private String homeNumber;
	private String contactNumber;
	private String note;
	private String currency = "EUR";
	private List<OrderItemForm> items = new ArrayList<>(List.of(new OrderItemForm()));

	/**
	 * Makes sure the page has at least one item row to fill in, e.g. after every row was removed.
	 */
	public void keepOneItemRow() {
		if (this.items.isEmpty()) {
			this.items.add(new OrderItemForm());
		}
	}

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
				filledItemRows().stream()
						.map(row -> this.items.get(row).toRequest())
						.toList());
	}

	/**
	 * The form field a validation error of the request belongs to, e.g. {@code deliveryAddress.city -> city}.
	 * Empty item rows are not part of the request, so {@code items[0].price} may belong to row 2 of the form.
	 */
	public String fieldOf(String requestPath) {
		if (requestPath.startsWith(ADDRESS_PREFIX)) {
			return requestPath.substring(ADDRESS_PREFIX.length());
		}
		Matcher item = ITEM_PATH.matcher(requestPath);
		if (item.matches()) {
			int row = filledItemRows().get(Integer.parseInt(item.group(1)));
			return "items[" + row + "]" + item.group(2);
		}
		return requestPath;
	}

	private List<Integer> filledItemRows() {
		return IntStream.range(0, this.items.size())
				.filter(row -> !this.items.get(row).isEmpty())
				.boxed()
				.toList();
	}

	private static String emptyToNull(String value) {
		return StringUtils.hasText(value) ? value : null;
	}
}
