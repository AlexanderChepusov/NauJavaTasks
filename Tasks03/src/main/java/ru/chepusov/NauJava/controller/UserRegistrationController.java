package ru.chepusov.NauJava.controller;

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

@Controller
@RequestMapping("/register")
class UserRegistrationController {
    private final UserRepository userRep;
    private PasswordEncoder passwordEncoder;

    public UserRegistrationController(UserRepository userRep, PasswordEncoder passwordEncoder) {
        this.userRep = userRep;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String registerNewUser(Model model) {
        User user = new User();
        model.addAttribute("user", user);
        return "registration";
    }

    @PostMapping
    public String registerUser(@ModelAttribute User user, @RequestParam("confirm") String confirm, Model model) {
        String login = user.getLogin().toLowerCase(Locale.ROOT);
        user.setLogin(login);
        if (userRep.existsByLogin(user.getLogin())) {
            //throw new AppException.create(new RuntimeException("User is allready created."));
            throw new IllegalArgumentException("User is allready exists!");
        }
        if (!user.getPassword().equals(confirm)) throw new IllegalArgumentException("Passwords are not match!!!");
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRoles(List.of(Role.USER));
        long id = userRep.save(user).getId();
        model.addAttribute("user", user);
        return "redirect:users/profile/" + id;
        //return "redirect:/users/view";  //return "redirect:/login";
    }

    @GetMapping("/non-login")
    public String loginPage() {
        // Получаем информацию о текущем пользователе
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // Если пользователь авторизован (и это не анонимный пользователь)
        if (auth != null && auth.isAuthenticated() &&
                !(auth.getPrincipal() instanceof String && auth.getPrincipal().equals("anonymousUser"))) {

            // Возвращаем шаблон для авторизованных (с кнопкой выхода)
            return "profile"; // Имя вашего шаблона, например, profile.html
        }

        // Иначе возвращаем обычную страницу логина
        return "login"; // login.html
    }



}
