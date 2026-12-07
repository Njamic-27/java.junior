package hr.abysalto.hiring.api.junior.repository;

import java.util.List;

import hr.abysalto.hiring.api.junior.model.Order;
import hr.abysalto.hiring.api.junior.model.OrderStatus;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.ListPagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends ListCrudRepository<Order, Long>, ListPagingAndSortingRepository<Order, Long>,
		OrderSearchRepository {

	List<Order> findByOrderStatus(OrderStatus orderStatus, Sort sort);

	boolean existsByBuyerId(Long buyerId);
}
