package com.springboot.IMS.service;

import com.springboot.IMS.entity.InterviewSchedule;

import java.util.List;

public interface InterviewScheduleService {
    InterviewSchedule addInterview(InterviewSchedule interviewSchedule);
    List<InterviewSchedule> findAll();

    InterviewSchedule getInterviewScheduleById(Long id);

    InterviewSchedule editInterviewSchedule(Long id, InterviewSchedule interviewScheduleUpdate);

    List<InterviewSchedule> searchInterviewSchedules(String searchQuery, Long interviewerId, String status);

    InterviewSchedule submitResult(Long id, String result, String note, String interviewerEmail);

    int markTodayInterviewsInProgress();

    int sendTodayInterviewReminders();
}
