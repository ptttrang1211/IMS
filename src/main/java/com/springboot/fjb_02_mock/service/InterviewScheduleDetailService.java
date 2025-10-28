package com.springboot.fjb_02_mock.service;

import com.springboot.fjb_02_mock.entity.InterviewScheduleDetails;
import com.springboot.fjb_02_mock.repository.InterviewScheduleDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InterviewScheduleDetailService {
    @Autowired
    InterviewScheduleDetailRepository interviewScheduleDetailRepository;
    public List<InterviewScheduleDetails> findAllInterviewDetails() {
        return interviewScheduleDetailRepository.findAll();
    }
}
