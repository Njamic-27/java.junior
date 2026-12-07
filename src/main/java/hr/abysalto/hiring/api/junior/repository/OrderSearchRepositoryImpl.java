package hr.abysalto.hiring.api.junior.repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import hr.abysalto.hiring.api.junior.dto.OrderSearchCriteria;
import hr.abysalto.hiring.api.junior.model.OrderStatus;
import hr.abysalto.hiring.api.junior.model.PaymentOption;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;

/**
 * Builds one SQL query from the search criteria, so filtering and sorting are both done by the database.
 * Filter values are always bound as parameters, and the ORDER BY clause is chosen from a fixed set of
 * expressions, so no user input ends up in the SQL text.
 */
@RequiredArgsConstructor
class OrderSearchRepositoryImpl implements OrderSearchRepository {
	private static final String SELECT = "SELECT o.order_nr FROM orders o JOIN buyer b ON b.buyer_id = o.buyer_id";

	private final NamedParameterJdbcOperations jdbcOperations;

	@Override
	public List<Long> searchOrderNrs(OrderSearchCriteria criteria) {
		List<String> conditions = new ArrayList<>();
		MapSqlParameterSource parameters = new MapSqlParameterSource();

		if (!criteria.status().isEmpty()) {
			conditions.add("o.order_status IN (:status)");
			parameters.addValue("status", names(criteria.status()));
		}
		if (!criteria.paymentOption().isEmpty()) {
			conditions.add("o.payment_option IN (:paymentOption)");
			parameters.addValue("paymentOption", names(criteria.paymentOption()));
		}
		if (criteria.buyer() != null) {
			conditions.add("LOWER(CONCAT(b.first_name, ' ', b.last_name)) LIKE :buyer ESCAPE '!'");
			parameters.addValue("buyer", "%" + escapeLike(criteria.buyer().toLowerCase(Locale.ROOT)) + "%");
		}
		if (criteria.from() != null) {
			conditions.add("o.order_time >= :from");
			parameters.addValue("from", criteria.from().atStartOfDay());
		}
		if (criteria.to() != null) {
			conditions.add("o.order_time < :dayAfterTo");
			parameters.addValue("dayAfterTo", criteria.to().plusDays(1).atStartOfDay());
		}
		if (criteria.minTotal() != null) {
			conditions.add("o.total_price >= :minTotal");
			parameters.addValue("minTotal", criteria.minTotal());
		}
		if (criteria.maxTotal() != null) {
			conditions.add("o.total_price <= :maxTotal");
			parameters.addValue("maxTotal", criteria.maxTotal());
		}

		String where = conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
		return this.jdbcOperations.queryForList(SELECT + where + " ORDER BY " + orderBy(criteria), parameters, Long.class);
	}

	private static List<String> names(Collection<? extends Enum<?>> values) {
		return values.stream().map(Enum::name).toList();
	}

	/**
	 * The sort column followed by the order number, so orders with equal values keep a stable order.
	 */
	private static String orderBy(OrderSearchCriteria criteria) {
		List<String> expressions = new ArrayList<>(switch (criteria.sortBy()) {
			case NUMBER -> List.<String>of();
			case TIME -> List.of("o.order_time");
			case BUYER -> List.of("b.first_name", "b.last_name");
			case STATUS -> List.of(declarationOrder("o.order_status", OrderStatus.values()));
			case PAYMENT -> List.of(declarationOrder("o.payment_option", PaymentOption.values()));
			case ITEMS -> List.of("(SELECT COALESCE(SUM(i.quantity), 0) FROM order_item i WHERE i.order_nr = o.order_nr)");
			case TOTAL -> List.of("o.total_price");
		});
		expressions.add("o.order_nr");

		String direction = criteria.sort().isAscending() ? " ASC" : " DESC";
		return expressions.stream().map(expression -> expression + direction).collect(Collectors.joining(", "));
	}

	/**
	 * Sorts an enum column in the order the constants are declared (e.g. the order status workflow)
	 * instead of alphabetically by name.
	 */
	private static String declarationOrder(String column, Enum<?>[] constants) {
		return Arrays.stream(constants)
				.map(constant -> "WHEN '" + constant.name() + "' THEN " + constant.ordinal())
				.collect(Collectors.joining(" ", "CASE " + column + " ", " END"));
	}

	/**
	 * Makes % and _ typed by the user match literally instead of acting as LIKE wildcards.
	 */
	private static String escapeLike(String value) {
		return value.replace("!", "!!").replace("%", "!%").replace("_", "!_");
	}
}
