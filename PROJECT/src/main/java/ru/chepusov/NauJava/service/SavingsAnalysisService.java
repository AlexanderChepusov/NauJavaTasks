package ru.chepusov.NauJava.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.chepusov.NauJava.entities.Account;
import ru.chepusov.NauJava.dto.SavingDetail;
import ru.chepusov.NauJava.repository.AccountRepository;
import ru.chepusov.NauJava.repository.OperationRepository;
import ru.chepusov.NauJava.repository.UserRepository;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

/**
 * Сервис для анализа наковлений.
 * <p>
 *     Инжектирует пул потоков для паралелльной обработки запросов к БД.
 *     Проводит анализ накоплений текущего пользователя: выводит список
 *     направлений накопления, накопленную сумму, а тажке сколько и на каких
 *     счетах накоплено. Рассчитанные суммы округляются до сотых.
 * </p>
 */
@Service
public class SavingsAnalysisService {
    private final UserRepository userRep;
    private final OperationRepository opRep;
    private final AccountRepository accRep;
    private final DataPrepareService dps;
    private static final Logger log = LoggerFactory.getLogger(SavingsAnalysisService.class);

    public SavingsAnalysisService(UserRepository userRep, OperationRepository opRep, AccountRepository accRep, DataPrepareService dps) {
        this.userRep = userRep;
        this.opRep = opRep;
        this.accRep = accRep;
        this.dps = dps;
    }
    public List<String> getUserCategories(long id) {
        log.info("Запустился сбор категорий накоплений для User#{}", id);
        return opRep.getUserSavingCategorises(id);
    }

    /**
     * Анализирует накопления пользователя.
     * <p>
     *     Метод собирает, анализирует накопления текущего авторизованного
     *     пользователя и подготоавливает их для передачи в шаблон представления.
     *     Программа определяет категории накоплений, для каждой - подсчитывает
     *     накопленную сумму и ее распределение по счетам.
     * </p>
     * @param id идентификатор текущего авторизованного пользователя
     * @return список объектов анализа накоплений по каждой категории
     */
    public List<SavingDetail> getSavingsData(long id) {
        long start = System.currentTimeMillis();
        List<String> categories = getUserCategories(id);
        log.debug("Собираем данные для {} накоплений пользователя #{}.", categories.size(), id);
        List<SavingDetail> result = new ArrayList<>();
        for (String x : categories) {
            try {
                result.add(fillSavingData(id, x));
                log.info("Для пользователя №{} успешно собрана информация о накполениях для категории {}.", id, x);
            }
            catch (Exception e) {
                log.error("Ошибка получения данных накоплений для категории {}, пользователя №{}", x, id);
                System.out.println(e.getMessage());
                e.printStackTrace();
                }
        }
        log.info("Анализ накоплений занял {} мс.", System.currentTimeMillis() - start);
        return result;
    }

    /**
     * Собирает данные анализа накоплений.
     * <p>
     *     Для категории осуществляется сбор и анализ операций,
     *     на основе которых и рассчитывается итоговое
     *     накопление и распределение по счетам.
     *     Т.к. делается несколько запросов к базе для получения
     *     категорий и операций, то они реализованы в ассинхронных процессах
     *     ({@code CompletableFuture}). Результаты запросов: список счетов
     *     для напоплений и соответсующие суммы - сопоставляются и помещаются
     *     в словарь {@code Map}, который является частью {@link SavingDetail}.
     *     Рассчитанные суммы округляются до сотых.
     * </p>
     * @param id идентификатор текущего авторизованного пользователя
     * @param catName имя обрабатываемой категории
     * @return объект анализа накоплений по выбранному направлению
     * @throws Exception, если выполнение запросов завершилось неудачей
     */

    public SavingDetail fillSavingData(long id, String catName) throws Exception {
        //сортируется по accounts_id внутри задачи
        CompletableFuture<List<Account>> accounts = CompletableFuture.supplyAsync(() -> {
            List<Account> accsList = opRep.getSavingAccountsForCategory(id,catName);
            log.debug("Для {} найдено {} счетов.", catName, accsList.size());
            if (accsList != null) {
                accsList.sort(Comparator.comparing(Account::getId));
            }
            return accsList;
        });

        //сортируется по account_id в запросе
        CompletableFuture<List<Double>> amounts = CompletableFuture.supplyAsync(() -> {
            return opRep.getSavingAccountSumForCategory(id, catName);
        });
        CompletableFuture.allOf(accounts, amounts).join();

        //сопоставляются данные счетов и сумм, накопленных на них
        List<Account> accList = accounts.join();
        List<Double> amountList = amounts.join();

        int n = accList.size();
        int m = amountList.size();
        log.debug("В категории {} получено {} счетов и для них рассчитано {} сумм накоплений.", catName, n, m);
        if (n == m) {
            double totalSumm = 0;
            Map<Account, Double> map = new TreeMap<>(Comparator.comparing(Account::getId));

            for (int i = 0; i < accList.size(); i++) {
                Account name = accList.get(i);
                double summ = amountList.get(i);
                summ = Math.round(summ * 100) / 100.0;
                totalSumm += summ;
                map.put(name, summ);
                log.info("Для {} накоплено {} в {}.", catName, totalSumm, name);
            }

            SavingDetail result = new SavingDetail();
            result.setAccountsSavings(map);
            result.setCategoryName(catName);
            totalSumm = Math.round(totalSumm * 100) / 100.0;
            result.setSumm(totalSumm);
            return result;
        } else {
            log.error("Ошибка аггрегированных запросов с получением суммы накоплений для категории {}", catName);
            throw new Exception("Wrong queries results: " + m + " and " + n);
        }

    }

}
