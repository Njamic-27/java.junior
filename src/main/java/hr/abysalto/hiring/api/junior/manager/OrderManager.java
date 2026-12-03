package hr.abysalto.hiring.api.junior.manager;

import java.util.List;

import hr.abysalto.hiring.api.junior.dto.CreateOrderRequest;
import hr.abysalto.hiring.api.junior.dto.OrderResponse;

public interface OrderManager {
	OrderResponse create(CreateOrderRequest request);
	List<OrderResponse> getAll();
	OrderResponse getByNr(Long orderNr);
}
