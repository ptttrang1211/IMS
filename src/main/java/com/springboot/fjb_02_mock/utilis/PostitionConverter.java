package com.springboot.fjb_02_mock.utilis;

import com.springboot.fjb_02_mock.constraint.Position;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class PostitionConverter implements AttributeConverter<Position, String> {
	
	@Override
    public String convertToDatabaseColumn(Position position){
        if (position == null) {
            return null;
        }
        return position.name(); // Convert the enum to its name representation as a String
    }

    @Override
    public Position convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        try {
            return Position.valueOf(dbData); // Convert the String back to the enum
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Unknown database value for enum Status: " + dbData, e);
        }
    }
}
