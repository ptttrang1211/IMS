
package com.springboot.fjb_02_mock.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import com.springboot.fjb_02_mock.constraint.*;
import com.springboot.fjb_02_mock.utilis.*;
import jakarta.persistence.*;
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
	
	@Column(name = "candidate_full_name")
	private String fullName;
	
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Column(name = "candidate_dob")
	private LocalDate dob;
	
	@Column(name = "candidate_phone")
	private String phone;
	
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
				'}';
	}
}
