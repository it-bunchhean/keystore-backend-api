package com.it_chhean.ecommerce.address;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.it_chhean.ecommerce.address.dto.request.AddressRequest;
import com.it_chhean.ecommerce.address.dto.response.AddressResponse;
import com.it_chhean.ecommerce.common.exception.ResourceNotFoundException;
import com.it_chhean.ecommerce.identity.infrastructure.persistence.SpringDataUserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;
    private final SpringDataUserRepository userRepository;
    private final AddressMapper addressMapper;

    @Transactional(readOnly = true)
    public List<AddressResponse> getAddresses(Long userId) {
        return addressRepository.findAllByUser_IdOrderByIdAsc(userId).stream()
                .map(addressMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AddressResponse getAddress(Long userId, Long addressId) {
        return addressMapper.toResponse(findAddress(userId, addressId));
    }

    @Transactional
    public AddressResponse createAddress(Long userId, AddressRequest request) {
        Address address = addressMapper.toEntity(request);
        address.setUser(userRepository.getReferenceById(userId));

        boolean shouldBeDefault = request.defaultAddress() || !addressRepository.existsByUser_Id(userId);
        if (shouldBeDefault) {
            clearDefault(userId);
            address.setDefaultAddress(true);
        }
        return addressMapper.toResponse(addressRepository.save(address));
    }

    @Transactional
    public AddressResponse updateAddress(Long userId, Long addressId, AddressRequest request) {
        Address address = findAddress(userId, addressId);
        addressMapper.update(address, request);
        if (request.defaultAddress()) {
            setDefault(address);
        }
        return addressMapper.toResponse(addressRepository.save(address));
    }

    @Transactional
    public AddressResponse setDefault(Long userId, Long addressId) {
        Address address = findAddress(userId, addressId);
        setDefault(address);
        return addressMapper.toResponse(address);
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address address = findAddress(userId, addressId);
        boolean wasDefault = address.isDefaultAddress();
        addressRepository.delete(address);
        if (wasDefault) {
            addressRepository.findFirstByUser_IdOrderByIdAsc(userId).ifPresent(next -> {
                next.setDefaultAddress(true);
                addressRepository.save(next);
            });
        }
    }

    private Address findAddress(Long userId, Long addressId) {
        return addressRepository.findByIdAndUser_Id(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
    }

    private void setDefault(Address address) {
        Long userId = address.getUser().getId();
        clearDefault(userId);
        address.setDefaultAddress(true);
    }

    private void clearDefault(Long userId) {
        List<Address> defaults = addressRepository.findAllByUser_IdAndDefaultAddressTrue(userId);
        defaults.forEach(item -> item.setDefaultAddress(false));
        addressRepository.saveAll(defaults);
    }
}
