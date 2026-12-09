package ru.chepusov.NauJava.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Контроллер домашней страницы.
 * <p>
 *     Реализует эндпоинты для начала работы с приложением,
 *     перенаправляющие на домашнюю страницу, где можно
 *     осуществить вход, получить список логинов пользователей,
 *     пройти процедуру регистрации или авторизации.
 * </p>
 */
@Controller
@RequestMapping("/")
public class HomeController {

    @GetMapping({"/", "/index",  "/home"})
    public String goHomepage() {
        return "home";
    }

    @GetMapping("/login")
    public String goToLogin() {
        return "login";
    }
}
