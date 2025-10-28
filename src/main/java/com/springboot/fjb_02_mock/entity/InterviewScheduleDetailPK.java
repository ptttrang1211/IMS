package com.springboot.fjb_02_mock.entity;

import java.io.Serializable;
import java.util.Objects;

public class InterviewScheduleDetailPK implements Serializable {

	private Long user;
	private Long interviewSchedule;

	public Long getUser() {
		return user;
	}

	public void setUser(Long user) {
		this.user = user;
	}

	public Long getInterviewSchedule() {
		return interviewSchedule;
	}

	public void setInterviewSchedule(Long interviewSchedule) {
		this.interviewSchedule = interviewSchedule;
	}

	@Override
	public int hashCode() {
		return Objects.hash(interviewSchedule, user);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		InterviewScheduleDetailPK other = (InterviewScheduleDetailPK) obj;
		return Objects.equals(interviewSchedule, other.interviewSchedule) && Objects.equals(user, other.user);
	}

}
