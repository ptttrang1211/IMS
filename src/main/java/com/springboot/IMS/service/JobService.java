package com.springboot.IMS.service;

import com.springboot.IMS.entity.Job;

import java.util.List;

public interface JobService {
    List<Job> getAllJobs();
    Job getJobById(Long id);
    void updateJob(Job job);
    void deleteJob(Long id);
    void save(Job job);
    int importJobs(List<Job> jobs);
    List<Job> findByJobTitle(String jobTitle);
    List<Job> findByJobStatus(String joStatus);
    int closeExpiredJobs();
}
