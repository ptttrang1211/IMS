package com.springboot.fjb_02_mock.service;

import com.springboot.fjb_02_mock.entity.InterviewSchedule;

import java.util.List;

public interface InterviewScheduleService {
    String addInterview( InterviewSchedule interviewSchedule);
    List<InterviewSchedule> findAll();

    InterviewSchedule getInterviewScheduleById(Long id);

    String editInterviewSchedule(Long id, InterviewSchedule interviewScheduleUpdate);

    List<InterviewSchedule> searchInterviewSchedules(String searchQuery, Long interviewerId, String status);
}