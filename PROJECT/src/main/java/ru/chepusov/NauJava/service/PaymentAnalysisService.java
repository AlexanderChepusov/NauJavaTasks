package ru.chepusov.NauJava.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.chepusov.NauJava.dto.PaymentDetail;
import ru.chepusov.NauJava.entities.Marketplace;
import ru.chepusov.NauJava.entities.Operation;
import ru.chepusov.NauJava.repository.CategoryRepository;
import ru.chepusov.NauJava.repository.OperationRepository;

import java.util.*;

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
            Collections.sort(paymentsList, Comparator.comparing(PaymentDetail::getPart).reversed());
            return paymentsList;
        } else {
            return Collections.emptyList();
        }
    }

    /**
     * Определяет любимые магазины пользователя.
     * Подсчитывает, в каких супермаркетах было совершено
     * больше всего покупок. Магазинов может быть
     * больше 1, поэтому возвращается список. Если
     * покупок не было, то возвращается пустой список.
     *
     * @param id    идентификатор пользователя
     * @return      список любимых магазинов
     */
    public List<Marketplace> getFavoriteMarketplace(long id) {
        List<Object[]> mps = opRep.findSortedMarketplaceForUser(id);
        if (mps.size() == 0) {
            return Collections.emptyList();
        }
        List<Marketplace> result = new ArrayList<>();
        long n = countMostPopularMarketPlace(mps);
        for (int i = 0; i < n; i++) {
            result.add((Marketplace)mps.get(i)[0]);
        }
        log.debug("Для пользователя #{} найдено {} любимых магазинов, куда он ходил {} раз.",
                id, result.size(), mps.get(0)[0]);
        return result;
    }

    /**
     * Опредлеяет количество самых популярных магазинов.
     *
     * @param list  набор массивов, где [0] - магазин {@code MarketPlace}, а [1] - количество покупок в нем
     * @return      количество самых популярных магазинов
     */
    private long countMostPopularMarketPlace(List<Object[]> list) {
        long result = 0;
        if (list == null || list.isEmpty()) {
            log.error("Пользователь не ходил в магазины.");
            return 0l;
        }
        long i = 0;
        for (Object[] x : list) {
            if ((Long)x[1] >= i) {
                result++;
                i = (Long) x[1];
            } else {
                break;
            }
        }
        return result;
    }

    /**
     * Подсчитывает количество покупок в любимом магазине.
     *
     * @param id    идентификатор пользователя
     * @param mp    любимый магазин
     * @return      количество покупок в любимом магазине
     */
    public long countPurchasesInFavoriteMarketplace(long id, Marketplace mp) {
        return opRep.countOperationByUser_IdAndMarketplace_IdAndType(id, mp.getId(), "payment");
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
