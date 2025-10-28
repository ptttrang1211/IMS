package com.springboot.fjb_02_mock.utilis;


import com.springboot.fjb_02_mock.constraint.Level;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class LevelConverter implements AttributeConverter<Level, String> {
	
	@Override
    public String convertToDatabaseColumn(Level level){
        if (level == null) {
            return null;
        }
        return level.name(); // Convert the enum to its name representation as a String
    }

    @Override
    public Level convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        try {
            return Level.valueOf(dbData); // Convert the String back to the enum
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Unknown database value for enum Status: " + dbData, e);
        }
    }
}
