package com.springboot.fjb_02_mock.service.impl;

import com.springboot.fjb_02_mock.constraint.UserStatus;
import com.springboot.fjb_02_mock.entity.User;
import com.springboot.fjb_02_mock.exception.DuplicateEmailException;
import com.springboot.fjb_02_mock.repository.UserRepository;
import com.springboot.fjb_02_mock.service.EmailService;
import com.springboot.fjb_02_mock.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserServiceImpl implements UserService {
    @Autowired
    UserRepository userRepository;
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    EmailService emailService;

    @Override
    public boolean authenticate(String email, String password) {

        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("user not found");
        }

        //kiểm tra trạng thái ng dùng
        if (user.getUserStatus() == UserStatus.DE_ACTIVE) {
            throw new RuntimeException("tài khoản bị vô hiệu hoá");
        }

        //kiểm tra mật khẩu
        return passwordEncoder.matches(password, user.getPassword());
    }

    @Override
    public void checkDuplicateEmail(String email) {
        if (isEmailEx(email)) {
            throw new DuplicateEmailException("Email already exits" + email);
        }
    }

    @Override
    public boolean isEmailEx(String email) {
        return userRepository.existsByEmail(email);
    }


    @Override
    public String createNewUser(User user) {
        //비밀 default
        String defaultPassword = "1234";

        // Mã hóa mật khẩu trước khi lưu vào DB
        String encodedPassword = passwordEncoder.encode(defaultPassword);
        user.setPassword(encodedPassword);

        userRepository.save(user);

        //gửi email mk mặc
        emailService.sendEmail(user.getEmail(), defaultPassword, user.getName());
        return "Đăng ký thành công";

    }


    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    // Phương thức tìm người dùng theo ID
    public User findUserById(Long id) {
        Optional<User> userOptional = userRepository.findById(id);
        return userOptional.orElse(null); // Trả về người dùng nếu có, nếu không thì trả về null
    }


    @Override
    public User findByEmail(String Email) {
        return userRepository.findByEmail(Email);
    }

    @Override
    public User findByRole(String role) {
        return null;
    }

    @Override
    public User findAllByEmailAndStatusIsFalse(String email) {
        return null;
    }

    @Override
    public String editUser(Long id, User userUpdate) {
        Optional<User> existingUserOptional = userRepository.findById(id);
        if (existingUserOptional.isPresent()) {
            User existingUser = existingUserOptional.get();
            existingUser.setName(userUpdate.getName());
            existingUser.setEmail(userUpdate.getEmail());
            existingUser.setPassword(userUpdate.getPassword());
            existingUser.setDob(userUpdate.getDob());
            existingUser.setPhone(userUpdate.getPhone());
            existingUser.setRole(userUpdate.getRole());
            existingUser.setUserStatus(userUpdate.getUserStatus());
            existingUser.setAddress(userUpdate.getAddress());
            existingUser.setGender(userUpdate.getGender());
            existingUser.setDepartment(userUpdate.getDepartment());
            existingUser.setNote(userUpdate.getNote());
            userRepository.save(existingUser);
            return "성공";
        } else {
            return "없다";
        }

    }

    public List<User> searchUsers(String query, String role) {
        if (role == null || role.isEmpty()) {
            return userRepository.searchUsers(query);
        } else {
            return userRepository.searchUsersWithRole(query, role);
        }
    }
}