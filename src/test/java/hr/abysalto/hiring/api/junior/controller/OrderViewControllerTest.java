package hr.abysalto.hiring.api.junior.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import hr.abysalto.hiring.api.junior.configuration.SecurityConfig;
import hr.abysalto.hiring.api.junior.dto.AddressResponse;
import hr.abysalto.hiring.api.junior.dto.OrderItemResponse;
import hr.abysalto.hiring.api.junior.dto.OrderResponse;
import hr.abysalto.hiring.api.junior.exception.InvalidStatusTransitionException;
import hr.abysalto.hiring.api.junior.exception.ResourceNotFoundException;
import hr.abysalto.hiring.api.junior.manager.OrderManager;
import hr.abysalto.hiring.api.junior.model.OrderStatus;
import hr.abysalto.hiring.api.junior.model.PaymentOption;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Sort;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrderViewController.class)
@Import(SecurityConfig.class)
@WithMockUser
class OrderViewControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OrderManager orderManager;

	@Test
	void listShowsOrdersSortedByTotalDescendingByDefault() throws Exception {
		when(this.orderManager.getAllSortedByTotal(Sort.Direction.DESC)).thenReturn(List.of(order(3L, OrderStatus.PREPARING)));

		this.mockMvc.perform(get("/orders"))
				.andExpect(status().isOk())
				.andExpect(view().name("order/index"))
				.andExpect(model().attribute("sort", Sort.Direction.DESC))
				.andExpect(content().string(containsString("Leia Organa")))
				.andExpect(content().string(containsString("53.60 EUR")))
				.andExpect(content().string(containsString("02.12.2026 19:45")))
				.andExpect(content().string(containsString("/orders?sort=ASC")));
	}

	@Test
	void listCanBeSortedAscending() throws Exception {
		when(this.orderManager.getAllSortedByTotal(Sort.Direction.ASC)).thenReturn(List.of());

		this.mockMvc.perform(get("/orders").param("sort", "ASC"))
				.andExpect(status().isOk())
				.andExpect(model().attribute("sort", Sort.Direction.ASC))
				.andExpect(content().string(containsString("No orders yet.")))
				.andExpect(content().string(containsString("/orders?sort=DESC")));
	}

	@Test
	void detailsShowOrderItemsTotalAndNextStatus() throws Exception {
		when(this.orderManager.getByNr(3L)).thenReturn(order(3L, OrderStatus.WAITING_FOR_CONFIRMATION));

		this.mockMvc.perform(get("/orders/3"))
				.andExpect(status().isOk())
				.andExpect(view().name("order/details"))
				.andExpect(model().attribute("nextStatuses", List.of(OrderStatus.PREPARING)))
				.andExpect(content().string(containsString("Grilled salmon")))
				.andExpect(content().string(containsString("33.80 EUR")))
				.andExpect(content().string(containsString("Palace Avenue 1, Alderaan")))
				.andExpect(content().string(containsString("Move to PREPARING")));
	}

	@Test
	void detailsOfFinishedOrderOfferNoStatusChange() throws Exception {
		when(this.orderManager.getByNr(1L)).thenReturn(order(1L, OrderStatus.DONE));

		this.mockMvc.perform(get("/orders/1"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("This order is finished.")));
	}

	@Test
	void detailsOfUnknownOrderReturnNotFound() throws Exception {
		when(this.orderManager.getByNr(99L)).thenThrow(new ResourceNotFoundException("Order", 99L));

		this.mockMvc.perform(get("/orders/99"))
				.andExpect(status().isNotFound());
	}

	@Test
	void changeStatusRedirectsToDetailsWithMessage() throws Exception {
		this.mockMvc.perform(post("/orders/3/status").param("status", "PREPARING"))
				.andExpect(redirectedUrl("/orders/3"))
				.andExpect(flash().attribute("message", "Order status changed to PREPARING"));
	}

	@Test
	void invalidStatusChangeRedirectsToDetailsWithError() throws Exception {
		when(this.orderManager.changeStatus(1L, OrderStatus.PREPARING))
				.thenThrow(new InvalidStatusTransitionException(OrderStatus.DONE, OrderStatus.PREPARING));

		this.mockMvc.perform(post("/orders/1/status").param("status", "PREPARING"))
				.andExpect(redirectedUrl("/orders/1"))
				.andExpect(flash().attribute("error", "Order status cannot change from DONE to PREPARING"));
	}

	static OrderResponse order(Long orderNr, OrderStatus status) {
		return new OrderResponse(orderNr, "Leia Organa", status, LocalDateTime.of(2026, 12, 2, 19, 45),
				PaymentOption.CARD_ON_DELIVERY, new AddressResponse("Alderaan", "Palace Avenue", "1"), "+385933333333",
				"Ring the bell twice.",
				List.of(new OrderItemResponse("Grilled salmon", 2, new BigDecimal("16.90"), new BigDecimal("33.80")),
						new OrderItemResponse("Caesar salad", 2, new BigDecimal("7.80"), new BigDecimal("15.60")),
						new OrderItemResponse("Mineral water", 2, new BigDecimal("2.10"), new BigDecimal("4.20"))),
				new BigDecimal("53.60"), "EUR");
	}
}
