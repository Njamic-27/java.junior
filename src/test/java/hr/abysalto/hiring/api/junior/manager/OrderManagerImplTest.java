package hr.abysalto.hiring.api.junior.manager;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import hr.abysalto.hiring.api.junior.dto.AddressRequest;
import hr.abysalto.hiring.api.junior.dto.CreateOrderRequest;
import hr.abysalto.hiring.api.junior.dto.OrderItemRequest;
import hr.abysalto.hiring.api.junior.dto.OrderResponse;
import hr.abysalto.hiring.api.junior.dto.OrderSearchCriteria;
import hr.abysalto.hiring.api.junior.exception.InvalidStatusTransitionException;
import hr.abysalto.hiring.api.junior.exception.ResourceNotFoundException;
import hr.abysalto.hiring.api.junior.model.Buyer;
import hr.abysalto.hiring.api.junior.model.BuyerAddress;
import hr.abysalto.hiring.api.junior.model.Order;
import hr.abysalto.hiring.api.junior.model.OrderItem;
import hr.abysalto.hiring.api.junior.model.OrderStatus;
import hr.abysalto.hiring.api.junior.model.PaymentOption;
import hr.abysalto.hiring.api.junior.repository.BuyerAddressRepository;
import hr.abysalto.hiring.api.junior.repository.BuyerRepository;
import hr.abysalto.hiring.api.junior.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderManagerImplTest {

	@Mock
	private OrderRepository orderRepository;
	@Mock
	private BuyerRepository buyerRepository;
	@Mock
	private BuyerAddressRepository buyerAddressRepository;
	@InjectMocks
	private OrderManagerImpl orderManager;

	@Test
	void createSavesDeliveryAddressAndNewOrder() {
		when(this.buyerRepository.findById(5L)).thenReturn(Optional.of(buyer(5L, "Leia", "Organa")));
		when(this.buyerAddressRepository.save(any())).thenAnswer(invocation -> {
			BuyerAddress address = invocation.getArgument(0);
			address.setBuyerAddressId(9L);
			return address;
		});
		when(this.orderRepository.save(any())).thenAnswer(invocation -> {
			Order order = invocation.getArgument(0);
			order.setOrderNr(42L);
			return order;
		});

		OrderResponse response = this.orderManager.create(createRequest(5L));

		assertThat(response.orderNr()).isEqualTo(42L);
		assertThat(response.buyerName()).isEqualTo("Leia Organa");
		assertThat(response.status()).isEqualTo(OrderStatus.WAITING_FOR_CONFIRMATION);
		assertThat(response.orderTime()).isNotNull();
		assertThat(response.deliveryAddress().city()).isEqualTo("Alderaan");
		assertThat(response.totalPrice()).isEqualByComparingTo("30.40");
		verify(this.orderRepository).save(any());
	}

	@Test
	void createFailsForUnknownBuyerWithoutSavingAnything() {
		when(this.buyerRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> this.orderManager.create(createRequest(99L)))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessage("Buyer 99 not found");
		verify(this.buyerAddressRepository, never()).save(any());
		verify(this.orderRepository, never()).save(any());
	}

	@Test
	void searchKeepsTheOrderOfTheSearchQuery() {
		OrderSearchCriteria criteria = OrderSearchCriteria.all();
		when(this.orderRepository.searchOrderNrs(criteria)).thenReturn(List.of(2L, 1L));
		when(this.orderRepository.findAllById(List.of(2L, 1L))).thenReturn(List.of(order(1L, 1L, 1L), order(2L, 2L, 2L)));
		when(this.buyerRepository.findAllById(Set.of(1L, 2L)))
				.thenReturn(List.of(buyer(1L, "Jabba", "Hutt"), buyer(2L, "Anakin", "Skywalker")));
		when(this.buyerAddressRepository.findAllById(Set.of(1L, 2L)))
				.thenReturn(List.of(address(1L, "Mos Eisley"), address(2L, "Coruscant")));

		List<OrderResponse> responses = this.orderManager.search(criteria);

		assertThat(responses).extracting(OrderResponse::orderNr).containsExactly(2L, 1L);
		assertThat(responses).extracting(OrderResponse::buyerName).containsExactly("Anakin Skywalker", "Jabba Hutt");
		assertThat(responses).extracting(response -> response.deliveryAddress().city())
				.containsExactly("Coruscant", "Mos Eisley");
	}

	@Test
	void searchWithoutMatchesLoadsNothingElse() {
		OrderSearchCriteria criteria = new OrderSearchCriteria(Set.of(OrderStatus.DONE), null, null, null, null, null, null, null, null);
		when(this.orderRepository.searchOrderNrs(criteria)).thenReturn(List.of());

		assertThat(this.orderManager.search(criteria)).isEmpty();
		verify(this.orderRepository, never()).findAllById(any());
		verify(this.buyerRepository, never()).findAllById(any());
	}

	@Test
	void getByNrFailsForUnknownOrder() {
		when(this.orderRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> this.orderManager.getByNr(99L))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessage("Order 99 not found");
	}

	@Test
	void changeStatusSavesOrderWithNewStatus() {
		when(this.orderRepository.findById(1L)).thenReturn(Optional.of(order(1L, 1L, 1L)));
		when(this.orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
		when(this.buyerRepository.findAllById(Set.of(1L))).thenReturn(List.of(buyer(1L, "Jabba", "Hutt")));
		when(this.buyerAddressRepository.findAllById(Set.of(1L))).thenReturn(List.of(address(1L, "Mos Eisley")));

		OrderResponse response = this.orderManager.changeStatus(1L, OrderStatus.PREPARING);

		assertThat(response.status()).isEqualTo(OrderStatus.PREPARING);
		verify(this.orderRepository).save(any());
	}

	@Test
	void changeStatusDoesNotSaveInvalidTransition() {
		when(this.orderRepository.findById(1L)).thenReturn(Optional.of(order(1L, 1L, 1L)));

		assertThatThrownBy(() -> this.orderManager.changeStatus(1L, OrderStatus.DONE))
				.isInstanceOf(InvalidStatusTransitionException.class);
		verify(this.orderRepository, never()).save(any());
	}

	@Test
	void changeStatusFailsForUnknownOrder() {
		when(this.orderRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> this.orderManager.changeStatus(99L, OrderStatus.DONE))
				.isInstanceOf(ResourceNotFoundException.class);
		verify(this.orderRepository, never()).save(any());
	}

	private static CreateOrderRequest createRequest(Long buyerId) {
		return new CreateOrderRequest(buyerId, PaymentOption.CARD_ON_DELIVERY,
				new AddressRequest("Alderaan", "Palace Avenue", "1"), "+385933333333", null, "EUR",
				List.of(new OrderItemRequest("Caesar salad", 2, new BigDecimal("7.80")),
						new OrderItemRequest("Tiramisu", 2, new BigDecimal("4.50")),
						new OrderItemRequest("Mineral water", 2, new BigDecimal("2.90"))));
	}

	private static Order order(Long orderNr, Long buyerId, Long addressId) {
		Order order = new Order();
		order.setOrderNr(orderNr);
		order.setBuyerId(buyerId);
		order.setDeliveryAddressId(addressId);
		order.addItem(new OrderItem("Burger", 1, new BigDecimal("11.50")));
		return order;
	}

	private static Buyer buyer(Long id, String firstName, String lastName) {
		Buyer buyer = new Buyer();
		buyer.setBuyerId(id);
		buyer.setFirstName(firstName);
		buyer.setLastName(lastName);
		return buyer;
	}

	private static BuyerAddress address(Long id, String city) {
		BuyerAddress address = new BuyerAddress();
		address.setBuyerAddressId(id);
		address.setCity(city);
		return address;
	}
}
