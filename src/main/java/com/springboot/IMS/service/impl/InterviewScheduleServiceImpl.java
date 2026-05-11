package com.springboot.IMS.service.impl;

import com.springboot.IMS.constraint.InterviewStatus;
import com.springboot.IMS.constraint.JobStatus;
import com.springboot.IMS.constraint.Status;
import com.springboot.IMS.entity.Candidate;
import com.springboot.IMS.entity.InterviewSchedule;
import com.springboot.IMS.entity.Job;
import com.springboot.IMS.entity.User;
import com.springboot.IMS.repository.CandidateRepository;
import com.springboot.IMS.repository.InterviewScheduleRepository;
import com.springboot.IMS.repository.JobRepository;
import com.springboot.IMS.repository.UserRepository;
import com.springboot.IMS.service.EmailService;
import com.springboot.IMS.service.InterviewScheduleService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class InterviewScheduleServiceImpl implements InterviewScheduleService {
    @Autowired
    private InterviewScheduleRepository interviewScheduleRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private EmailService emailService;

    @Override
    public List<InterviewSchedule> findAll() {
        return interviewScheduleRepository.findAll();
    }

    @Override
    public InterviewSchedule addInterview(InterviewSchedule interviewSchedule) {
        validateInterviewSchedule(interviewSchedule);
        validateNewInterviewDay(interviewSchedule);
        attachManagedReferences(interviewSchedule);
        validateCandidateAvailability(interviewSchedule.getCandidate(), null);

        if (interviewSchedule.getStatus() == null) {
            interviewSchedule.setStatus(InterviewStatus.OPEN);
        }

        InterviewSchedule savedInterviewSchedule = interviewScheduleRepository.save(interviewSchedule);
        markCandidateJobInProgress(savedInterviewSchedule.getCandidate());
        syncCandidateStatus(savedInterviewSchedule);
        return savedInterviewSchedule;
    }

    @Override
    public InterviewSchedule getInterviewScheduleById(Long id) {
        return interviewScheduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy lịch phỏng vấn với ID: " + id));
    }

    @Override
    public InterviewSchedule editInterviewSchedule(Long id, InterviewSchedule interviewScheduleUpdate) {
        InterviewSchedule existingInterviewSchedule = interviewScheduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy lịch phỏng vấn với ID: " + id));

        validateEditable(existingInterviewSchedule, interviewScheduleUpdate);
        validateInterviewSchedule(interviewScheduleUpdate);
        attachManagedReferences(interviewScheduleUpdate);
        validateCandidateAvailability(interviewScheduleUpdate.getCandidate(), id);

        existingInterviewSchedule.setTitle(interviewScheduleUpdate.getTitle().trim());
        existingInterviewSchedule.setCandidate(interviewScheduleUpdate.getCandidate());
        existingInterviewSchedule.setInterviewDay(interviewScheduleUpdate.getInterviewDay());
        existingInterviewSchedule.setStartTime(interviewScheduleUpdate.getStartTime());
        existingInterviewSchedule.setEndTime(interviewScheduleUpdate.getEndTime());
        existingInterviewSchedule.setNote(interviewScheduleUpdate.getNote());
        existingInterviewSchedule.setStatus(interviewScheduleUpdate.getStatus() == null ? InterviewStatus.OPEN : interviewScheduleUpdate.getStatus());
        existingInterviewSchedule.setMeetingId(interviewScheduleUpdate.getMeetingId());
        existingInterviewSchedule.setCreator(interviewScheduleUpdate.getCreator());
        existingInterviewSchedule.setLocation(interviewScheduleUpdate.getLocation());

        InterviewSchedule savedInterviewSchedule = interviewScheduleRepository.save(existingInterviewSchedule);
        syncCandidateStatus(savedInterviewSchedule);
        return savedInterviewSchedule;
    }

    @Override
    public List<InterviewSchedule> searchInterviewSchedules(String searchQuery, Long interviewerId, String status) {
        return interviewScheduleRepository.searchInterviewSchedules(searchQuery, interviewerId, parseStatus(status));
    }

    @Override
    public InterviewSchedule submitResult(Long id, String result, String note, String interviewerEmail) {
        InterviewSchedule interviewSchedule = interviewScheduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy lịch phỏng vấn với ID: " + id));
        User interviewer = userRepository.findByEmail(interviewerEmail);
        if (interviewer == null) {
            throw new IllegalArgumentException("Không tìm thấy interviewer hiện tại.");
        }

        boolean assigned = interviewSchedule.getInterviewScheduleDetails() != null
                && interviewSchedule.getInterviewScheduleDetails().stream()
                .anyMatch(detail -> detail.getUser() != null && interviewer.getId().equals(detail.getUser().getId()));
        if (!assigned) {
            throw new IllegalArgumentException("Bạn chỉ được submit result cho lịch được assign cho mình.");
        }

        InterviewStatus resultStatus = parseStatus(result);
        if (resultStatus != InterviewStatus.PASS && resultStatus != InterviewStatus.FAIL && resultStatus != InterviewStatus.CANCEL) {
            throw new IllegalArgumentException("Result chỉ được là PASS, FAIL hoặc CANCEL.");
        }

        if (interviewSchedule.getStatus() == InterviewStatus.PASS || interviewSchedule.getStatus() == InterviewStatus.FAIL) {
            throw new IllegalArgumentException("Lịch này đã có result, không thể submit lại.");
        }

        interviewSchedule.setStatus(resultStatus);
        interviewSchedule.setNote(note);
        InterviewSchedule savedInterviewSchedule = interviewScheduleRepository.save(interviewSchedule);
        syncCandidateStatus(savedInterviewSchedule);
        return savedInterviewSchedule;
    }

    private void validateInterviewSchedule(InterviewSchedule interviewSchedule) {
        if (interviewSchedule.getTitle() == null || interviewSchedule.getTitle().isBlank()) {
            throw new IllegalArgumentException("Schedule title không được để trống.");
        }

        if (interviewSchedule.getCandidate() == null || interviewSchedule.getCandidate().getCandidateId() == null) {
            throw new IllegalArgumentException("Vui lòng chọn candidate.");
        }

        if (interviewSchedule.getCreator() == null || interviewSchedule.getCreator().getId() == null) {
            throw new IllegalArgumentException("Vui lòng chọn recruiter owner.");
        }

        if (interviewSchedule.getInterviewDay() == null) {
            throw new IllegalArgumentException("Vui lòng chọn ngày phỏng vấn.");
        }

        if (interviewSchedule.getStartTime() == null || interviewSchedule.getEndTime() == null) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ giờ bắt đầu và kết thúc.");
        }

        if (!interviewSchedule.getEndTime().isAfter(interviewSchedule.getStartTime())) {
            throw new IllegalArgumentException("Giờ kết thúc phải sau giờ bắt đầu.");
        }
    }

    private void validateNewInterviewDay(InterviewSchedule interviewSchedule) {
        if (interviewSchedule.getInterviewDay().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày phỏng vấn phải lớn hơn hoặc bằng ngày hiện tại.");
        }
    }

    private void validateEditable(InterviewSchedule existingInterviewSchedule, InterviewSchedule interviewScheduleUpdate) {
        InterviewStatus existingStatus = existingInterviewSchedule.getStatus();
        InterviewStatus nextStatus = interviewScheduleUpdate.getStatus();

        if (existingStatus == InterviewStatus.PASS || existingStatus == InterviewStatus.FAIL) {
            throw new IllegalArgumentException("Không thể chỉnh sửa lịch sau khi interviewer đã submit result.");
        }

        if (existingStatus == InterviewStatus.CANCEL && nextStatus != InterviewStatus.OPEN) {
            throw new IllegalArgumentException("Lịch đã cancel chỉ được chuyển về OPEN để phỏng vấn lại.");
        }
    }

    private void attachManagedReferences(InterviewSchedule interviewSchedule) {
        Candidate candidate = candidateRepository.findById(interviewSchedule.getCandidate().getCandidateId())
                .orElseThrow(() -> new IllegalArgumentException("Candidate không tồn tại."));
        User creator = userRepository.findById(interviewSchedule.getCreator().getId())
                .orElseThrow(() -> new IllegalArgumentException("Recruiter owner không tồn tại."));

        interviewSchedule.setCandidate(candidate);
        interviewSchedule.setCreator(creator);
    }

    private InterviewStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }

        try {
            return InterviewStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Status interview không hợp lệ.");
        }
    }

    private void validateCandidateAvailability(Candidate candidate, Long currentScheduleId) {
        InterviewSchedule existingSchedule = candidate.getInterviewSchedule();
        if (existingSchedule == null || existingSchedule.getId() == null) {
            return;
        }

        if (currentScheduleId == null || !existingSchedule.getId().equals(currentScheduleId)) {
            throw new IllegalArgumentException("Candidate này đã có interview schedule khác.");
        }
    }

    private void syncCandidateStatus(InterviewSchedule interviewSchedule) {
        Candidate candidate = interviewSchedule.getCandidate();
        if (candidate == null) {
            return;
        }

        InterviewStatus interviewStatus = interviewSchedule.getStatus();
        if (interviewStatus == InterviewStatus.PASS) {
            candidate.setStatus(Status.PASSED);
        } else if (interviewStatus == InterviewStatus.FAIL) {
            candidate.setStatus(Status.FAILED_INTERVIEW);
        } else if (interviewStatus == InterviewStatus.CANCEL) {
            candidate.setStatus(Status.CANCELLED);
        } else if (interviewStatus == InterviewStatus.IN_PROGRESS) {
            candidate.setStatus(Status.IN_PROGRESS);
        } else {
            candidate.setStatus(Status.WAITING_INTERVIEW);
        }

        candidateRepository.save(candidate);
    }

    private void markCandidateJobInProgress(Candidate candidate) {
        if (candidate == null || candidate.getJob() == null) {
            return;
        }

        Job job = candidate.getJob();
        if (job.getJobStatus() == JobStatus.OPEN) {
            job.setJobStatus(JobStatus.IN_PROGRESS);
            jobRepository.save(job);
        }
    }

    @Override
    public int markTodayInterviewsInProgress() {
        List<InterviewSchedule> schedules = interviewScheduleRepository.findByInterviewDayLessThanEqualAndStatus(
                LocalDate.now(),
                InterviewStatus.OPEN
        );

        schedules.forEach(schedule -> {
            schedule.setStatus(InterviewStatus.IN_PROGRESS);
            syncCandidateStatus(schedule);
        });
        interviewScheduleRepository.saveAll(schedules);
        return schedules.size();
    }

    @Override
    public int sendTodayInterviewReminders() {
        List<InterviewSchedule> schedules = interviewScheduleRepository.findByInterviewDayAndStatusIn(
                LocalDate.now(),
                List.of(InterviewStatus.OPEN, InterviewStatus.IN_PROGRESS)
        );

        int sentCount = 0;
        for (InterviewSchedule schedule : schedules) {
            if (schedule.getInterviewScheduleDetails() == null) {
                continue;
            }

            for (var detail : schedule.getInterviewScheduleDetails()) {
                User interviewer = detail.getUser();
                if (interviewer == null || interviewer.getEmail() == null || interviewer.getEmail().isBlank()) {
                    continue;
                }

                try {
                    emailService.sendInterviewReminder(
                            interviewer.getEmail(),
                            interviewer.getName() == null ? "Interviewer" : interviewer.getName(),
                            schedule.getTitle(),
                            schedule.getCandidate() == null ? "-" : schedule.getCandidate().getFullName(),
                            schedule.getInterviewDay() + " " + schedule.getStartTime() + " - " + schedule.getEndTime()
                    );
                    sentCount++;
                } catch (RuntimeException ignored) {
                    // Mail configuration should not stop status automation.
                }
            }
        }
        return sentCount;
    }
}
