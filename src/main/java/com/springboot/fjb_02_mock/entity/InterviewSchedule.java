
package com.springboot.fjb_02_mock.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import com.springboot.fjb_02_mock.constraint.InterviewStatus;
import com.springboot.fjb_02_mock.constraint.ResultInterviewSchedule;
import com.springboot.fjb_02_mock.utilis.InterviewStatusConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "interview_schedule")
@Data
@AllArgsConstructor
@NoArgsConstructor

public class InterviewSchedule {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "schedule_id")
	private Long id;

	@Column(name = "schedule_name")
	private String title;

	@Column(name = "schedule")
	private LocalDate schedule;

	@Column(name = "work_location")
	private String location;

	@Column(name = "interview_day")
	private LocalDate interviewDay;

	@Column(name = "time_start")
	private LocalTime startTime;

	@Column(name = "time_end")
	private LocalTime endTime;

	@Column(name = "meeting_id")
	private String meetingId;

	@Column(name = "interview_note")
	private String note;

	@Convert(converter = InterviewStatusConverter.class)
	@Enumerated(EnumType.STRING)
	@Column(name = "interview_status")
	private InterviewStatus status;

	@ManyToOne(fetch = FetchType.LAZY)
	@JsonIgnoreProperties("interviewSchedules")
	private User creator;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "candidate_id", referencedColumnName = "candidateId")
	@JsonIgnore
	private Candidate candidate;

	@OneToMany(mappedBy = "interviewSchedule", fetch = FetchType.LAZY)
	@JsonIgnore
	private List<InterviewScheduleDetails> interviewScheduleDetails;

	@Enumerated(EnumType.STRING)
	@Column(name = "result_interviewSchedule")
	private ResultInterviewSchedule result;
	@Override
	public String toString() {
		return "InterviewSchedule{" +
				", title='" + title + '\'' +
				", schedule=" + schedule +
				", location='" + location + '\'' +
				", interviewDay=" + interviewDay +
				", startTime=" + startTime +
				", endTime=" + endTime +
				", meetingId='" + meetingId + '\'' +
				", note='" + note + '\'' +
				", status=" + status +
				'}';
	}

}
