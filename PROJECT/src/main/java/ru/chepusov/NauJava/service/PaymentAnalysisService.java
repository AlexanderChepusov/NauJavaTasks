package ru.chepusov.NauJava.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.chepusov.NauJava.dto.PaymentDetail;
import ru.chepusov.NauJava.entities.Operation;
import ru.chepusov.NauJava.repository.CategoryRepository;
import ru.chepusov.NauJava.repository.OperationRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.DoubleSummaryStatistics;
import java.util.List;

/**
 * Сервис для анализа расходов.
 * <p>
 *     Для текущего авторизованного пользователя проводится анализ расходов:
 *      - подсчитываются суммарный доход и расход, анализируется их баланс (в шаблоне);
 *      - для каждой категории вычисляются суммарные траты, средний чек, количество
 *      операций, а также определяетя доля расходов по категории в общих затратах.
 *      Рассчитанные суммы округлены до сотых.
 * </p>
 */
@Service
public class PaymentAnalysisService {
    private final OperationRepository opRep;
    private final CategoryRepository catRep;
    private static final Logger log = LoggerFactory.getLogger(PaymentAnalysisService.class);

    public PaymentAnalysisService(OperationRepository opRep, CategoryRepository catRep) {
        this.opRep = opRep;
        this.catRep = catRep;
    }

    /**
     * Обрабатывает операции пользователя.
     * <p>
     *     Собирает информацию о категориях расходов пользователя,
     *     далее для каждой категории рассчитывает сумму расходов,
     *     средний чек, количество операций и долю трат по категории
     *     в общих расходах. Рассчитанные суммы округляются до сотых.
     * </p>
     * @param id идентификатор текущего пользователя
     * @return список объектов анализа для каждой категории расходов
     * или пустой список, если операций не найдено
     */
    public List<PaymentDetail> getOperationsPerCategory(long id) { //Map<Category, Operation>
        //обнуляем суммарный расход, чтобы он не накапливался при обновлении странички
        PaymentDetail.setTotalPayment(0.0);
        List<String> cats = opRep.getUserCategorises(id);
        int n = cats.size();
        log.debug("У пользователя {} найдены расходы в {} категориях.", id, n);

        List<PaymentDetail> paymentsList = new ArrayList<>();

        for(String x : cats) {
            List<Operation> ops = opRep.findByUser_IdAndCategory_NameIgnoreCaseAndType(
                    id, x, "payment");
            log.debug("Найдено {} операций для категории {}.", ops.size(), x);
            if (!ops.isEmpty() && ops != null) {
                PaymentDetail pd = new PaymentDetail(catRep.findByName(x));
                log.debug("Создана единица анализа расходов для категории {}.", x);

                DoubleSummaryStatistics ds = ops.stream()
                        .mapToDouble(op -> op.getAmount()) // используем mapToDouble
                        .summaryStatistics();

                pd.setSumm(ds.getSum());
                pd.setAverage(ds.getAverage());
                pd.setCount(ds.getCount());

                PaymentDetail.setTotalPayment(PaymentDetail.getTotalPayment() + ds.getSum());

                paymentsList.add(pd);
                log.debug("В список внесены данные по категории: {}", pd);
            }
        }
        log.debug("Обработаны {} категорий, итоговый расход - {}"
                , paymentsList.size(), PaymentDetail.getTotalPayment());
        if (paymentsList.size() != 0) {
            return paymentsList;
        } else {
            return Collections.emptyList();
        }
    }

    //Возвращает разницу доходов и расходов
    public double getBalance(long id) {
        Double income = getIncome(id);
        Double payment = getPayment(id);

        double result = income - payment;
        result = Math.round(result * 100) / 100.0;
        log.debug("Баланс = {}", result);
        return result;
    }

    //Возвращает сумму доходов пользователя
    public double getIncome(long id) {
        Double income = opRep.getOperationsSumm(id, "income");
        if (income == null) {
            income = Double.valueOf(0);
        }
        income = Math.round(income * 100) / 100.0;
        log.debug("Суммарный доход = {}", income);
        return income;
    }

    //Возвращает сумму расходов пользователя
    public double getPayment(long id) {
        Double payment = opRep.getOperationsSumm(id, "payment");
        if (payment == null) {
            payment = Double.valueOf(0);
        }
        payment = Math.round(payment * 100) / 100.0;
        log.debug("Суммарный расход = {}", payment);
        return payment;
    }


}
