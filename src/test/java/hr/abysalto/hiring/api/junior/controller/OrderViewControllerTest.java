package hr.abysalto.hiring.api.junior.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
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
import hr.abysalto.hiring.api.junior.dto.OrderSearchCriteria;
import hr.abysalto.hiring.api.junior.exception.InvalidStatusTransitionException;
import hr.abysalto.hiring.api.junior.exception.ResourceNotFoundException;
import hr.abysalto.hiring.api.junior.manager.BuyerManager;
import hr.abysalto.hiring.api.junior.manager.OrderManager;
import hr.abysalto.hiring.api.junior.model.Buyer;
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

	@MockitoBean
	private BuyerManager buyerManager;

	@Test
	void listShowsOrdersSortedByTotalDescendingByDefault() throws Exception {
		when(this.orderManager.search(criteria(null, Sort.Direction.DESC))).thenReturn(List.of(order(3L, OrderStatus.PREPARING)));

		this.mockMvc.perform(get("/orders"))
				.andExpect(status().isOk())
				.andExpect(view().name("order/index"))
				.andExpect(model().attribute("sort", Sort.Direction.DESC))
				.andExpect(content().string(containsString("Leia Organa")))
				.andExpect(content().string(containsString("53.60 EUR")))
				.andExpect(content().string(containsString("02.12.2026 19:45")))
				.andExpect(content().string(containsString(">Preparing</span>")))
				.andExpect(content().string(containsString("<td>Card on delivery</td>")))
				.andExpect(content().string(not(containsString("CARD_ON_DELIVERY</td>"))))
				.andExpect(content().string(containsString("/orders?sort=ASC")));
	}

	@Test
	void listCanBeSortedAscending() throws Exception {
		when(this.orderManager.search(criteria(null, Sort.Direction.ASC))).thenReturn(List.of());

		this.mockMvc.perform(get("/orders").param("sort", "ASC"))
				.andExpect(status().isOk())
				.andExpect(model().attribute("sort", Sort.Direction.ASC))
				.andExpect(content().string(containsString("No orders found.")))
				.andExpect(content().string(containsString("/orders?sort=DESC")));
	}

	@Test
	void listCanBeFilteredByStatusKeepingItWhenSorting() throws Exception {
		when(this.orderManager.search(criteria(OrderStatus.PREPARING, Sort.Direction.DESC)))
				.thenReturn(List.of(order(3L, OrderStatus.PREPARING)));

		this.mockMvc.perform(get("/orders").param("status", "PREPARING"))
				.andExpect(status().isOk())
				.andExpect(model().attribute("status", OrderStatus.PREPARING))
				.andExpect(content().string(containsString("<option value=\"PREPARING\" selected=\"selected\">")))
				.andExpect(content().string(containsString("/orders?sort=ASC&amp;status=PREPARING")));
	}

	@Test
	void emptyStatusFilterShowsAllOrders() throws Exception {
		when(this.orderManager.search(criteria(null, Sort.Direction.DESC))).thenReturn(List.of(order(3L, OrderStatus.DONE)));

		this.mockMvc.perform(get("/orders").param("status", "").param("sort", "DESC"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Leia Organa")));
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
				.andExpect(content().string(containsString("Move to Preparing")));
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
				.andExpect(flash().attribute("message", "Order status changed to Preparing"));
	}

	@Test
	void invalidStatusChangeRedirectsToDetailsWithError() throws Exception {
		when(this.orderManager.changeStatus(1L, OrderStatus.PREPARING))
				.thenThrow(new InvalidStatusTransitionException(OrderStatus.DONE, OrderStatus.PREPARING));

		this.mockMvc.perform(post("/orders/1/status").param("status", "PREPARING"))
				.andExpect(redirectedUrl("/orders/1"))
				.andExpect(flash().attribute("error", "Order status cannot change from Done to Preparing"));
	}

	@Test
	void newOrderPageShowsBuyersAndEmptyItemRows() throws Exception {
		when(this.buyerManager.getAllBuyers()).thenReturn(List.of(buyer()));

		this.mockMvc.perform(get("/orders/new"))
				.andExpect(status().isOk())
				.andExpect(view().name("order/new"))
				.andExpect(content().string(containsString("Leia Organa")))
				.andExpect(content().string(containsString("<option value=\"CARD_ON_DELIVERY\">Card on delivery</option>")))
				.andExpect(content().string(containsString("items[4].price")));
	}

	@Test
	void invalidNewOrderIsShownAgainWithErrors() throws Exception {
		when(this.buyerManager.getAllBuyers()).thenReturn(List.of(buyer()));

		this.mockMvc.perform(post("/orders")
						.param("buyerId", "5")
						.param("city", "Alderaan")
						.param("currency", "EUR"))
				.andExpect(status().isOk())
				.andExpect(view().name("order/new"))
				.andExpect(model().attribute("errors", hasItem("items: must not be empty")))
				.andExpect(model().attribute("errors", hasItem("paymentOption: must not be null")))
				.andExpect(content().string(containsString("deliveryAddress.street: must not be blank")));

		verifyNoInteractions(this.orderManager);
	}

	@Test
	void validNewOrderIsCreatedAndShown() throws Exception {
		when(this.orderManager.create(any())).thenReturn(order(5L, OrderStatus.WAITING_FOR_CONFIRMATION));

		this.mockMvc.perform(post("/orders")
						.param("buyerId", "5")
						.param("paymentOption", "CASH")
						.param("city", "Alderaan")
						.param("street", "Palace Avenue")
						.param("contactNumber", "+385933333333")
						.param("currency", "EUR")
						.param("items[0].name", "Tiramisu")
						.param("items[0].quantity", "2")
						.param("items[0].price", "4.50"))
				.andExpect(redirectedUrl("/orders/5"));
	}

	private static Buyer buyer() {
		Buyer buyer = new Buyer();
		buyer.setBuyerId(5L);
		buyer.setFirstName("Leia");
		buyer.setLastName("Organa");
		return buyer;
	}

	private static OrderSearchCriteria criteria(OrderStatus status, Sort.Direction direction) {
		return new OrderSearchCriteria(status, null, null, null, null, null, null, null, direction);
	}

	static OrderResponse order(Long orderNr, OrderStatus status) {
		return new OrderResponse(orderNr, "Leia Organa", status, LocalDateTime.of(2026, 12, 2, 19, 45),
				PaymentOption.CARD_ON_DELIVERY, new AddressResponse("Alderaan", "Palace Avenue", "1"), "+385933333333",
				"Ring the bell twice.",
				List.of(new OrderItemResponse("Grilled salmon", 2, new BigDecimal("16.90"), new BigDecimal("33.80")),
						new OrderItemResponse("Caesar salad", 2, new BigDecimal("7.80"), new BigDecimal("15.60")),
						new OrderItemResponse("Mineral water", 2, new BigDecimal("2.10"), new BigDecimal("4.20"))),
				6, new BigDecimal("53.60"), "EUR");
	}
}
