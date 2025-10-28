package com.springboot.fjb_02_mock.utilis;



import com.springboot.fjb_02_mock.constraint.Benenfits;
import jakarta.persistence.AttributeConverter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class BenefitConverter implements AttributeConverter<List<Benenfits>, String> {
	@Override
    public String convertToDatabaseColumn(List<Benenfits> benefitList) {
        if (benefitList == null || benefitList.isEmpty()) {
            return null; // Use null for empty list
        }
        return benefitList.stream()
                .map(Benenfits::name)
                .collect(Collectors.joining(","));
    }

    @Override
    public List<Benenfits> convertToEntityAttribute(String benefitsString) {
        if (benefitsString == null || benefitsString.isEmpty()) {
            return List.of(); // Return an empty list if the string is null or empty
        }
        return Arrays.stream(benefitsString.split(","))
                .map(Benenfits::valueOf)
                .collect(Collectors.toList());
    }
}
