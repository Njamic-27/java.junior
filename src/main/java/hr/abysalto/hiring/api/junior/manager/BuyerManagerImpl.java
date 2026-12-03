package hr.abysalto.hiring.api.junior.manager;

import hr.abysalto.hiring.api.junior.exception.ResourceNotFoundException;
import hr.abysalto.hiring.api.junior.model.Buyer;
import hr.abysalto.hiring.api.junior.repository.BuyerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BuyerManagerImpl implements BuyerManager {
	private final BuyerRepository buyerRepository;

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
		this.buyerRepository.deleteById(id);
	}
}
