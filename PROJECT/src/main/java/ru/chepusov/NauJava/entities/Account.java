package ru.chepusov.NauJava.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;

import java.time.OffsetDateTime;

/**
 * Сущность "банковский счет".
 * <p>
 *     Хранит в себе следующие атрибуты счета:
 *     - название счета, например, Green-bank;
 *     - тип счета: дебетовый, накопительный, вклад и т.п. (для детального анализа);
 *     - срок действия счета.
 *     Реализует связь "один-к-одному" по отношению к пользователю.
 * </p>
 */
@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    @NotBlank
    private String name;

    @Column
    private String type;

    @Column
    private OffsetDateTime expirationDate;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore //не сериализует родителя (т.е. пользователя)
    private User user;

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public OffsetDateTime getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(OffsetDateTime expirationDate) {
        this.expirationDate = expirationDate;
    }

    @Override
    public String toString() {
        return "Account_" + id + " "
                + name +
                ", type: " + type +
                ", finishes " + expirationDate;
    }

    public String presentAccount() {
        return id + "# " +
                name + (type == null ? "" : "(" + type + ")");
    }
}
