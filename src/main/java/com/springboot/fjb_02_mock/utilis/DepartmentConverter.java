package com.springboot.fjb_02_mock.utilis;
;
import com.springboot.fjb_02_mock.constraint.Department;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class DepartmentConverter implements AttributeConverter<Department, String> {
	@Override
	public String convertToDatabaseColumn(Department department) {
		if (department == null) {
			return null;
		}
		return department.name(); // Convert the enum to its name representation as a String
	}

	@Override
	public Department convertToEntityAttribute(String dbData) {
		if (dbData == null || dbData.isEmpty()) {
			return null;
		}
		try {
			return Department.valueOf(dbData); // Convert the String back to the enum
		} catch (IllegalArgumentException e) {
			throw new RuntimeException("Unknown database value for enum Status: " + dbData, e);
		}
	}
}
