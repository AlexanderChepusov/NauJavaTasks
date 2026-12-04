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
        return opRep.getUserSavingCategorises(id);
    }

    public List<SavingData> getSavingsData(long id) {
        long start = System.currentTimeMillis();
        List<String> categories = getUserCategories(id);
        log.info("Обрабатываем {} категорий.", categories.size());
        List<SavingData> result = new ArrayList<>();
        for (String x : categories) {
            try {
                log.debug("Работаем с {}", x);
                result.add(fillSavingData(id, x));
            }
            catch (Exception e) {
                System.out.println(e.getMessage());
                e.printStackTrace();
            }
        }
        log.info("Анализ накоплений осуществлен за {} мс.", System.currentTimeMillis() - start);
         return result;
    }

    public SavingData fillSavingData(long id, String catName) throws Exception {
        List<Account> accList = opRep.getSavingAccountsForCategory(id,catName);
        accList.sort(Comparator.comparing(Account::getId));
        log.debug("Найдено {} счетов.", accList.size());
        List<Double> amountList = opRep.getSavingAccountSumForCategory(id, catName);
        log.debug("Найдено {} сумм.", accList.size());
        int n = accList.size();
        int m = amountList.size();
        if (n == m) {
            double totalSumm = 0;
            Map<Account, Double> map = new TreeMap<>(Comparator.comparing(Account::getId));
            for (int i = 0; i < accList.size(); i++) {
                Account name = accList.get(i);
                double summ = amountList.get(i);
                summ = Math.round(summ * 100) / 100.0;
                totalSumm += summ;
                map.put(name, summ);
            }
            SavingData result = new SavingData();
            totalSumm = Math.round(totalSumm * 100) / 100.0;
            result.setCategoryName(catName);
            result.setAccountsSavings(map);
            result.setSumm(totalSumm);
            return result;
        } else {
            log.error("неправильно сработал аггрегированный запрос(((");
            throw new Exception("Wrong queries results: " + m + " and " + n);
        }

    }

}
