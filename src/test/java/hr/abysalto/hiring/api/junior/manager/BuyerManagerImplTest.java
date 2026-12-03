package hr.abysalto.hiring.api.junior.manager;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import hr.abysalto.hiring.api.junior.exception.BuyerHasOrdersException;
import hr.abysalto.hiring.api.junior.exception.ResourceNotFoundException;
import hr.abysalto.hiring.api.junior.model.Buyer;
import hr.abysalto.hiring.api.junior.repository.BuyerRepository;
import hr.abysalto.hiring.api.junior.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BuyerManagerImplTest {

	@Mock
	private BuyerRepository buyerRepository;
	@Mock
	private OrderRepository orderRepository;
	@InjectMocks
	private BuyerManagerImpl buyerManager;

	@Test
	void getByIdReturnsExistingBuyer() {
		Buyer buyer = new Buyer();
		buyer.setBuyerId(1L);
		when(this.buyerRepository.findById(1L)).thenReturn(Optional.of(buyer));

		assertThat(this.buyerManager.getById(1L)).isSameAs(buyer);
	}

	@Test
	void getByIdFailsForUnknownBuyer() {
		when(this.buyerRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> this.buyerManager.getById(99L))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessage("Buyer 99 not found");
	}

	@Test
	void deleteRemovesBuyerWithoutOrders() {
		when(this.orderRepository.existsByBuyerId(3L)).thenReturn(false);

		this.buyerManager.deleteById(3L);

		verify(this.buyerRepository).deleteById(3L);
	}

	@Test
	void deleteRefusesBuyerWithOrders() {
		when(this.orderRepository.existsByBuyerId(1L)).thenReturn(true);

		assertThatThrownBy(() -> this.buyerManager.deleteById(1L))
				.isInstanceOf(BuyerHasOrdersException.class)
				.hasMessage("Buyer 1 has orders and cannot be deleted");
		verify(this.buyerRepository, never()).deleteById(1L);
	}
}
