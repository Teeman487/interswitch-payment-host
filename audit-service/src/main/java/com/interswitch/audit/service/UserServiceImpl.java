//package com.banking.user.service;
//
//import com.banking.commons.exception.BankingException;
//import com.banking.commons.exception.ResponseCodes;
//import com.banking.user.dtos.UserResponse;
//import com.banking.user.model.Users;
//import com.banking.user.repository.UserRepository;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//@Service
//public class UserServiceImpl implements UserService{
//    private final UserRepository userRepository;
//
//    public UserServiceImpl(UserRepository userRepository) {
//        this.userRepository = userRepository;
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public UserResponse getUserById(String id) {
//        Users user = userRepository.findById(id).orElseThrow(() ->
//                new BankingException(ResponseCodes.USER_NOT_FOUND, "User does not exist", 404));
//        return mapperToDto(user);
//    }
//
//    private UserResponse mapperToDto(Users user) {
//        return new UserResponse(
//                user.getId(),
//                user.getFirstName(),
//                user.getLastName(),
//                user.getEmail(),
//                user.getPhoneNumber(),
//                user.getStatus()
//        );
//    }
//}
