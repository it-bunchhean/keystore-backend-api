package com.it_chhean.ecommerce.address;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findAllByUser_IdOrderByIdAsc(Long userId);

    Optional<Address> findByIdAndUser_Id(Long id, Long userId);

    Optional<Address> findFirstByUser_IdOrderByIdAsc(Long userId);

    boolean existsByUser_Id(Long userId);

    List<Address> findAllByUser_IdAndDefaultAddressTrue(Long userId);
}
