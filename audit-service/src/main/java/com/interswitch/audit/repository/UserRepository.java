//package com.banking.user.repository;
//
//import com.banking.user.model.Users;
//import jakarta.validation.constraints.Email;
//import jakarta.validation.constraints.NotBlank;
//import jakarta.validation.constraints.Pattern;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import java.util.Optional;
//
//public interface UserRepository extends JpaRepository<Users, String> {
//    boolean existsByEmail(@NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email);
//
//    boolean existsByPhoneNumber(@NotBlank(message = "Phone number is required") @Pattern(regexp = "^(\\\\+234|0)[789][01]\\\\d{8}$", message = "Invalid number") String s);
//
//    Optional<Users> findByEmail(@NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email);
//}
