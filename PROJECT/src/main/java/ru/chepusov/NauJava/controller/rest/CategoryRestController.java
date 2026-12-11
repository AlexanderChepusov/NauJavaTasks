package ru.chepusov.NauJava.controller.rest;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ru.chepusov.NauJava.entities.Category;
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.repository.CategoryRepository;

import java.util.Map;

/**
 * REST-контроллер категорий.
 * <p>
 *     Предназначен для удаления выбранной категорий.
 *     Эта функция не реализована в веб-интерфейсе.
 *     Переименование категории осуществляется за счет
 *     создания нового и удаления старого объекта, т.к.
 *     имя используется в качестве первичного ключа, и
 *     Hibernate не дает его переименовывать.
 * </p>
 */
@RestController
@RequestMapping(path="/categories/edit", produces="application/json")
@Tag(name = "Категории")
public class CategoryRestController {
    private final CategoryRepository catRep;

    private static final Logger log = LoggerFactory.getLogger(CategoryRestController.class);

    public CategoryRestController(CategoryRepository catRep) {
        this.catRep = catRep;
    }

    /**
     * Удаляет категоирю по ее названию.
     * Доступно только администраторам.
     *
     * @param cat название категории
     * @param user авторизованный пользователь
     * @return объект удаленной категории
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{cat}")
    public Category deleteCategory(@PathVariable String cat, @AuthenticationPrincipal User user) {
        Category category = catRep.findByName(cat);
        catRep.deleteByNameIgnoreCase(cat);
        log.warn("{} удалил категорию {}", user.getLogin(), category);
        return category;
    }


}
