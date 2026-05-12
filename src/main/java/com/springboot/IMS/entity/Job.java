
package com.springboot.IMS.entity;


import com.springboot.IMS.constraint.Benenfits;
import com.springboot.IMS.constraint.JobStatus;
import com.springboot.IMS.constraint.LevelExp;
import com.springboot.IMS.constraint.Skill;
import com.springboot.IMS.utilis.BenefitConverter;
import com.springboot.IMS.utilis.JobStatusConverter;
import com.springboot.IMS.utilis.LevelExpListConverter;
import com.springboot.IMS.utilis.SkillListConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Job {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "Job title is required.")
	@Column(name = "job_title")
	private String jobTitle;

	@NotNull(message = "Start date is required.")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Column(name = "job_stat_date")
	private LocalDate startDate;

	@NotNull(message = "End date is required.")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Column(name = "job_end_date")
	private LocalDate endDate;

	@NotEmpty(message = "At least one skill is required.")
	@Convert(converter = SkillListConverter.class)
	@Column(name = "skills_require")
	private List<Skill> skillsRequire;

	@NotEmpty(message = "At least one level is required.")
	@Convert(converter = LevelExpListConverter.class)
	@Column(name = "level_require")
	private List<LevelExp> levelRequire;

	@DecimalMin(value = "0.0", inclusive = false, message = "Min salary must be greater than 0.")
	@Column(name = "min_salary")
	private float minSalary;

	@DecimalMin(value = "0.0", inclusive = false, message = "Max salary must be greater than 0.")
	@Column(name = "max_salary")
	private float maxSalary;

	@NotEmpty(message = "At least one benefit is required.")
	@Convert(converter = BenefitConverter.class)
	@Column(name = "job_benefit")
	private List<Benenfits> benenfits;

	@NotBlank(message = "Working address is required.")
	@Column(name = "working_addess")
	private String workingAddress;

	@NotBlank(message = "Description is required.")
	@Column(name = "job_description")
	private String description;

	@NotNull(message = "Job status is required.")
	@Convert(converter = JobStatusConverter.class)
	@Column(name = "job_status")
	private JobStatus jobStatus;

	@OneToMany(mappedBy = "job", fetch = FetchType.LAZY)
	private List<Candidate> candidates;

	@AssertTrue(message = "Start date must be before or equal to end date.")
	public boolean isDateRangeValid() {
		return startDate == null || endDate == null || !startDate.isAfter(endDate);
	}

	@AssertTrue(message = "Min salary must be less than or equal to max salary.")
	public boolean isSalaryRangeValid() {
		return minSalary <= maxSalary;
	}
}
