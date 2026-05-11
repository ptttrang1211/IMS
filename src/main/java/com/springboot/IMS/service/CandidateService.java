package com.springboot.IMS.service;
import com.springboot.IMS.entity.Candidate;

import java.util.List;

public interface CandidateService {
	void saveCandidate(Candidate candidate);

	List<Candidate> findAllCandidates();

	List<Candidate> searchCandidates(String search);

	Candidate getCandidateById(Long id);

	void updateCandidate(Candidate candidate);

	String deleteCandidate(Long id);
	
	 List<Candidate> getCandidatesWithPassedInterview();
}
