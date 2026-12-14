package ru.chepusov.NauJava.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.chepusov.NauJava.dto.PaymentDetail;
import ru.chepusov.NauJava.dto.SavingDetail;
import ru.chepusov.NauJava.entities.Marketplace;
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.service.PaymentAnalysisService;
import ru.chepusov.NauJava.service.SavingsAnalysisService;

import java.util.List;

/**
 * Контроллер для финансового анализа.
 * <p>
 *     Реализует 2 эндпоинта: для получения резульатов анализа
 *     расходов и доходов. Для текущего пользователя с помощью
 *     соответствующих сервисо формируются списки объектов анализа,
 *     которые помещаются в модель - и данные отображаются шаблоном.
 * </p>
 */

@Controller
@RequestMapping("/analysis")
public class AnalysisController {
    private final PaymentAnalysisService pas;
    private final SavingsAnalysisService sas;

    private static final Logger log = LoggerFactory.getLogger(AnalysisController.class);

    public AnalysisController(PaymentAnalysisService pas, SavingsAnalysisService sas) {
        this.pas = pas;
        this.sas = sas;
    }

    /**
     * Анализирует расходы.
     * <p>
     *     Подготавливает данные о расходах пользователя:
     *     с помощью сервиса проводит их анализ и результаты
     *     передает в модель для представления в веб-интерфейсе.
     *     Подсчитываются суммарные расходы, доходы, вычисляется
     *     баланс доходов и расходов, фомрируется список расходов
     *     по категориям, содержащий суммарную трату по категории,
     *     средний чек, количество покупок и долю этой категории
     *     в общих тратах. Также на основании количества покупок
     *     определюется самые популярные магазины.
     * </p>
     * @param user  авторизованный пользователь
     * @param model модель Spring MVC
     * @return      имя шаблона для представления анализа расходов
     */
    @GetMapping("/purchases")
    public String showPurchases(@AuthenticationPrincipal User user, Model model) {
        Long id = user.getId();
        List<PaymentDetail> data = pas.getOperationsPerCategory(id);
        log.debug("Передаем в шаблон {} записей после анализа расходов.", data.size());
        model.addAttribute("data", data);
        model.addAttribute("balance", pas.getBalance(id));
        model.addAttribute("income", pas.getIncome(id));
        model.addAttribute("payment", pas.getPayment(id));

        //Находим любимый магазин
        List<Marketplace> mpList = pas.getFavoriteMarketplace(id);
        if (mpList.size() != 0) {
            //кладем в подель количество покупок любимом магазине
            long purchases = pas.countPurchasesInFavoriteMarketplace(id, mpList.get(0));
            model.addAttribute("purchases", purchases);
        }
        model.addAttribute("favoriteMP", mpList);
        return "purchaseAnalysis";
    }

    /**
     * Анализирует накопления.
     * <p>
     *     Подготавливает данные о накоплениях пользователя,
     *     с помощью сервиса проводит их анализ и результаты
     *     передает в модель для представления в веб-интерфейсе.
     *     Вычисляется накопленная на каждую цель сумма и приводится
     *     список счетов и сумм на них, хранаящих средств для
     *     данной цели. Также подсчитывается сумма накоплений.
     * </p>
     * @param user  авторизованный пользователь
     * @param model модель Spring MVC
     * @return      имя шаблона для представления анализа расходов
     */
    @GetMapping("/savings")
    public String showSavings(@AuthenticationPrincipal User user, Model model) {
        long id = user.getId();
        List<SavingDetail> list = sas.getSavingsData(id);
        log.debug("Найдено {} категорий накоплений.", list.size());

        //Подсчитывает сумму всех накоплений
        double totalSumm = list.stream().mapToDouble(o -> o.getSumm()).sum();

        model.addAttribute("savingsList", list);
        model.addAttribute("totalSaving", totalSumm);

        //не работает на моей IDEшке
        //BigDecimal bd = BigDecimal.valueOf(totalSumm).setScale(2, RoundingMode.);
        //model.addAttribute("totalSaving", bd);
        return "savingsAnalysis";
    }
}
