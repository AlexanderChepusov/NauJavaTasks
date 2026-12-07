package ru.chepusov.NauJava.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.chepusov.NauJava.dto.SavingDetail;
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.service.PaymentAnalysisService;
import ru.chepusov.NauJava.service.SavingsAnalysisService;

import java.util.List;


@Controller
@RequestMapping("/analysis")
public class AnalysisController {
    private final PaymentAnalysisService oas;
    private final SavingsAnalysisService sas;

    public AnalysisController(PaymentAnalysisService oas, SavingsAnalysisService sas) {
        this.oas = oas;
        this.sas = sas;
    }

    @GetMapping("/purchases")
    public String showPurchases(@AuthenticationPrincipal User user, Model model) {
        Long id = user.getId();
        String[][] data = oas.getOperationsPerCategory(id);
        model.addAttribute("data", data);

        double balance = oas.getBalance(id);
        balance = Math.round(balance * 100) / 100.0;
        model.addAttribute("balance", balance);
        model.addAttribute("income", oas.getIncome(id));
        model.addAttribute("payment", oas.getPayment(id));
        return "purchaseAnalysis";
    }

    @GetMapping("/savings")
    public String showSavings(@AuthenticationPrincipal User user, Model model) {
        long id = user.getId();
        List<SavingDetail> list = sas.getSavingsData(id);
        double totalSumm = list.stream().mapToDouble(o -> o.getSumm()).sum();
        //totalSumm = Math.round(totalSumm * 100) / 100.0;

        model.addAttribute("savingsList", list);
        model.addAttribute("totalSaving", totalSumm);

        //BigDecimal bd = BigDecimal.valueOf(totalSumm).setScale(2, RoundingMode.); //не работает на моей IDEшке
        //model.addAttribute("totalSaving", bd);
        return "savingsAnalysis";
    }
}
