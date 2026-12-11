package ru.chepusov.NauJava.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.chepusov.NauJava.entities.Account;
import ru.chepusov.NauJava.entities.Category;
import ru.chepusov.NauJava.entities.Marketplace;
import ru.chepusov.NauJava.repository.AccountRepository;
import ru.chepusov.NauJava.repository.CategoryRepository;
import ru.chepusov.NauJava.repository.MarketplaceRepository;

import java.util.List;
import java.util.stream.StreamSupport;

/**
 * Подгатавливает набор данных для шаблона.
 * <p>
 *     Класс подготавливает для шаблона данные, которые необходимы для отображения
 *     операций пользователя.
 * </p>
 */
@Service
public class DataPrepareService {
    private final CategoryRepository catRep;
    private final MarketplaceRepository mpRep;
    private final AccountRepository accRep;

    private static final Logger log = LoggerFactory.getLogger(PaymentAnalysisService.class);


    public DataPrepareService(CategoryRepository catRep, MarketplaceRepository mpRep, AccountRepository accRep) {
        this.catRep = catRep;
        this.mpRep = mpRep;
        this.accRep = accRep;
    }

    //Собирает все категории для формирования списка выбора при записи новой операции
    public List<Category> prepareCategories() {
        return StreamSupport.stream(catRep.findAllByOrderByName().spliterator(), false)
                .toList(); //findAll(Sort.by("name"))
    }

    //Формирует список доступных магазинов для записи новой операции
    public List<Marketplace> prepareMarketplaces() {
        return StreamSupport.stream(mpRep.findAllByOrderById().spliterator(), false).toList();
    }

    //Формирует список счетов пользователя
    public List<Account> getUserAccounts(Long id) {
        List<Account> list = accRep.findByUser_IdOrderByIdDesc(id); //.orElse(Collections.emptyList());
        log.debug("У пользователя #{} найдено {} счетов.", id, list.size());
        System.out.println("---------" + list + "-----------");
        return list;
    }

    public Category getCategoryByName(String name) {
        return catRep.findByName(name);
    }

    /**
     * Создает новую категорию из введенных пользователем данных.
     * <p>
     *     Для создания категории обязателен ввод уникального имени категории.
     *     Иначе программа вернет {@code null}. Если категория с таким именем уже есть,
     *     то программа изменит ее (например, установит новый % кэшбека).
     *
     * </p>
     * @param name название новой категории (обязательный параметр!)
     * @param percentage процент кэшбека или ставка вклада при накоплении (будет применяться в следующих версиях)
     * @param type тип категории: доходная, расходная или для накопления (несет только справочную информацию)
     * @return объект {@code Category}, основанный на введенных данных
     */
    public Category addNewCategory(String name, String percentage, String type) {
        int perc = -1;
        if (name == null || name.isEmpty()) {
            log.error("Не введено имя новой категории!");
            return null;
        }
        Category category  = new Category();
        if (catRep.findByName(name) != null) {
            log.warn("Введено имя существующей категории: {}", name);
            //return catRep.findByName(name);   //если не удавается модифицировать существующую категорию
             category  = catRep.findByName(name);
        }
        try {
            perc = Integer.parseInt(percentage);
        } catch (Exception e) {
            perc = 0;
        } finally {

            category.setType(type);
            category.setPercentage(perc);
            category.setName(name.toLowerCase());
            log.info("Cоздается категория {}", category);
            return catRep.save(category);
        }

    }

}
