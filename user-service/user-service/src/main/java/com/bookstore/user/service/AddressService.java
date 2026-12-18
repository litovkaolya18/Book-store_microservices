
package com.bookstore.user.service;

import com.bookstore.user.entity.Address;
import com.bookstore.user.repository.AddressRepository;
import com.bookstore.user.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressService(
            AddressRepository addressRepository,
            UserRepository userRepository
    ) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    // Проверка существования пользователя
    private void checkUser(UUID userId) {

        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Пользователь не найден"
            );
        }
    }

    // Добавление адреса
    public Address addAddress(
            UUID userId,
            String city,
            String street,
            String house,
            String apartment,
            String postalCode
    ) {

        checkUser(userId);

        Address address = new Address();

        address.setUserId(userId);
        address.setCity(city);
        address.setStreet(street);
        address.setHouse(house);
        address.setApartment(apartment);
        address.setPostalCode(postalCode);

        return addressRepository.save(address);
    }

    // Получение всех адресов пользователя
    public List<Address> getAddresses(UUID userId) {

        checkUser(userId);

        return addressRepository.findAllByUserId(userId);
    }

    // Изменение адреса
    public Address updateAddress(
            UUID userId,
            UUID addressId,
            String city,
            String street,
            String house,
            String apartment,
            String postalCode
    ) {

        checkUser(userId);

        Address address = addressRepository
                .findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Адрес не найден"
                ));

        address.setCity(city);
        address.setStreet(street);
        address.setHouse(house);
        address.setApartment(apartment);
        address.setPostalCode(postalCode);

        return addressRepository.save(address);
    }

    // Удаление адреса
    public void deleteAddress(UUID userId, UUID addressId) {

        checkUser(userId);

        Address address = addressRepository
                .findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Адрес не найден"
                ));

        addressRepository.delete(address);
    }
}
