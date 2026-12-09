package ru.chepusov.NauJava.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Кастомный класс исключений.
 * <p>
 *     Используется для удобства работы с исключениями.
 * </p>
 */
public class AppException {
    private String message;
    private static final Logger log = LoggerFactory.getLogger(AppException.class);

    private AppException(String message) {
        this.message = message;
        log.error("Возникла ошибка!!! {}", message);

    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public static AppException create(Throwable e) {
        return new AppException(e.getMessage());
    }

    public static AppException create(String message) {
        return new AppException(message);
    }
}