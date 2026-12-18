package com.bookstore.catalog.config;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;

// Передача JWT-токена пользователя в межсервисные запросы
@Component
public class AuthPropagationInterceptor
        implements ClientHttpRequestInterceptor {

    @Override
    public ClientHttpResponse intercept(
            HttpRequest request,
            byte[] body,
            ClientHttpRequestExecution execution
    ) throws IOException {

        ServletRequestAttributes attributes =
                (ServletRequestAttributes)
                        RequestContextHolder.getRequestAttributes();

        if (attributes != null) {
            String authorization = attributes.getRequest()
                    .getHeader(HttpHeaders.AUTHORIZATION);

            if (authorization != null) {
                request.getHeaders().set(
                        HttpHeaders.AUTHORIZATION, authorization
                );
            }
        }

        return execution.execute(request, body);
    }
}
