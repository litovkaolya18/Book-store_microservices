
package com.bookstore.user.controller;

import com.bookstore.user.dto.AddressRequest;
import com.bookstore.user.dto.AddressResponse;
import com.bookstore.user.entity.Address;
import com.bookstore.user.service.AddressService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/internal/users/{userId}/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    // Добавление адреса
    @PostMapping
    public ResponseEntity<AddressResponse> addAddress(
            @PathVariable UUID userId,
            @RequestBody AddressRequest request
    ) {

        Address address = addressService.addAddress(
                userId,
                request.getCity(),
                request.getStreet(),
                request.getHouse(),
                request.getApartment(),
                request.getPostalCode()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(address));
    }

    // Получение всех адресов пользователя
    @GetMapping
    public ResponseEntity<List<AddressResponse>> getAddresses(
            @PathVariable UUID userId
    ) {

        List<AddressResponse> addresses = addressService
                .getAddresses(userId)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(addresses);
    }

    // Изменение адреса
    @PutMapping("/{addressId}")
    public ResponseEntity<AddressResponse> updateAddress(
            @PathVariable UUID userId,
            @PathVariable UUID addressId,
            @RequestBody AddressRequest request
    ) {

        Address address = addressService.updateAddress(
                userId,
                addressId,
                request.getCity(),
                request.getStreet(),
                request.getHouse(),
                request.getApartment(),
                request.getPostalCode()
        );

        return ResponseEntity.ok(toResponse(address));
    }

    // Удаление адреса
    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            @PathVariable UUID userId,
            @PathVariable UUID addressId
    ) {

        addressService.deleteAddress(userId, addressId);

        return ResponseEntity.noContent().build();
    }

    // Преобразование Address в AddressResponse
    private AddressResponse toResponse(Address address) {

        return new AddressResponse(
                address.getId(),
                address.getUserId(),
                address.getCity(),
                address.getStreet(),
                address.getHouse(),
                address.getApartment(),
                address.getPostalCode()
        );
    }
}
