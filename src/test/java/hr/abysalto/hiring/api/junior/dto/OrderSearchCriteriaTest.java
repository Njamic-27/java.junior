package hr.abysalto.hiring.api.junior.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import hr.abysalto.hiring.api.junior.model.OrderStatus;
import hr.abysalto.hiring.api.junior.model.PaymentOption;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

class OrderSearchCriteriaTest {

	private static final LocalDate DEC_1 = LocalDate.of(2026, 12, 1);
	private static final LocalDate DEC_3 = LocalDate.of(2026, 12, 3);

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
	void sortsByTotalDescendingByDefault() {
		OrderSearchCriteria criteria = OrderSearchCriteria.all();

		assertThat(criteria.sortBy()).isEqualTo(OrderSortField.TOTAL);
		assertThat(criteria.sort()).isEqualTo(Sort.Direction.DESC);
		assertThat(validator.validate(criteria)).isEmpty();
	}

	@Test
	void blankBuyerMeansNoBuyerFilter() {
		assertThat(criteria("   ", null, null, null, null).buyer()).isNull();
		assertThat(criteria("  han ", null, null, null, null).buyer()).isEqualTo("han");
	}

	@Test
	void acceptsClosedAndOpenRanges() {
		assertThat(validator.validate(criteria(null, DEC_1, DEC_3, "10", "50"))).isEmpty();
		assertThat(validator.validate(criteria(null, DEC_1, DEC_1, "10", "10"))).isEmpty();
		assertThat(validator.validate(criteria(null, DEC_1, null, "10", null))).isEmpty();
		assertThat(validator.validate(criteria(null, null, DEC_3, null, "50"))).isEmpty();
	}

	@Test
	void rejectsFromDateAfterToDate() {
		assertThat(invalidFields(criteria(null, DEC_3, DEC_1, null, null))).containsExactly("dateRangeValid");
	}

	@Test
	void rejectsMinTotalGreaterThanMaxTotal() {
		assertThat(invalidFields(criteria(null, null, null, "50", "10"))).containsExactly("totalRangeValid");
	}

	@Test
	void rejectsNegativeTotals() {
		assertThat(invalidFields(criteria(null, null, null, "-1", "-1"))).containsExactlyInAnyOrder("minTotal", "maxTotal");
	}

	@Test
	void choosingAnotherColumnUsesItsFirstDirection() {
		OrderSearchCriteria byTotal = OrderSearchCriteria.all();

		assertThat(byTotal.sortedBy(OrderSortField.BUYER).sort()).isEqualTo(Sort.Direction.ASC);
		assertThat(byTotal.sortedBy(OrderSortField.TIME).sort()).isEqualTo(Sort.Direction.DESC);
	}

	@Test
	void choosingTheSameColumnReversesTheDirection() {
		OrderSearchCriteria byTotal = OrderSearchCriteria.all();

		OrderSearchCriteria ascending = byTotal.sortedBy(OrderSortField.TOTAL);

		assertThat(ascending.sortBy()).isEqualTo(OrderSortField.TOTAL);
		assertThat(ascending.sort()).isEqualTo(Sort.Direction.ASC);
		assertThat(ascending.sortedBy(OrderSortField.TOTAL).sort()).isEqualTo(Sort.Direction.DESC);
	}

	@Test
	void sortingKeepsFiltersAndClearingFiltersKeepsSorting() {
		OrderSearchCriteria filtered = new OrderSearchCriteria(OrderStatus.PREPARING, PaymentOption.CASH, "han",
				DEC_1, DEC_3, new BigDecimal("10"), null, OrderSortField.TIME, Sort.Direction.ASC);

		assertThat(filtered.activeFilterCount()).isEqualTo(6);
		assertThat(filtered.sortedBy(OrderSortField.BUYER).activeFilterCount()).isEqualTo(6);
		assertThat(filtered.withoutFilters())
				.isEqualTo(new OrderSearchCriteria(null, null, null, null, null, null, null, OrderSortField.TIME, Sort.Direction.ASC));
		assertThat(filtered.withoutFilters().activeFilterCount()).isZero();
	}

	@Test
	void choosingAStatusFiltersByItAndChoosingItAgainShowsAllStatuses() {
		OrderSearchCriteria preparing = OrderSearchCriteria.all().toggledStatus(OrderStatus.PREPARING);

		assertThat(preparing.status()).isEqualTo(OrderStatus.PREPARING);
		assertThat(preparing.toggledStatus(OrderStatus.DONE).status()).isEqualTo(OrderStatus.DONE);
		assertThat(preparing.toggledStatus(OrderStatus.PREPARING).status()).isNull();
	}

	@Test
	void buildsLinkWithOnlyTheCriteriaThatAreSet() {
		assertThat(OrderSearchCriteria.all().toUrl("/orders")).isEqualTo("/orders?sortBy=TOTAL&sort=DESC");

		OrderSearchCriteria filtered = new OrderSearchCriteria(OrderStatus.PREPARING, null, "han solo",
				DEC_1, null, new BigDecimal("10.50"), null, OrderSortField.BUYER, Sort.Direction.ASC);

		assertThat(filtered.toUrl("/orders"))
				.isEqualTo("/orders?status=PREPARING&buyer=han%20solo&from=2026-12-01&minTotal=10.50&sortBy=BUYER&sort=ASC");
	}

	private static OrderSearchCriteria criteria(String buyer, LocalDate from, LocalDate to, String minTotal, String maxTotal) {
		return new OrderSearchCriteria(null, null, buyer, from, to,
				minTotal == null ? null : new BigDecimal(minTotal),
				maxTotal == null ? null : new BigDecimal(maxTotal),
				null, null);
	}

	private static Set<String> invalidFields(OrderSearchCriteria criteria) {
		return validator.validate(criteria).stream()
				.map(ConstraintViolation::getPropertyPath)
				.map(Object::toString)
				.collect(Collectors.toSet());
	}
}
