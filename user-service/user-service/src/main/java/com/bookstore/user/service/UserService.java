
package com.bookstore.user.service;

import com.bookstore.user.entity.User;
import com.bookstore.user.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Регистрация нового пользователя
    public User registerUser(
            String fullName,
            String email,
            String password,
            String phone
    ) {

        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException(
                    "Пользователь с таким email уже существует"
            );
        }

        User user = new User();

        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(
                passwordEncoder.encode(password)
        );
        user.setPhone(phone);

        return userRepository.save(user);
    }

    // Авторизация пользователя
    public User authenticateUser(
            String email,
            String password
    ) {

        // Ищем пользователя по email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Неверный email или пароль"
                ));

        // Проверяем пароль
        if (!passwordEncoder.matches(
                password,
                user.getPasswordHash()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Неверный email или пароль"
            );
        }

        return user;
    }

    // Получение пользователя по ID
    public User getUserById(UUID id) {

        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Пользователь не найден"
                ));
    }

    // Изменение профиля пользователя
    public User updateUserProfile(
            UUID id,
            String fullName,
            String email,
            String phone
    ) {

        // Ищем пользователя
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Пользователь не найден"
                ));

        // Проверяем, не занята ли почта другим пользователем
        userRepository.findByEmail(email).ifPresent(existingUser -> {
            if (!existingUser.getId().equals(id)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Эта почта уже используется другим пользователем"
                );
            }
        });

        // Обновляем данные пользователя
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);

        return userRepository.save(user);
    }
}
