package hr.abysalto.hiring.api.junior.controller;

import java.util.Set;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

import hr.abysalto.hiring.api.junior.configuration.SecurityConfig;
import hr.abysalto.hiring.api.junior.dto.OrderSearchCriteria;
import hr.abysalto.hiring.api.junior.dto.OrderSortField;
import hr.abysalto.hiring.api.junior.exception.InvalidStatusTransitionException;
import hr.abysalto.hiring.api.junior.exception.ResourceNotFoundException;
import hr.abysalto.hiring.api.junior.model.OrderStatus;
import hr.abysalto.hiring.api.junior.model.PaymentOption;
import hr.abysalto.hiring.api.junior.manager.OrderManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web layer only: request validation and error responses, with the manager mocked.
 */
@WebMvcTest(OrderRestController.class)
@Import(SecurityConfig.class)
@WithMockUser
class OrderRestControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OrderManager orderManager;

	@Test
	void invalidOrderIsRejectedWithFieldErrors() throws Exception {
		String invalidOrder = """
				{
				  "buyerId": 4,
				  "paymentOption": "CASH",
				  "deliveryAddress": { "city": "", "street": "Hangar Street" },
				  "contactNumber": "+385944444444",
				  "currency": "euro",
				  "items": [ { "name": "Burger", "quantity": 0, "price": -1 } ]
				}
				""";

		this.mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(invalidOrder))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Bad Request"))
				.andExpect(jsonPath("$.detail").value("Request validation failed"))
				.andExpect(jsonPath("$.errors['deliveryAddress.city']").value("must not be blank"))
				.andExpect(jsonPath("$.errors.currency").value("must be a 3-letter ISO 4217 code, e.g. EUR"))
				.andExpect(jsonPath("$.errors['items[0].quantity']").value("must be greater than 0"))
				.andExpect(jsonPath("$.errors['items[0].price']").value("must be greater than or equal to 0"));

		verifyNoInteractions(this.orderManager);
	}

	@Test
	void orderWithoutItemsIsRejected() throws Exception {
		String orderWithoutItems = """
				{
				  "buyerId": 4,
				  "paymentOption": "CASH",
				  "deliveryAddress": { "city": "Corellia", "street": "Hangar Street" },
				  "contactNumber": "+385944444444",
				  "currency": "EUR",
				  "items": []
				}
				""";

		this.mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(orderWithoutItems))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.items").value("must contain at least one item"));
	}

	@Test
	void malformedJsonIsRejectedAsProblemDetail() throws Exception {
		this.mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content("{ not json"))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(400));
	}

	@Test
	void missingStatusIsRejected() throws Exception {
		this.mockMvc.perform(patch("/api/orders/1/status").contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.status").value("must not be null"));

		verifyNoInteractions(this.orderManager);
	}

	@Test
	void invalidStatusTransitionIsReportedAsConflict() throws Exception {
		when(this.orderManager.changeStatus(1L, OrderStatus.PREPARING))
				.thenThrow(new InvalidStatusTransitionException(OrderStatus.DONE, OrderStatus.PREPARING));

		this.mockMvc.perform(patch("/api/orders/1/status").contentType(MediaType.APPLICATION_JSON)
						.content("{ \"status\": \"PREPARING\" }"))
				.andExpect(status().isConflict())
				.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Invalid status change"))
				.andExpect(jsonPath("$.detail").value("Order status cannot change from DONE to PREPARING"));
	}

	@Test
	void unknownSortDirectionIsRejectedAsProblemDetail() throws Exception {
		this.mockMvc.perform(get("/api/orders").param("sort", "sideways"))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.errors.sort").value("invalid value 'sideways'"));
		verifyNoInteractions(this.orderManager);
	}

	@Test
	void searchParametersAreBoundToCriteria() throws Exception {
		this.mockMvc.perform(get("/api/orders")
						.param("status", "PREPARING")
						.param("paymentOption", "CASH")
						.param("buyer", "han")
						.param("from", "2026-12-01")
						.param("to", "2026-12-03")
						.param("minTotal", "10")
						.param("maxTotal", "50.5")
						.param("sortBy", "BUYER")
						.param("sort", "ASC"))
				.andExpect(status().isOk());

		verify(this.orderManager).search(new OrderSearchCriteria(Set.of(OrderStatus.PREPARING), Set.of(PaymentOption.CASH), "han",
				LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3), new BigDecimal("10"), new BigDecimal("50.5"),
				OrderSortField.BUYER, Sort.Direction.ASC));
	}

	@Test
	void invalidRangesAreRejectedWithFieldErrors() throws Exception {
		this.mockMvc.perform(get("/api/orders")
						.param("from", "2026-12-05")
						.param("to", "2026-12-01")
						.param("minTotal", "50")
						.param("maxTotal", "10"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.dateRangeValid").value("'from' must not be after 'to'"))
				.andExpect(jsonPath("$.errors.totalRangeValid").value("'minTotal' must not be greater than 'maxTotal'"));
		verifyNoInteractions(this.orderManager);
	}

	@Test
	void malformedDateAndUnknownSortFieldAreRejected() throws Exception {
		this.mockMvc.perform(get("/api/orders").param("from", "03.12.2026").param("sortBy", "PRICE"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.from").value("invalid value '03.12.2026'"))
				.andExpect(jsonPath("$.errors.sortBy").value("invalid value 'PRICE'"));
		verifyNoInteractions(this.orderManager);
	}

	@Test
	void unknownOrderIsReportedAsNotFound() throws Exception {
		when(this.orderManager.getByNr(99L)).thenThrow(new ResourceNotFoundException("Order", 99L));

		this.mockMvc.perform(get("/api/orders/99"))
				.andExpect(status().isNotFound())
				.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Resource not found"))
				.andExpect(jsonPath("$.detail").value("Order 99 not found"));
	}

	@Test
	void unknownBuyerIsReportedAsNotFound() throws Exception {
		when(this.orderManager.create(any())).thenThrow(new ResourceNotFoundException("Buyer", 999L));
		String order = """
				{
				  "buyerId": 999,
				  "paymentOption": "CASH",
				  "deliveryAddress": { "city": "Corellia", "street": "Hangar Street" },
				  "contactNumber": "+385944444444",
				  "currency": "EUR",
				  "items": [ { "name": "Burger", "quantity": 1, "price": 11.50 } ]
				}
				""";

		this.mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(order))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Buyer 999 not found"));
	}
}
