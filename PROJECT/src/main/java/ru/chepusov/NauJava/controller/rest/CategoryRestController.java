package ru.chepusov.NauJava.controller.rest;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ru.chepusov.NauJava.entities.Category;
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.repository.CategoryRepository;

import java.util.Map;

/**
 * REST-контроллер категорий.
 * <p>
 *     Предназначен для редактирования категорий операции,
 *     реализованы функции, которых нет в веб-интерфейсе.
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

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @PatchMapping("/{cat}")
    public Category changeName(@PathVariable String cat, @RequestBody String update) throws Exception {
        Category category = catRep.findByName(cat);
        category.setName(update);
        System.out.println("smth");
        deleteCategory(cat);
        log.warn("Меняем категорию {} на {}", cat, category);
        return catRep.save(category);
    }

    /**
     * Удалят категоирю по ее названию.
     *
     * @param cat название категории
     * @return объект удаленной категории
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{cat}")
    public Category deleteCategory(@PathVariable String cat) {
        Category category = catRep.findByName(cat);
        catRep.deleteByNameIgnoreCase(cat);
        log.warn("Удалили категорию {}", category);
        return category;
    }


}
