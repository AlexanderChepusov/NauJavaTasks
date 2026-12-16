package ru.chepusov.NauJava.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.transaction.annotation.Transactional;
import ru.chepusov.NauJava.entities.Account;
import ru.chepusov.NauJava.entities.Category;
import ru.chepusov.NauJava.entities.Marketplace;
import ru.chepusov.NauJava.entities.Operation;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Репозиторий финансовыых операций.
 * <p>
 *     Осуществляет извлечение финансовых операций и связанных
 *     объектов (пользователя, счет, магазин) из соответствующих
 *     таблиц БД.
 *     Поиск по категории осуществляется в нижнем регистре,
 *     чтобы избежать проблем работы Hibernate с прописными
 *     и строчными буквами.
 *     Методу findByIdAndUser_Id, который используется при
 *     редактировании операции, добавлена аннотация @EntityGraph:
 *     без него НЕ В РЕЖИМЕ ОТЛАДКИ падает с ошибкой LazyInitializationException .
 *
 * </p>
 */
@RepositoryRestResource
public interface OperationRepository extends CrudRepository<Operation, Long> {

    default List<Operation> findByCategory_Name(String category) {
        return findByCategory_NameIgnoreCase(category);
    }
    List<Operation> findByCategory_NameIgnoreCase(String name);

    List<Operation> findByUserAndCategory_NameIgnoreCase(long userId, String category);

    List<Operation> findByUser_IdAndCategory_NameIgnoreCaseAndType(long userId, String category, String type);

    List<Operation> findByUserId(long id);

    List<Operation> findByType(String type);

    @Query("select distinct o.category.name from Operation o where o.user.id = :id order by o.category.name")
    List<String> getUserCategorises(@Param("id") Long id);

    @Query("select distinct o.category.name from Operation o where o.user.id = :id and o.type='saving' order by o.category.name")
    List<String> getUserSavingCategorises(@Param("id") Long id);

    @Query("select o.account from Operation o where o.user.id = :id and o.type='saving' and o.category.name = :cat")  // group by o.account order by o.account.id")
    List<Account> getSavingAccountsForCategory (@Param("id") Long id, @Param("cat") String cat);

    @Query("select sum(o.amount) from Operation o where o.user.id = :id and o.type='saving' and o.category.name = :cat group by o.account.id order by o.account.id")
    List<Double> getSavingAccountSumForCategory (@Param("id") Long id, @Param("cat") String cat); //, @Param("accId") long accId);

    @Query("select sum(o.amount) from Operation o where o.user.id = :id and o.type= :type")
    Double getOperationsSumm(@Param("id") Long id, @Param("type") String type); //, @Param("accId") long accId);

    @Query("select o.id from Operation o where o.user.id = :id")
    Set<Long> getUserOperationsIdList(@Param("id") long id);

    @EntityGraph(attributePaths = {"account", "marketplace"})
    Optional<Operation> findByIdAndUser_Id(long opId, long userId);

    @Query("SELECT o FROM Operation o join o.category c where c.name = :cat ")
    List<Operation> findByCat(@Param("cat") String cat);

    //подсчитывает количество операций у пользователя #id
    long countByUser_Id(long id);

    //
    @Query("select o.marketplace, count(o) as num from Operation o where o.user.id = :id and o.type='payment' group by o.marketplace order by num desc")
    List<Object[]> findSortedMarketplaceForUser(@Param("id") long id);

    //Подсчитывает количество покупок пользователя в данном магазине
    long countOperationByUser_IdAndMarketplace_IdAndType(long uid, long mid, String type);

    //Попытка победить Hibernate... неудачная
    default List<Operation> findByCategoryName(String category) {
        if (category != null || !category.isEmpty()) {
            category =  category.substring(0, 1).toUpperCase() + category.substring(1);
        }
        return findByCategory_NameIgnoreCase(category);
    }

    //Зачищает счет в операциях при его удалении
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("update Operation o set o.account = null where o.account = :acc")
    long setNullForAccount(@Param("acc") Account acc);


}

