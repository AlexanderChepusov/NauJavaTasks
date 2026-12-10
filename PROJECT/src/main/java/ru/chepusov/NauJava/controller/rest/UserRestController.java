package ru.chepusov.NauJava.controller.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import ru.chepusov.NauJava.entities.Role;
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.repository.UserRepository;
import java.util.List;
import java.util.Map;

/**
 * REST-контроллер пользователей.
 * <p>
 *     Предназначен для редактирования данных пользователей.
 *     Реализует инструменты изменения данных, которые не
 *     реализованы в web-интерфейсе.
 *     Позволяет редактировать данные пользователя, переназначать
 *     его права-роли.
 * </p>
 */
@RestController
@RequestMapping(path="/users/edit", produces="application/json")
//@CrossOrigin(origins={"http://localhos:8080", "http://anotherSite.com"})
@Tag(name = "Пользователи")
public class UserRestController {
    private final UserRepository userRep;
    private final PasswordEncoder encoder;
    private static final Logger log = LoggerFactory.getLogger(UserRestController.class);

    public UserRestController(UserRepository userRep, PasswordEncoder encoder) {
        this.userRep = userRep;
        this.encoder = encoder;
    }

    /**
     * Редактирует данные пользователя, содержащиеся в теле запроса.
     *
     * @param id идентификатор пользователя
     * @param updates словарь редактируемых полей и их новых значений
     * @return отредактированного (и сохранненого в базе) пользователя
     * @throws Exception если такого пользователя нет в БД
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}")
    public User editUser(@PathVariable long id, @RequestBody Map<String, Object> updates) throws Exception {
        User user = userRep.findById(id);
        if (user == null ) {
            throw new Exception("User wasn't found.");
        }
        if (updates.containsKey("firstName")) {
            user.setFirstName((String) updates.get("firstName"));
            log.info("У пользователя {} было изменено имя на {}."
                    , user.getLogin(), user.getFirstName());
        }
        if (updates.containsKey("lastName")) {
            user.setLastName((String) updates.get("lastName"));
            log.info("У пользователя {} была изменена фамилия на {}."
                    , user.getLogin(), user.getLastName());
        }
        if (updates.containsKey("age")) {
            user.setAge((Integer) updates.get("age"));
            log.info("У пользователя {} был изменен возраст на {}."
                    , user.getLogin(), user.getAge());
        }
        if (updates.containsKey("login")) {
            String old_login = user.getLogin();
            user.setLogin((String) updates.get("login"));
            log.info("У пользователя {} был изменен логин на {}."
                    , old_login, user.getLogin());
        }
        if (updates.containsKey("password")) {
            user.setPassword(encoder.encode((String) updates.get("password")));
            log.info("У пользователя {} был изменен пароль."
                    , user.getLogin());
        }
        log.info("{} будет изменен на {}", user.getLogin(), user);
        return userRep.save(user);
    }

    /**
     * Добавляет пользователю новую роль.
     * Если в теле запроса передается некорректное значение
     * (такой роли нет), то присваивается роль по умолчанию
     * {@code USER}.
     *
     * @param id идентификатор пользователя
     * @param role название роли
     * @return пользователь с новым набором ролей
     * @throws Exception
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/role/{id}")
    public User changeRole(@PathVariable long id, @RequestBody String role) throws Exception {
        User user = userRep.findById(id);
        if (user == null ) {
            log.error("Для редактирования роли отсутсвует пользователь #{}", id);
            throw new Exception("User wasn't found.");
        }
        List<Role> list = user.getRoles();
        list.add(Role.getRole(role));
        user.setRoles(list);
        log.info("У пользователя {} установлены роли {}.", user.getLogin(), user.getRoles());
        return userRep.save(user);
    }

    /**
     * Удаляет роль из списка привилегий пользователя.
     * Роль {@code USER} не удаляется.
     *
     * @param id идентификатор пользователя
     * @param role название удаляемой роли
     * @return пользователь с новым набором ролей
     * @throws Exception если пользователя с таким {@code id} не существует
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/role/{id}")
    public User deleteRole(@PathVariable long id, @RequestBody String role) throws Exception {
        User user = userRep.findById(id);
        if (user == null ) {
            log.error("Для редактирования роли отсутсвует пользователь #{}", id);
            throw new Exception("User wasn't found.");
        }
        Role removingRole = Role.getRole(role);
        if (removingRole == Role.USER) {
            throw new Exception("Indeletable role!");
        }
        List<Role> list = user.getRoles();
        log.warn("У пользователя {} удаляется роль {}.", user.getLogin(), Role.getRole(role));
        list.remove(Role.getRole(role));
        user.setRoles(list);
        log.info("У пользователя {} установлены роли {}.", user.getLogin(), user.getRoles());
        return userRep.save(user);
    }

}
