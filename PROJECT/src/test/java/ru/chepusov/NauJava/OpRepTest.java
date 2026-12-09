package ru.chepusov.NauJava;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.chepusov.NauJava.dto.PaymentDetail;
import ru.chepusov.NauJava.repository.OperationRepository;
import ru.chepusov.NauJava.service.PaymentAnalysisService;

import java.util.List;

@SpringBootTest
public class OpRepTest {

    private final OperationRepository opRep;
    private final PaymentAnalysisService oas;

    @Autowired
    public OpRepTest(OperationRepository opRep, PaymentAnalysisService oas) {
        this.opRep = opRep;
        this.oas = oas;
    }


    @Test
    public void queryTest() {
        System.out.println("----------------QUERY TEST----------------");
        int id= 13;
        List<PaymentDetail> list = oas.getOperationsPerCategory(id);
        for (PaymentDetail x : list) {
            System.out.print(x.getCatName() + " ");
            System.out.println();
        }
        Assertions.assertEquals(5, list.size());
    }

    @Test
    public void getCatsTest() {
        //User user =
        List<String> list = opRep.getUserCategorises(Long.valueOf(13l));
        System.out.println(list);
        Assertions.assertEquals(5, list.size(), "Не совпало((");
    }

    @Test
    public void balanceTest() {
        long id = 13;
        long p = 59786l ;
        long i = 260000l;
        System.out.println("<<<<<<<<<<<<------------->>>>>>>>>>>>");
        Assertions.assertEquals(i - p, oas.getBalance(id), "Не совпало...(");
        System.out.println(">>>>>>>>>>>>>>---------------<<<<<<<<<<<<<<<<<");
    }
}



