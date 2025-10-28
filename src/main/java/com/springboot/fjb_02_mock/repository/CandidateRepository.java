package com.springboot.fjb_02_mock.repository;
import com.springboot.fjb_02_mock.constraint.InterviewStatus;
import com.springboot.fjb_02_mock.entity.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;



@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {
	List<Candidate> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name, String email);
	
	List<Candidate> findByInterviewScheduleStatus(InterviewStatus status);
}
