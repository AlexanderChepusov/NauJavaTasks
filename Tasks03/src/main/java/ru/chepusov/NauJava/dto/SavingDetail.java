package ru.chepusov.NauJava.dto;

import ru.chepusov.NauJava.entities.Account;

import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

/**
 * Информация для анализа накоплений.
 * <p>
 *     Класс используется для передачи проанализрованных данных
 *     о накоплениях в опреелнной категории в шаблон представления
 *     через контроллер.
 *     Класс подсчитывает суммарные накопления на заданную цель.
 *     Также указывает, сколько и на каких счетах накоплено в данной категории.
 * </p>
 */
public class SavingDetail {
    private String categoryName;

    //Сопоставляет счет и сумму на нем для данного накопления
    private Map<Account, Double> accountsSavings = new TreeMap<>(Comparator.comparing(Account::getId));

    private double summ;

    public double getSumm() {
        return summ;
    }

    public void setSumm(double summ) {
        this.summ = summ;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Map<Account, Double> getAccountsSavings() {
        return accountsSavings;
    }

    public void setAccountsSavings(Map<Account, Double> accountsSavings) {
        this.accountsSavings = accountsSavings;
    }

    @Override
    public String toString() {
        return "Savings for " +
                categoryName + "-category: \n\t" +
                accMoney(accountsSavings) + "\n\r";
    }

    public String accMoney(Map<Account, Double> map) {
        StringBuilder sb = new StringBuilder("");
        for (Map.Entry<Account, Double> x : map.entrySet()) {
            String name = x.getKey().getId() + "#" + x.getKey().getName() + " - ";
            String money = x.getValue().toString() + " RUB.";
            sb.append(name);
            sb.append(money);
            sb.append("\n\t");
        }
        return sb.toString();
    }
}
