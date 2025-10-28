package com.springboot.fjb_02_mock.controller;

import com.springboot.fjb_02_mock.entity.User;
import com.springboot.fjb_02_mock.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

//    @Autowired
//    private BCryptPasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register/save")
    public String registerUser(@ModelAttribute("user") User user) {
       // user.setPassword(passwordEncoder.encode(user.getPassword()));
       // userService.saveUser(user);
        return "login";
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "forgot-form";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(String email) {
    //    userService.sendPasswordResetEmail(email);
        return "login";
    }
}
