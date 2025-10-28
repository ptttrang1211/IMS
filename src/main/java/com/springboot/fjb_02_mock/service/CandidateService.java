package com.springboot.fjb_02_mock.service;
import com.springboot.fjb_02_mock.entity.Candidate;

import java.util.List;

public interface CandidateService {
	void saveCandidate(Candidate candidate);

	List<Candidate> findAllCandidates();

	Object searchCandidates(String search);

	Candidate getCandidateById(Long id);

	void updateCandidate(Candidate candidate);

	void changeStatusToBanned(Long id);
	
	 List<Candidate> getCandidatesWithPassedInterview();
}
