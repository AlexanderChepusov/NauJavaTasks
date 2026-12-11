package ru.chepusov.NauJava.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import ru.chepusov.NauJava.entities.Category;
import ru.chepusov.NauJava.entities.Marketplace;

import java.util.List;

/**
 * Репозиторий магазинов.
 * <p>
 * Используется для хранения и работы с торговыми точками.
 * Извлекает объект по имеющимся полям класса.
 * </p>
 */
@RepositoryRestResource
public interface MarketplaceRepository extends CrudRepository<Marketplace, Integer> {
    List<Marketplace> findByAddress(String address);
    Marketplace findById(long id);
    List<Marketplace> findByName(String name);
    List<Marketplace> findByWorkingTimeAfter(int hours);

    List<Marketplace> findAllByOrderById();
}
