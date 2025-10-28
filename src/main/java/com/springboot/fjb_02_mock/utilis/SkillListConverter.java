package com.springboot.fjb_02_mock.utilis;
import com.springboot.fjb_02_mock.constraint.Skill;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Converter(autoApply = false)
public class SkillListConverter implements AttributeConverter<List<Skill>, String> {
	
	@Override
    public String convertToDatabaseColumn(List<Skill> skillList) {
        if (skillList == null || skillList.isEmpty()) {
            return null; // Use null for empty list
        }
        return skillList.stream()
                .map(Skill::name)
                .collect(Collectors.joining(","));
    }

    @Override
    public List<Skill> convertToEntityAttribute(String skillsString) {
        if (skillsString == null || skillsString.isEmpty()) {
            return List.of(); // Return an empty list if the string is null or empty
        }
        return Arrays.stream(skillsString.split(","))
                .map(Skill::valueOf)
                .collect(Collectors.toList());
    }
}
