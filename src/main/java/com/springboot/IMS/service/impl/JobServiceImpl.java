package com.springboot.IMS.service.impl;

import com.springboot.IMS.constraint.JobStatus;
import com.springboot.IMS.entity.Job;
import com.springboot.IMS.repository.JobRepository;
import com.springboot.IMS.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
public class JobServiceImpl implements JobService {
    @Autowired
    private JobRepository jobRepository;

    @Override
    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    @Override
    public Job getJobById(Long id) {
        return jobRepository.findById(id).orElse(null);
    }

    @Override
    public void updateJob(Job job) {
        jobRepository.save(job);
    }

    @Override
    public void deleteJob(Long id) {
        jobRepository.deleteById(id);
    }

    @Override
    public void save(Job job) {
        if (job.getJobStatus() == null) {
            job.setJobStatus(JobStatus.OPEN);
        }
        jobRepository.save(job);
    }

    @Override
    public int importJobs(List<Job> jobs) {
        jobs.forEach(job -> {
            if (job.getJobStatus() == null) {
                job.setJobStatus(JobStatus.OPEN);
            }
        });
        jobRepository.saveAll(jobs);
        return jobs.size();
    }

    @Override
    public List<Job> findByJobTitle(String jobTitle) {
        return jobRepository.findByJobTitleContainingIgnoreCase(jobTitle);
    }

    @Override
    public List<Job> findByJobStatus(String jobStatus) {
        if (jobStatus == null || jobStatus.isEmpty()) {
            return jobRepository.findAll();
        }

        try {
            JobStatus status = JobStatus.valueOf(jobStatus.trim().toUpperCase());
            return jobRepository.findByJobStatus(status);
        } catch (IllegalArgumentException e) {
            return Collections.emptyList();
        }
    }

    @Override
    public int closeExpiredJobs() {
        List<Job> expiredJobs = jobRepository.findByEndDateBeforeAndJobStatusIn(
                LocalDate.now(),
                List.of(JobStatus.OPEN, JobStatus.IN_PROGRESS)
        );

        expiredJobs.forEach(job -> job.setJobStatus(JobStatus.CLOSED));
        jobRepository.saveAll(expiredJobs);
        return expiredJobs.size();
    }
}
