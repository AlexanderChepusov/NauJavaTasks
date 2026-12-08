package ru.chepusov.NauJava.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.chepusov.NauJava.config.Config;
import ru.chepusov.NauJava.entities.Category;
import ru.chepusov.NauJava.entities.Operation;
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.repository.OperationRepository;
import ru.chepusov.NauJava.repository.UserRepository;
import ru.chepusov.NauJava.service.DataPrepareService;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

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

    @GetMapping
    public String showCurrentUserOperations(@AuthenticationPrincipal User user) {
        long id = user.getId();
        return "redirect:/operations/" + id;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public String showAllOperations(Model model){
        List<Operation> list = (List<Operation>) opRep.findAll();
        Collections.sort(list, Comparator.comparing(Operation::getDateTime).reversed());
        log.debug("Показываем все {} операции.", list.size());
        model.addAttribute("operations", list);
        return "operations";
    }

    @GetMapping("/{id}")
    public String showUserOperations(@PathVariable long id, Model model, @AuthenticationPrincipal User user) {
        if (id != user.getId()) {
            log.error("{} #{} пытается посмотреть операции пользователя #{}", user.getLogin(), user.getId(),id);
            throw new AccessDeniedException("Вам недуступна данная операция");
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

    @PostMapping("/fillOperation")
    public  String fillOperationData(@AuthenticationPrincipal User user , @RequestParam("opID") long id, RedirectAttributes redirectAttributes) {
        log.warn("FIL_OPERATION:: User#{} редактерует операцию №{}", user.getId(), id);

        if (!opRep.getUserOperationsIdList(user.getId()).contains(id)) {
            System.out.println();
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
        //DEBUG System.out.println("Local DT:" + ldt);
        log.debug("Operation: {}", operation);
        redirectAttributes.addFlashAttribute("operation", operation);

        return "redirect:/operations/" + user.getId();
    }

    @PostMapping("/new")
    //for REST!!! @ResponseStatus(HttpStatus.CREATED)
    public String addNewOperation(@AuthenticationPrincipal User user, Model model
            , @ModelAttribute Operation operation, @RequestParam String caty,
                                  @RequestParam String dt) {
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

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteOperation(@PathVariable("id") long id, @AuthenticationPrincipal User user) {
        log.warn("Пользователем #{} удалена операция №{}", user.getId(), id);
        opRep.deleteById(id);
        return "redirect:/operations/all";
    }
}
