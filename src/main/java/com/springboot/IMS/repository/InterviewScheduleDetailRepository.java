package com.springboot.IMS.repository;



import com.springboot.IMS.entity.InterviewScheduleDetailPK;
import com.springboot.IMS.entity.InterviewSchedule;
import com.springboot.IMS.entity.InterviewScheduleDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewScheduleDetailRepository extends JpaRepository<InterviewScheduleDetails, InterviewScheduleDetailPK> {
    void deleteByInterviewSchedule(InterviewSchedule interviewSchedule);

    List<InterviewScheduleDetails> findByInterviewSchedule_Id(Long interviewScheduleId);
}
