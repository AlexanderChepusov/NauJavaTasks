package ru.chepusov.NauJava;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.chepusov.NauJava.dto.PaymentDetail;
import ru.chepusov.NauJava.entities.Marketplace;
import ru.chepusov.NauJava.repository.OperationRepository;
import ru.chepusov.NauJava.service.PaymentAnalysisService;

import java.util.List;

@SpringBootTest
public class OpRepTest {
    private final PaymentAnalysisService pas;
    private final OperationRepository opRep;
    //private final PaymentAnalysisService oas;

    @Autowired
    public OpRepTest(PaymentAnalysisService pas, OperationRepository opRep) {
        this.pas = pas;
        this.opRep = opRep;
//        this.oas = oas;
    }




    @Test
    public void mpTest(){
        System.out.println("------------------MP-------------------------");
        long id = 13;
        List<Object[]> list = (opRep.findSortedMarketplaceForUser(id));
        System.out.println(list.size());
        for (Object[] row : list) {
            Marketplace marketplace = (Marketplace) row[0];
            Long count = (Long) row[1];
            System.out.println(marketplace + " - туда ходили " + count + " раз.");
        }
        List<Marketplace> l2 = pas.getFavoriteMarketplace(id);
        System.out.println(l2);
        long num = opRep.countOperationByUser_IdAndMarketplace_IdAndType(id,
                l2.get(0).getId(), "payment");
        System.out.println("NUM = " + num);
        System.out.println("!!!!!!!!!!-------------MP----------------!!!!!!!!!!");
    }


    //@Test
    public void queryTest() {
        System.out.println("----------------QUERY TEST----------------");
        int id= 13;
        List<PaymentDetail> list = pas.getOperationsPerCategory(id);
        for (PaymentDetail x : list) {
            System.out.print(x.getCatName() + " ");
            System.out.println();
        }
        Assertions.assertEquals(5, list.size());
    }

    //@Test
    public void getCatsTest() {
        //User user =
        List<String> list = opRep.getUserCategorises(Long.valueOf(13l));
        System.out.println(list);
        Assertions.assertEquals(5, list.size(), "Не совпало((");
    }

    //@Test
    public void balanceTest() {
        long id = 13;
        long p = 59786l ;
        long i = 260000l;
        System.out.println("<<<<<<<<<<<<------------->>>>>>>>>>>>");
        Assertions.assertEquals(i - p, pas.getBalance(id), "Не совпало...(");
        System.out.println(">>>>>>>>>>>>>>---------------<<<<<<<<<<<<<<<<<");
    }
}



