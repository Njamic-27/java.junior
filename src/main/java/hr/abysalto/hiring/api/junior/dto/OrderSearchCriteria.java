package hr.abysalto.hiring.api.junior.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import hr.abysalto.hiring.api.junior.model.OrderStatus;
import hr.abysalto.hiring.api.junior.model.PaymentOption;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Filters and sort order of the order list, shared by the REST API and the order pages.
 * Every filter is optional; without any filter all orders are returned, highest total first.
 */
public record OrderSearchCriteria(
		@Parameter(description = "Only orders with one of these statuses, e.g. status=WAITING_FOR_CONFIRMATION&status=PREPARING")
		Set<OrderStatus> status,
		@Parameter(description = "Only orders with one of these payment options, e.g. paymentOption=CASH&paymentOption=CARD_ON_DELIVERY")
		Set<PaymentOption> paymentOption,
		@Parameter(description = "Part of the buyer's name, case insensitive")
		@Size(max = 100) String buyer,
		@Parameter(description = "Orders placed on or after this date (yyyy-MM-dd)")
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
		@Parameter(description = "Orders placed on or before this date (yyyy-MM-dd)")
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
		@Parameter(description = "Lowest total amount")
		@PositiveOrZero BigDecimal minTotal,
		@Parameter(description = "Highest total amount")
		@PositiveOrZero BigDecimal maxTotal,
		@Parameter(description = "Column to sort by, TOTAL when omitted")
		OrderSortField sortBy,
		@Parameter(description = "Sort direction: ASC or DESC, DESC when omitted")
		Sort.Direction sort) {

	public OrderSearchCriteria {
		status = enumSet(OrderStatus.class, status);
		paymentOption = enumSet(PaymentOption.class, paymentOption);
		buyer = StringUtils.hasText(buyer) ? buyer.strip() : null;
		sortBy = sortBy == null ? OrderSortField.TOTAL : sortBy;
		sort = sort == null ? Sort.Direction.DESC : sort;
	}

	/**
	 * All orders, highest total first.
	 */
	public static OrderSearchCriteria all() {
		return new OrderSearchCriteria(null, null, null, null, null, null, null, null, null);
	}

	/**
	 * The same filters sorted by the given column. Choosing the current column again reverses the direction.
	 */
	public OrderSearchCriteria sortedBy(OrderSortField field) {
		Sort.Direction direction = field == this.sortBy
				? (this.sort.isAscending() ? Sort.Direction.DESC : Sort.Direction.ASC)
				: field.getFirstDirection();
		return new OrderSearchCriteria(this.status, this.paymentOption, this.buyer, this.from, this.to,
				this.minTotal, this.maxTotal, field, direction);
	}

	/**
	 * The same sort order without any filter.
	 */
	public OrderSearchCriteria withoutFilters() {
		return new OrderSearchCriteria(null, null, null, null, null, null, null, this.sortBy, this.sort);
	}

	/**
	 * Number of filters in use; several selected statuses count as one status filter.
	 */
	public long activeFilterCount() {
		long choices = Stream.of(this.status, this.paymentOption).filter(set -> !set.isEmpty()).count();
		return choices + Stream.of(this.buyer, this.from, this.to, this.minTotal, this.maxTotal)
				.filter(Objects::nonNull)
				.count();
	}

	/**
	 * Link to the given path with these criteria as query parameters, e.g. for the sortable column headers.
	 */
	public String toUrl(String path) {
		UriComponentsBuilder url = UriComponentsBuilder.fromPath(path);
		this.status.forEach(value -> url.queryParam("status", value));
		this.paymentOption.forEach(value -> url.queryParam("paymentOption", value));
		return url
				.queryParamIfPresent("buyer", Optional.ofNullable(this.buyer))
				.queryParamIfPresent("from", Optional.ofNullable(this.from))
				.queryParamIfPresent("to", Optional.ofNullable(this.to))
				.queryParamIfPresent("minTotal", Optional.ofNullable(this.minTotal).map(BigDecimal::toPlainString))
				.queryParamIfPresent("maxTotal", Optional.ofNullable(this.maxTotal).map(BigDecimal::toPlainString))
				.queryParam("sortBy", this.sortBy)
				.queryParam("sort", this.sort)
				.encode()
				.build()
				.toUriString();
	}

	@AssertTrue(message = "'from' must not be after 'to'")
	public boolean isDateRangeValid() {
		return this.from == null || this.to == null || !this.from.isAfter(this.to);
	}

	@AssertTrue(message = "'minTotal' must not be greater than 'maxTotal'")
	public boolean isTotalRangeValid() {
		return this.minTotal == null || this.maxTotal == null || this.minTotal.compareTo(this.maxTotal) <= 0;
	}

	/**
	 * Read-only copy in declaration order, so links list the values in the same order every time.
	 * A missing parameter and empty values (e.g. {@code status=}) mean "no filter".
	 */
	private static <E extends Enum<E>> Set<E> enumSet(Class<E> type, Collection<E> values) {
		EnumSet<E> set = EnumSet.noneOf(type);
		if (values != null) {
			values.stream().filter(Objects::nonNull).forEach(set::add);
		}
		return Collections.unmodifiableSet(set);
	}
}
