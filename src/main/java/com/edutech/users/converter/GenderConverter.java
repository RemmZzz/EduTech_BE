package com.edutech.users.converter;

import com.edutech.users.enums.Gender;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class GenderConverter implements AttributeConverter<Gender, String> {
    @Override
    public String convertToDatabaseColumn(Gender attribute) {
        return attribute == null ? null : attribute.name();
    }
    @Override
    public Gender convertToEntityAttribute(String dbData) {
        return dbData == null ? null : Gender.from(dbData);
    }
}
