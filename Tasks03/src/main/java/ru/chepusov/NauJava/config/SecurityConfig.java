package ru.chepusov.NauJava.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import ru.chepusov.NauJava.service.UserAuthService;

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

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests((reqests) -> reqests
                    .requestMatchers("/swagger-ui/index.html", "/delete").hasRole("ADMIN")
                    //функция создания отчетов будет добавлена во второй версии
                    //.requestMatchers("/create", "/reports/create").hasRole("CREATOR")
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
                )
        ;
        return http.build();
    }
}
