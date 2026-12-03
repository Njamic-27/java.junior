package hr.abysalto.hiring.api.junior.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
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
