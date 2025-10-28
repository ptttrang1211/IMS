package com.springboot.fjb_02_mock.utilis;
import com.springboot.fjb_02_mock.constraint.Status;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class StatusConverter implements AttributeConverter<Status, String> {

	@Override
    public String convertToDatabaseColumn(Status status) {
        if (status == null) {
            return null;
        }
        return status.name(); // Convert the enum to its name representation as a String
    }

    @Override
    public Status convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        try {
            return Status.valueOf(dbData); // Convert the String back to the enum
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Unknown database value for enum Status: " + dbData, e);
        }
    }
}
