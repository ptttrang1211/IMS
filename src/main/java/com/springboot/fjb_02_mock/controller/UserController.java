package com.springboot.fjb_02_mock.controller;

import com.springboot.fjb_02_mock.entity.User;
import com.springboot.fjb_02_mock.exception.DuplicateEmailException;
import com.springboot.fjb_02_mock.repository.UserRepository;
import com.springboot.fjb_02_mock.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/api/user/")
public class UserController {
    @Autowired
    UserRepository userRepository;
    @Autowired
    UserService userService;

    @GetMapping("/list")
    public String getAllUsers(Model model){
        List<User> users = userService.findAll();
        model.addAttribute("users",users);
        return "user_list";
    }
    @GetMapping("/create")
    public String showCreateUserForm() {
        return "user_create"; // Trả về tên của view
    }

    // Xử lý yêu cầu tạo người dùng
    @PostMapping("/create")
    public String createUser( @ModelAttribute User user, Model model) {

        try{
            //ktra email bị trùng
            userService.checkDuplicateEmail(user.getEmail());
            //ko trùng tạo ng dùng
            userService.createNewUser(user);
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
    public String showEditUserForm(@PathVariable Long id, Model model) {
        User user = userService.findUserById(id); // Tìm người dùng theo ID
        if (user != null) {
            model.addAttribute("user", user); // Thêm người dùng vào mô hình
            return "editUser"; // Trả về tên của view
        } else {
            model.addAttribute("errorMessage", "Người dùng không tồn tại");
            return "error"; // Trả về trang lỗi nếu không tìm thấy người dùng
        }
    }


    // Xử lý yêu cầu cập nhật người dùng
    @PostMapping("/edit/{id}")
    public String editUser(@PathVariable Long id, @ModelAttribute User userUpdate, Model model) {
        String result = userService.editUser(id, userUpdate); // Gọi phương thức editUser
        if (result.equals("성공")) {
            return "redirect:/api/user/list"; // Chuyển hướng đến danh sách người dùng sau khi thành công
        } else {
            model.addAttribute("errorMessage", result); // Thêm thông báo lỗi vào mô hình
            return "error"; // Trả về trang lỗi nếu có vấn đề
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
