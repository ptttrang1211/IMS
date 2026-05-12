package com.springboot.IMS.repository;
import com.springboot.IMS.constraint.InterviewStatus;
import com.springboot.IMS.entity.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;



@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {
	List<Candidate> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name, String email);
		
	List<Candidate> findByInterviewScheduleStatus(InterviewStatus status);

	List<Candidate> findByInterviewScheduleStatusAndOfferIsNull(InterviewStatus status);
}
