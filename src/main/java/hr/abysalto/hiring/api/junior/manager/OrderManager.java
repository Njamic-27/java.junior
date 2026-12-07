package hr.abysalto.hiring.api.junior.manager;

import java.util.List;

import hr.abysalto.hiring.api.junior.dto.CreateOrderRequest;
import hr.abysalto.hiring.api.junior.dto.OrderResponse;
import hr.abysalto.hiring.api.junior.dto.OrderSearchCriteria;
import hr.abysalto.hiring.api.junior.model.OrderStatus;

public interface OrderManager {
	OrderResponse create(CreateOrderRequest request);
	/**
	 * Orders matching the criteria, in the requested order.
	 */
	List<OrderResponse> search(OrderSearchCriteria criteria);
	OrderResponse getByNr(Long orderNr);
	OrderResponse changeStatus(Long orderNr, OrderStatus status);
}
