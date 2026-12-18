
package com.bookstore.user.repository;

import com.bookstore.user.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AddressRepository
        extends JpaRepository<Address, UUID> {

    // Получение всех адресов пользователя
    List<Address> findAllByUserId(UUID userId);

    // Поиск конкретного адреса пользователя
    Optional<Address> findByIdAndUserId(
            UUID id,
            UUID userId
    );
}
