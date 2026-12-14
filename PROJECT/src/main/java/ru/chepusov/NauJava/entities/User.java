package ru.chepusov.NauJava.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Сущность "пользователь".
 * <p>
 * Хранит имя, фамилию, уникальный логин для доступа к системе
 * и связывает учетную запись с набором финансовых операций.
 * У пользователя может быть несколько счетов (в разных банках,
 * накопительный, дебетовый).
 * Реализует интерфейс UserDetails для работы со Spring Security.
 * К пользователю привязаны роли,по умолчанию - USER.
 * </p>
 */
@Entity
//@JsonIgnoreProperties("user") // Если сериализуем User, то внутри его accounts игнорируем поле user
@Table(name = "users")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String firstName;

    @Column
    private String lastName;

    @Column
    private Integer age;

    @NotBlank(message = "Логин - обязательный идентификатор!")
    @Column(unique = true)
    private String login;

    @Column
    //@JsonIgnore
    private String password;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "roles", columnDefinition = "text[]")
    @ColumnTransformer(write = "?::text[]")
    private List<Role> roles = new ArrayList<>();


    //Проверка для отображения в шаблоне информации только для администратора
    public boolean isAdmin() {
        return roles.contains(Role.ADMIN);
    }


    //@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    //private List<Operation> operations = new ArrayList<>();


    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Account> accounts = new ArrayList<>();

    public List<Account> getAccounts() {
        Collections.sort(accounts, Comparator.comparing(Account::getId));
        return accounts;
    }

    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts;
    }

    public List<Role> getRoles() {
        return roles;
    }

    public void setRoles(List<Role> roles) {
        this.roles = roles;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    @Override
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lsstName) {
        this.lastName = lsstName;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    @Override
    public String toString() {
        return id + "# " + firstName + " " +
                lastName
                + ", " + age + " years";
                //+ roles.stream().forEach(System.out::println + " ");
    }


    //Устанавливает набор привилегий пользователя по списку ролей
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<String> userRolesList = roles.stream().map(role -> role.name()).collect(Collectors.toList()); //toList();
        List<SimpleGrantedAuthority> list = userRolesList.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase(Locale.ROOT)))
                .collect(Collectors.toList());
        return list;
    }

    @Override
    public String getUsername() {
        return login;
    }
}
