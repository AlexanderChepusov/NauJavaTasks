package ru.chepusov.NauJava.controller.rest;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.chepusov.NauJava.entities.Marketplace;
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.repository.MarketplaceRepository;

import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * REST-контроллер для магазинов.
 * <p>
 *     Реализует интерфейс работы с сущностями-магазинами.
 *     Позовляет создавать новые магазины, редактировать
 *     и удалять существующие. Для созданя требуются
 *     права создателя (CREATOR).
 *     Удалять сущность может только админитсратор.
 *     В веб-интерфейсе это никак не осуществляется.
 * </p>
 */
@RestController
@RequestMapping(path="/marketplaces/edit", produces="application/json")
//@CrossOrigin(origins={"http://localhos:8080", "http://anotherSite.com"})
@Tag(name = "Магазины")
public class MarkeplaceRestController {
    private final MarketplaceRepository mpRep;

    private static final Logger log = LoggerFactory.getLogger(MarkeplaceRestController.class);

    public MarkeplaceRestController(MarketplaceRepository mpRep) {
        this.mpRep = mpRep;
    }

    /**
     * Создает новый магазин.
     *
     * @param mp    объект магазина из тела запроса
     * @param user  авторизованный пользователь (для логирования)
     * @return      созданный и сохраненный в БД магазин
     */
    @PreAuthorize("hasRole('CREATOR')")
    @ResponseStatus(HttpStatus.CREATED)
    @PutMapping("/add")
    public Marketplace addMarketplace(@RequestBody Marketplace mp, @AuthenticationPrincipal User user) {
        log.info("{} создал магазин {}", user.getLogin(), mp);
        return mpRep.save(mp);
    }

    /**
     * Редактирует существующий магазин.
     *
     * @param id        идентификатор редактируемого магазина
     * @param updates   набор изменяемых значений из тела запроса
     * @param user      авторизованный пользователь (для логирования)
     * @return          отредактированный магазин
     * @throws Exception    , если магазина с таким {@code id} нет
     */
    @PreAuthorize("hasAnyRole('CREATOR', 'ADMIN')")
    @PatchMapping("/{id}")
    public Marketplace editMarketplace(@PathVariable("id") long id
            , @RequestBody Map<String, Object> updates
            , @AuthenticationPrincipal User user) throws Exception {
        Marketplace mp = mpRep.findById(id);
        if (mp == null ) {
            throw new Exception("Такого магазина нет.");
        }
        if (updates.containsKey("name")) {
            mp.setName((String) updates.get("name"));
            log.info("У магазина {} было изменено название на {}."
                    , mp.getId(), mp.getName());
        }
        if (updates.containsKey("address")) {
            mp.setAddress((String) updates.get("address"));
            log.info("У магазина {} был изменен адрес на {}."
                    , mp.getName(), mp.getAddress());
        }
        if (updates.containsKey("workingTime")) {
            mp.setWorkingTime((Integer) updates.get("workingTime")); // .get("workingTime"));
            log.info("У магазина {} было изменено время работы - до {}."
                    , mp.getName(), mp.getWorkingTime());
        }

        log.warn("{} отредактировал магазин {}", user.getLogin(), mp);
        return mpRep.save(mp);
    }

    /**
     * Удаляет магазин по id.
     * Если такового нету, то выбрасывает исключение
     *
     * @param id    идентификатор удаляемого магазина
     * @param user  авторизованный пользователь
     * @return      удаленный магазин
     * @throws Exception если магазина с таким {@code id} нет
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public Marketplace deleteMarketplace(@PathVariable long id
            , @AuthenticationPrincipal User user) throws Exception {
        Marketplace mp = mpRep.findById(id);
        if (mp == null ) {
            throw new Exception("Такого магазина нет.");
        }
        log.warn("{} удаляет магазин {}", user.getLogin(), mp);
        mpRep.delete(mp);
        return mp;
    }
}
