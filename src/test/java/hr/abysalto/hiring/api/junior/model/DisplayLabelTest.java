package hr.abysalto.hiring.api.junior.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class DisplayLabelTest {

	@Test
	void paymentOptionsHaveReadableLabels() {
		assertThat(PaymentOption.CASH.getLabel()).isEqualTo("Cash");
		assertThat(PaymentOption.CARD_UPFRONT.getLabel()).isEqualTo("Card (paid upfront)");
		assertThat(PaymentOption.CARD_ON_DELIVERY.getLabel()).isEqualTo("Card on delivery");
	}

	@Test
	void orderStatusesHaveReadableLabels() {
		assertThat(OrderStatus.WAITING_FOR_CONFIRMATION.getLabel()).isEqualTo("Waiting for confirmation");
		assertThat(OrderStatus.PREPARING.getLabel()).isEqualTo("Preparing");
		assertThat(OrderStatus.DONE.getLabel()).isEqualTo("Done");
	}

	@ParameterizedTest
	@EnumSource(PaymentOption.class)
	void paymentOptionLabelsAreNotConstantNames(PaymentOption option) {
		assertThat(option.getLabel()).doesNotContain("_").isNotEqualTo(option.name());
	}

	@ParameterizedTest
	@EnumSource(OrderStatus.class)
	void orderStatusLabelsAreNotConstantNames(OrderStatus status) {
		assertThat(status.getLabel()).doesNotContain("_").isNotEqualTo(status.name());
	}
}
