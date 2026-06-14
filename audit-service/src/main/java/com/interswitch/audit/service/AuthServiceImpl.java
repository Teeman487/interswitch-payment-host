//package com.banking.user.service;
//
//import com.banking.commons.exception.BankingException;
//import com.banking.commons.exception.ResponseCodes;
//import com.banking.commons.security.JwtUtils;
//import com.banking.user.dtos.AuthResponse;
//import com.banking.user.dtos.LoginRequestDto;
//import com.banking.user.dtos.RegistrationRequest;
//import com.banking.user.dtos.UserResponse;
//import com.banking.user.model.Kyc_Profiles;
//import com.banking.user.model.UserStatus;
//import com.banking.user.model.Users;
//import com.banking.user.repository.KycRepository;
//import com.banking.user.repository.UserRepository;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.Date;
//import java.util.UUID;
//import java.util.concurrent.TimeUnit;
//
//@Service
//@Transactional
//@Slf4j
//public class AuthServiceImpl implements AuthService{
//    private final UserRepository userRepository;
//    private final PasswordEncoder passwordEncoder;
//    private final JwtUtils jwtUtils;
//    private final RedisTemplate<String, String> redisTemplate;
//    private final KycRepository kycRepository;
//
//    @Value("${jwt.expiration}")
//    private long accessTokenExpirationTime;
//    @Value("${jwt.refresh-token-expiration}")
//    private long refreshTokenExpirationTime;
//
//    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtils jwtUtils, RedisTemplate<String, String> redisTemplate, KycRepository kycRepository) {
//        this.userRepository = userRepository;
//        this.passwordEncoder = passwordEncoder;
//        this.jwtUtils = jwtUtils;
//        this.redisTemplate = redisTemplate;
//        this.kycRepository = kycRepository;
//    }
//
//    @Override
//    public AuthResponse login(LoginRequestDto requestDto) {
//        Users user = userRepository.findByEmail(requestDto.email())
//                .orElseThrow(() ->
//                        new BankingException(
//                                        ResponseCodes.USER_NOT_FOUND,
//                                        "User with email: " + requestDto.email() + " not found",
//                                        404));
//
//        if (!passwordEncoder.matches(requestDto.password(), user.getPassword())) {
//            throw new BankingException(ResponseCodes.SYSTEM_ERROR, "invalid password", 400);
//        }
//
//        if(user.getStatus().equals(UserStatus.BLOCKED) || user.getStatus().equals(UserStatus.INACTIVE)){
//            throw new BankingException(ResponseCodes.SYSTEM_ERROR, "This account has been blocked, kindly contact the nearest customer center", 403);
//        }
//        log.info("Login successful: {}", user.getId());
//        return mapperToResponse(user);
//    }
//
//    @Override
//    public AuthResponse register(RegistrationRequest request) {
//        if (request == null) {
//            throw new BankingException(ResponseCodes.SYSTEM_ERROR, "Bad request, Request body cannot be null", 400);
//        }
//        if (userRepository.existsByEmail(request.email())){
//            throw new BankingException(ResponseCodes.SYSTEM_ERROR, "Email already exists", 409);
//        }
//        if (userRepository.existsByPhoneNumber(request.phoneNumber())){
//            throw new BankingException(ResponseCodes.SYSTEM_ERROR, "Phone number already exists", 409);
//        }
//        Users newUser = Users.builder()
//                .email(request.email())
//                .password(passwordEncoder.encode(request.password()))
//                .firstName(request.firstName())
//                .lastName(request.lastName())
//                .phoneNumber(request.phoneNumber())
//                .build();
//
//        Users savedUser = userRepository.save(newUser);
//        Kyc_Profiles kycProfiles = Kyc_Profiles.builder()
//                .userId(savedUser)
//                .build();
//        kycRepository.save(kycProfiles);
//        log.info("new user saved successfully with id: {}", savedUser.getId());
//        return mapperToResponse(savedUser);
//    }
//
//
//    @Override
//    public AuthResponse refresh(String refreshToken) {
//        String redisKey = "refresh_token:" + refreshToken;
//        String userId =  redisTemplate.opsForValue().get(redisKey);
//        if (userId == null) {
//            throw new BankingException(ResponseCodes.SYSTEM_ERROR, "invalid or expired refresh token", 401);
//        }
//        Users user = userRepository.findById(userId).orElseThrow(() -> new BankingException(ResponseCodes.SYSTEM_ERROR, "user not found", 404));
//        redisTemplate.delete(redisKey);
//        log.info("new refresh token made for : {}", userId);
//        return mapperToResponse(user);
//    }
//
//    @Override
//    public void logout(String token) {
//        try {
//            Date expiration = jwtUtils.extractClaims(token).getExpiration();
//            long ttl = expiration.getTime() - System.currentTimeMillis();
//            if (ttl > 0){
//                redisTemplate.opsForValue().set("blacklist:" + token, "logout", ttl, TimeUnit.SECONDS);
//            }
//            String userId = jwtUtils.extractUserId(token);
//            redisTemplate.delete("refresh_user" + userId);
//            log.info("user logged out: {}", userId);
//        }catch (Exception e){
//            log.warn("logout failed: {}", e.getMessage());
//        }
//    }
//
//    private AuthResponse mapperToResponse(Users savedUser) {
//        String accessToken = jwtUtils.generateToken(savedUser.getId(), savedUser.getEmail(), "USER");
//        String refreshToken = UUID.randomUUID().toString() + "." + UUID.randomUUID().toString();
//        redisTemplate.opsForValue().set("refresh token:" + refreshToken, savedUser.getId(), refreshTokenExpirationTime, TimeUnit.MILLISECONDS);
//        return new AuthResponse(
//                accessToken,
//                refreshToken,
//                "Bearer",
//                accessTokenExpirationTime/1000,
//                new UserResponse(
//                        savedUser.getId(),
//                        savedUser.getFirstName(),
//                        savedUser.getLastName(),
//                        savedUser.getEmail(),
//                        savedUser.getPhoneNumber(),
//                        savedUser.getStatus()
//                )
//        );
//    }
//}
