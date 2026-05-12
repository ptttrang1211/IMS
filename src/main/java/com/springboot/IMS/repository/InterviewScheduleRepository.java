package com.springboot.IMS.repository;

import com.springboot.IMS.constraint.InterviewStatus;
import com.springboot.IMS.entity.InterviewSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface InterviewScheduleRepository extends JpaRepository<InterviewSchedule, Long> {
    InterviewSchedule findByCandidateCandidateId(Long candidateId);

    List<InterviewSchedule> findByInterviewDayLessThanEqualAndStatus(LocalDate interviewDay, InterviewStatus status);

    List<InterviewSchedule> findByInterviewDayAndStatusIn(LocalDate interviewDay, Collection<InterviewStatus> statuses);

    @Query("""
            SELECT i
            FROM InterviewSchedule i
            WHERE (:searchQuery IS NULL
               OR TRIM(:searchQuery) = ''
               OR LOWER(i.title) LIKE LOWER(CONCAT('%', TRIM(:searchQuery), '%'))
               OR LOWER(i.candidate.fullName) LIKE LOWER(CONCAT('%', TRIM(:searchQuery), '%'))
               OR LOWER(i.creator.name) LIKE LOWER(CONCAT('%', TRIM(:searchQuery), '%')))
              AND (:creatorId IS NULL OR i.creator.id = :creatorId)
              AND (:status IS NULL OR i.status = :status)
            ORDER BY i.interviewDay DESC, i.startTime DESC
            """)
    List<InterviewSchedule> searchInterviewSchedules(
            @Param("searchQuery") String searchQuery,
            @Param("creatorId") Long creatorId,
            @Param("status") InterviewStatus status
    );
}
