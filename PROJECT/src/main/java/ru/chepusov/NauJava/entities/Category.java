package ru.chepusov.NauJava.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Locale;

/**
 * Сущность "категория покупок/накоплений".
 * <p>
 * Отражает
 * - наименование категории расходов/накоплений;
 * - процент кэшбека или накоплений;
 * - тип категории: доходы/расходы/накопления.
 * </p>
 */
@Entity
@Table(name = "categories")
public class Category {
    /**
     * Название категории.
     * Является первичным ключом в БД, поэтому изменение
     * имени категории затруднительно. Для переименования
     * рекомендуется создать категорию с новым именем,
     * а старую удалить (для этого реализован REST-интерфейс).
     */
    @Id
    @NotBlank(message = "Введите название категории!")
    private String name;

    /**
     * Процент кэшбека или ставка по вкладу.
     * В текущей версии программы не используется.
     * Данное поле заложено для реализации в следующих
     * версиях более сложного функционала с углубленным
     * анализом и оценкой доходов за счет получения кэшбека от
     * банков и процентов по вкладам.
     */
    @Column
    private Integer percentage;

    @Column
    private String type;


    //private Integer id;

    public Category(String name, Integer percentage, String type) {
        this.name = name.toLowerCase(Locale.ROOT);
        this.percentage = percentage;
        if (type.equalsIgnoreCase("income"))
            this.type = type;
        else
            this.type = "payment";
    }

    public Category(String name, Integer percentage) {
        this.name = name.toLowerCase(Locale.ROOT);
        this.percentage = percentage;
        this.type = "payment";
    }

    public Category(String name) {
        this.name = name.toLowerCase(Locale.ROOT);
        this.percentage = 0;
        this.type = "payment";
    }

    @Autowired
    public Category() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getPercentage() {
        return percentage;
    }

    public void setPercentage(Integer percentage) {
        this.percentage = percentage;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "Category: " +
                 name;
    }
}
