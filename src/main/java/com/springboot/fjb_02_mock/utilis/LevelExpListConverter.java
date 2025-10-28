package com.springboot.fjb_02_mock.utilis;



import com.springboot.fjb_02_mock.constraint.LevelExp;
import jakarta.persistence.AttributeConverter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class LevelExpListConverter implements AttributeConverter<List<LevelExp>, String> {

	@Override
	public String convertToDatabaseColumn(List<LevelExp> levelList) {
		if (levelList == null || levelList.isEmpty()) {
			return null; // Use null for empty list
		}
		return levelList.stream().map(LevelExp::name).collect(Collectors.joining(","));
	}

	@Override
	public List<LevelExp> convertToEntityAttribute(String levelExpString) {
		if (levelExpString == null || levelExpString.isEmpty()) {
			return List.of(); // Return an empty list if the string is null or empty
		}
		return Arrays.stream(levelExpString.split(",")).map(LevelExp::valueOf).collect(Collectors.toList());
	}
}
