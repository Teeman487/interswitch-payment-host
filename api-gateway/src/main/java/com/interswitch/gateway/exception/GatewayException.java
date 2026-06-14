//package com.banking.gateway.exception;
//
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
//import org.springframework.core.io.buffer.DataBuffer;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.MediaType;
//import org.springframework.stereotype.Component;
//import org.springframework.web.server.ServerWebExchange;
//import reactor.core.publisher.Mono;
//
//import java.time.Instant;
//import java.util.Map;
//
//@Component
//@Slf4j
//public class GatewayException implements ErrorWebExceptionHandler {
//    private final ObjectMapper objectMapper;
//
//    public GatewayException(ObjectMapper objectMapper) {
//        this.objectMapper = objectMapper;
//    }
//
//    @Override
//    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
//        log.error("Gateway error on path {}: {}",
//                exchange.getRequest().getURI().getPath(),
//                ex.getMessage());
//
//        exchange.getResponse().setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
//        exchange.getResponse().getHeaders()
//                .setContentType(MediaType.APPLICATION_JSON);
//
//        Map<String, Object> errorBody = Map.of(
//                "status", "FAILED",
//                "code", "GW_001",
//                "message", "Gateway error: " + ex.getMessage(),
//                "timestamp", Instant.now().toString()
//        );
//
//        try {
//            byte[] bytes = objectMapper.writeValueAsBytes(errorBody);
//            DataBuffer buffer = exchange.getResponse()
//                    .bufferFactory().wrap(bytes);
//            return exchange.getResponse().writeWith(Mono.just(buffer));
//        } catch (JsonProcessingException e) {
//            return exchange.getResponse().setComplete();
//        }
//    }
//}
