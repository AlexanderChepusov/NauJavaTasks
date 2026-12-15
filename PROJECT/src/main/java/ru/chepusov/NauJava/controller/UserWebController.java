package ru.chepusov.NauJava.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.chepusov.NauJava.entities.Role;
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.repository.UserRepository;
import ru.chepusov.NauJava.service.SavingsAnalysisService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Контроллер для работы с пользователями.
 * <p>
 *     Обеспечивает порядок создания нового пользователя,
 *     удаления существующей учетной записи, отображения
 *     списка всех зарегистрированных пользователей, а
 *     также подробной информации о текущем авторизованном
 *     пользователе.
 * </p>
 */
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
        list.sort(Comparator.comparing(User::getId));
        log.info("Показываем {} пользователей.", list.size());
        model.addAttribute("usersList", list);
        return "users";
    }

    @GetMapping("/edit")
    public String goToSwagger() {
        return "redirect:/swagger-ui/index.html";
    }

    //В любом случае будет показывать профиль текущего пользователя
    @GetMapping("/profile/{id}")
    public String showProfile(@PathVariable long id, Model model, @AuthenticationPrincipal User curUser) {
        //пользователь хочет просмотреть свой профиль или чужой?
        if (curUser.getId() != id) {
            log.warn("Пользователь {} пытается просмортеть профиль #{}!", curUser.getLogin(), id);
            return "redirect:/users/profile/" + curUser.getId();
        }

        User user = userRep.findById(id);
        model.addAttribute("user", user);
        return "profile";
    }

    @GetMapping("/profile")
    public String showCurrentUser(Model model) {
        // Получаем логин текущего авторизованного пользователя
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String login = auth.getName();
        if (login == null || login.isEmpty()) {
            log.error("Для отображения профиля не пройдена авторизация! login = {}", login);
        }

        // Ищем пользователя в базе по логину
        User user = userRep.findByLogin(login);
        if (user == null) {
            log.error("Пользователь {} из контекста не найден - не можем попасть в профиль.", login);
            return "redirect:/home";
        }
        model.addAttribute("user", user);
        return "profile";
    }


    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteUser(@PathVariable("id") long id, @AuthenticationPrincipal User user) throws Exception {
        //FRESH user!
        user = userRep.findById(user.getId());
        if (!user.isAdmin()) {
            log.error("{} НеАдмин пытается удалить операцию #{}", user.getLogin(), id);
            throw new Exception("Попытка удаления операции не админитсратором!!!");
        }

        log.warn("Удаляется пользователь {}# {}", id, userRep.findById(id).getLogin());
        userRep.deleteById((int)id);
        return "redirect:/users/view";
    }
}
