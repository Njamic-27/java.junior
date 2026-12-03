package hr.abysalto.hiring.api.junior.manager;

import java.util.List;

import hr.abysalto.hiring.api.junior.dto.CreateOrderRequest;
import hr.abysalto.hiring.api.junior.dto.OrderResponse;
import org.springframework.data.domain.Sort;

public interface OrderManager {
	OrderResponse create(CreateOrderRequest request);
	List<OrderResponse> getAllSortedByTotal(Sort.Direction direction);
	OrderResponse getByNr(Long orderNr);
}
