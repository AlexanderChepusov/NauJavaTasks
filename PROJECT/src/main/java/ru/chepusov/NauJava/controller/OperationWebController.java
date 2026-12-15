package ru.chepusov.NauJava.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.chepusov.NauJava.config.Config;
import ru.chepusov.NauJava.entities.Category;
import ru.chepusov.NauJava.entities.Operation;
import ru.chepusov.NauJava.entities.Role;
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.repository.OperationRepository;
import ru.chepusov.NauJava.repository.UserRepository;
import ru.chepusov.NauJava.service.DataPrepareService;

import javax.naming.Binding;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Контроллер для работы с финансовыми операциями.
 * <P>
 *      Контроллер передает в модель и отображает в шаблоне
 *      только операции авторизованного пользователя. Доступ
 *      к чужим операциям блокируется.
 *      Пользователь с правами администратора может получить
 *      список операций всех пользователей, а также осуществлять
 *      удалене операций и пользователей.
 * </P>
 */
@Controller
@RequestMapping("/operations")
@Tag(name = "Операции")
public class OperationWebController {
    private final OperationRepository opRep;
    private final DataPrepareService dps;

    private final UserRepository userRep;

    private static final Logger log = LoggerFactory.getLogger(OperationWebController.class);

    private final Config config;

    public OperationWebController(OperationRepository opRep, DataPrepareService dps, UserRepository userRep, Config config) {
        this.opRep = opRep;
        this.dps = dps;
        this.userRep = userRep;
        this.config = config;
    }

    /**
     * Перенаправляет на страницу со списком финансовых
     * операций пользователя
     * @param user авторизованный пользователь
     * @return эндпоинт с операциями по id пользователя
     */
    @GetMapping
    public String showCurrentUserOperations(@AuthenticationPrincipal User user) {
        if (opRep.countByUser_Id(user.getId()) == 0) {
            log.info("У пользователя пока нет операций, поэтому перейдите в профиль и добавьте счет, если нужно.");
            //return "redirect:/users/profile";
        }
        long id = user.getId();
        return "redirect:/operations/" + id;
    }

    /**
     * Формирует данные для вывода всех операций из БД
     * только для администратора
     * @param model модель в Spring MVC
     * @return имя шаблона для отображения ВСЕХ операций
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public String showAllOperations(Model model){
        List<Operation> list = (List<Operation>) opRep.findAll();
        Collections.sort(list, Comparator.comparing(Operation::getDateTime).reversed());
        log.debug("Показываем все {} операции.", list.size());
        model.addAttribute("operations", list);
        return "operations";
    }

    /**
     * Формирует для модели список операций для авторизованного
     * пользователя с #{@code id}, сортирует их по новизне,
     * также отслеживает не производится ли редактирование имеющейся операции.
     *
     * @param id идентификатор пользователя
     * @param model модель Spring MVC
     * @param user  авторизованный пользователь ({@code User})
     * @return
     */
    @GetMapping("/{id}")
    public String showUserOperations(@PathVariable long id, Model model, @AuthenticationPrincipal User user) {
        if (id != user.getId()) {
            log.error("{} #{} пытается посмотреть операции пользователя #{}", user.getLogin(), user.getId(),id);
            return "redirect:/operations";
            //throw new AccessDeniedException("Вам недуступна данная операция");
        }
        user = userRep.findById(id);

        model.addAttribute("catList", dps.prepareCategories());
        model.addAttribute("accList", user.getAccounts());
        model.addAttribute("mpList", dps.prepareMarketplaces());

        log.debug("Подготовлены данные для пользователя #{}", user.getId());

        List<Operation> list = opRep.findByUserId(id);
        Collections.sort(list, Comparator.comparing(Operation::getDateTime).reversed());
        log.debug("У пользователя {} #{} найдено {} операций.", user.getLogin(), user.getId(), list.size());

        model.addAttribute("operations", list);

        //Проверяем, есть ли операция для редактирования
        Operation op = (Operation)model.getAttribute("operation");
        if (op == null) {
            op = new Operation();
        }
        model.addAttribute("operation", op);
        return "operationsList";
    }

