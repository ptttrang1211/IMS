package com.springboot.IMS.controller;

import com.springboot.IMS.constraint.Role;
import com.springboot.IMS.entity.User;
import com.springboot.IMS.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class homeController {

    private final UserService userService;

    public homeController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/home")
    public String home(Model model, Authentication authentication) {
        if (authentication != null) {
            // Sau khi login, principal name hiện tại chính là email vì mình cấu hình
            // Spring Security authenticate bằng email trong CustomUserDetailsService.
            String email = authentication.getName();
            User currentUser = userService.findByEmail(email);

            if (currentUser != null) {
                model.addAttribute("currentUserName", currentUser.getName());
                model.addAttribute("currentUserEmail", currentUser.getEmail());
                model.addAttribute("currentUserRole", currentUser.getRole());
                model.addAttribute("canManageUsers", currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.MANAGER);
                model.addAttribute("canManageJobs", currentUser.getRole() == Role.ADMIN
                        || currentUser.getRole() == Role.MANAGER
                        || currentUser.getRole() == Role.RECRUITER);
                model.addAttribute("canManageOffers", currentUser.getRole() == Role.ADMIN
                        || currentUser.getRole() == Role.MANAGER
                        || currentUser.getRole() == Role.RECRUITER);
            }
        }

        return "home"; // trả về tên file home.html (template view)
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }

}
