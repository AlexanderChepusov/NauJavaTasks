package ru.chepusov.NauJava.entities;

import jakarta.persistence.*;

/**
 * Сущность "магазин".
 * <p>
 * Хранит следующие данные о точке продаж:
 * - название магазина,
 * - адрес магазина,
 * - время работы.
 * </p>
 * <p>
 *     В текущей версии не несет особой смысловой нагрузки.
 *     Будет использована в следующих версиях для анализа
 *     покупок, определения самого "популярного" магазина.
 * </p>
 */
@Entity
@Table(name = "marketplaces")

public class Marketplace {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Override
    public String toString() {
        return "Supermarket " +
                name + "(#" + id +
                "), address: " + address +
                ", works until " + workingTime;
    }

    @Column
    private String name;

    @Column
    private String address;

    @Column
    private Integer workingTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getWorkingTime() {
        return workingTime;
    }

    public void setWorkingTime(Integer workingTime) {
        this.workingTime = workingTime;
    }
}
