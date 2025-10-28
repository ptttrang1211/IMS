package com.springboot.fjb_02_mock.utilis;


import com.springboot.fjb_02_mock.constraint.InterviewStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class InterviewStatusConverter implements AttributeConverter<InterviewStatus, String> {
	@Override
	public String convertToDatabaseColumn(InterviewStatus interviewStatus) {
		if (interviewStatus == null) {
			return null;
		}
		return interviewStatus.name(); // Chuyển đổi enum thành chuỗi
	}

	@Override
	public InterviewStatus convertToEntityAttribute(String dbData) {
		if (dbData == null || dbData.isEmpty()) {
			return null;
		}
		try {
			return InterviewStatus.valueOf(dbData); // Chuyển đổi chuỗi trở lại thành enum
		} catch (IllegalArgumentException e) {
			throw new RuntimeException("Unknown database value for enum InterviewStatus: " + dbData, e);
		}
	}
}