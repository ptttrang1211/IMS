package com.springboot.fjb_02_mock.service.impl;

import com.springboot.fjb_02_mock.constraint.InterviewStatus;
import com.springboot.fjb_02_mock.constraint.Status;

import com.springboot.fjb_02_mock.entity.Candidate;
import com.springboot.fjb_02_mock.exception.ResourceNotFoundException;
import com.springboot.fjb_02_mock.repository.CandidateRepository;
import com.springboot.fjb_02_mock.service.CandidateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CandidateServiceImpl implements CandidateService {

	@Autowired
	private CandidateRepository candidateRepository;

	@Override
    public void saveCandidate(Candidate candidate) {
        candidateRepository.save(candidate);
    }

    @Override
    public List<Candidate> findAllCandidates() {
        return candidateRepository.findAll();
    }

    @Override
    public Object searchCandidates(String search) {
        return candidateRepository.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(search, search);
    }

	@Override
	public Candidate getCandidateById(Long id) {
		return candidateRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Candidate not found with ID " + id));
	}

	@Override
	public void updateCandidate(Candidate candidate) {
		candidateRepository.save(candidate);

	}

	@Override
	public void changeStatusToBanned(Long id) {
		Candidate candidate = candidateRepository.findById(id)
		        .orElseThrow(() -> new IllegalArgumentException("Invalid candidate ID: " + id));
		    candidate.setStatus(Status.BANNED);
		    candidateRepository.save(candidate);

	}
	
	 @Override
	    public List<Candidate> getCandidatesWithPassedInterview() {
	        return candidateRepository.findByInterviewScheduleStatus(InterviewStatus.PASS);
	    }
    
    

}
