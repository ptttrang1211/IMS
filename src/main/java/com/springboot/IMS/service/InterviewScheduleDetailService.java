package com.springboot.IMS.service;

import com.springboot.IMS.entity.InterviewSchedule;
import com.springboot.IMS.entity.InterviewScheduleDetails;
import com.springboot.IMS.entity.User;
import com.springboot.IMS.repository.InterviewScheduleDetailRepository;
import com.springboot.IMS.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class InterviewScheduleDetailService {
    @Autowired
    InterviewScheduleDetailRepository interviewScheduleDetailRepository;

    @Autowired
    UserRepository userRepository;

    public List<InterviewScheduleDetails> findAllInterviewDetails() {
        return interviewScheduleDetailRepository.findAll();
    }

    public List<InterviewScheduleDetails> findByInterviewScheduleId(Long interviewScheduleId) {
        return interviewScheduleDetailRepository.findByInterviewSchedule_Id(interviewScheduleId);
    }

    public void syncAssignees(InterviewSchedule interviewSchedule, List<Long> assigneeIds) {
        interviewScheduleDetailRepository.deleteByInterviewSchedule(interviewSchedule);

        if (assigneeIds == null || assigneeIds.isEmpty()) {
            return;
        }

        List<User> assignees = userRepository.findAllById(assigneeIds);
        List<InterviewScheduleDetails> details = new ArrayList<>();

        for (User assignee : assignees) {
            InterviewScheduleDetails detail = new InterviewScheduleDetails();
            detail.setUser(assignee);
            detail.setInterviewSchedule(interviewSchedule);
            detail.setNameInterviewer(assignee.getName());
            detail.setInterviewScheduleTitle(interviewSchedule.getTitle());
            detail.setInterviewDate(interviewSchedule.getInterviewDay());
            details.add(detail);
        }

        interviewScheduleDetailRepository.saveAll(details);
    }
}
