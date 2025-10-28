
package com.springboot.fjb_02_mock.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;


@Entity
@Table(name = "interview_schedule_detail")
@IdClass(InterviewScheduleDetailPK.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InterviewScheduleDetails {

	@Id
	@ManyToOne
	@JoinColumn(name = "user_id", referencedColumnName = "user_id")
	private User user;

	@Id
	@ManyToOne
	@JoinColumn(name = "schedule_id", referencedColumnName = "schedule_id")
	private InterviewSchedule interviewSchedule;
	
	@Column(name = "name_interviewer")
	private String nameInterviewer;
	
	@Column(name = "interview_title")
	private String interviewScheduleTitle;
	
	@Column(name = "interview_date")
	private LocalDate interviewDate;

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public InterviewSchedule getInterviewSchedule() {
		return interviewSchedule;
	}

	public void setInterviewSchedule(InterviewSchedule interviewSchedule) {
		this.interviewSchedule = interviewSchedule;
	}

}
