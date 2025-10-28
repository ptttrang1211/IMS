package com.springboot.fjb_02_mock.repository;



import com.springboot.fjb_02_mock.entity.InterviewScheduleDetailPK;
import com.springboot.fjb_02_mock.entity.InterviewScheduleDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InterviewScheduleDetailRepository extends JpaRepository<InterviewScheduleDetails, InterviewScheduleDetailPK> {
}
