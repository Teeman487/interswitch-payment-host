//package com.banking.user.model;
//
//import jakarta.persistence.*;
//import lombok.Builder;
//import lombok.Data;
//import lombok.Getter;
//import lombok.Setter;
//import org.hibernate.annotations.CreationTimestamp;
//import org.hibernate.annotations.UpdateTimestamp;
//
//import java.time.Instant;
//
//@Table(name = "Actors")
//@Entity
//@Builder
//@Getter
//@Setter
//@Data
//public class Users {
//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    private String id;
//    @Column(unique = true, nullable = false)
//    private String email;
//    @Column(nullable = false)
//    private String password;
//    @Column(nullable = false)
//    private String firstName;
//    @Column(nullable = false)
//    private String lastName;
//    @Column(unique = true, nullable = false)
//    private String phoneNumber;
//    @Builder.Default
//    @Enumerated(EnumType.STRING)
//    private UserStatus status = UserStatus.PENDING_KYC;
//    @Builder.Default
//    @Column(updatable = false, nullable = false)
//    private Instant createdAt =  Instant.now();
//    @Builder.Default
//    private Instant updatedAt  = Instant.now();
//
//    @PreUpdate
//    private void preUpdate() {
//        this.updatedAt = Instant.now();
//    }
//}
