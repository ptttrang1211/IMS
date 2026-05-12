package com.springboot.IMS.service.impl;

import com.springboot.IMS.constraint.InterviewStatus;
import com.springboot.IMS.constraint.Status;

import com.springboot.IMS.entity.Candidate;
import com.springboot.IMS.entity.InterviewSchedule;
import com.springboot.IMS.entity.Job;
import com.springboot.IMS.entity.Offer;
import com.springboot.IMS.entity.User;
import com.springboot.IMS.exception.ResourceNotFoundException;
import com.springboot.IMS.repository.CandidateRepository;
import com.springboot.IMS.repository.InterviewScheduleRepository;
import com.springboot.IMS.repository.JobRepository;
import com.springboot.IMS.repository.OfferRepository;
import com.springboot.IMS.repository.UserRepository;
import com.springboot.IMS.service.CandidateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CandidateServiceImpl implements CandidateService {

	@Autowired
	private CandidateRepository candidateRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private InterviewScheduleRepository interviewScheduleRepository;

	@Autowired
	private OfferRepository offerRepository;

	@Autowired
	private JobRepository jobRepository;

	@Override
    public void saveCandidate(Candidate candidate) {
		attachRecruiter(candidate);
		attachJob(candidate);
		if (candidate.getStatus() == null) {
			candidate.setStatus(Status.OPEN);
		}
        candidateRepository.save(candidate);
    }

    @Override
    public List<Candidate> findAllCandidates() {
        return candidateRepository.findAll();
    }

    @Override
    public List<Candidate> searchCandidates(String search) {
        return candidateRepository.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(search, search);
    }

	@Override
	public Candidate getCandidateById(Long id) {
		return candidateRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Candidate not found with ID " + id));
	}

	@Override
	public void updateCandidate(Candidate candidate) {
		Candidate existingCandidate = candidateRepository.findById(candidate.getCandidateId())
				.orElseThrow(() -> new ResourceNotFoundException("Candidate not found with ID " + candidate.getCandidateId()));

		existingCandidate.setFullName(candidate.getFullName());
		existingCandidate.setDob(candidate.getDob());
		existingCandidate.setPhone(candidate.getPhone());
		existingCandidate.setEmail(candidate.getEmail());
		existingCandidate.setAddress(candidate.getAddress());
		existingCandidate.setGender(candidate.getGender());
		existingCandidate.setPosition(candidate.getPosition());
		existingCandidate.setSkills(candidate.getSkills());
		existingCandidate.setStatus(candidate.getStatus());
		existingCandidate.setYearOfExp(candidate.getYearOfExp());
		existingCandidate.setLevel(candidate.getLevel());
		existingCandidate.setNote(candidate.getNote());

		// Khi form edit không upload CV mới, mình giữ lại CV cũ để tránh mất file.
		if (candidate.getCv() != null) {
			existingCandidate.setCv(candidate.getCv());
		}

		if (candidate.getRecruiter() != null && candidate.getRecruiter().getId() != null) {
			User recruiter = userRepository.findById(candidate.getRecruiter().getId())
					.orElseThrow(() -> new IllegalArgumentException("Recruiter không tồn tại."));
			existingCandidate.setRecruiter(recruiter);
		}

		if (candidate.getJob() != null && candidate.getJob().getId() != null) {
			Job job = jobRepository.findById(candidate.getJob().getId())
					.orElseThrow(() -> new IllegalArgumentException("Job không tồn tại."));
			existingCandidate.setJob(job);
		} else {
			existingCandidate.setJob(null);
		}

		candidateRepository.save(existingCandidate);

	}

	@Override
	@Transactional
	public String deleteCandidate(Long id) {
		Candidate candidate = candidateRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Candidate not found with ID " + id));

		if (candidate.getStatus() != Status.OPEN) {
			throw new IllegalArgumentException("Chỉ được xóa candidate ở trạng thái OPEN.");
		}

		Offer offer = offerRepository.findByCandidateCandidateId(id);
		if (offer != null) {
			// Candidate đã đi tới bước Offer thì không nên xóa cứng để tránh gãy lịch sử nghiệp vụ.
			candidate.setStatus(Status.BANNED);
			candidateRepository.save(candidate);
			return "Candidate đã có offer nên được chuyển sang BANNED thay vì xóa khỏi hệ thống.";
		}

		InterviewSchedule interviewSchedule = interviewScheduleRepository.findByCandidateCandidateId(id);
		if (interviewSchedule != null) {
			// Khi candidate đã có lịch phỏng vấn, mình cũng giữ lại record bằng soft delete
			// để không làm mất mối liên kết lịch sử interview.
			candidate.setStatus(Status.BANNED);
			candidateRepository.save(candidate);
			return "Candidate đã có interview schedule nên được chuyển sang BANNED thay vì xóa khỏi hệ thống.";
		}

		candidateRepository.delete(candidate);
		return "Candidate deleted successfully.";
	}
	
	 @Override
	    public List<Candidate> getCandidatesWithPassedInterview() {
	        return candidateRepository.findByInterviewScheduleStatusAndOfferIsNull(InterviewStatus.PASS);
	    }

	private void attachRecruiter(Candidate candidate) {
		if (candidate.getRecruiter() == null || candidate.getRecruiter().getId() == null) {
			throw new IllegalArgumentException("Vui lòng chọn recruiter owner.");
		}

		User recruiter = userRepository.findById(candidate.getRecruiter().getId())
				.orElseThrow(() -> new IllegalArgumentException("Recruiter không tồn tại."));
		candidate.setRecruiter(recruiter);
	}

	private void attachJob(Candidate candidate) {
		if (candidate.getJob() == null || candidate.getJob().getId() == null) {
			return;
		}

		Job job = jobRepository.findById(candidate.getJob().getId())
				.orElseThrow(() -> new IllegalArgumentException("Job không tồn tại."));
		candidate.setJob(job);
	}

}
