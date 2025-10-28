
package com.springboot.fjb_02_mock.entity;


import com.springboot.fjb_02_mock.constraint.Benenfits;
import com.springboot.fjb_02_mock.constraint.JobStatus;
import com.springboot.fjb_02_mock.constraint.LevelExp;
import com.springboot.fjb_02_mock.constraint.Skill;
import com.springboot.fjb_02_mock.utilis.BenefitConverter;
import com.springboot.fjb_02_mock.utilis.JobStatusConverter;
import com.springboot.fjb_02_mock.utilis.LevelExpListConverter;
import com.springboot.fjb_02_mock.utilis.SkillListConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
	
	@Column(name = "job_stat_date")
	private LocalDate startDate;
	
	@Column(name = "job_end_date")
	private LocalDate endDate;
	
	@Convert(converter = SkillListConverter.class)
	@Column(name = "skills_require")
	private List<Skill> skillsRequire;
	
	@Convert(converter = LevelExpListConverter.class)
	@Column(name = "level_require")
	private List<LevelExp> levelRequire;
	
	@Column(name = "min_salary")
	private float minSalary;
	
	@Column(name = "max_salary")
	private float maxSalary;
	
	@Convert(converter = BenefitConverter.class)
	@Column(name = "job_benefit")
	private List<Benenfits> benenfits;
	
	@Column(name = "working_addess")
	private String workingAddress;
	
	@Column(name = "job_description")
	private String description;
	
	@Convert(converter = JobStatusConverter.class)
	@Column(name = "job_status")
	private JobStatus jobStatus;
	
}
