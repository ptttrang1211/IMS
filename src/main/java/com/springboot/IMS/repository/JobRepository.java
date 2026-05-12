package com.springboot.IMS.repository;

import com.springboot.IMS.constraint.JobStatus;
import com.springboot.IMS.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByJobTitleContainingIgnoreCase(String jobTitle);

    List<Job> findByJobStatus(JobStatus jobStatus);

    List<Job> findByEndDateBeforeAndJobStatusIn(LocalDate endDate, Collection<JobStatus> statuses);
}
