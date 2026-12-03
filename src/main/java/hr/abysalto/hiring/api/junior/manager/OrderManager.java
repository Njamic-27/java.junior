package hr.abysalto.hiring.api.junior.manager;

import java.util.List;

import hr.abysalto.hiring.api.junior.dto.CreateOrderRequest;
import hr.abysalto.hiring.api.junior.dto.OrderResponse;
import hr.abysalto.hiring.api.junior.model.OrderStatus;
import org.springframework.data.domain.Sort;

public interface OrderManager {
	OrderResponse create(CreateOrderRequest request);
	/**
	 * Orders sorted by total amount, only those with the given status or all of them when status is null.
	 */
	List<OrderResponse> getOrders(OrderStatus status, Sort.Direction direction);
	OrderResponse getByNr(Long orderNr);
	OrderResponse changeStatus(Long orderNr, OrderStatus status);
}
