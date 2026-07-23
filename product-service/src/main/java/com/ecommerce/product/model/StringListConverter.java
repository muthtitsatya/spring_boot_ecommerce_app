package com.ecommerce.product.model;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.List;

@Converter
public class StringListConverter implements AttributeConverter<List<String>, String> {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	@Override
	public String convertToDatabaseColumn(List<String> attribute) {
		try {
			return attribute == null ? null : MAPPER.writeValueAsString(attribute);
		} catch (Exception ex) {
			throw new IllegalStateException(ex);
		}
	}

	@Override
	public List<String> convertToEntityAttribute(String dbData) {
		if (dbData == null || dbData.isBlank()) {
			return null;
		}
		try {
			return MAPPER.readValue(dbData, new TypeReference<List<String>>() {
			});
		} catch (Exception ex) {
			throw new IllegalStateException(ex);
		}
	}
}
