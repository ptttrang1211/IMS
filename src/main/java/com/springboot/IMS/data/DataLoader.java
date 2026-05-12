package com.springboot.IMS.data;


import com.springboot.IMS.constraint.*;
import com.springboot.IMS.entity.Candidate;
import com.springboot.IMS.entity.User;
import com.springboot.IMS.repository.CandidateRepository;
import com.springboot.IMS.repository.InterviewScheduleDetailRepository;
import com.springboot.IMS.repository.InterviewScheduleRepository;
import com.springboot.IMS.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, CandidateRepository candidateRepository,
                                   InterviewScheduleRepository interviewScheduleRepository,
                                   InterviewScheduleDetailRepository interviewScheduleDetailRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            // Auth cũ từng lưu password dạng raw text, nên ở đây mình migrate nhẹ:
            // nếu gặp password chưa được BCrypt encode thì encode lại để login được ngay.
            List<User> existingUsers = userRepository.findAll();
            boolean migrated = false;
            for (User existingUser : existingUsers) {
                if (existingUser.getPassword() != null && !looksLikeBcryptHash(existingUser.getPassword())) {
                    existingUser.setPassword(passwordEncoder.encode(existingUser.getPassword()));
                    migrated = true;
                }
                if (shouldActivateExistingUser(existingUser)) {
                    existingUser.setUserStatus(UserStatus.ACTIVE);
                    migrated = true;
                }
            }
            if (migrated) {
                userRepository.saveAll(existingUsers);
            }

            // Chỉ seed dữ liệu mẫu ở lần đầu để tránh duplicate user/candidate sau mỗi lần restart.
            if (!existingUsers.isEmpty() || candidateRepository.count() > 0) {
                return;
            }

            // Save users//data test
            User user1 = new User(null, "Nguyen Van A", "abc@gmail.com", Role.ADMIN, passwordEncoder.encode("123"),
                    LocalDate.of(1990, 1, 1), "0123456789", UserStatus.ACTIVE,
                    "123 Street, City", Gender.MALE, Department.IT, "Ghi chú 1", null, null, null, null);
            User user2 = new User(null, "Tran Thi B", "b@example.com", Role.INTERVIEWER, passwordEncoder.encode("password456"),
                    LocalDate.of(1992, 2, 2), "0987654321", UserStatus.ACTIVE,
                    "456 Street, City", Gender.FEMALE, Department.HR, "Ghi chú 2", null, null, null, null);
            User user3 = new User(null, "Le Van C", "c@example.com", Role.INTERVIEWER, passwordEncoder.encode("password789"),
                    LocalDate.of(1995, 3, 3), "0912345678", UserStatus.DE_ACTIVE,
                    "789 Street, City", Gender.MALE, Department.MARKETING, "Ghi chú 3", null, null, null, null);

            userRepository.saveAll(Arrays.asList(user1, user2, user3));

            // Creating Candidates
            Candidate candidate1 = new Candidate(null, "Nguyen Van D", LocalDate.of(1990, 5, 15), "0123456789",
                    "nguyen.d@example.com", "123 Đường ABC, Quận 1, TP.HCM", Gender.MALE, new byte[]{0, 1, 2},
                    Position.BA, Arrays.asList(Skill.JAVA, Skill.PYTHON),
                    Status.OPEN, 5, Level.PHD, "Có khả năng làm việc nhóm tốt.", user1, null, null, null);

            Candidate candidate2 = new Candidate(null, "Trần Thị E", LocalDate.of(1995, 8, 22), "0987654321",
                    "tran.e@example.com", "456 Đường XYZ, Quận 2, TP.HCM", Gender.FEMALE, new byte[]{0, 1, 2},
                    Position.BA, Arrays.asList(Skill.PYTHON, Skill.JAVA),
                    Status.CANCELLED, 3, Level.HIGH_SCHOOL, "Đã hoàn thành nhiều dự án thực tế.", user2, null, null, null);

            Candidate candidate3 = new Candidate(null, "Nguyen Van F", LocalDate.of(1992, 12, 1), "0123456788",
                    "nguyen.f@example.com", "789 Đường DEF, Quận 3, TP.HCM", Gender.MALE, new byte[]{0, 1, 2},
                    Position.BACK_END, Arrays.asList(Skill.JAVA, Skill.JAVA, Skill.PYTHON),
                    Status.OPEN, 4, Level.MASTER, "Có kinh nghiệm trong phát triển phần mềm.", user3, null, null, null);

            Candidate candidate4 = new Candidate(null, "Trần Thị G", LocalDate.of(1994, 7, 15), "0987654320",
                    "tran.g@example.com", "321 Đường XYZ, Quận 4, TP.HCM", Gender.FEMALE, new byte[]{0, 1, 2},
                    Position.BA, Arrays.asList(Skill.PYTHON, Skill.JAVA),
                    Status.OPEN, 2, Level.HIGH_SCHOOL, "Có khả năng thiết kế đồ họa tốt.", user1, null, null, null);

            Candidate candidate5 = new Candidate(null, "Le Van H", LocalDate.of(1988, 3, 30), "0912345670",
                    "le.h@example.com", "654 Đường ABC, Quận 5, TP.HCM", Gender.MALE, new byte[]{0, 1, 2},
                    Position.BA, Arrays.asList(Skill.JAVA, Skill.NODEJS),
                    Status.OPEN, 6, Level.PHD, "Có kinh nghiệm kiểm thử phần mềm.", user2, null, null, null);
            candidateRepository.saveAll(Arrays.asList(candidate1, candidate2, candidate3, candidate4, candidate5));

        };
    }

    private boolean looksLikeBcryptHash(String password) {
        return password.startsWith("$2a$")
                || password.startsWith("$2b$")
                || password.startsWith("$2y$");
    }

    private boolean shouldActivateExistingUser(User user) {
        if (user.getUserStatus() != UserStatus.DE_ACTIVE) {
            return false;
        }

        // Bật lại admin seed để team luôn có 1 account quản trị đăng nhập được.
        if ("tranggd@gmail.com".equalsIgnoreCase(user.getEmail())) {
            return true;
        }

        // Account tự đăng ký từ form public hiện chỉ có name/email/password.
        // Vì project chưa có bước admin duyệt thật, mình migrate nhóm này sang ACTIVE
        // để tránh bị kẹt ở màn login sau khi đã register.
        return user.getRole() == Role.RECRUITER
                && user.getDob() == null
                && user.getPhone() == null
                && user.getAddress() == null
                && user.getDepartment() == null;
    }
}
