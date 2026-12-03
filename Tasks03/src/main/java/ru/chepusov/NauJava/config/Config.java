package ru.chepusov.NauJava.config;

import java.util.Map;
import java.util.TreeMap;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.annotation.Scope;
import ru.chepusov.NauJava.entities.MoneyOperation;

@Configuration
@ConfigurationProperties(prefix="app")
public class Config
{
    String name;
    String version;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    @PostConstruct
    private void appDataPrint() {
        System.out.println("----- Application: " + name + ", version " + version + " -----");
    }
}
