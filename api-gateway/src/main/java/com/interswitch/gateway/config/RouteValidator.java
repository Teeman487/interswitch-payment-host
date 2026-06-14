//package com.banking.gateway.config;
//
//import org.springframework.http.server.reactive.ServerHttpRequest;
//import org.springframework.stereotype.Component;
//
//import java.util.List;
//import java.util.function.Predicate;
//
//@Component
//public class RouteValidator {
//    private static final List<String> PUBLIC_ENDPOINTS = List.of(
//            "/api/v1/auth/register",
//            "/api/v1/auth/login",
//            "/api/v1/auth/refresh"
//    );
//
//    public Predicate<ServerHttpRequest> isSecured =
//            request -> PUBLIC_ENDPOINTS
//                    .stream()
//                    .noneMatch(uri -> request.getURI().getPath().contains(uri));
//}
