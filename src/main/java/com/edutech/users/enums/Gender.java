package com.edutech.users.enums;

public enum Gender {
    MALE, FEMALE, OTHER;

    public static Gender from(String s) {
        if (s == null) return null;
        try { return Gender.valueOf(s.trim().toUpperCase()); }
        catch (IllegalArgumentException ex) { return null; }
    }
}
