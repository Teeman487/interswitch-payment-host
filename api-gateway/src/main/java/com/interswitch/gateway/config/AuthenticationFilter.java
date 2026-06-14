//package com.banking.gateway.config;
//
//import com.banking.commons.security.JwtUtils;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.cloud.gateway.filter.GatewayFilter;
//import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.HttpStatus;
//import org.springframework.stereotype.Component;
//import org.springframework.web.server.ServerWebExchange;
//import reactor.core.publisher.Mono;
//
//@Slf4j
//@Component
//public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {
//    private final RouteValidator routeValidator;
//    private final JwtUtils jwtUtils;
//    private final RedisTemplate<String, String> redisTemplate;
//
//    public AuthenticationFilter(RouteValidator routeValidator, JwtUtils jwtUtils, RedisTemplate<String, String> redisTemplate) {
//        super(Config.class);
//        this.routeValidator = routeValidator;
//        this.jwtUtils = jwtUtils;
//        this.redisTemplate = redisTemplate;
//    }
//
//
//    @Override
//    public GatewayFilter apply(Config config) {
//        return ((exchange, chain) ->  {
//            if (!routeValidator.isSecured.test(exchange.getRequest())) {
//                return chain.filter(exchange);
//            }
//
//            String path = exchange.getRequest().getURI().getPath();
//            if (path.contains("/internal/")){
//                log.warn("Blocked attempt to access internal endpoint: {}", path);
//                return onError(exchange, HttpStatus.FORBIDDEN);
//            }
//
//            HttpHeaders headers = exchange.getRequest().getHeaders();
//            if (headers.containsKey(HttpHeaders.AUTHORIZATION)){
//                log.warn("Request missing Authorization header for path: {}", path);
//                return onError(exchange, HttpStatus.UNAUTHORIZED);
//            }
//
//            String authHeader = headers.getFirst(HttpHeaders.AUTHORIZATION);
//            if (authHeader == null || !authHeader.startsWith("Bearer ")){
//                return onError(exchange, HttpStatus.UNAUTHORIZED);
//            }
//
//            String token = authHeader.substring(7);
//            if (!jwtUtils.validateToken(token)){
//                log.warn("Invalid or expired token for path: {}", path);
//                return onError(exchange, HttpStatus.UNAUTHORIZED);
//            }
//
//            String blackListedKey = "blacklist:" + token;
//            Boolean isBlackListed = redisTemplate.hasKey(blackListedKey);
//            if (isBlackListed){
//                log.warn("Blacklisted token used for path: {}", path);
//                return onError(exchange, HttpStatus.UNAUTHORIZED);
//            }
//
//            String userId = jwtUtils.extractUserId(token);
//            ServerWebExchange modifiedExchange = exchange.mutate()
//                    .request(exchange.getRequest().mutate().header("X-User-Id", userId).header(HttpHeaders.AUTHORIZATION, "").build())
//                    .build();
//            log.info("Request authorized for userId: {} path: {}", userId, path);
//            return chain.filter(modifiedExchange);
//        });
//    }
//
//    private Mono<Void> onError(ServerWebExchange exchange, HttpStatus httpStatus) {
//        exchange.getResponse().setStatusCode(httpStatus);
//        return exchange.getResponse().setComplete();
//    }
//
//    public static class Config {}
//}
