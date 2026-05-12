package com.springboot.IMS.service.impl;

import com.springboot.IMS.constraint.InterviewStatus;
import com.springboot.IMS.constraint.JobStatus;
import com.springboot.IMS.constraint.Role;
import com.springboot.IMS.constraint.Status;
import com.springboot.IMS.entity.Candidate;
import com.springboot.IMS.entity.InterviewSchedule;
import com.springboot.IMS.entity.Job;
import com.springboot.IMS.entity.Offer;
import com.springboot.IMS.entity.User;
import com.springboot.IMS.exception.ResourceNotFoundException;
import com.springboot.IMS.repository.CandidateRepository;
import com.springboot.IMS.repository.JobRepository;
import com.springboot.IMS.repository.OfferRepository;
import com.springboot.IMS.repository.UserRepository;
import com.springboot.IMS.service.OfferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class OfferServiceImpl implements OfferService {

    @Autowired
    private OfferRepository offerRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Override
    public void saveOffer(Offer offer) {
        if (offer == null || offer.getCandidate() == null || offer.getCandidate().getCandidateId() == null) {
            throw new IllegalArgumentException("Vui lòng chọn candidate hợp lệ để tạo offer.");
        }

        Long candidateId = offer.getCandidate().getCandidateId();
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new IllegalArgumentException("Candidate không tồn tại."));

        InterviewSchedule interviewSchedule = candidate.getInterviewSchedule();
        if (interviewSchedule == null || interviewSchedule.getStatus() != InterviewStatus.PASS) {
            throw new IllegalArgumentException("Chỉ candidate đã pass interview mới được tạo offer.");
        }

        if (offerRepository.existsByCandidateCandidateId(candidateId)) {
            throw new IllegalArgumentException("Candidate này đã có offer trước đó.");
        }

        if (offer.getSalary() <= 0) {
            throw new IllegalArgumentException("Salary phải lớn hơn 0.");
        }

        if (offer.getStartDate() != null && offer.getEndDate() != null
                && offer.getEndDate().isBefore(offer.getStartDate())) {
            throw new IllegalArgumentException("End date không được sớm hơn start date.");
        }

        if (offer.getDueDate() != null && offer.getStartDate() != null
                && offer.getDueDate().isAfter(offer.getStartDate())) {
            throw new IllegalArgumentException("Due date nên trước hoặc bằng start date.");
        }

        offer.setCandidate(candidate);
        offer.setInterviewNote(interviewSchedule.getNote());
        offer.setStatus(Status.WAITING_APPROVAL);

        if (offer.getPosition() == null) {
            offer.setPosition(candidate.getPosition());
        }

        if (offer.getApprover() != null && offer.getApprover().getId() != null) {
            User approver = userRepository.findById(offer.getApprover().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Approver không tồn tại."));
            offer.setApprover(approver);
        } else {
            offer.setApprover(null);
        }

        offerRepository.save(offer);

        candidate.setStatus(Status.WAITING_APPROVAL);
        candidateRepository.save(candidate);
    }

    @Override
    public List<Offer> findAllOffers() {
        return offerRepository.findAllByOrderByOfferIdDesc();
    }

    @Override
    public List<Offer> findVisibleOffers(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return List.of();
        }

        User currentUser = userRepository.findByEmail(authentication.getName());
        if (currentUser != null && currentUser.getRole() == Role.MANAGER) {
            return offerRepository.findByApproverEmailOrderByOfferIdDesc(currentUser.getEmail());
        }

        return findAllOffers();
    }

    @Override
    public Offer getOfferById(Long offerId) {
        return offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer không tồn tại với ID " + offerId));
    }

    @Override
    public Offer approveOffer(Long offerId, String approverEmail) {
        return updateApprovalStatus(offerId, approverEmail, Status.APPROVED_OFFER);
    }

    @Override
    public Offer rejectOffer(Long offerId, String approverEmail) {
        return updateApprovalStatus(offerId, approverEmail, Status.REJECT_OFFER);
    }

    @Override
    public List<Offer> findOffersForExport(LocalDate fromDate, LocalDate toDate, Authentication authentication) {
        List<Offer> offers;
        if (fromDate != null && toDate != null) {
            offers = offerRepository.findByDueDateBetweenOrderByOfferIdDesc(fromDate, toDate);
        } else {
            offers = findAllOffers();
        }

        User currentUser = authentication == null ? null : userRepository.findByEmail(authentication.getName());
        if (currentUser != null && currentUser.getRole() == Role.MANAGER) {
            return offers.stream()
                    .filter(offer -> offer.getApprover() != null && currentUser.getId().equals(offer.getApprover().getId()))
                    .toList();
        }
        return offers;
    }

    private Offer updateApprovalStatus(Long offerId, String approverEmail, Status nextStatus) {
        Offer offer = getOfferById(offerId);
        User actor = userRepository.findByEmail(approverEmail);
        if (actor == null) {
            throw new IllegalArgumentException("Không tìm thấy approver hiện tại.");
        }

        if (actor.getRole() == Role.MANAGER
                && (offer.getApprover() == null || !actor.getId().equals(offer.getApprover().getId()))) {
            throw new IllegalArgumentException("Manager chỉ được phê duyệt offer được assign cho mình.");
        }

        if (offer.getStatus() != Status.WAITING_APPROVAL) {
            throw new IllegalArgumentException("Chỉ offer ở trạng thái WAITING_APPROVAL mới được approve/reject.");
        }

        offer.setStatus(nextStatus);
        offerRepository.save(offer);

        Candidate candidate = offer.getCandidate();
        if (candidate != null) {
            candidate.setStatus(nextStatus);
            candidateRepository.save(candidate);
            if (nextStatus == Status.APPROVED_OFFER) {
                closeCandidateJob(candidate);
            }
        }

        return offer;
    }

    private void closeCandidateJob(Candidate candidate) {
        Job job = candidate.getJob();
        if (job == null) {
            return;
        }

        job.setJobStatus(JobStatus.CLOSED);
        jobRepository.save(job);
    }
}
