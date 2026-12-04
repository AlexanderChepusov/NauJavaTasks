package ru.chepusov.NauJava.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.chepusov.NauJava.entities.Account;
import ru.chepusov.NauJava.entities.SavingData;
import ru.chepusov.NauJava.repository.AccountRepository;
import ru.chepusov.NauJava.repository.OperationRepository;
import ru.chepusov.NauJava.repository.UserRepository;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class SavingsAnalysisService {
    private final UserRepository userRep;
    private final OperationRepository opRep;
    private final AccountRepository accRep;
    private final DataPrepareService dps;

    private final ExecutorService threadPool;
    private static final Logger log = LoggerFactory.getLogger(SavingsAnalysisService.class);

    public SavingsAnalysisService(UserRepository userRep, OperationRepository opRep, AccountRepository accRep, DataPrepareService dps,
                                  ExecutorService threadPool) {
        this.userRep = userRep;
        this.opRep = opRep;
        this.accRep = accRep;
        this.dps = dps;
        this.threadPool = threadPool;
    }
    public List<String> getUserCategories(long id) {
        log.info("Запустился сбор категорий для User#{}", id);
        return opRep.getUserSavingCategorises(id);
    }

    public List<SavingData> getSavingsData(long id) {
        log.debug("GetSavingsData for User#{}", id);
        List<String> categories = getUserCategories(id);
        log.debug("Собираем данные для {} категорий.", categories.size());
        List<SavingData> result = new ArrayList<>();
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
         return result;
    }

    public SavingData fillSavingData(long id, String catName) throws Exception {
        long start = System.currentTimeMillis();
        List<Account> list2 = opRep.getSavingAccountsForCategory(id,catName);
        log.debug("В синхроне найдено {} счетов.", list2.size());
        //сортируется по accounts_id внутри задачи
        CompletableFuture<List<Account>> accounts = CompletableFuture.supplyAsync(() -> {
            List<Account> accsList = opRep.getSavingAccountsForCategory(id,catName);
            log.debug("Найдено {} счетов.", accsList.size());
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

        List<Account> accList = accounts.join();
        List<Double> amountList = amounts.join();

        int n = accList.size();
        int m = amountList.size();
        log.debug("Получено {} счетов и для них рассчитано {} сумм накоплений.", n, m);
        if (n == m) {
            double totalSumm = 0;
            Map<Account, Double> map = new ConcurrentHashMap<>(); // TreeMap<>(Comparator.comparing(Account::getId));

            for (int i = 0; i < accList.size(); i++) {
                final int index = i;
                threadPool.execute(() -> {
                    Account name = accList.get(index);
                    double summ = amountList.get(index);
                    summ = Math.round(summ * 100) / 100.0;
                    log.debug("В категории {}", catName);
                    //totalSumm += summ;
                    map.put(name, summ);
                    log.info("Для {} накоплено {} в {}.", catName, summ, name);
                });
            }
            SavingData result = new SavingData();
            TreeMap<Account, Double> sortedMap = new TreeMap<>(Comparator.comparing(Account::getId));
            sortedMap.putAll(map);
            result.setAccountsSavings(sortedMap);
            result.setCategoryName(catName);

            totalSumm = sortedMap.values().stream()
                    .filter(Objects::nonNull)
                    .mapToDouble(Double::doubleValue).sum();

            totalSumm = Math.round(totalSumm * 100) / 100.0;
            result.setSumm(totalSumm);
            System.out.println("Анализ расходных операций занял "
                    + (System.currentTimeMillis() - start) + " мс.");
            log.info("Анализ расходов занял {} мс.", System.currentTimeMillis() - start);
            return result;
        } else {
            log.error("Ошибка аггрегированных запросов с получением суммы накоплений для категории {}", catName);
            throw new Exception("Wrong queries results: " + m + " and " + n);
        }

    }

}
