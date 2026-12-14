package ru.chepusov.NauJava.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.OffsetDateTime;

/**
 * Сущность "финансовая операция".
 * <p>
 * Сущность связана с основной таблицей для анализа - с набором операций пользователя.
 * Каждая операция прявязана к конкретному пользователю, банковскому счету и магазину.
 * Со всеми этими сущностями реализована связь "Многие-к-одному".
 *
 * </p>
 */
@Entity
@Table(name = "operations")
public class Operation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String type;

    @Column
    @NotNull(message = "Сумма обязательна")
    @Positive(message = "Сумма должна быть больше нуля")
    private Double amount;

    @ManyToOne
    @JoinColumn(name = "category_name")
    private Category category;

    //@ManyToOne()
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")  // имя колонки в БД
    private Account account;

    //@ManyToOne
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column
    private OffsetDateTime dateTime;

    //@ManyToOne
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "marketplace_id")
    private Marketplace marketplace;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public OffsetDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(OffsetDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public Marketplace getMarketplace() {
        return marketplace;
    }

    public void setMarketplace(Marketplace marketplace) {
        this.marketplace = marketplace;
    }

    @Override
    public String toString() {
        if (type == null) type = "payment";
        return id + "::" + (type.toUpperCase()) + " $" + amount + " in "
                + category + " category " +
                dateTime + " in "
                + marketplace + " (userID "
                + user + "; accountID "
                + account + ").";

    }
}
