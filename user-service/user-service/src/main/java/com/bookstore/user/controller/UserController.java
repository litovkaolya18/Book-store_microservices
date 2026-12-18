
package com.bookstore.user.controller;

import com.bookstore.user.dto.RegisterRequest;
import com.bookstore.user.dto.UserResponse;
import com.bookstore.user.dto.LoginRequest;
import com.bookstore.user.dto.LoginResponse;
import com.bookstore.user.dto.UpdateUserRequest;

import com.bookstore.user.entity.User;

import com.bookstore.user.service.UserService;
import com.bookstore.user.service.JwtService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;

    public UserController(
            UserService userService,
            JwtService jwtService
    ) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    // Регистрация пользователя
    @PostMapping("/auth/register")
    public ResponseEntity<UserResponse> registerUser(
            @Valid @RequestBody RegisterRequest request
    ) {

        User user = userService.registerUser(
                request.getFullName(),
                request.getEmail(),
                request.getPassword(),
                request.getPhone()
        );

        UserResponse response = new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Авторизация пользователя
    @PostMapping("/auth/login")
    public ResponseEntity<LoginResponse> loginUser(
            @Valid @RequestBody LoginRequest request
    ) {

        User user = userService.authenticateUser(
                request.getEmail(),
                request.getPassword()
        );

        // Создаём JWT-токен
        String token = jwtService.generateToken(user);

        LoginResponse response = new LoginResponse(
                token,
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone()
        );

        return ResponseEntity.ok(response);
    }

    // Получение профиля пользователя
    @GetMapping("/internal/users/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable UUID id
    ) {

        User user = userService.getUserById(id);

        UserResponse response = new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone()
        );

        return ResponseEntity.ok(response);
    }

    // Изменение профиля пользователя
    @PutMapping("/internal/users/{id}")
    public ResponseEntity<UserResponse> updateUserProfile(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserRequest request
    ) {

        User user = userService.updateUserProfile(
                id,
                request.getFullName(),
                request.getEmail(),
                request.getPhone()
        );

        UserResponse response = new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone()
        );

        return ResponseEntity.ok(response);
    }
}
