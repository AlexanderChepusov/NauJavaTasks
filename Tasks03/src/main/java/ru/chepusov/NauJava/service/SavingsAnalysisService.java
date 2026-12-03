package ru.chepusov.NauJava.service;

import lombok.extern.slf4j.Slf4j;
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
        log.info("Запустился сбор категорий для User#{}", id);
        return opRep.getUserSavingCategorises(id);
    }

    public List<SavingData> getSavingsData(long id) {
        log.debug("GetSavingsData for User#{}", id);
        List<String> categories = getUserCategories(id);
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
        List<Account> accList = opRep.getSavingAccountsForCategory(id,catName);
        accList.sort(Comparator.comparing(Account::getId));
        List<Double> amountList = opRep.getSavingAccountSumForCategory(id, catName);
        int n = accList.size();
        int m = amountList.size();
        log.debug("Получено {} счетов и для них рассчитано {} сумм накоплений.", n, m);
        if (n == m) {
            double totalSumm = 0;
            Map<Account, Double> map = new TreeMap<>(Comparator.comparing(Account::getId));
            for (int i = 0; i < accList.size(); i++) {
                Account name = accList.get(i);
                double summ = amountList.get(i);
                summ = Math.round(summ * 100) / 100.0;
                totalSumm += summ;
                map.put(name, summ);
                log.info("Для {} накоплено {}.", name, summ);
            }
            SavingData result = new SavingData();
            totalSumm = Math.round(totalSumm * 100) / 100.0;
            result.setCategoryName(catName);
            result.setAccountsSavings(map);
            result.setSumm(totalSumm);
            return result;
        } else {
            log.error("Ошибка аггрегированных запросов с получением суммы накоплений для категории {}", catName);
            throw new Exception("Wrong queries results: " + m + " and " + n);
        }

    }

}
