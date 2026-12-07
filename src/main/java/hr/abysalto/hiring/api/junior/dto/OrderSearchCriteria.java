package hr.abysalto.hiring.api.junior.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import hr.abysalto.hiring.api.junior.model.OrderStatus;
import hr.abysalto.hiring.api.junior.model.PaymentOption;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.util.StringUtils;

/**
 * Filters and sort order of the order list, shared by the REST API and the order pages.
 * Every filter is optional; without any filter all orders are returned, highest total first.
 */
public record OrderSearchCriteria(
		@Parameter(description = "Only orders with this status")
		OrderStatus status,
		@Parameter(description = "Only orders with this payment option")
		PaymentOption paymentOption,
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

	@AssertTrue(message = "'from' must not be after 'to'")
	public boolean isDateRangeValid() {
		return this.from == null || this.to == null || !this.from.isAfter(this.to);
	}

	@AssertTrue(message = "'minTotal' must not be greater than 'maxTotal'")
	public boolean isTotalRangeValid() {
		return this.minTotal == null || this.maxTotal == null || this.minTotal.compareTo(this.maxTotal) <= 0;
	}
}
