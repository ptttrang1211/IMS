package com.springboot.fjb_02_mock.repository;

import com.springboot.fjb_02_mock.entity.InterviewSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InterviewScheduleRepository extends JpaRepository<InterviewSchedule, Long> {
    @Query("SELECT i FROM InterviewSchedule i " +
            "WHERE (LOWER(i.title) LIKE LOWER(CONCAT('%', :searchQuery, '%')) " +
            "OR LOWER(i.candidate.fullName) LIKE LOWER(CONCAT('%', :searchQuery, '%')) " +
            "OR LOWER(i.creator.name) LIKE LOWER(CONCAT('%', :searchQuery, '%')) " +
            "OR i.status = :status) " +
            "AND (:interviewerId IS NULL OR i.creator.id = :interviewerId)")
    List<InterviewSchedule> searchInterviewSchedules(
            @Param("searchQuery") String searchQuery,
            @Param("interviewerId") Long interviewerId,
            @Param("status") String status
    );


    Optional<InterviewSchedule> findById(Long id);
}