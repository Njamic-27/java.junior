package hr.abysalto.hiring.api.junior.dto;

import hr.abysalto.hiring.api.junior.model.BuyerAddress;

public record AddressResponse(String city, String street, String homeNumber) {

	public static AddressResponse from(BuyerAddress address) {
		return new AddressResponse(address.getCity(), address.getStreet(), address.getHomeNumber());
	}
}
