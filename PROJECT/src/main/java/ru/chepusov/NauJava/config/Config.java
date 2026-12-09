package ru.chepusov.NauJava.config;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Общие настройки приложения.
 * <p>
 *     Бин конфигурации, который принимает общие параметры приложения:
 *     - имя приложения,
 *     - версия приложения,
 *     - временнАя зона.
 *     Параметры задаются в конфигурационном файле и имеют приставку "app".
 * </p>
 * <p>
 *     После создания выводит название и текущую версию.
 * </p>
 */
@Configuration
@ConfigurationProperties(prefix="app")
public class Config
{
    private String name;
    private String version;

    private int timeZone;

    public int getTimeZone() {
        return timeZone;
    }

    public void setTimeZone(int timeZone) {
        this.timeZone = timeZone;
    }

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
