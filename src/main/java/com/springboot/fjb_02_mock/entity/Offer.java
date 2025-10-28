package com.springboot.fjb_02_mock.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import com.springboot.fjb_02_mock.constraint.*;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "offer")
@Data
public class Offer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long offerId;

	@Column(name = "position")
	private Position position;

	@Column(name = "status")
	private Status status;

	@Column(name = "contract_type")
	private ContractType contractType;

	@Column(name = "candidate_level")
	private LevelExp levelExp;

	@Column(name = "department")
	private Department department;

	@Column(name = "due_date")
	private LocalDate dueDate;

	@Column(name = "start_date")
	private LocalDate startDate;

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
