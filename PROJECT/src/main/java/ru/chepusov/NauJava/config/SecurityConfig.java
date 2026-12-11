package ru.chepusov.NauJava.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import ru.chepusov.NauJava.service.UserAuthService;

/**
 * Бин конфигурации системы безопасности Spring.
 * <p>
 *     В данном узле создается бин кодирования паролей,
 *     а также задается цепочка фильтров безопасноти.
 *     В бин инжектируется сервис авторизации, реализующий
 *     {@code UserDetail}
 * </p>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private final UserAuthService userAuthService;

    public SecurityConfig(UserAuthService userAuthService) {
        this.userAuthService = userAuthService;
    }

    @Bean
    public PasswordEncoder getPasswordEncoder()
    {
        return new BCryptPasswordEncoder();
    }

    /**
     * Бин определяет цепочку фильтров безопасности Spring Security.
     * <p>
     *     Swagger-UI и операции удаления доступны только администратору.
     *     Всем доступны только эндпоинты регистрации, входа в систему,
     *     домашняя страница и просмотр имен пользователей.
     *     Все остальные эндпоинты требуют аутентификации.
     * </p>
     *
     * @param http  обрабатываемый запрос
     * @return      сгенерированная цепочка фильтров
     * @throws Exception исключения системы безопасности
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests((reqests) -> reqests
                    .requestMatchers("/swagger-ui/index.html", "/delete").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.PATCH, "/users/edit/**",
                            "/accounts/edit/**", "/marketplaces/edit/**",
                            "/categories/edit/**").hasAnyRole("ADMIN", "CREATOR")
                    .requestMatchers(HttpMethod.PUT, "/**").hasRole("CREATOR")
                    .requestMatchers("/register", "/","/login", "/home", "/index", "/users/view", "/users/list").permitAll()
                    .requestMatchers("/**").authenticated()
                )
                .formLogin(form -> form
                                .loginPage("/login")
                                .defaultSuccessUrl("/operations", true)
                                .permitAll()
                ).logout(logout -> logout
                                .logoutUrl("/logout")
                                .logoutSuccessUrl("/login?logout") // <-- КУДА ИДТИ ПОСЛЕ ВЫХОДА
                                .invalidateHttpSession(true)           // Удалить сессию (true по умолчанию)
                                .deleteCookies("JSESSIONID")
                                .permitAll()
                ).httpBasic(Customizer.withDefaults()) //для доступа по REST API
        ;
        //Для изменения данных через REST-API
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/rest/**"
                , "/users/edit/**"
                , "/accounts/edit/**"
                , "/categories/edit/**"
                , "/marketplaces/edit/**"
        ));
        return http.build();
    }
}
