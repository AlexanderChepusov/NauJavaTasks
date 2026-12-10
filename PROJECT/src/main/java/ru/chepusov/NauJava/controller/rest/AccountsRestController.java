package ru.chepusov.NauJava.controller.rest;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import ru.chepusov.NauJava.config.Config;
import ru.chepusov.NauJava.entities.Account;
import ru.chepusov.NauJava.entities.Role;
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.repository.AccountRepository;
import ru.chepusov.NauJava.repository.UserRepository;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

/**
 * REST-контроллер счетов пользователей.
 * <p>
 *     Предназначен для редактирования счетов пользователей.
 *     Позволяет редактировать данные счетов пользователя:
 *     менять название, тип и срок действия.
 *     Этих инструментов нет в web-интерфейсе.
 * </p>
 */
@RestController
@RequestMapping(path="/accounts/edit", produces="application/json")
//@CrossOrigin(origins={"http://localhos:8080", "http://anotherSite.com"})
@Tag(name = "Счета")
public class AccountsRestController {
    private final AccountRepository accRep;
    private final Config config;
    private static final Logger log = LoggerFactory.getLogger(UserRestController.class);

    public AccountsRestController(AccountRepository accRep, Config config) {
        this.accRep = accRep;
        this.config = config;
    }

    /**
     * Редактирует счет пользователя:
     * меняет поля,содержащиеся в теле запроса.
     *
     * @param id идентификатор счета
     * @param updates словарь редактируемых полей и их новых значений
     * @return отредактированный (и сохранненый в базе) счет пользователя
     * @throws Exception если такого счета нет в БД
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}")
    public Account editUser(@PathVariable long id, @RequestBody Map<String, Object> updates) throws Exception {
        Account acc = accRep.findById(id).orElse(null);
        if (acc == null ) {
            log.error("Счет №{} не найден.", id);
            throw new Exception("Account wasn't found.");
        }
        if (updates.containsKey("name")) {
            acc.setName((String) updates.get("firstName"));
            log.info("У счета {} было изменено название на {}."
                    , acc.getId(), acc.getName());
        }
        if (updates.containsKey("type")) {
            acc.setType((String) updates.get("type"));
            log.info("У счета {} был изменен тип на {}."
                    , acc.getId(), acc.getType());
        }
        if (updates.containsKey("expirationDate")) {
            String dt = (String) updates.get("expirationDate");
            LocalDateTime dateTime = LocalDateTime.parse(dt);
            ZoneOffset offset = ZoneOffset.ofHours(config.getTimeZone());
            acc.setExpirationDate(OffsetDateTime.of(dateTime, offset));
            log.info("У счета {} была изменена дата на {}."
                    , acc.getId(), acc.getExpirationDate());
        }
        log.info("Счет {} будет изменен на {}", acc.getId(), acc);
        return accRep.save(acc);
    }

}

