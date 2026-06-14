//package com.banking.user.controller;
//
//import com.banking.user.dtos.UserResponse;
//import com.banking.user.service.UserService;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//@RequestMapping("/api/v1/internal")
//public class InternalController {
//    private final UserService userService;
//
//    public InternalController(UserService userService) {
//        this.userService = userService;
//    }
//
//    @GetMapping("/users/{userId}")
//    public ResponseEntity<UserResponse> getUserById(@RequestParam String userId) {
//        var result = userService.getUserById(userId);
//        return new ResponseEntity<>(result, HttpStatus.OK);
//    }
//}
