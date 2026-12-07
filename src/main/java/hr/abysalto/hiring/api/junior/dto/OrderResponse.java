package hr.abysalto.hiring.api.junior.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import hr.abysalto.hiring.api.junior.model.Buyer;
import hr.abysalto.hiring.api.junior.model.BuyerAddress;
import hr.abysalto.hiring.api.junior.model.Order;
import hr.abysalto.hiring.api.junior.model.OrderStatus;
import hr.abysalto.hiring.api.junior.model.PaymentOption;

public record OrderResponse(
		Long orderNr,
		String buyerName,
		OrderStatus status,
		LocalDateTime orderTime,
		PaymentOption paymentOption,
		AddressResponse deliveryAddress,
		String contactNumber,
		String note,
		List<OrderItemResponse> items,
		int itemCount,
		BigDecimal totalPrice,
		String currency) {

	public static OrderResponse from(Order order, Buyer buyer, BuyerAddress deliveryAddress) {
		return new OrderResponse(
				order.getOrderNr(),
				buyer.fullName(),
				order.getOrderStatus(),
				order.getOrderTime(),
				order.getPaymentOption(),
				AddressResponse.from(deliveryAddress),
				order.getContactNumber(),
				order.getNote(),
				order.getItems().stream().map(OrderItemResponse::from).toList(),
				order.itemCount(),
				order.getTotalPrice(),
				order.getCurrency());
	}
}
