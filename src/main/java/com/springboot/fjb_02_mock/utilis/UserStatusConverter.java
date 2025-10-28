package com.springboot.fjb_02_mock.utilis;


import com.springboot.fjb_02_mock.constraint.UserStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class UserStatusConverter implements AttributeConverter<UserStatus, String> {
	@Override
	public String convertToDatabaseColumn(UserStatus department) {
		if (department == null) {
			return null;
		}
		return department.name(); // Convert the enum to its name representation as a String
	}

	@Override
	public UserStatus convertToEntityAttribute(String dbData) {
		if (dbData == null || dbData.isEmpty()) {
			return null;
		}
		try {
			return UserStatus.valueOf(dbData); // Convert the String back to the enum
		} catch (IllegalArgumentException e) {
			throw new RuntimeException("Unknown database value for enum Status: " + dbData, e);
		}
	}
}
