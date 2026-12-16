package ru.chepusov.NauJava.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.chepusov.NauJava.entities.Account;
import ru.chepusov.NauJava.entities.Category;
import ru.chepusov.NauJava.entities.Marketplace;
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.repository.AccountRepository;
import ru.chepusov.NauJava.repository.CategoryRepository;
import ru.chepusov.NauJava.repository.MarketplaceRepository;
import ru.chepusov.NauJava.repository.OperationRepository;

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

    private final OperationRepository opRep;

    private static final Logger log = LoggerFactory.getLogger(PaymentAnalysisService.class);


    public DataPrepareService(CategoryRepository catRep, MarketplaceRepository mpRep, AccountRepository accRep, OperationRepository opRep) {
        this.catRep = catRep;
        this.mpRep = mpRep;
        this.accRep = accRep;
        this.opRep = opRep;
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
        List<Account> list = accRep.findByUser_IdOrderByIdAsc(id); //.orElse(Collections.emptyList());
        log.debug("У пользователя #{} найдено {} счетов.", id, list.size());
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

    /**
     * Подготавливает данные для удаления акааунта по его ID.
     * <p>
     *     В операции об'null'яет счет в операциях, с которыми
     *     связан данный счет, а также разрывает связь с пользователем.
     * </p>
     *
     * @param acc Удаляемый счет
     */
    public void prepareForAccountDeletion(Account acc) {
        if (acc == null) {
            log.error("Удаляется null-счет...");
        }
        long n = opRep.setNullForAccount(acc);
        log.info("Обнулены {} операций со счетом {}", n, acc);

        User user = acc.getUser();
        acc.setUser(null);
//        List<Account> accList = user.getAccounts();
//        accList.remove(acc);
//        user.setAccounts(accList);
        log.info("У пользователя {} удален счет {}.", "user", acc);
    }


}
