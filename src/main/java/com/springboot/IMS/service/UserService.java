package com.springboot.IMS.service;

import com.springboot.IMS.entity.User;

import java.util.List;
public interface UserService {
    boolean authenticate(String email, String password);

    void checkDuplicateEmail(String email);

    String registerUser(User user);

    String resetPassword(String email);

    String createNewUser(User user);

    List<User> findAll();

    String editUser(Long id, User user);

    User findUserById(Long id);

    boolean isEmailEx(String email);

    User findByEmail(String Email);

    User findByRole(String role);

    User findAllByEmailAndStatusIsFalse(String email);

    List<User> searchUsers(String query, String role);

    List<User> findOfferApprovers();

    List<User> findRecruitmentOwners();

    List<User> findInterviewers();

}
