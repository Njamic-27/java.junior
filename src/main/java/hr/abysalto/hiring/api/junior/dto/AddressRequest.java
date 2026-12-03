package hr.abysalto.hiring.api.junior.dto;

import hr.abysalto.hiring.api.junior.model.BuyerAddress;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressRequest(
		@NotBlank @Size(max = 100) String city,
		@NotBlank @Size(max = 100) String street,
		@Size(max = 100) String homeNumber) {

	public BuyerAddress toBuyerAddress() {
		BuyerAddress address = new BuyerAddress();
		address.setCity(this.city);
		address.setStreet(this.street);
		address.setHomeNumber(this.homeNumber);
		return address;
	}
}
