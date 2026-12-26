package com.it_chhean.ecommerce.address;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.it_chhean.ecommerce.address.dto.request.AddressRequest;
import com.it_chhean.ecommerce.address.dto.response.AddressResponse;
import com.it_chhean.ecommerce.identity.infrastructure.security.user.CustomUserDetails;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping
    public List<AddressResponse> getAddresses(@AuthenticationPrincipal CustomUserDetails user) {
        return addressService.getAddresses(user.getId());
    }

    @GetMapping("/{addressId}")
    public AddressResponse getAddress(@AuthenticationPrincipal CustomUserDetails user,
                                      @PathVariable Long addressId) {
        return addressService.getAddress(user.getId(), addressId);
    }

    @PostMapping
    public ResponseEntity<AddressResponse> createAddress(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody AddressRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(addressService.createAddress(user.getId(), request));
    }

    @PutMapping("/{addressId}")
    public AddressResponse updateAddress(@AuthenticationPrincipal CustomUserDetails user,
                                         @PathVariable Long addressId,
                                         @Valid @RequestBody AddressRequest request) {
        return addressService.updateAddress(user.getId(), addressId, request);
    }

    @PatchMapping("/{addressId}/default")
    public AddressResponse setDefault(@AuthenticationPrincipal CustomUserDetails user,
                                      @PathVariable Long addressId) {
        return addressService.setDefault(user.getId(), addressId);
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(@AuthenticationPrincipal CustomUserDetails user,
                                              @PathVariable Long addressId) {
        addressService.deleteAddress(user.getId(), addressId);
        return ResponseEntity.noContent().build();
    }
}
