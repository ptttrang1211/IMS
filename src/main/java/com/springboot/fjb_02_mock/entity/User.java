package com.springboot.fjb_02_mock.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;

import com.springboot.fjb_02_mock.constraint.Department;
import com.springboot.fjb_02_mock.constraint.Gender;
import com.springboot.fjb_02_mock.constraint.Role;
import com.springboot.fjb_02_mock.constraint.UserStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "user_id")
	private Long id;
	
	@Column(name = "user_name")
	private String name;
	
	@Column(name = "user_email")
	private String email;

	@Enumerated(EnumType.STRING)
	@Column(name = "role")
	private Role role;
	
	@Column(name = "account_password")
	private String password;
	
	@Column(name = "date_of_birth")
	private LocalDate dob;
	
	@Column(name = "phone")
	private String phone;

	@Enumerated(EnumType.STRING)
	@Column(name = "status")
	private UserStatus userStatus;
	
	@Column(name = "address")
	private String address;
	
	@Column(name = "gender")
	private Gender gender;
	
	@Column(name = "department")
	private Department department;
	
	@Column(name = "note")
	private String note;


	@OneToMany(mappedBy = "creator", fetch = FetchType.LAZY)
	@JsonIgnore
	private List<InterviewSchedule> interviewSchedules;
	
	@OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
	@JsonIgnore
	private List<InterviewScheduleDetails> interviewScheduleDetails;
	
	@OneToMany(mappedBy = "recruiter", fetch = FetchType.LAZY)
	@JsonIgnore
	private List<Candidate> candidates;

	@OneToMany(mappedBy = "approver", fetch = FetchType.LAZY)
	@JsonIgnore
	private List<Offer> offers;


	@Override
	public String toString() {
		return "User{" +
				"id=" + id +
				", name='" + name + '\'' +
				", email='" + email + '\'' +
				", role=" + role +
				", password='" + password + '\'' +
				", dob=" + dob +
				", phone='" + phone + '\'' +
				", userStatus=" + userStatus +
				", address='" + address + '\'' +
				", gender=" + gender +
				", department=" + department +
				", note='" + note + '\'' +
				'}';
	}
}
