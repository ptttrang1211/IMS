package com.springboot.IMS.service.impl;

import com.springboot.IMS.constraint.Role;
import com.springboot.IMS.constraint.UserStatus;
import com.springboot.IMS.entity.User;
import com.springboot.IMS.exception.DuplicateEmailException;
import com.springboot.IMS.exception.ResourceNotFoundException;
import com.springboot.IMS.repository.UserRepository;
import com.springboot.IMS.service.EmailService;
import com.springboot.IMS.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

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

        if (user.getUserStatus() == UserStatus.DE_ACTIVE) {
            throw new RuntimeException("tài khoản bị vô hiệu hoá");
        }

        return passwordEncoder.matches(password, user.getPassword());
    }

    @Override
    public void checkDuplicateEmail(String email) {
        if (isEmailEx(email)) {
            throw new DuplicateEmailException("Email already exists " + email);
        }
    }

    @Override
    public boolean isEmailEx(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public String registerUser(User user) {
        checkDuplicateEmail(user.getEmail());

        if (user.getRole() == null) {
            user.setRole(Role.RECRUITER);
        }
        if (user.getUserStatus() == null) {
            // Ở version hiện tại chưa có màn admin duyệt account sau khi self-register,
            // nên để người dùng mới có thể đăng nhập ngay, mình kích hoạt account luôn.
            // Nếu sau này có workflow duyệt riêng thì chỉ cần đổi lại về DE_ACTIVE.
            user.setUserStatus(UserStatus.ACTIVE);
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        return "Đăng ký thành công. Bạn có thể đăng nhập ngay.";
    }

    @Override
    public String resetPassword(String email) {
        User user = userRepository.findFirstByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Email không tồn tại trong hệ thống."));

        String temporaryPassword = generateTemporaryPassword();
        user.setPassword(passwordEncoder.encode(temporaryPassword));
        userRepository.save(user);
        emailService.sendTemporaryPassword(user.getEmail(), temporaryPassword, user.getName());
        return "Mật khẩu tạm đã được gửi về email của bạn.";
    }

    @Override
    public String createNewUser(User user) {
        String defaultPassword = "1234";
        user.setPassword(passwordEncoder.encode(defaultPassword));

        if (user.getUserStatus() == null) {
            user.setUserStatus(UserStatus.ACTIVE);
        }

        userRepository.save(user);
        emailService.sendAccountCredentials(user.getEmail(), defaultPassword, user.getName());
        return "Đăng ký thành công";
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public User findUserById(Long id) {
        Optional<User> userOptional = userRepository.findById(id);
        return userOptional.orElse(null);
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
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
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Người dùng không tồn tại"));

        if (!existingUser.getEmail().equalsIgnoreCase(userUpdate.getEmail())
                && userRepository.existsByEmail(userUpdate.getEmail())) {
            return "Email already exists";
        }

        existingUser.setName(userUpdate.getName());
        existingUser.setEmail(userUpdate.getEmail());
        existingUser.setDob(userUpdate.getDob());
        existingUser.setPhone(userUpdate.getPhone());
        existingUser.setRole(userUpdate.getRole());
        existingUser.setUserStatus(userUpdate.getUserStatus());
        existingUser.setAddress(userUpdate.getAddress());
        existingUser.setGender(userUpdate.getGender());
        existingUser.setDepartment(userUpdate.getDepartment());
        existingUser.setNote(userUpdate.getNote());

        if (userUpdate.getPassword() != null && !userUpdate.getPassword().isBlank()) {
            existingUser.setPassword(passwordEncoder.encode(userUpdate.getPassword()));
        }

        userRepository.save(existingUser);
        return "성공";
    }

    @Override
    public List<User> searchUsers(String query, String role) {
        String normalizedQuery = query == null ? "" : query.trim();
        Role roleFilter = parseRole(role);

        if (roleFilter == null) {
            return userRepository.searchUsers(normalizedQuery);
        }
        return userRepository.searchUsersWithRole(normalizedQuery, roleFilter);
    }

    @Override
    public List<User> findOfferApprovers() {
        return userRepository.findByRoleIn(List.of(Role.ADMIN, Role.MANAGER));
    }

    @Override
    public List<User> findRecruitmentOwners() {
        return userRepository.findByRoleIn(List.of(Role.ADMIN, Role.RECRUITER));
    }

    @Override
    public List<User> findInterviewers() {
        return userRepository.findByRoleIn(List.of(Role.INTERVIEWER));
    }

    private Role parseRole(String role) {
        if (role == null || role.isBlank()) {
            return null;
        }

        try {
            return Role.valueOf(role.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private String generateTemporaryPassword() {
        return UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10);
    }
}
