package ru.chepusov.NauJava.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.chepusov.NauJava.entities.Role;
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.repository.UserRepository;
import ru.chepusov.NauJava.service.SavingsAnalysisService;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/users")
public class UserWebController {
    private final UserRepository userRep;
    private static final Logger log = LoggerFactory.getLogger(UserWebController.class);

    public UserWebController(UserRepository userRep) {
        this.userRep = userRep;
    }

    @GetMapping({"/list", "/view"})
    public String showAllUsers(Model model) {
        List<User> list = (List<User>) userRep.findAll();
        log.info("Показываем {} пользователей.", list.size());
        model.addAttribute("usersList", list);
        return "users";
    }

    @GetMapping("users/add")
    public String addNewUser(Model model) { //@ModelAttribute User user) {
        User user = new User();
        model.addAttribute("user", user);
        return "userCreation";
    }

    @GetMapping("/profile/{id}")
    public String showProfile(@PathVariable long id, Model model) {
        User user = userRep.findById(id);
        model.addAttribute("user", user);
        return "profile";
    }

    @GetMapping("/profile")
    public String showCurrentUser(Model model) {
        // Получаем логин текущего авторизованного пользователя
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String login = auth.getName();

        // Ищем пользователя в базе по логину
        User user = userRep.findByLogin(login);
        if (user == null) {
            log.error("Пользователь {} из контекста не найден - не можем попасть в профиль.", login);
            return "redirect:/home";
        }
        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping ("users/new")
    public String createNewUser(@ModelAttribute User user) { //@ModelAttribute User user) {
        //User user = new User();
        System.out.println("DANGEROUS method is invoked!!!!");
        userRep.save(user);
        //model.addAttribute(user);
        return "redirect:/users/view";
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteUser(@PathVariable("id") long id) {
        log.warn("Удаляется пользователь {}# {}", id, userRep.findById(id).getLogin());
        userRep.deleteById((int)id);
        return "redirect:/users/view";
    }
}