    /**
     * Формирует список операций в одной категории.
     *
     * @param user авторизованный пользователь({@code User})
     * @param category название категории ({@code String})
     * @param model
     * @return
     */
    @GetMapping("/cat/{category}")
    public String showOneCateory(@AuthenticationPrincipal User user,@PathVariable String category, Model model) {
        user = userRep.findById(user.getId());

        model.addAttribute("catList", dps.prepareCategories());
        model.addAttribute("accList", user.getAccounts());
        model.addAttribute("mpList", dps.prepareMarketplaces());

        List<Operation> list = opRep.findByCategory_Name(category);
        Collections.sort(list, Comparator.comparing(Operation::getDateTime).reversed());
        log.debug("Нашли {} операций для категории {}", list.size(), category);

        model.addAttribute("operations", list);
        model.addAttribute("operation", new Operation());
        return "operationsList";
    }

    /**
     * Формирует данные для вставки в поле редактирования операции.
     * Если введен корректный {@code id} операции, то из БД будут
     * вставлены данные для соответствующей записи. Если операция
     * не принадлежит текущему пользователю, то будут вставлены
     * значения по умолчанию и текущие дата-время. Если введен
     * некорректный идентификатор операции, пользователь будет
     * перенаправлен на страницу ошибки.
     *
     * @param user авторизованный пользователь({@code User})
     * @param sid идентификатор редактируемой операции из формы в виде строки
     * @param redirectAttributes объект из Spring MVC для передачи данных посредством redirect'а
     * @param model модель Spring MVC
     * @return
     */
    @PostMapping("/fillOperation")
    public  String fillOperationData(@AuthenticationPrincipal User user
            , @Valid @RequestParam(value = "opID", required = false) String sid//, Errors errors
            , RedirectAttributes redirectAttributes, Model model) {
        if (sid == null || sid.isBlank()) {
            log.error("При редактировании операции не введена сумма!");
            model.addAttribute("errorMessage", "Не введен ID операции для редактирования!");
            return "error";
        }

        long id;
        try {
            id = Long.parseLong(sid);
        } catch (Exception e) {
            log.error("Введенно совершенно некорректное значение идентификатора операции для редактирования");
            model.addAttribute("errorMessage", "Вместо ID редактируемнной операции - не число!");
            return "error";
        }

        log.warn("FIL_OPERATION:: User#{} редактерует операцию №{}", user.getId(), id);

        if (!opRep.getUserOperationsIdList(user.getId()).contains(id)) {
            log.error("#{} пытается исправить чужую операцию №{}!", user.getId(), id);
        }

        //корректно ли редактирование операции?
        Operation operation = opRep.findByIdAndUser_Id(id, user.getId()).orElse(new Operation());// findById(id).orElse(new Operation());
        //DEBUGSystem.out.println("Current DT = " + operation.getDateTime());

        //устаканиваем вопросы со временем: если нет даты или редактирование недопустимо,
        //  то вставляем текущий момент времени
        if (operation.getDateTime() == null) {
            operation.setDateTime(OffsetDateTime.now());
        }
        LocalDateTime ldt = operation.getDateTime().toLocalDateTime();
        log.debug("Operation: {}", operation);
        redirectAttributes.addFlashAttribute("operation", operation);

        return "redirect:/operations/" + user.getId();
    }

