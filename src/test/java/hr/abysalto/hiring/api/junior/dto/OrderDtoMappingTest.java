package hr.abysalto.hiring.api.junior.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import hr.abysalto.hiring.api.junior.model.Buyer;
import hr.abysalto.hiring.api.junior.model.BuyerAddress;
import hr.abysalto.hiring.api.junior.model.Order;
import hr.abysalto.hiring.api.junior.model.PaymentOption;
import org.junit.jupiter.api.Test;

class OrderDtoMappingTest {

	@Test
	void createRequestIsMappedToOrderWithCalculatedTotal() {
		CreateOrderRequest request = new CreateOrderRequest(
				2L, PaymentOption.CASH, new AddressRequest("Coruscant", "Senate District", "500"),
				"+385922222222", "No onions", "EUR",
				List.of(new OrderItemRequest("Cevapi", 2, new BigDecimal("9.90")),
						new OrderItemRequest("Lemonade", 1, new BigDecimal("3.20"))));

		Order order = request.toOrder(7L);

		assertThat(order.getBuyerId()).isEqualTo(2L);
		assertThat(order.getDeliveryAddressId()).isEqualTo(7L);
		assertThat(order.getPaymentOption()).isEqualTo(PaymentOption.CASH);
		assertThat(order.getNote()).isEqualTo("No onions");
		assertThat(order.getItems()).hasSize(2);
		assertThat(order.getTotalPrice()).isEqualByComparingTo("23.00");
	}

	@Test
	void orderIsMappedToResponseWithBuyerNameAndAddress() {
		Order order = new CreateOrderRequest(
				5L, PaymentOption.CARD_UPFRONT, null, "+385933333333", null, "EUR",
				List.of(new OrderItemRequest("Tiramisu", 2, new BigDecimal("4.50"))))
				.toOrder(3L);
		Buyer buyer = new Buyer();
		buyer.setFirstName("Leia");
		buyer.setLastName("Organa");
		BuyerAddress address = new AddressRequest("Alderaan", "Palace Avenue", "1").toBuyerAddress();

		OrderResponse response = OrderResponse.from(order, buyer, address);

		assertThat(response.buyerName()).isEqualTo("Leia Organa");
		assertThat(response.deliveryAddress()).isEqualTo(new AddressResponse("Alderaan", "Palace Avenue", "1"));
		assertThat(response.items()).singleElement()
				.extracting(OrderItemResponse::lineTotal)
				.isEqualTo(new BigDecimal("9.00"));
		assertThat(response.itemCount()).isEqualTo(2);
		assertThat(response.totalPrice()).isEqualByComparingTo("9.00");
	}
}
