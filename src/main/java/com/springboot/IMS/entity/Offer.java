package com.springboot.IMS.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import com.springboot.IMS.constraint.*;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "offer")
@Data
public class Offer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long offerId;

	@Enumerated(EnumType.STRING)
	@Column(name = "position")
	private Position position;

	@Enumerated(EnumType.STRING)
	@Column(name = "status")
	private Status status;

	@Enumerated(EnumType.STRING)
	@Column(name = "contract_type")
	private ContractType contractType;

	@Enumerated(EnumType.STRING)
	@Column(name = "candidate_level")
	private LevelExp levelExp;

	@Enumerated(EnumType.STRING)
	@Column(name = "department")
	private Department department;

	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Column(name = "due_date")
	private LocalDate dueDate;

	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Column(name = "start_date")
	private LocalDate startDate;

	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Column(name = "end_date")
	private LocalDate endDate;

	@Column(name = "salary")
	private float salary;

	@Column(name = "note")
	private String note;

	@Column(name = "interview_note")
	private String interviewNote;

	@ManyToOne(fetch = FetchType.LAZY)
	@JsonIgnoreProperties("offers")
	private User approver;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "candidate_id", referencedColumnName = "candidateId")
	@JsonIgnoreProperties("offer")
	private Candidate candidate;

}
