package hr.abysalto.hiring.api.junior.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Runs the whole application against the seeded H2 database. Every test is rolled back.
 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser
@Transactional
class OrderApiIntegrationTest {

	private static final String NEW_ORDER = """
			{
			  "buyerId": 4,
			  "paymentOption": "CARD_ON_DELIVERY",
			  "deliveryAddress": { "city": "Corellia", "street": "Hangar Street", "homeNumber": "94" },
			  "contactNumber": "+385944444444",
			  "note": "Leave it at the door",
			  "currency": "EUR",
			  "items": [
			    { "name": "Margherita pizza", "quantity": 2, "price": 8.50 },
			    { "name": "Lemonade", "quantity": 3, "price": 3.20 }
			  ]
			}
			""";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void createsOrderWithCalculatedTotal() throws Exception {
		String location = this.mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(NEW_ORDER))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", containsString("/api/orders/")))
				.andExpect(jsonPath("$.orderNr").isNumber())
				.andExpect(jsonPath("$.buyerName").value("Han Solo"))
				.andExpect(jsonPath("$.status").value("WAITING_FOR_CONFIRMATION"))
				.andExpect(jsonPath("$.orderTime").isNotEmpty())
				.andExpect(jsonPath("$.deliveryAddress.street").value("Hangar Street"))
				.andExpect(jsonPath("$.items", hasSize(2)))
				.andExpect(jsonPath("$.items[1].lineTotal").value(9.60))
				.andExpect(jsonPath("$.totalPrice").value(26.60))
				.andExpect(jsonPath("$.currency").value("EUR"))
				.andReturn().getResponse().getHeader("Location");

		this.mockMvc.perform(get(location))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalPrice").value(26.60))
				.andExpect(jsonPath("$.note").value("Leave it at the door"));
	}

	@Test
	void returnsOrderWithItemsBuyerNameAndAddress() throws Exception {
		this.mockMvc.perform(get("/api/orders/3"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.buyerName").value("Leia Organa"))
				.andExpect(jsonPath("$.paymentOption").value("CARD_ON_DELIVERY"))
				.andExpect(jsonPath("$.deliveryAddress.city").value("Alderaan"))
				.andExpect(jsonPath("$.items", hasSize(3)))
				.andExpect(jsonPath("$.itemCount").value(6))
				.andExpect(jsonPath("$.totalPrice").value(53.60));
	}

	@Test
	void returnsAllOrdersSortedByTotalDescendingByDefault() throws Exception {
		this.mockMvc.perform(get("/api/orders"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(10)))
				.andExpect(jsonPath("$[*].totalPrice", contains(57.20, 53.60, 52.00, 34.50, 32.60, 27.60, 24.00, 13.10, 11.50, 9.50)));
	}

	@Test
	void sortsOrdersByTotalAscending() throws Exception {
		this.mockMvc.perform(get("/api/orders").param("sort", "ASC"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].totalPrice", contains(9.50, 11.50, 13.10, 24.00, 27.60, 32.60, 34.50, 52.00, 53.60, 57.20)));
	}

	@Test
	void filtersOrdersByStatus() throws Exception {
		this.mockMvc.perform(get("/api/orders")
						.param("status", "WAITING_FOR_CONFIRMATION")
						.param("sort", "ASC"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].orderNr", contains(4, 7, 3, 9)));
	}

	@Test
	void filtersOrdersByAnyOfSeveralStatuses() throws Exception {
		this.mockMvc.perform(get("/api/orders")
						.param("status", "PREPARING", "DONE")
						.param("sort", "ASC"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].orderNr", contains(10, 2, 5, 8, 6, 1)));
	}

	@Test
	void sortsOrdersByBuyerName() throws Exception {
		this.mockMvc.perform(get("/api/orders").param("sortBy", "BUYER").param("sort", "ASC"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].buyerName").value("Anakin Skywalker"))
				.andExpect(jsonPath("$[9].buyerName").value("Leia Organa"));
	}

	@Test
	void sortsOrdersByItemCount() throws Exception {
		this.mockMvc.perform(get("/api/orders").param("sortBy", "ITEMS").param("sort", "DESC"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].itemCount", contains(10, 9, 8, 7, 6, 5, 4, 3, 2, 1)));
	}

	@Test
	void combinesFilters() throws Exception {
		this.mockMvc.perform(get("/api/orders")
						.param("buyer", "anakin")
						.param("from", "2026-12-03")
						.param("minTotal", "20")
						.param("sortBy", "TIME")
						.param("sort", "ASC"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].orderNr", contains(5, 9)));
	}

	@Test
	void filtersOrdersByPaymentOptionAndTotalRange() throws Exception {
		this.mockMvc.perform(get("/api/orders")
						.param("paymentOption", "CARD_UPFRONT")
						.param("maxTotal", "30"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].orderNr", contains(8, 2)));
	}

	@Test
	void rejectsInvalidDateRange() throws Exception {
		this.mockMvc.perform(get("/api/orders").param("from", "2026-12-05").param("to", "2026-12-01"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.dateRangeValid").exists());
	}

	@Test
	void rejectsUnknownStatusFilter() throws Exception {
		this.mockMvc.perform(get("/api/orders").param("status", "COOKING"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void rejectsUnknownSortDirection() throws Exception {
		this.mockMvc.perform(get("/api/orders").param("sort", "sideways"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void changesOrderStatusAndKeepsItsItems() throws Exception {
		this.mockMvc.perform(patch("/api/orders/3/status").contentType(MediaType.APPLICATION_JSON)
						.content("{ \"status\": \"PREPARING\" }"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PREPARING"));

		this.mockMvc.perform(get("/api/orders/3"))
				.andExpect(jsonPath("$.status").value("PREPARING"))
				.andExpect(jsonPath("$.items", hasSize(3)))
				.andExpect(jsonPath("$.totalPrice").value(53.60));
	}

	@Test
	void rejectsChangingStatusOfFinishedOrder() throws Exception {
		this.mockMvc.perform(patch("/api/orders/1/status").contentType(MediaType.APPLICATION_JSON)
						.content("{ \"status\": \"PREPARING\" }"))
				.andExpect(status().isConflict());

		this.mockMvc.perform(get("/api/orders/1"))
				.andExpect(jsonPath("$.status").value("DONE"));
	}

	@Test
	void rejectsUnknownStatus() throws Exception {
		this.mockMvc.perform(patch("/api/orders/3/status").contentType(MediaType.APPLICATION_JSON)
						.content("{ \"status\": \"COOKING\" }"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void returnsNotFoundWhenChangingStatusOfUnknownOrder() throws Exception {
		this.mockMvc.perform(patch("/api/orders/999/status").contentType(MediaType.APPLICATION_JSON)
						.content("{ \"status\": \"DONE\" }"))
				.andExpect(status().isNotFound());
	}

	@Test
	void returnsNotFoundForUnknownOrder() throws Exception {
		this.mockMvc.perform(get("/api/orders/999"))
				.andExpect(status().isNotFound());
	}

	@Test
	void returnsNotFoundWhenBuyerDoesNotExist() throws Exception {
		this.mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
						.content(NEW_ORDER.replace("\"buyerId\": 4", "\"buyerId\": 999")))
				.andExpect(status().isNotFound());
	}
}
