package com.springboot.fjb_02_mock.utilis;


import com.springboot.fjb_02_mock.constraint.JobStatus;
import jakarta.persistence.AttributeConverter;

public class JobStatusConverter implements AttributeConverter<JobStatus, String> {
	@Override
	public String convertToDatabaseColumn(JobStatus jobStatus) {
		if (jobStatus == null) {
			return null;
		}
		return jobStatus.name(); // Convert the enum to its name representation as a String
	}

	@Override
	public JobStatus convertToEntityAttribute(String dbData) {
		if (dbData == null || dbData.isEmpty()) {
			return null;
		}
		try {
			return JobStatus.valueOf(dbData); // Convert the String back to the enum
		} catch (IllegalArgumentException e) {
			throw new RuntimeException("Unknown database value for enum Status: " + dbData, e);
		}
	}
}
