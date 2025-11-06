package com.edutech.users.converter;

import com.edutech.users.enums.Role;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class RoleConverter implements AttributeConverter<Role, String> {
    @Override public String convertToDatabaseColumn(Role attribute) {
        return attribute == null ? null : attribute.name();
    }
    @Override public Role convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        try { return Role.valueOf(dbData.trim().toUpperCase()); }
        catch (IllegalArgumentException ex) { return Role.USER; } // fallback an toàn
    }
}
