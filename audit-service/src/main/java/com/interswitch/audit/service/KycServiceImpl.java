//package com.banking.user.service;
//
//import com.banking.commons.enums.KycTiers;
//import com.banking.commons.exception.BankingException;
//import com.banking.commons.exception.ResponseCodes;
//import com.banking.user.dtos.KycStatusResponse;
//import com.banking.user.dtos.KycVerificationRequestDto;
//import com.banking.user.model.Kyc_Profiles;
//import com.banking.user.repository.KycRepository;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//
//import java.nio.charset.StandardCharsets;
//import java.security.MessageDigest;
//import java.security.NoSuchAlgorithmException;
//import java.time.Instant;
//import java.util.HexFormat;
//
//@Slf4j
//@Service
//public class KycServiceImpl implements KycService {
//    private final KycRepository kycRepository;
//
//    public KycServiceImpl(KycRepository kycRepository) {
//        this.kycRepository = kycRepository;
//    }
//
//    @Override
//    public KycStatusResponse verifyUser(String userId, KycVerificationRequestDto requestDto) {
//        var user = kycRepository.findByUserId(userId).orElseThrow(() ->
//                new BankingException(ResponseCodes.USER_NOT_FOUND, "User does not exist", 404));
//
//        String bvnHash = hashSensitiveData(requestDto.bvn());
//        user.setBvn(bvnHash);
//        user.setBvnVerified(true);
//
//        boolean ninProvided = requestDto.nin() != null && !requestDto.nin().isEmpty();
//        if (ninProvided) {
//            String ninHash = hashSensitiveData(requestDto.nin());
//            user.setNin(ninHash);
//            user.setNinVerified(true);
//        }
//        KycTiers newTier = ninProvided ? KycTiers.TIER_3 : KycTiers.TIER_2;
//        user.setTier(newTier);
//        user.setVerifiedAt(Instant.now());
//
//        kycRepository.save(user);
//
//        log.info("User {} has been verified by KYC, tier upgraded to : {}", user, newTier);
//        return mapperToKycResponse(user);
//    }
//
//    @Override
//    public KycStatusResponse getStatus(String userId) {
//        var user = kycRepository.findByUserId(userId).orElseThrow(() ->
//                new BankingException(ResponseCodes.USER_NOT_FOUND, "User does not exist", 404));
//        return mapperToKycResponse(user);
//    }
//
//    private String hashSensitiveData(String data) {
//        try {
//            MessageDigest md = MessageDigest.getInstance("SHA-256");
//            byte[] bytes = md.digest(data.getBytes(StandardCharsets.UTF_8));
//            return HexFormat.of().formatHex(bytes);
//        }
//        catch (NoSuchAlgorithmException e) {
//            throw new BankingException(ResponseCodes.SYSTEM_ERROR, e.getMessage(), 500);
//        }
//    }
//
//    private KycStatusResponse mapperToKycResponse(Kyc_Profiles user) {
//        return new KycStatusResponse(
//                user.getTier(),
//                user.isBvnVerified(),
//                user.isNinVerified(),
//                user.getTier().getSingleTransactionLimit(),
//                user.getTier().getDailyLimit()
//        );
//    }
//
//}
