package ru.chepusov.NauJava.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.chepusov.NauJava.entities.Role;
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.repository.UserRepository;

import java.lang.Exception;
import java.util.List;
import java.util.Locale;

/**
 * Контроллер создания нового пользователя.
 * <p>
 *     Подготавливает данные для регистрации нового
 *     пользователя и создания новой записи в БД.
 * </p>
 *
 */
@Controller
@RequestMapping("/register")
public class UserRegistrationController {
    private final UserRepository userRep;
    private PasswordEncoder passwordEncoder;
    private static final Logger log = LoggerFactory.getLogger(UserRegistrationController.class);


    public UserRegistrationController(UserRepository userRep, PasswordEncoder passwordEncoder) {
        this.userRep = userRep;
        this.passwordEncoder = passwordEncoder;
    }

    //переход по "./register"
    @GetMapping
    public String registerNewUser(Model model) {
        User user = new User();
        model.addAttribute("user", user);
        return "registration";
    }

    /**
     * Создает нового пользователя на базе данных из HTML-формы.
     * Логин переводится в нижний регистр, проверяется совпадение
     * 2 полей паролей во избежание опечаток. После создания
     * учетной записи пользователь направляется на страничку
     * своего профиля, где может добавить банковские счета и
     * после этого вносить свои финансовые операции.
     *
     * @param user пользователь, формируемый моделью MVC
     * @param confirm подтверждение пароля
     * @param model модель в SpringMVC
     * @return строка-редирект на страничку профиля пользователя
     */
    @PostMapping
    public String registerUser(@ModelAttribute User user, @RequestParam("confirm") String confirm, Model model) {
        String login = user.getLogin().toLowerCase(Locale.ROOT);
        user.setLogin(login);
        if (userRep.existsByLogin(user.getLogin())) {
            log.error("Попытка дублирования пользователя {}!", login);
            throw new IllegalArgumentException("User is allready exists!");
        }
        if (!user.getPassword().equals(confirm)) throw new IllegalArgumentException("Passwords are not match!!!");
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRoles(List.of(Role.USER));
        long id = userRep.save(user).getId();
        log.info("Создан пользователь {} #{}", login,id);
        model.addAttribute("user", user);
        return "redirect:/users/profile"; //operations/" + id;
    }
}
