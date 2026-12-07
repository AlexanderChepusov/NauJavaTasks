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
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.service.PaymentAnalysisService;
import ru.chepusov.NauJava.service.SavingsAnalysisService;

import java.util.List;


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

    @GetMapping("/purchases")
    public String showPurchases(@AuthenticationPrincipal User user, Model model) {
        Long id = user.getId();
        List<PaymentDetail> data = pas.getOperationsPerCategory(id);
        log.debug("Передаем в шаблон {} записей после анализа расходов.", data.size());
        model.addAttribute("data", data);

        double balance = pas.getBalance(id);
        balance = Math.round(balance * 100) / 100.0;
        model.addAttribute("balance", balance);
        model.addAttribute("income", pas.getIncome(id));
        model.addAttribute("payment", pas.getPayment(id));
        return "purchaseAnalysis";
    }

    @GetMapping("/savings")
    public String showSavings(@AuthenticationPrincipal User user, Model model) {
        long id = user.getId();
        List<SavingDetail> list = sas.getSavingsData(id);
        log.debug("Найдено {} категорий накоплений.", list.size());
        double totalSumm = list.stream().mapToDouble(o -> o.getSumm()).sum();
        //totalSumm = Math.round(totalSumm * 100) / 100.0;

        model.addAttribute("savingsList", list);
        model.addAttribute("totalSaving", totalSumm);

        //BigDecimal bd = BigDecimal.valueOf(totalSumm).setScale(2, RoundingMode.); //не работает на моей IDEшке
        //model.addAttribute("totalSaving", bd);
        return "savingsAnalysis";
    }
}
