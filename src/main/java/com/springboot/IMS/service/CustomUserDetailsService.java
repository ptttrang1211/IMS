package com.springboot.IMS.service;

import com.springboot.IMS.constraint.UserStatus;
import com.springboot.IMS.entity.User;
import com.springboot.IMS.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService{

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Spring Security luôn gọi vào đây khi người dùng submit form login.
        // Ở project này mình dùng email làm "username" để đăng nhập.
        User user = userRepository.findFirstByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));

        List<GrantedAuthority> authorities = List.of(
                () -> "ROLE_" + user.getRole().name()
        );

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(authorities)
                // Tài khoản DE_ACTIVE sẽ bị chặn ngay ở tầng authentication.
                .disabled(user.getUserStatus() == UserStatus.DE_ACTIVE)
                .build();
    }
}
