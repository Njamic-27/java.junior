package hr.abysalto.hiring.api.junior.manager;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;

import hr.abysalto.hiring.api.junior.exception.ResourceNotFoundException;
import hr.abysalto.hiring.api.junior.model.Buyer;
import hr.abysalto.hiring.api.junior.repository.BuyerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BuyerManagerImplTest {

	@Mock
	private BuyerRepository buyerRepository;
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
}
