package hr.abysalto.hiring.api.junior.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import hr.abysalto.hiring.api.junior.dto.OrderSearchCriteria;
import hr.abysalto.hiring.api.junior.dto.OrderSortField;
import hr.abysalto.hiring.api.junior.model.OrderStatus;
import hr.abysalto.hiring.api.junior.model.PaymentOption;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.data.domain.Sort;

/**
 * Searches the seeded orders (see data.sql):
 * <pre>
 * nr  buyer             status     time         payment           items  total
 *  1  Jabba Hutt        DONE       01.12 18:30  CASH                 5   34.50
 *  2  Anakin Skywalker  PREPARING  02.12 12:15  CARD_UPFRONT         2   13.10
 *  3  Leia Organa       WAITING    02.12 19:45  CARD_ON_DELIVERY     6   53.60
 *  4  Han Solo          WAITING    03.12 09:05  CASH                 1   11.50
 *  5  Anakin Skywalker  DONE       03.12 13:20  CARD_ON_DELIVERY     4   24.00
 *  6  Han Solo          PREPARING  04.12 19:10  CASH                 3   32.60
 *  7  Jabba Hutt        WAITING    05.12 11:40  CARD_UPFRONT         8   52.00
 *  8  Leia Organa       PREPARING  05.12 20:30  CARD_UPFRONT         7   27.60
 *  9  Anakin Skywalker  WAITING    06.12 12:00  CASH                 9   57.20
 * 10  Han Solo          DONE       06.12 18:15  CARD_ON_DELIVERY    10    9.50
 * </pre>
 */
@DataJdbcTest
class OrderSearchRepositoryTest {

	@Autowired
	private OrderRepository orderRepository;

	static Stream<Arguments> ascendingOrderBySortField() {
		return Stream.of(
				Arguments.of(OrderSortField.NUMBER, List.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L)),
				Arguments.of(OrderSortField.TIME, List.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L)),
				Arguments.of(OrderSortField.BUYER, List.of(2L, 5L, 9L, 4L, 6L, 10L, 1L, 7L, 3L, 8L)),
				Arguments.of(OrderSortField.STATUS, List.of(3L, 4L, 7L, 9L, 2L, 6L, 8L, 1L, 5L, 10L)),
				Arguments.of(OrderSortField.PAYMENT, List.of(1L, 4L, 6L, 9L, 2L, 7L, 8L, 3L, 5L, 10L)),
				Arguments.of(OrderSortField.ITEMS, List.of(4L, 2L, 6L, 5L, 1L, 3L, 8L, 7L, 9L, 10L)),
				Arguments.of(OrderSortField.TOTAL, List.of(10L, 4L, 2L, 5L, 8L, 6L, 1L, 7L, 3L, 9L)));
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("ascendingOrderBySortField")
	void sortsByEveryColumnInBothDirections(OrderSortField sortBy, List<Long> ascending) {
		List<Long> descending = new ArrayList<>(ascending);
		Collections.reverse(descending);

		assertThat(search(sortedBy(sortBy, Sort.Direction.ASC))).containsExactlyElementsOf(ascending);
		assertThat(search(sortedBy(sortBy, Sort.Direction.DESC))).containsExactlyElementsOf(descending);
	}

	@Test
	void returnsAllOrdersByHighestTotalWithoutCriteria() {
		assertThat(search(OrderSearchCriteria.all())).containsExactly(9L, 3L, 7L, 1L, 6L, 8L, 5L, 2L, 4L, 10L);
	}

	@Test
	void filtersByStatus() {
		assertThat(search(new OrderSearchCriteria(Set.of(OrderStatus.PREPARING), null, null, null, null, null, null, null, null)))
				.containsExactly(6L, 8L, 2L);
	}

	@Test
	void filtersByPaymentOption() {
		assertThat(search(new OrderSearchCriteria(null, Set.of(PaymentOption.CASH), null, null, null, null, null, null, null)))
				.containsExactly(9L, 1L, 6L, 4L);
	}

	@Test
	void filtersByAnyOfSeveralStatuses() {
		assertThat(search(new OrderSearchCriteria(Set.of(OrderStatus.PREPARING, OrderStatus.DONE), null,
				null, null, null, null, null, null, null)))
				.containsExactly(1L, 6L, 8L, 5L, 2L, 10L);
	}

	@Test
	void filtersByAnyOfSeveralPaymentOptions() {
		assertThat(search(new OrderSearchCriteria(null, Set.of(PaymentOption.CASH, PaymentOption.CARD_UPFRONT),
				null, null, null, null, null, null, null)))
				.containsExactly(9L, 7L, 1L, 6L, 8L, 2L, 4L);
	}

	@Test
	void filtersByPartOfBuyerNameIgnoringCase() {
		assertThat(search(byBuyer("han"))).containsExactly(6L, 4L, 10L);
		assertThat(search(byBuyer("SKY"))).containsExactly(9L, 5L, 2L);
		assertThat(search(byBuyer("leia organa"))).containsExactly(3L, 8L);
	}

	@Test
	void treatsLikeWildcardsInBuyerNameAsText() {
		assertThat(search(byBuyer("%"))).isEmpty();
		assertThat(search(byBuyer("_"))).isEmpty();
	}

	@Test
	void filtersByDateRangeIncludingTheWholeLastDay() {
		LocalDate from = LocalDate.of(2026, 12, 2);
		LocalDate to = LocalDate.of(2026, 12, 3);

		assertThat(search(new OrderSearchCriteria(null, null, null, from, to, null, null, null, null)))
				.containsExactly(3L, 5L, 2L, 4L);
	}

	@Test
	void filtersByTotalRangeIncludingBounds() {
		assertThat(search(new OrderSearchCriteria(null, null, null, null, null,
				new BigDecimal("24.00"), new BigDecimal("34.50"), null, null)))
				.containsExactly(1L, 6L, 8L, 5L);
	}

	@Test
	void combinesFiltersWithSorting() {
		OrderSearchCriteria criteria = new OrderSearchCriteria(Set.of(OrderStatus.WAITING_FOR_CONFIRMATION), Set.of(PaymentOption.CASH),
				null, LocalDate.of(2026, 12, 3), null, null, null, OrderSortField.TIME, Sort.Direction.ASC);

		assertThat(search(criteria)).containsExactly(4L, 9L);
	}

	@Test
	void returnsNothingWhenNoOrderMatches() {
		assertThat(search(new OrderSearchCriteria(Set.of(OrderStatus.DONE), Set.of(PaymentOption.CARD_UPFRONT),
				null, null, null, null, null, null, null))).isEmpty();
	}

	private List<Long> search(OrderSearchCriteria criteria) {
		return this.orderRepository.searchOrderNrs(criteria);
	}

	private static OrderSearchCriteria sortedBy(OrderSortField sortBy, Sort.Direction direction) {
		return new OrderSearchCriteria(null, null, null, null, null, null, null, sortBy, direction);
	}

	private static OrderSearchCriteria byBuyer(String buyer) {
		return new OrderSearchCriteria(null, null, buyer, null, null, null, null, null, null);
	}
}
