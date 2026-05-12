package com.springboot.IMS.controller;

import com.springboot.IMS.entity.User;
import com.springboot.IMS.exception.DuplicateEmailException;
import com.springboot.IMS.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/api/user/")
public class UserController {
    @Autowired
    UserService userService;

    @GetMapping("/list")
    public String getAllUsers(Model model){
        List<User> users = userService.findAll();
        model.addAttribute("users",users);
        return "user_list";
    }
    @GetMapping("/create")
    public String showCreateUserForm(Model model) {
        model.addAttribute("user", new User());
        return "user_create"; // Trả về tên của view
    }

    // Xử lý yêu cầu tạo người dùng
    @PostMapping("/create")
    public String createUser(@ModelAttribute User user, Model model, RedirectAttributes redirectAttributes) {

        try{
            //ktra email bị trùng
            userService.checkDuplicateEmail(user.getEmail());
            //ko trùng tạo ng dùng
            userService.createNewUser(user);
            redirectAttributes.addFlashAttribute("message", "Tạo user thành công.");
            return "redirect:/api/user/list"; // Sau khi tạo xong, chuyển về danh sách
        }catch(DuplicateEmailException e) {
            //hiển thị thông báo lỗi chỉ liên quan đến email
            model.addAttribute("errorMessage", e.getMessage());

            //giữ lại all các trường
            model.addAttribute("user", user);
            return "user_create";
        }
    }



    // Hiển thị biểu mẫu chỉnh sửa người dùng
    @GetMapping("/edit/{id}")
    public String showEditUserForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        User user = userService.findUserById(id); // Tìm người dùng theo ID
        if (user != null) {
            model.addAttribute("user", user); // Thêm người dùng vào mô hình
            return "editUser"; // Trả về tên của view
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Người dùng không tồn tại");
            return "redirect:/api/user/list";
        }
    }


    // Xử lý yêu cầu cập nhật người dùng
    @PostMapping("/edit/{id}")
    public String editUser(@PathVariable Long id,
                           @ModelAttribute("user") User userUpdate,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        try {
            String result = userService.editUser(id, userUpdate); // Gọi phương thức editUser
            if (result.equals("성공")) {
                redirectAttributes.addFlashAttribute("message", "Cập nhật user thành công.");
                return "redirect:/api/user/list"; // Chuyển hướng đến danh sách người dùng sau khi thành công
            } else {
                userUpdate.setId(id);
                model.addAttribute("user", userUpdate);
                model.addAttribute("errorMessage", result); // Thêm thông báo lỗi vào mô hình
                return "editUser";
            }
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/api/user/list";
        }
    }

    @GetMapping("/search")
    public String searchUsers(@RequestParam("query") String query,
                              @RequestParam(value = "role", required = false) String role,
                              Model model) {
        List<User> users = userService.searchUsers(query, role);
        model.addAttribute("users", users);
        return "user_list";
    }

}
