package hr.abysalto.hiring.api.junior.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import hr.abysalto.hiring.api.junior.model.PaymentOption;
import org.junit.jupiter.api.Test;

class OrderFormTest {

	@Test
	void newFormHasOneEmptyItemRowAndDefaultCurrency() {
		OrderForm form = new OrderForm();

		assertThat(form.getItems()).singleElement().matches(OrderItemForm::isEmpty);
		assertThat(form.getCurrency()).isEqualTo("EUR");
	}

	@Test
	void toRequestIgnoresEmptyItemRowsAndBlankOptionalFields() {
		OrderForm form = new OrderForm();
		form.setBuyerId(4L);
		form.setPaymentOption(PaymentOption.CASH);
		form.setCity("Corellia");
		form.setStreet("Hangar Street");
		form.setHomeNumber("");
		form.setContactNumber("+385944444444");
		form.setNote("  ");
		form.setItems(emptyRows(3));
		form.getItems().get(1).setName("Burger");
		form.getItems().get(1).setQuantity(2);
		form.getItems().get(1).setPrice(new BigDecimal("11.50"));

		CreateOrderRequest request = form.toRequest();

		assertThat(request.buyerId()).isEqualTo(4L);
		assertThat(request.deliveryAddress()).isEqualTo(new AddressRequest("Corellia", "Hangar Street", null));
		assertThat(request.note()).isNull();
		assertThat(request.items()).containsExactly(new OrderItemRequest("Burger", 2, new BigDecimal("11.50")));
	}

	@Test
	void formWithoutItemRowsGetsOneBack() {
		OrderForm form = new OrderForm();
		form.getItems().clear();

		form.keepOneItemRow();
		form.keepOneItemRow();

		assertThat(form.getItems()).hasSize(1);
	}

	@Test
	void requestErrorsAreMappedToTheFormFieldsTheyBelongTo() {
		OrderForm form = new OrderForm();
		form.setItems(emptyRows(4));
		form.getItems().get(1).setName("Burger");
		form.getItems().get(3).setName("Lemonade");

		assertThat(form.fieldOf("buyerId")).isEqualTo("buyerId");
		assertThat(form.fieldOf("deliveryAddress.city")).isEqualTo("city");
		assertThat(form.fieldOf("items")).isEqualTo("items");
		assertThat(form.fieldOf("items[0].price")).isEqualTo("items[1].price");
		assertThat(form.fieldOf("items[1].quantity")).isEqualTo("items[3].quantity");
	}

	@Test
	void partiallyFilledItemRowIsKeptSoValidationCanReportIt() {
		OrderForm form = new OrderForm();
		form.getItems().get(0).setName("Burger");

		assertThat(form.toRequest().items()).containsExactly(new OrderItemRequest("Burger", 0, null));
	}

	private static List<OrderItemForm> emptyRows(int count) {
		return new ArrayList<>(Stream.generate(OrderItemForm::new).limit(count).toList());
	}
}
