package ru.chepusov.NauJava.dto;

import ru.chepusov.NauJava.entities.Category;

/**
 * Параметры платежей.
 * <p>
 *     Класс предназначен для передачи обработанных расходных операций
 *     пользователя для 1 категории в шаблон представления через контроллер.
 *     Реализована простейшая статистическая обработка: расчет
 *     суммарного расхода в категории, средней цены покупки, количество
 *     покупок в данной категории. Также реализован подсчет суммарного расхода
 *     и вычисление доли платежей по данной категории в общих тратах.
 *     Сумма, среднее, доля и суммарный расход округляются до сотых.
 * </p>
 */
public class PaymentDetail {
    private static double totalPayment;
    private final Category category;

    private String catName;

    public String getCatName() {
        return catName;
    }

    private double summ;
    private double average;
    private long count;

    public PaymentDetail(Category category) {
        this.category = category;
        this.catName = category.getName();
    }

    //Возвращает долю расходов в данной категории
    public double getPart() {
        return Math.round(summ / totalPayment * 10000) / 100.0;
    }

    public static double getTotalPayment() {
        return Math.round(totalPayment * 100) / 100.0;
    }

    public static void setTotalPayment(double totalPayment) {
        PaymentDetail.totalPayment = totalPayment;
    }

    public double getSumm() {
        return Math.round(summ * 100) / 100.0;
    }

    public void setSumm(double summ) {
        this.summ = summ;
    }

    public double getAverage() {
        return Math.round(average * 100) / 100.0;
    }

    public void setAverage(double average) {
        this.average = average;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return "Payment detail for " +
                 catName + " category: " +
                "summ = " + summ +
                ", average = " + average +
                ", count = " + count + ".";
    }
}
