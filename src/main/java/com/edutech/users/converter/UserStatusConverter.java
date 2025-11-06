package com.edutech.users.converter;

import com.edutech.users.enums.UserStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class UserStatusConverter implements AttributeConverter<UserStatus, String> {
    @Override public String convertToDatabaseColumn(UserStatus attribute) {
        return attribute == null ? null : attribute.name();
    }
    @Override public UserStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        try { return UserStatus.valueOf(dbData.trim().toUpperCase()); }
        catch (IllegalArgumentException ex) { return UserStatus.PENDING; } // fallback
    }
}
