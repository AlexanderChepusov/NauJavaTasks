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

    public OperationWebController(OperationRepository opRep, DataPrepareService dps, UserRepository userRep) {
        this.opRep = opRep;
        this.dps = dps;
        this.userRep = userRep;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/")
    public String showAllOperations(Model model){
        List<Operation> list = (List<Operation>) opRep.findAll();
        log.debug("Показываем {} операций.", list.size());
        model.addAttribute("operations", list);
        return "operations";
    }

    @GetMapping("/{id}")
    public String showUserOperations(@PathVariable long id, Model model, @AuthenticationPrincipal User user) {
        if (id != user.getId()) {
            log.error("{} #{} пытается посмотреть операции пользователя #{}", user.getLogin(), user.getId(),id);
            throw new AccessDeniedException("Вам недуступна данная операция");
        }

//        CompletableFuture<List<Category>> future1 = CompletableFuture.supplyAsync(() -> {
//            // Симулируем длительную задачу
//            long startTime1 = System.currentTimeMillis();
//            usersCount.set((int) userRep.count());
//            time1.set(System.currentTimeMillis() - startTime1);
//            return usersCount;
//        });
        user = userRep.findById(id);

        model.addAttribute("catList", dps.prepareCategories());
        model.addAttribute("accList", user.getAccounts());
        model.addAttribute("mpList", dps.prepareMarketplaces());

        log.debug("Подготовлены данные для пользователя #{}", user.getId());

        List<Operation> list = opRep.findByUserId(id);
        log.debug("У пользователя {} #{} найдено {} операций.", user.getLogin(), user.getId(), list.size());

        System.out.println(list.size() + " ops found.");

        Collections.sort(list, Comparator.comparing(Operation::getDateTime).reversed());
        model.addAttribute("operations", list);

        //!!!!Че за фигня????
        Operation op = (Operation)model.getAttribute("operation");
        System.out.println("<----------Show by ID--------------> " + op);

        if (op == null)
            op = new Operation();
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

        model.addAttribute("operations", list);
        model.addAttribute("operation", new Operation());
        return "operationsList";
    }

    @PostMapping("/fillOperation")
    public  String fillOperationData(@AuthenticationPrincipal User user , @RequestParam("opID") long id, RedirectAttributes redirectAttributes) {
        System.out.println("!!!!!!    OPERATION ID = " + id);
        System.out.println("__________________________We are in fillOperation_______________________");
        if (!opRep.getUserOperationsIdList(user.getId()).contains(id)) {
            System.out.println("Попытка исправить чужую операцию!!!!");
            //LOG
        }

        Operation operation = opRep.findByIdAndUser_Id(id, user.getId()).orElse(new Operation());// findById(id).orElse(new Operation());
        System.out.println("Current DT = " + operation.getDateTime());
        if (operation.getDateTime() == null) {
            operation.setDateTime(OffsetDateTime.now());
            System.out.println("INSERT NOW-time");
        }
        LocalDateTime ldt = operation.getDateTime().toLocalDateTime();
        System.out.println("Local DT:" + ldt);
        System.out.println("Operation:\n\t" + operation + "\n");
        redirectAttributes.addFlashAttribute("operation", operation);

        return "redirect:/operations/" + user.getId();
    }

    @PostMapping("/new")
    //@ResponseStatus(HttpStatus.CREATED)
    public String addNewOperation(@AuthenticationPrincipal User user, Model model
            , @ModelAttribute Operation operation, @RequestParam String caty,
                                  @RequestParam String dt) {
        OffsetDateTime odt = convertToODT(dt);

        operation.setDateTime(odt);
        operation.setUser(user);
        operation.setCategory(dps.getCategoryByName(caty));

        System.out.println(operation);

        opRep.save(operation);

        model.addAttribute("catList", dps.prepareCategories());
        model.addAttribute("accList", user.getAccounts()); //dps.getUserAccounts(user.getId()));
        model.addAttribute("mpList", dps.prepareMarketplaces());

        List<Operation> list = opRep.findByUserId(user.getId());
        model.addAttribute("operation", new Operation());
        model.addAttribute("operations", list);
        return "redirect:/operations/" + user.getId();
    }

    public OffsetDateTime convertToODT(String dt) {
        OffsetDateTime odt;
        if (dt.isEmpty() || dt == null) {
            LocalDateTime ldt = LocalDateTime.now();
            odt = OffsetDateTime.of(ldt, ZoneOffset.ofHours(0));
            ZoneOffset zo = odt.getOffset();
            //System.out.println("<><><><><><>" + odt);
//            odt = odt.withOffsetSameInstant(ZoneOffset.of("+00:00"));
//            System.out.println("<><><><><><>" + odt);
//            odt = odt.withOffsetSameInstant(ZoneOffset.of("-05:00"));
//            System.out.println("<><><><><><>" + odt);
        } else {
            LocalDateTime dateTime = LocalDateTime.parse(dt);
            ZoneOffset offset = ZoneOffset.ofHours(0);
            odt = OffsetDateTime.of(dateTime, offset);
        }
        return odt;
    }

    @PostMapping("/newCat")
    //@ResponseStatus(HttpStatus.CREATED)
    public String addNewCategory(@AuthenticationPrincipal User user, @RequestParam String catName, @RequestParam String percentage, @RequestParam String type) {
        Category category = dps.addNewCategory(catName, percentage, type); //new Category();

        System.out.println(category + ", " + category.getPercentage() + "%, type - " + category.getType());

        System.out.println();
        return "redirect:/operations/" + user.getId();
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteOperation(@PathVariable("id") long id) {
        opRep.deleteById(id);
        return "redirect:/operations/";
    }

}
