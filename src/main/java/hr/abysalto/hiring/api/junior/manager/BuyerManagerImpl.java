package hr.abysalto.hiring.api.junior.manager;

import hr.abysalto.hiring.api.junior.exception.BuyerHasOrdersException;
import hr.abysalto.hiring.api.junior.exception.ResourceNotFoundException;
import hr.abysalto.hiring.api.junior.model.Buyer;
import hr.abysalto.hiring.api.junior.repository.BuyerRepository;
import hr.abysalto.hiring.api.junior.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BuyerManagerImpl implements BuyerManager {
	private final BuyerRepository buyerRepository;
	private final OrderRepository orderRepository;

	@Override
	public Iterable<Buyer> getAllBuyers() {
		return this.buyerRepository.findAll();
	}

	@Override
	public void save(Buyer buyer) {
		this.buyerRepository.save(buyer);
	}

	@Override
	public Buyer getById(Long id) {
		return this.buyerRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Buyer", id));
	}

	@Override
	public void deleteById(Long id) {
		if (this.orderRepository.existsByBuyerId(id)) {
			throw new BuyerHasOrdersException(id);
		}
		this.buyerRepository.deleteById(id);
	}
}
