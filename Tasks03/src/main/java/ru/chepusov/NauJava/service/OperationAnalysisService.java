package ru.chepusov.NauJava.service;

import org.springframework.stereotype.Service;
import ru.chepusov.NauJava.entities.Category;
import ru.chepusov.NauJava.entities.Operation;
import ru.chepusov.NauJava.repository.OperationRepository;

import java.util.DoubleSummaryStatistics;
import java.util.List;

@Service
public class OperationAnalysisService {
    private final OperationRepository opRep;

    public OperationAnalysisService(OperationRepository opRep) {
        this.opRep = opRep;
    }

    public String[][] getOperationsPerCategory(long id) { //Map<Category, Operation>
        //List<Category> cats2 = opRep.findCategoryByUserIdOrderByCategory_Name(id);
        List<String> cats = opRep.getUserCategorises(id);
        int n = cats.size();
        //Array{"сумма", "количество операций", "средний чек"}
        String data[][] = new String[n][4];
        int i = 0;
        //LOG
        //System.out.println("Найдено " + n + " категорий пользователя №" + id);
        for(String x : cats) {
            List<Operation> ops = opRep.findByUser_IdAndCategory_NameIgnoreCaseAndType(
                    id, x, "payment");
//            DoubleStream ds = (DoubleStream) ops.stream().map(op -> op.getAmount()).toList();
//            DoubleSummaryStatistics stats = ds.collect(DoubleSummaryStatistics::new,
//                    DoubleSummaryStatistics::accept,
//                    DoubleSummaryStatistics::combine);
            if (!ops.isEmpty() && ops != null) {
                DoubleSummaryStatistics ds = ops.stream()
                        .mapToDouble(op -> op.getAmount()) // используем mapToDouble
                        .summaryStatistics();

                data[i][0] = cats.get(i);
                data[i][1] = String.valueOf(Math.round(ds.getSum() * 100) / 100.0);
                data[i][2] = String.valueOf(Math.round(ds.getAverage() * 100) / 100.0);
                data[i][3] = String.valueOf(ds.getCount());
            }
            i++;
        }
        //printArr(data) ;//, cats);
        //Map<Category, Operation> map = new TreeMap<>();
        return data;

    }

    static void printArr(String[][] data){ //}, List<Category> list) {
        int i =0;
        for (String[] x : data ) {
            //System.out.print(list.get(i++) + ": ");
            for (String y : x) {
                System.out.print(y + "\t");
            }
            System.out.println();
        }
    }

    public double getBalance(long id) {
        Double income = getIncome(id);
        Double payment = getPayment(id);

        double result = income - payment;
        result = Math.round(result * 100) / 100.0;
        return result;
    }

    public double getIncome(long id) {
        Double income = opRep.getOperationsSumm(id, "income");
        if (income == null) {
            income = Double.valueOf(0);
        }
        income = Math.round(income * 100) / 100.0;
        return income;
    }

    public double getPayment(long id) {
        Double payment = opRep.getOperationsSumm(id, "payment");
        if (payment == null) {
            payment = Double.valueOf(0);
        }
        payment = Math.round(payment * 100) / 100.0;
        return payment;
    }


}
