package ru.chepusov.NauJava.entities;

import java.util.Map;
import java.util.TreeMap;

public class SavingData {
    private String categoryName;
    private Map<Account, Double> accountsSavings = new TreeMap<>();

    @Override
    public String toString() {
        return "Savings for " +
                categoryName + "-category: \n\t" +
                accMoney(accountsSavings);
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
