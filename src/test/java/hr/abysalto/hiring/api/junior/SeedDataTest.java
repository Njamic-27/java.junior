package hr.abysalto.hiring.api.junior;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.jdbc.core.JdbcTemplate;

@JdbcTest
class SeedDataTest {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void seedOrdersHaveItems() {
		Integer ordersWithoutItems = this.jdbcTemplate.queryForObject("""
				SELECT COUNT(*) FROM orders o
				WHERE NOT EXISTS (SELECT 1 FROM order_item i WHERE i.order_nr = o.order_nr)
				""", Integer.class);

		assertThat(ordersWithoutItems).isZero();
	}

	@Test
	void seedOrderTotalsMatchSumOfTheirItems() {
		List<BigDecimal[]> totals = this.jdbcTemplate.query("""
				SELECT o.total_price, SUM(i.price * i.quantity) AS items_total
				FROM orders o JOIN order_item i ON i.order_nr = o.order_nr
				GROUP BY o.order_nr, o.total_price
				""", (rs, rowNum) -> new BigDecimal[] { rs.getBigDecimal(1), rs.getBigDecimal(2) });

		assertThat(totals).isNotEmpty();
		assertThat(totals).allSatisfy(row -> assertThat(row[0]).isEqualByComparingTo(row[1]));
	}
}
