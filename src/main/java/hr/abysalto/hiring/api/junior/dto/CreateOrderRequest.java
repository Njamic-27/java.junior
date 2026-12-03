package hr.abysalto.hiring.api.junior.dto;

import java.util.List;

import hr.abysalto.hiring.api.junior.model.Order;
import hr.abysalto.hiring.api.junior.model.PaymentOption;

public record CreateOrderRequest(
		Long buyerId,
		PaymentOption paymentOption,
		AddressRequest deliveryAddress,
		String contactNumber,
		String note,
		String currency,
		List<OrderItemRequest> items) {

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
