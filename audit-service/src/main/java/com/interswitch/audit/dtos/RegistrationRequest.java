//package com.banking.user.dtos;
//
//import jakarta.validation.constraints.Email;
//import jakarta.validation.constraints.NotBlank;
//import jakarta.validation.constraints.Pattern;
//import jakarta.validation.constraints.Size;
//
//public record RegistrationRequest(
//        @NotBlank(message = "Last name is required")
//        String firstName,
//        @NotBlank(message = "Last name is required")
//        String lastName,
//        @NotBlank(message = "Email is required")
//        @Email(message = "Invalid email format")
//        String email,
//        @NotBlank(message = "Phone number is required")
//        @Pattern(regexp = "^(\\\\+234|0)[789][01]\\\\d{8}$", message = "Invalid number")
//        String phoneNumber,
//        @NotBlank(message = "Password is required")
//        @Size(min = 8, message = "Password must be at least 8 characters")
//        String password
//) {
//}
