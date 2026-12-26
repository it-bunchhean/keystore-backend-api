package com.it_chhean.ecommerce.address;

import org.springframework.stereotype.Component;

import com.it_chhean.ecommerce.address.dto.request.AddressRequest;
import com.it_chhean.ecommerce.address.dto.response.AddressResponse;

@Component
public class AddressMapper {

    public Address toEntity(AddressRequest request) {
        Address address = new Address();
        address.setRecipientName(request.recipientName().trim());
        address.setPhone(request.phone().trim());
        address.setAddressLine(request.addressLine().trim());
        address.setCity(request.city().trim());
        address.setDefaultAddress(request.defaultAddress());
        return address;
    }

    public void update(Address address, AddressRequest request) {
        address.setRecipientName(request.recipientName().trim());
        address.setPhone(request.phone().trim());
        address.setAddressLine(request.addressLine().trim());
        address.setCity(request.city().trim());
    }

    public AddressResponse toResponse(Address address) {
        return new AddressResponse(address.getId(), address.getRecipientName(), address.getPhone(),
                address.getAddressLine(), address.getCity(), address.isDefaultAddress());
    }
}
