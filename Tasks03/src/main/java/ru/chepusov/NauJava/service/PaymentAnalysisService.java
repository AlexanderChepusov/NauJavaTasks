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

@Service
public class PaymentAnalysisService {
    private final OperationRepository opRep;
    private final CategoryRepository catRep;
    private static final Logger log = LoggerFactory.getLogger(PaymentAnalysisService.class);

    public PaymentAnalysisService(OperationRepository opRep, CategoryRepository catRep) {
        this.opRep = opRep;
        this.catRep = catRep;
    }

    public List<PaymentDetail> getOperationsPerCategory(long id) { //Map<Category, Operation>
        //List<Category> cats2 = opRep.findCategoryByUserIdOrderByCategory_Name(id);
        List<String> cats = opRep.getUserCategorises(id);
        int n = cats.size();
        log.debug("У пользователя {} найдены расходы в {} категориях.", id, n);

        List<PaymentDetail> paymentsList = new ArrayList<>();

        for(String x : cats) {
            List<Operation> ops = opRep.findByUser_IdAndCategory_NameIgnoreCaseAndType(
                    id, x, "payment");
            log.debug("Найдено {} операций для категории {}.", ops.size(), x);
//            DoubleStream ds = (DoubleStream) ops.stream().map(op -> op.getAmount()).toList();
//            DoubleSummaryStatistics stats = ds.collect(DoubleSummaryStatistics::new,
//                    DoubleSummaryStatistics::accept,
//                    DoubleSummaryStatistics::combine);
            if (!ops.isEmpty() && ops != null) {
                PaymentDetail pd = new PaymentDetail(catRep.findByName(x));
                log.debug("Создана единица анализа расходов для категории {}.", x);

                DoubleSummaryStatistics ds = ops.stream()
                        .mapToDouble(op -> op.getAmount()) // используем mapToDouble
                        .summaryStatistics();

                //запись названия категории - уже сделано в конструкторе
                //data[i][0] = cats.get(i);

                //записываем сумму расходов в категории
                //data[i][1] = String.valueOf(Math.round(ds.getSum() * 100) / 100.0);
                pd.setSumm(ds.getSum());

                //записываем средний чек
                //data[i][2] = String.valueOf(Math.round(ds.getAverage() * 100) / 100.0);
                pd.setAverage(ds.getAverage());

                //записываем количество операций
                //data[i][3] = String.valueOf(ds.getCount());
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


    public double getBalance(long id) {
        Double income = getIncome(id);
        Double payment = getPayment(id);

        double result = income - payment;
        result = Math.round(result * 100) / 100.0;
        log.debug("Баланс = {}", result);
        return result;
    }

    public double getIncome(long id) {
        Double income = opRep.getOperationsSumm(id, "income");
        if (income == null) {
            income = Double.valueOf(0);
        }
        income = Math.round(income * 100) / 100.0;
        log.debug("Суммарный доход = {}", income);
        return income;
    }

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
