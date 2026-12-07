package hr.abysalto.hiring.api.junior.dto;

import java.util.List;

import hr.abysalto.hiring.api.junior.model.Order;
import hr.abysalto.hiring.api.junior.model.PaymentOption;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateOrderRequest(
		@NotNull(message = "must be chosen") Long buyerId,
		@NotNull(message = "must be chosen") PaymentOption paymentOption,
		@NotNull @Valid AddressRequest deliveryAddress,
		@NotBlank @Pattern(regexp = "^\\+?[0-9 /-]{6,20}$", message = "must be a valid phone number") String contactNumber,
		@Size(max = 500) String note,
		@NotNull @Pattern(regexp = "^[A-Z]{3}$", message = "must be a 3-letter ISO 4217 code, e.g. EUR") String currency,
		@NotEmpty(message = "must contain at least one item") List<@Valid OrderItemRequest> items) {

	public Order toOrder(Long deliveryAddressId) {
		Order order = new Order();
		order.setBuyerId(this.buyerId);
		order.setPaymentOption(this.paymentOption);
		order.setDeliveryAddressId(deliveryAddressId);
		order.setContactNumber(this.contactNumber);
		order.setNote(this.note);
		order.setCurrency(this.currency);
		this.items.forEach(item -> order.addItem(item.toOrderItem()));
		return order;
	}
}
