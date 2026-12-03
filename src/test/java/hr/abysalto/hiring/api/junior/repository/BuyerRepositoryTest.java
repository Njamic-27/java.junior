package hr.abysalto.hiring.api.junior.repository;

import static org.assertj.core.api.Assertions.assertThat;

import hr.abysalto.hiring.api.junior.model.Buyer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;

@DataJdbcTest
class BuyerRepositoryTest {

	@Autowired
	private BuyerRepository buyerRepository;

	@Test
	void findAllReturnsBuyersFromSeedData() {
		Iterable<Buyer> buyers = this.buyerRepository.findAll();

		assertThat(buyers)
				.extracting(Buyer::getLastName)
				.containsExactly("Hutt", "Skywalker", "Binks", "Solo", "Organa");
	}

	@Test
	void savedBuyerCanBeFoundById() {
		Buyer buyer = new Buyer();
		buyer.setFirstName("Obi-Wan");
		buyer.setLastName("Kenobi");

		Buyer saved = this.buyerRepository.save(buyer);

		assertThat(this.buyerRepository.findById(saved.getBuyerId()))
				.get()
				.extracting(Buyer::getLastName)
				.isEqualTo("Kenobi");
	}
}
