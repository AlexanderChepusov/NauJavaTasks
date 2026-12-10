package ru.chepusov.NauJava.entities;

/**
 * Сущность "роль пользователя".
 * <p>
 * Используется для реализации различных сценариев
 * доступа групп пользователей (администраторов,
 * простых пользователей и т.п.).
 * </p>
 */
public enum Role {
    USER,
    ADMIN,
    CREATOR;

    public static Role getRole(String str) {
        if (str == null || str.isBlank()) {
            return USER;
        }
        try {
            return Role.valueOf(str.toUpperCase());
        } catch (IllegalArgumentException e) {
            return USER;
        }
    }
}