    /**
     * Осуществляет созание новой операции и ее вставку в БД.
     * Т.к. HTML-форма не передает адексатно OffsetDateTime,
     * то принимаем дату-время в виде текста и обрабатываем
     * в контроллере. Т.к. для создания объекта операции
     * требуется категория-объект, то получая название категории
     * {@code caty}, извлекаем по нему объект из БД - и уже
     * после этого получаем полностью собранный объект-операцию
     * и помещаем ее в БД.
     * С учетом созданной операции для модели формируется
     * новый их список, отсортированный по новизне.
     * Если не введена сумма операции (обязательный параметр),
     * то пользователь будет перенаправлен на страницу с ошибкой.
     *
     * @param user авторизованный пользователь({@code User})
     * @param model модель в Spring MVC
     * @param operation операция, сформированная на базе HTML-формы
     * @param caty название категории ({@code String})
     * @param dt дата-время из формы
     * @return
     */
    @PostMapping("/new")
    public String addNewOperation(@AuthenticationPrincipal User user, Model model
            , @Valid @ModelAttribute Operation operation, Errors errors //, BindingResult br
            , @RequestParam String caty, @RequestParam String dt) {
        if (errors.hasErrors()) {
            log.error("При создании операции введена неверная сумма: {}!"
                    , operation.getAmount());
            model.addAttribute("errorMessage",
                    "Введена некорректная сумма операции: " + operation.getAmount() + "!");
            return "error";
        }

        Long opID = operation.getId();
        if ((opID != null) && !opRep.getUserOperationsIdList(user.getId()).contains(opID)) {
            log.error("Пользователь {} #{} изменяет чужую операцию №{}!", user.getLogin(), user.getId(), opID);
        } else {
            OffsetDateTime odt = convertToODT(dt);

            operation.setDateTime(odt);
            operation.setUser(user);
            operation.setCategory(dps.getCategoryByName(caty));

            opRep.save(operation);
            log.info("Добавлена операция {}", operation);

            model.addAttribute("catList", dps.prepareCategories());
            model.addAttribute("accList", user.getAccounts()); //dps.getUserAccounts(user.getId()));
            model.addAttribute("mpList", dps.prepareMarketplaces());

            List<Operation> list = opRep.findByUserId(user.getId());
            Collections.sort(list, Comparator.comparing(Operation::getDateTime).reversed());
            model.addAttribute("operation", new Operation());
            model.addAttribute("operations", list);
        }
        return "redirect:/operations/" + user.getId();
    }

    public OffsetDateTime convertToODT(String dt) {
        log.debug("Конвертируем время...");
        OffsetDateTime odt;
        if (dt.isEmpty() || dt == null) {
            LocalDateTime ldt = LocalDateTime.now();
            odt = OffsetDateTime.of(ldt, ZoneOffset.ofHours(config.getTimeZone()));
            ZoneOffset zo = odt.getOffset();
        } else {
            LocalDateTime dateTime = LocalDateTime.parse(dt);
            ZoneOffset offset = ZoneOffset.ofHours(config.getTimeZone());
            odt = OffsetDateTime.of(dateTime, offset);
        }
        return odt;
    }

    /**
     * Создает новую категорию или редактирует имеющуюся, если
     * совпадает введенное имя-идентификатор.
     *
     * @param user  авторизованный пользователь({@code User})
     * @param catName название категории ({@code String})
     * @param percentage процент кэшбека или ставка вклада
     * @param type тип категории
     * @return строка-редирект на страницу операций данного пользователя
     */
    @PostMapping("/newCat")
    public String addNewCategory(@AuthenticationPrincipal User user, @RequestParam String catName, @RequestParam String percentage, @RequestParam String type) {
        Category category = dps.addNewCategory(catName, percentage, type); //new Category();
        if (category == null) {
            log.error("Пользователю #{} не удалось добавить категорию {}", user.getId(), catName);
        } else {
            log.info("Пользователем #{} добавлена категория {}", user.getId(), category);
        }
        return "redirect:/operations/" + user.getId();
    }

    /**
     * Осуществляет удаление операции по {@code id}.
     * Доступно только для администратора.
     *
     * @param id идентификатор операции
     * @param user авторизованный пользователь
     * @return строка-редирект на список всех операций
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public String deleteOperation(@PathVariable("id") long id, @AuthenticationPrincipal User user) throws Exception {
        //FRESH user!
        user = userRep.findById(user.getId());
        if (!user.isAdmin()) {
            log.error("{} НеАдмин пытается удалить операцию #{}", user.getLogin(), id);
            throw new Exception("Попытка удаления операции не админитсратором!!!");
        }
        log.warn("Пользователем #{} удалена операция №{}", user.getId(), id);
        opRep.deleteById(id);
        return "redirect:/operations/all";
    }
}
