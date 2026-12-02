package ru.chepusov.NauJava.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.chepusov.NauJava.entities.Category;
import ru.chepusov.NauJava.entities.Operation;
import ru.chepusov.NauJava.entities.SavingData;
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.service.OperationAnalysisService;
import ru.chepusov.NauJava.service.SavingsAnalysisService;
import java.math.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Controller
@RequestMapping("/analysis")
public class AnalysisController {
    private final OperationAnalysisService oas;
    private final SavingsAnalysisService sas;

    public AnalysisController(OperationAnalysisService oas, SavingsAnalysisService sas) {
        this.oas = oas;
        this.sas = sas;
    }

    @GetMapping("/purchases")
    public String showPurchases(@AuthenticationPrincipal User user, Model model) {
        Long id = user.getId();
        String[][] data = oas.getOperationsPerCategory(id); // new TreeMap<>();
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
        List<SavingData> list = sas.getSavingsData(id);
        double totalSumm = list.stream().mapToDouble(o -> o.getSumm()).sum();
        //totalSumm = Math.round(totalSumm * 100) / 100.0;
        //BigDecimal bd = BigDecimal.valueOf(totalSumm).setScale(2, RoundingMode.);
        model.addAttribute("savingsList", list);
        model.addAttribute("totalSaving", totalSumm);
        //model.addAttribute("totalSaving", bd);
        return "savingsAnalysis";
    }
}
