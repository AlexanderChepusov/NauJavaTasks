package ru.chepusov.NauJava.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
@ConfigurationProperties(prefix="threads")
public class AsyncConfig {
    private int num;

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }

    //количество потоков в пуле


    @Bean(destroyMethod = "shutdown")
    public ExecutorService fixedThreadPool() {
        System.out.println("Threads number is " + num);
        return Executors.newFixedThreadPool(num);
    }
}
