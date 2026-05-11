package com.springboot.IMS.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class BusinessAutomationScheduler {
    private final InterviewScheduleService interviewScheduleService;
    private final JobService jobService;

    public BusinessAutomationScheduler(InterviewScheduleService interviewScheduleService, JobService jobService) {
        this.interviewScheduleService = interviewScheduleService;
        this.jobService = jobService;
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void runMidnightStatusAutomation() {
        interviewScheduleService.markTodayInterviewsInProgress();
        jobService.closeExpiredJobs();
    }

    @Scheduled(cron = "0 0 8 * * *")
    public void sendInterviewReminders() {
        interviewScheduleService.sendTodayInterviewReminders();
    }
}
