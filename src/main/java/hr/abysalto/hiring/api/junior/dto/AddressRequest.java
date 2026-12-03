package hr.abysalto.hiring.api.junior.dto;

import hr.abysalto.hiring.api.junior.model.BuyerAddress;

public record AddressRequest(String city, String street, String homeNumber) {

	public BuyerAddress toBuyerAddress() {
		BuyerAddress address = new BuyerAddress();
		address.setCity(this.city);
		address.setStreet(this.street);
		address.setHomeNumber(this.homeNumber);
		return address;
	}
}
