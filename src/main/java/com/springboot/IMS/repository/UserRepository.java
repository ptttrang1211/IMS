package com.springboot.IMS.repository;

import com.springboot.IMS.constraint.Role;
import com.springboot.IMS.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    public Optional<User> findFirstByEmail(String email);

    User findByEmail(String email);

    boolean existsByEmail(String email);


    @Query("""
            SELECT u
            FROM User u
            WHERE :query IS NULL
               OR TRIM(:query) = ''
               OR LOWER(u.name) LIKE LOWER(CONCAT('%', TRIM(:query), '%'))
               OR LOWER(u.email) LIKE LOWER(CONCAT('%', TRIM(:query), '%'))
               OR LOWER(u.phone) LIKE LOWER(CONCAT('%', TRIM(:query), '%'))
            """)
    List<User> searchUsers(@Param("query") String query);

    @Query("""
            SELECT u
            FROM User u
            WHERE (:query IS NULL
               OR TRIM(:query) = ''
               OR LOWER(u.name) LIKE LOWER(CONCAT('%', TRIM(:query), '%'))
               OR LOWER(u.email) LIKE LOWER(CONCAT('%', TRIM(:query), '%'))
               OR LOWER(u.phone) LIKE LOWER(CONCAT('%', TRIM(:query), '%')))
              AND (:role IS NULL OR u.role = :role)
            """)
    List<User> searchUsersWithRole(@Param("query") String query, @Param("role") Role role);

    List<User> findByRoleIn(Collection<Role> roles);
}
