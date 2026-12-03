package ru.chepusov.NauJava.controller.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.repository.UserRepository;

import java.util.List;

@RestController
@RequestMapping(path="/users", produces="application/json")
//@CrossOrigin(origins={"http://tacocloud:8080", "http://tacocloud.com"})
@Tag(name = "Пользователи")
public class UserRestController {
    private final UserRepository userRep;

    public UserRestController(UserRepository userRep) {
        this.userRep = userRep;
    }

    @GetMapping("/")
    public List<User> findAllUsers() {
        return (List<User>) userRep.findAll();
    }

    @GetMapping("/young_list")
    @Operation(summary = "Выводит пользователей нужного возраста")
    public List<User> userListView(@RequestParam(required = false, defaultValue = "80") int age) {
        return userRep.findByAgeLessThan(age);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // Вернет код 201 (Created) при успехе
    public User addUser(@RequestBody User user) {
        System.out.println("User " + user + " is saved!");
        return userRep.save(user);
    }
}
