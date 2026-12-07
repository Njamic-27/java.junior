package hr.abysalto.hiring.api.junior.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import hr.abysalto.hiring.api.junior.dto.OrderSummary;
import hr.abysalto.hiring.api.junior.model.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Renders the Thymeleaf pages against the seeded H2 database. Every test is rolled back.
 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser
@Transactional
class OrderPagesIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void rootRedirectsToOrders() throws Exception {
		this.mockMvc.perform(get("/"))
				.andExpect(redirectedUrl("/orders"));
	}

	@Test
	void orderListShowsSeededOrders() throws Exception {
		this.mockMvc.perform(get("/orders"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Leia Organa")))
				.andExpect(content().string(containsString("53.60 EUR")));
	}

	@Test
	void orderListSummarisesTheListedOrders() throws Exception {
		this.mockMvc.perform(get("/orders"))
				.andExpect(status().isOk())
				.andExpect(result -> {
					OrderSummary summary = (OrderSummary) result.getModelAndView().getModel().get("summary");
					assertThat(summary.countByStatus()).containsExactly(
							entry(OrderStatus.WAITING_FOR_CONFIRMATION, 4L),
							entry(OrderStatus.PREPARING, 3L),
							entry(OrderStatus.DONE, 3L));
				})
				.andExpect(content().string(containsString("315.60 EUR")))
				.andExpect(content().string(containsString("href=\"/orders?status=PREPARING&amp;sortBy=TOTAL&amp;sort=DESC\"")));

		this.mockMvc.perform(get("/orders").param("status", "PREPARING"))
				.andExpect(content().string(containsString("73.30 EUR")))
				.andExpect(content().string(containsString("title=\"Show all statuses\" aria-pressed=\"true\"")));
	}

	@Test
	void orderListCanBeFilteredByStatus() throws Exception {
		this.mockMvc.perform(get("/orders").param("status", "DONE"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Jabba Hutt")))
				.andExpect(content().string(not(containsString("Leia Organa"))));
	}

	@Test
	void orderCanBeCreatedAndMovedToNextStatusFromThePages() throws Exception {
		String orderPage = this.mockMvc.perform(post("/orders")
						.param("buyerId", "2")
						.param("paymentOption", "CARD_UPFRONT")
						.param("city", "Coruscant")
						.param("street", "Senate District")
						.param("homeNumber", "500")
						.param("contactNumber", "+385922222222")
						.param("currency", "EUR")
						.param("items[0].name", "Cevapi")
						.param("items[0].quantity", "2")
						.param("items[0].price", "9.90"))
				.andExpect(redirectedUrlPattern("/orders/*"))
				.andReturn().getResponse().getRedirectedUrl();

		this.mockMvc.perform(get(orderPage))
				.andExpect(content().string(containsString("Anakin Skywalker")))
				.andExpect(content().string(containsString("19.80 EUR")))
				.andExpect(content().string(containsString("Move to Preparing")));

		this.mockMvc.perform(post(orderPage + "/status").param("status", "PREPARING"))
				.andExpect(redirectedUrl(orderPage));

		this.mockMvc.perform(get(orderPage))
				.andExpect(content().string(containsString("Move to Done")));
	}

	@Test
	void buyerPageLinksToOrders() throws Exception {
		this.mockMvc.perform(get("/buyer/"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("href=\"/orders\"")));
	}
}
