package hr.abysalto.hiring.api.junior.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import hr.abysalto.hiring.api.junior.configuration.SecurityConfig;
import hr.abysalto.hiring.api.junior.dto.AddressResponse;
import hr.abysalto.hiring.api.junior.dto.OrderItemResponse;
import hr.abysalto.hiring.api.junior.dto.OrderResponse;
import hr.abysalto.hiring.api.junior.dto.OrderSearchCriteria;
import hr.abysalto.hiring.api.junior.dto.OrderSortField;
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
		when(this.orderManager.search(OrderSearchCriteria.all())).thenReturn(List.of(order(3L, OrderStatus.PREPARING)));

		this.mockMvc.perform(get("/orders"))
				.andExpect(status().isOk())
				.andExpect(view().name("order/index"))
				.andExpect(model().attribute("criteria", OrderSearchCriteria.all()))
				.andExpect(content().string(containsString("Leia Organa")))
				.andExpect(content().string(containsString("53.60 EUR")))
				.andExpect(content().string(containsString("02.12.2026 19:45")))
				.andExpect(content().string(containsString(">Preparing</span>")))
				.andExpect(content().string(containsString("<span>Card on delivery</span>")))
				.andExpect(content().string(not(containsString("CARD_ON_DELIVERY</"))))
				.andExpect(content().string(containsString("data-href=\"/orders/3\"")))
				.andExpect(content().string(containsString("1 order</p>")));
	}

	@Test
	void everyColumnHeaderSortsAndTheActiveOneReversesTheDirection() throws Exception {
		when(this.orderManager.search(OrderSearchCriteria.all())).thenReturn(List.of(order(3L, OrderStatus.PREPARING)));

		this.mockMvc.perform(get("/orders"))
				.andExpect(content().string(containsString("href=\"/orders?sortBy=NUMBER&amp;sort=DESC\"")))
				.andExpect(content().string(containsString("href=\"/orders?sortBy=BUYER&amp;sort=ASC\"")))
				.andExpect(content().string(containsString("href=\"/orders?sortBy=TIME&amp;sort=DESC\"")))
				.andExpect(content().string(containsString("href=\"/orders?sortBy=STATUS&amp;sort=ASC\"")))
				.andExpect(content().string(containsString("href=\"/orders?sortBy=PAYMENT&amp;sort=ASC\"")))
				.andExpect(content().string(containsString("href=\"/orders?sortBy=ITEMS&amp;sort=DESC\"")))
				.andExpect(content().string(containsString("href=\"/orders?sortBy=TOTAL&amp;sort=ASC\"")))
				.andExpect(content().string(containsString("aria-sort=\"descending\"")));
	}

	@Test
	void listCanBeSortedByAnyColumn() throws Exception {
		OrderSearchCriteria byBuyer = new OrderSearchCriteria(null, null, null, null, null, null, null,
				OrderSortField.BUYER, Sort.Direction.ASC);
		when(this.orderManager.search(byBuyer)).thenReturn(List.of());

		this.mockMvc.perform(get("/orders").param("sortBy", "BUYER").param("sort", "ASC"))
				.andExpect(status().isOk())
				.andExpect(model().attribute("criteria", byBuyer))
				.andExpect(content().string(containsString("No orders found")))
				.andExpect(content().string(containsString("Create the first order")))
				.andExpect(content().string(containsString("href=\"/orders?sortBy=BUYER&amp;sort=DESC\"")));
	}

	@Test
	void filtersAreKeptWhenSortingAndCanBeCleared() throws Exception {
		OrderSearchCriteria filtered = new OrderSearchCriteria(Set.of(OrderStatus.PREPARING, OrderStatus.DONE),
				Set.of(PaymentOption.CASH), "han",
				LocalDate.of(2026, 12, 1), null, new BigDecimal("10"), null, null, null);
		when(this.orderManager.search(filtered)).thenReturn(List.of(order(3L, OrderStatus.PREPARING)));

		this.mockMvc.perform(get("/orders")
						.param("status", "PREPARING", "DONE")
						.param("paymentOption", "CASH")
						.param("buyer", "han")
						.param("from", "2026-12-01")
						.param("minTotal", "10"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("value=\"PREPARING\" checked=\"checked\"")))
				.andExpect(content().string(containsString("value=\"DONE\" checked=\"checked\"")))
				.andExpect(content().string(containsString("value=\"WAITING_FOR_CONFIRMATION\">")))
				.andExpect(content().string(containsString("value=\"CASH\" checked=\"checked\"")))
				.andExpect(content().string(containsString("value=\"han\"")))
				.andExpect(content().string(containsString("value=\"2026-12-01\"")))
				.andExpect(content().string(containsString(
						"/orders?status=PREPARING&amp;status=DONE&amp;paymentOption=CASH&amp;buyer=han&amp;from=2026-12-01&amp;minTotal=10&amp;sortBy=BUYER&amp;sort=ASC")))
				.andExpect(content().string(containsString("href=\"/orders?sortBy=TOTAL&amp;sort=DESC\"")))
				.andExpect(content().string(containsString("<span class=\"filter-count\">5</span>")));
	}

	@Test
	void invalidFilterRangesAreHighlightedAndNothingIsSearched() throws Exception {
		this.mockMvc.perform(get("/orders")
						.param("from", "2026-12-05")
						.param("to", "2026-12-01")
						.param("minTotal", "50")
						.param("maxTotal", "10"))
				.andExpect(status().isOk())
				.andExpect(model().attribute("filterErrors", java.util.Map.of(
						"to", "Pick a date on or after the start date",
						"maxTotal", "Enter an amount at least as high as the lowest total")))
				.andExpect(content().string(containsString("Fix the highlighted filters to see orders.")))
				.andExpect(content().string(containsString("form-control is-invalid")));
		verifyNoInteractions(this.orderManager);
	}

	@Test
	void unreadableFilterValueIsReportedInsteadOfFailing() throws Exception {
		this.mockMvc.perform(get("/orders").param("minTotal", "abc"))
				.andExpect(status().isOk())
				.andExpect(model().attribute("filterErrors", java.util.Map.of("minTotal", "Enter a valid value")));
		verifyNoInteractions(this.orderManager);
	}

	@Test
	void emptyStatusFilterShowsAllOrders() throws Exception {
		when(this.orderManager.search(OrderSearchCriteria.all())).thenReturn(List.of(order(3L, OrderStatus.DONE)));

		this.mockMvc.perform(get("/orders").param("status", "").param("buyer", " ").param("sort", "DESC"))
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
	void newOrderPageShowsBuyersAndOneEmptyItemRow() throws Exception {
		when(this.buyerManager.getAllBuyers()).thenReturn(List.of(buyer()));

		this.mockMvc.perform(get("/orders/new"))
				.andExpect(status().isOk())
				.andExpect(view().name("order/new"))
				.andExpect(content().string(containsString("Leia Organa")))
				.andExpect(content().string(containsString("<option value=\"CARD_ON_DELIVERY\">Card on delivery</option>")))
				.andExpect(content().string(containsString("name=\"items[0].price\"")))
				.andExpect(content().string(not(containsString("name=\"items[1].price\""))))
				.andExpect(content().string(containsString("id=\"item-row-template\"")))
				.andExpect(content().string(containsString("data-add-item")));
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
				.andExpect(model().attributeHasFieldErrors("orderForm", "items", "paymentOption", "street", "contactNumber"))
				.andExpect(content().string(containsString("Check the highlighted fields.")))
				.andExpect(content().string(containsString("id=\"street\" type=\"text\" class=\"form-control is-invalid\"")))
				.andExpect(content().string(containsString("<div class=\"invalid-feedback\">must not be blank</div>")))
				.andExpect(content().string(containsString("must contain at least one item")))
				.andExpect(content().string(not(containsString("id=\"city\" type=\"text\" class=\"form-control is-invalid\""))));

		verifyNoInteractions(this.orderManager);
	}

	@Test
	void invalidOrderKeepsTheItemRowsThatWereSent() throws Exception {
		when(this.buyerManager.getAllBuyers()).thenReturn(List.of(buyer()));

		this.mockMvc.perform(post("/orders")
						.param("items[0].name", "Tiramisu")
						.param("items[1].name", "Lemonade")
						.param("items[2].name", "Burger"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("name=\"items[2].name\" value=\"Burger\"")));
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
