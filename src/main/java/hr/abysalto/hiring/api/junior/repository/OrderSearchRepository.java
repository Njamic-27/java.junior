package hr.abysalto.hiring.api.junior.repository;

import java.util.List;

import hr.abysalto.hiring.api.junior.dto.OrderSearchCriteria;

/**
 * Custom part of {@link OrderRepository}: filtering and sorting that derived queries cannot express,
 * such as sorting by the buyer's name or by the number of items.
 */
public interface OrderSearchRepository {

	/**
	 * Numbers of the orders matching the criteria, in the requested order.
	 */
	List<Long> searchOrderNrs(OrderSearchCriteria criteria);
}
