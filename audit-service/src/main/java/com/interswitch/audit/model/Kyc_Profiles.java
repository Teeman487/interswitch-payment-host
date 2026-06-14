//package com.banking.user.model;
//
//import com.banking.commons.enums.KycTiers;
//import jakarta.persistence.*;
//import lombok.Builder;
//import lombok.Data;
//import lombok.Getter;
//import lombok.Setter;
//
//import java.math.BigDecimal;
//import java.time.Instant;
//import java.time.LocalDateTime;
//@Entity
//@Builder
//@Getter
//@Setter
//@Data
//public class Kyc_Profiles {
//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    private String kyc_profile_id;
//    @OneToOne(cascade = CascadeType.ALL)
//    @JoinColumn(name = "userId", unique = true, nullable = false)
//    private Users userId;
//    @Enumerated(EnumType.STRING)
//    @Builder.Default
//    private KycTiers tier = KycTiers.TIER_1;
//    private String bvn;
//    private String nin;
//    @Builder.Default
//    private boolean bvnVerified = false;
//    @Builder.Default
//    private boolean ninVerified = false;
//    @Builder.Default
//    private Instant verifiedAt =  Instant.now();
//    @Builder.Default
//    private Instant createdAt =  Instant.now();
//
//}
