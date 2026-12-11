package ru.chepusov.NauJava.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import ru.chepusov.NauJava.entities.Account;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий банковских счетов.
 * <p>
 *     Репозиторий для работы со счетами через БД.
 *     База извлекает счета по ID пользователя или номеру (ID) счета.
 * </p>
 */

@RepositoryRestResource
public interface AccountRepository extends CrudRepository<Account, Long> {
    @Query("select a from Account a where a.id = ?1")
    Optional<Account> findById(Long id);

    List<Account> findByUser_IdOrderByIdDesc(Long id);

    //List<Account> findAll();
}
