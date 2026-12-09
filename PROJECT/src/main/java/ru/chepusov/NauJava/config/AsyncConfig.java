package ru.chepusov.NauJava.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Создает глобальный пул потоков и удаляет его при завершении работы приложения.
 * <p>
 *     Пул потоков с фиксированным размером создается в отдельном бине,
 *     чтобы Spring мог контролировать его жизненный цикл и автоматически закрывать
 *     ресурс при завершении работы.
 * </p>
 * <p>
 *     Количество потоков задается в файле {@code application.properties}
 *     через свойство {@code threads.num}.
 * </p>
 */
@Configuration
@ConfigurationProperties(prefix="threads")
public class AsyncConfig {
    /**
     * Количество потоков в пуле
     */
    private int num = 4;

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }

    /**
     * Создает и настраивает бин пула потоков с фиксированным размером.
     * <p>
     * При завершении работы приложения автоматически закрывается
     * Spring'ом за счет вызова метода {@code shutdown()}.
     * </p>
     * @return настроенный экземпляр {@link ExecutorService} (FixedThreadPool)
     */
    @Bean(destroyMethod = "shutdown")
    public ExecutorService fixedThreadPool() {
        System.out.println("Threads number is " + num);
        return Executors.newFixedThreadPool(num);
    }
}
