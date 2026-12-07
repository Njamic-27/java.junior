package hr.abysalto.hiring.api.junior.manager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import hr.abysalto.hiring.api.junior.dto.CreateOrderRequest;
import hr.abysalto.hiring.api.junior.dto.OrderResponse;
import hr.abysalto.hiring.api.junior.dto.OrderSearchCriteria;
import hr.abysalto.hiring.api.junior.exception.ResourceNotFoundException;
import hr.abysalto.hiring.api.junior.model.Buyer;
import hr.abysalto.hiring.api.junior.model.BuyerAddress;
import hr.abysalto.hiring.api.junior.model.Order;
import hr.abysalto.hiring.api.junior.model.OrderStatus;
import hr.abysalto.hiring.api.junior.repository.BuyerAddressRepository;
import hr.abysalto.hiring.api.junior.repository.BuyerRepository;
import hr.abysalto.hiring.api.junior.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderManagerImpl implements OrderManager {
	private final OrderRepository orderRepository;
	private final BuyerRepository buyerRepository;
	private final BuyerAddressRepository buyerAddressRepository;

	@Override
	@Transactional
	public OrderResponse create(CreateOrderRequest request) {
		Buyer buyer = this.buyerRepository.findById(request.buyerId())
				.orElseThrow(() -> new ResourceNotFoundException("Buyer", request.buyerId()));
		BuyerAddress deliveryAddress = this.buyerAddressRepository.save(request.deliveryAddress().toBuyerAddress());

		Order order = request.toOrder(deliveryAddress.getBuyerAddressId());
		order.setOrderTime(LocalDateTime.now());

		return OrderResponse.from(this.orderRepository.save(order), buyer, deliveryAddress);
	}

	@Override
	public List<OrderResponse> search(OrderSearchCriteria criteria) {
		List<Long> orderNrs = this.orderRepository.searchOrderNrs(criteria);
		if (orderNrs.isEmpty()) {
			return List.of();
		}
		Map<Long, Order> orders = byId(this.orderRepository.findAllById(orderNrs), Order::getOrderNr);
		return toResponses(orderNrs.stream().map(orders::get).toList());
	}

	@Override
	public OrderResponse getByNr(Long orderNr) {
		return toResponse(findOrder(orderNr));
	}

	@Override
	@Transactional
	public OrderResponse changeStatus(Long orderNr, OrderStatus status) {
		Order order = findOrder(orderNr);
		order.changeStatus(status);
		return toResponse(this.orderRepository.save(order));
	}

	private Order findOrder(Long orderNr) {
		return this.orderRepository.findById(orderNr)
				.orElseThrow(() -> new ResourceNotFoundException("Order", orderNr));
	}

	private OrderResponse toResponse(Order order) {
		return toResponses(List.of(order)).get(0);
	}

	/**
	 * Loads the buyers and delivery addresses of all orders with one query each, instead of one per order.
	 */
	private List<OrderResponse> toResponses(List<Order> orders) {
		Map<Long, Buyer> buyers = byId(
				this.buyerRepository.findAllById(ids(orders, Order::getBuyerId)), Buyer::getBuyerId);
		Map<Long, BuyerAddress> addresses = byId(
				this.buyerAddressRepository.findAllById(ids(orders, Order::getDeliveryAddressId)), BuyerAddress::getBuyerAddressId);

		return orders.stream()
				.map(order -> OrderResponse.from(order, buyers.get(order.getBuyerId()), addresses.get(order.getDeliveryAddressId())))
				.toList();
	}

	private static Set<Long> ids(List<Order> orders, Function<Order, Long> idOf) {
		return orders.stream().map(idOf).collect(Collectors.toSet());
	}

	private static <T> Map<Long, T> byId(Iterable<T> entities, Function<T, Long> idOf) {
		return Streamable.of(entities).stream().collect(Collectors.toMap(idOf, Function.identity()));
	}
}
