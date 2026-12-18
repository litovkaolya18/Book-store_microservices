package com.bookstore.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Маршрутизация запросов к внутренним микросервисам
@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouteLocator gatewayRoutes(
            RouteLocatorBuilder builder,
            @Value("${app.services.user-url}") String userUrl,
            @Value("${app.services.catalog-url}") String catalogUrl,
            @Value("${app.services.cart-url}") String cartUrl,
            @Value("${app.services.order-url}") String orderUrl,
            @Value("${app.services.payment-url}") String paymentUrl
    ) {

        return builder.routes()

                // User Service: регистрация и авторизация
                .route("user-service-auth", route -> route
                        .path("/auth/**")
                        .uri(userUrl)
                )

                // User Service: профили и адреса
                // /users/{id}/... -> /internal/users/{id}/...
                .route("user-service-users", route -> route
                        .path("/users/**")
                        .filters(filters -> filters.rewritePath(
                                "/users/(?<path>.*)",
                                "/internal/users/$\\{path}"
                        ))
                        .uri(userUrl)
                )

                // Catalog Service: книги, авторы, жанры, отзывы
                .route("catalog-service", route -> route
                        .path(
                                "/books/**",
                                "/authors/**",
                                "/genres/**",
                                "/reviews/**"
                        )
                        .uri(catalogUrl)
                )

                // Cart Service: корзина
                .route("cart-service", route -> route
                        .path("/cart/**")
                        .uri(cartUrl)
                )

                // Order Service: заказы
                .route("order-service", route -> route
                        .path("/orders/**")
                        .uri(orderUrl)
                )

                // Payment Service: платежи
                .route("payment-service", route -> route
                        .path("/payments/**")
                        .uri(paymentUrl)
                )

                .build();
    }
}
