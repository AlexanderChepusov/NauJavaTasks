package ru.chepusov.NauJava.controller;

import jakarta.validation.Valid;
import org.bouncycastle.crypto.engines.EthereumIESEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;
import ru.chepusov.NauJava.config.Config;
import ru.chepusov.NauJava.entities.Account;
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.repository.AccountRepository;
import ru.chepusov.NauJava.repository.UserRepository;

import java.time.*;

/**
 * Контроллер специфических операций авторизованного пользователя.
 * <p>
 *     Передает в модель актуальные данные для представления
 *     его профиля. Приходится "обновлять" пользователя запросом
 *     к БД, т.к. при создании нового счета он может сразу не
 *     отображаться.
 *     POST-запрос создает новый банковский счет для пользователя.
 * </p>
 */

@Controller
@RequestMapping("/")
public class CurrentUserController {
    private final UserRepository userRep;
    private final AccountRepository accRep;

    private final Config config;

    private static final Logger log = LoggerFactory.getLogger(CurrentUserController.class);

    public CurrentUserController(UserRepository userRep, AccountRepository accRep, Config config) {
        this.userRep = userRep;
        this.accRep = accRep;
        this.config = config;
    }

    @GetMapping("/profile")
    public String showProfile(@AuthenticationPrincipal User currentUser, Model model) {
        // currentUser уже содержит данные авторизованного пользователя
        //Получаем данные из базы, т.к. currentUser может быть кэширован
        User freshUser = userRep.findByLogin(currentUser.getLogin());
        model.addAttribute("currentUser", freshUser);
        return "profile";
    }

    @PostMapping("/newAccount")
    public String createAccountForUser(@Valid @ModelAttribute Account acc, Errors errors, @RequestParam String expDate, Model model) {
        if (errors.hasErrors()) {
            log.error("Не введено название счета");
            model.addAttribute("errorMessage", "Введите название счета!");
            return "error";
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.isAuthenticated() && !(auth.getPrincipal() instanceof String)) {
            //Обрабатываем дату-время
            if (expDate.isBlank()) {
                log.warn("Не введен срок действия карты - будет по умолчанию 1 января 2100 года.");
                expDate = "2100-01-01"; //заглушка, чтобы не падало из-за пустой даты
            }
            LocalDateTime localDate = LocalDate.parse(expDate).atStartOfDay();
            // Добавляем часовой пояс (например, +05:00 Екатеринбург) или берем из конфигурационного файла
            ZoneOffset offset = ZoneOffset.ofHours(config.getTimeZone());
            // Создаем OffsetDateTime
            OffsetDateTime offsetDateTime = OffsetDateTime.of(localDate, offset);
            acc.setUser((User)auth.getPrincipal());
            acc.setExpirationDate(offsetDateTime);
            log.warn("Пользователь {} создает счет.", acc.getUser().getLogin());
            accRep.save(acc);
            log.info("{} #{} добавил счет {}", ((User) auth.getPrincipal()).getLogin(), ((User) auth.getPrincipal()).getId(), acc);
            return "redirect:/profile";
        }
        return "redirect:/login";
    }
}
