package hr.abysalto.hiring.api.junior.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import hr.abysalto.hiring.api.junior.model.PaymentOption;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CreateOrderRequestValidationTest {

	private static final AddressRequest ADDRESS = new AddressRequest("Corellia", "Hangar Street", "94");
	private static final OrderItemRequest ITEM = new OrderItemRequest("Burger", 1, new BigDecimal("11.50"));

	private static ValidatorFactory validatorFactory;
	private static Validator validator;

	@BeforeAll
	static void createValidator() {
		validatorFactory = Validation.buildDefaultValidatorFactory();
		validator = validatorFactory.getValidator();
	}

	@AfterAll
	static void closeValidator() {
		validatorFactory.close();
	}

	@Test
	void validRequestHasNoViolations() {
		CreateOrderRequest request = new CreateOrderRequest(
				4L, PaymentOption.CASH, ADDRESS, "+385 91 444 4444", null, "EUR", List.of(ITEM));

		assertThat(validator.validate(request)).isEmpty();
	}

	@Test
	void missingRequiredFieldsAreReported() {
		CreateOrderRequest request = new CreateOrderRequest(null, null, null, null, null, null, null);

		assertThat(invalidFields(request)).containsExactlyInAnyOrder(
				"buyerId", "paymentOption", "deliveryAddress", "contactNumber", "currency", "items");
	}

	@Test
	void invalidValuesAreReportedIncludingNestedOnes() {
		CreateOrderRequest request = new CreateOrderRequest(
				4L, PaymentOption.CASH, new AddressRequest("", "Hangar Street", null), "call me", "x".repeat(501), "euro",
				List.of(new OrderItemRequest(" ", 0, new BigDecimal("-1.999"))));

		assertThat(invalidFields(request)).containsExactlyInAnyOrder(
				"deliveryAddress.city", "contactNumber", "note", "currency",
				"items[0].name", "items[0].quantity", "items[0].price");
	}

	@Test
	void orderNeedsAtLeastOneItem() {
		CreateOrderRequest request = new CreateOrderRequest(
				4L, PaymentOption.CASH, ADDRESS, "+385914444444", null, "EUR", List.of());

		assertThat(invalidFields(request)).containsExactly("items");
	}

	private static Set<String> invalidFields(Object request) {
		return validator.validate(request).stream()
				.map(ConstraintViolation::getPropertyPath)
				.map(Object::toString)
				.collect(Collectors.toSet());
	}
}
