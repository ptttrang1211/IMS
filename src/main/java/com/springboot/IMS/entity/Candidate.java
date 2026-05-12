
package com.springboot.IMS.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import com.springboot.IMS.constraint.*;
import com.springboot.IMS.utilis.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;


@Entity
@Table(name = "candidates")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Candidate {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long candidateId;
	
	@NotBlank(message = "Full name is required.")
	@Column(name = "candidate_full_name")
	private String fullName;
	
	@NotNull(message = "Date of birth is required.")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Column(name = "candidate_dob")
	private LocalDate dob;
	
	@NotBlank(message = "Phone is required.")
	@Column(name = "candidate_phone")
	private String phone;
	
	@NotBlank(message = "Email is required.")
	@Email(message = "Email format is invalid.")
	@Column(name = "candicate_email")
	private String email;
	
	@Column(name = "candidate_address")
	private String address;
	
	@Convert(converter = GenderConverter.class)
	@Column(name = "candidate_gender")
	private Gender gender;
	
	@Lob
	@Column(name = "candidate_cv", nullable = true)
	private byte[] cv;
	
	@Convert(converter = PostitionConverter.class)
	@Column(name = "candidate_position")
	private Position position;
	
	@Convert(converter = SkillListConverter.class)
	@Column(name = "candidate_skill")
	private List<Skill> skills;
	
	@Convert(converter = StatusConverter.class)
	@Column (name = "candidate_status")
	private Status status;
	
	@Column(name = "candidate_year_exp")
	private Integer yearOfExp;
	
	@Convert(converter = LevelConverter.class)
	@Column(name = "candidate_level")
	private Level level;
	
	@Column(name = "candidate_note")
	private String note;

	@ManyToOne(fetch = FetchType.LAZY)
	@JsonIgnoreProperties("candidates")
	private User recruiter;

	@ManyToOne(fetch = FetchType.LAZY)
	@JsonIgnoreProperties("candidates")
	private Job job;

	@OneToOne(mappedBy = "candidate", fetch = FetchType.LAZY )
	@JsonIgnore
	private InterviewSchedule interviewSchedule;
	
	@OneToOne(mappedBy = "candidate", fetch = FetchType.LAZY)
	@JsonIgnore
	private Offer offer;



	@Override
	public String toString() {
		return "Candidate{" +
				"candidateId=" + candidateId +
				", fullName='" + fullName + '\'' +
				", dob=" + dob +
				", phone='" + phone + '\'' +
				", email='" + email + '\'' +
				", address='" + address + '\'' +
				", gender=" + gender +
				", cv=" + Arrays.toString(cv) +
				", position=" + position +
				", skills=" + skills +
				", status=" + status +
				", yearOfExp=" + yearOfExp +
				", level=" + level +
				", note='" + note + '\'' +
				", recruiter=" + recruiter +
				", job=" + (job == null ? null : job.getId()) +
				'}';
	}

}
