package com.springboot.fjb_02_mock.utilis;


import com.springboot.fjb_02_mock.constraint.Role;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class RoleConverter implements AttributeConverter<Role, String> {
	@Override
	public String convertToDatabaseColumn(Role role) {
		if (role == null) {
			return null;
		}
		return role.name(); // Convert the enum to its name representation as a String
	}

	@Override
	public Role convertToEntityAttribute(String dbData) {
		if (dbData == null || dbData.isEmpty()) {
			return null;
		}
		try {
			return Role.valueOf(dbData); // Convert the String back to the enum
		} catch (IllegalArgumentException e) {
			throw new RuntimeException("Unknown database value for enum Status: " + dbData, e);
		}
	}
}
