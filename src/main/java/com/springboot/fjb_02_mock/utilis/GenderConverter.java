package com.springboot.fjb_02_mock.utilis;


import com.springboot.fjb_02_mock.constraint.Gender;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class GenderConverter implements AttributeConverter<Gender, String> {

	@Override
    public String convertToDatabaseColumn(Gender gender){
        if (gender == null) {
            return null;
        }
        return gender.name(); // Convert the enum to its name representation as a String
    }

    @Override
    public Gender convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        try {
            return Gender.valueOf(dbData); // Convert the String back to the enum
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Unknown database value for enum Status: " + dbData, e);
        }
    }

}
