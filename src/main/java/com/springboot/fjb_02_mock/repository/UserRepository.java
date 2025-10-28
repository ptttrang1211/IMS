package com.springboot.fjb_02_mock.repository;
import com.springboot.fjb_02_mock.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    public Optional<User> findFirstByEmail(String email);

    User findByEmail(String email);

    boolean existsByEmail(String email);


    @Query(value = "SELECT * FROM users WHERE " +
            "(SUBSTRING(user_email, 1, CHARINDEX('@', user_email) - 1) LIKE CONCAT('%', TRIM(:query), '%') " +
            "OR user_email LIKE CONCAT('%', TRIM(:query), '%') " +
            "OR phone LIKE CONCAT('%', TRIM(:query), '%'))", nativeQuery = true)
    List<User> searchUsers(@Param("query") String query);

    @Query(value = "SELECT * FROM users WHERE " +
            "(SUBSTRING(user_email, 1, CHARINDEX('@', user_email) - 1) LIKE CONCAT('%', TRIM(:query), '%') " +
            "OR user_email LIKE CONCAT('%', TRIM(:query), '%') " +
            "OR phone LIKE CONCAT('%', TRIM(:query), '%')) " +
            "AND (:role IS NULL OR role = :role)", nativeQuery = true)
    List<User> searchUsersWithRole(@Param("query") String query, @Param("role") String role);
}
