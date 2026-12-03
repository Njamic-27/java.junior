package hr.abysalto.hiring.api.junior.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OrderStatusTest {

	@ParameterizedTest(name = "{0} -> {1}: {2}")
	@CsvSource({
			"WAITING_FOR_CONFIRMATION, WAITING_FOR_CONFIRMATION, false",
			"WAITING_FOR_CONFIRMATION, PREPARING,                true",
			"WAITING_FOR_CONFIRMATION, DONE,                     false",
			"PREPARING,                WAITING_FOR_CONFIRMATION, false",
			"PREPARING,                PREPARING,                false",
			"PREPARING,                DONE,                     true",
			"DONE,                     WAITING_FOR_CONFIRMATION, false",
			"DONE,                     PREPARING,                false",
			"DONE,                     DONE,                     false" })
	void statusMovesForwardOneStepAtATime(OrderStatus current, OrderStatus next, boolean allowed) {
		assertThat(current.canChangeTo(next)).isEqualTo(allowed);
	}

	@Test
	void nextStatusesFollowTheWorkflow() {
		assertThat(OrderStatus.WAITING_FOR_CONFIRMATION.nextStatuses()).containsExactly(OrderStatus.PREPARING);
		assertThat(OrderStatus.PREPARING.nextStatuses()).containsExactly(OrderStatus.DONE);
		assertThat(OrderStatus.DONE.nextStatuses()).isEmpty();
	}
}
