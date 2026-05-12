package com.springboot.IMS.controller;

import com.springboot.IMS.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PasswordResetController {

    @Autowired
    private UserService userService;

    @PostMapping("/forgot-password2")
    public String forgotPassword(@RequestParam String email) {
       // userService.sendPasswordResetEmail(email);
        return "Password reset email sent!";
    }
}
