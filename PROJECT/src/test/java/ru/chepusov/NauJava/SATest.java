package ru.chepusov.NauJava;


import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.chepusov.NauJava.repository.AccountRepository;
import ru.chepusov.NauJava.repository.OperationRepository;
import ru.chepusov.NauJava.repository.UserRepository;
import ru.chepusov.NauJava.service.DataPrepareService;
import ru.chepusov.NauJava.service.SavingsAnalysisService;

@SpringBootTest
class SATest {
    private final UserRepository userRep;
    private final OperationRepository opRep;
    private final AccountRepository accRep;
    private final DataPrepareService dps;

    private final SavingsAnalysisService sas;

    @Autowired
    public SATest(UserRepository userRep, OperationRepository opRep, AccountRepository accRep, DataPrepareService dps, SavingsAnalysisService sas) {
        this.userRep = userRep;
        this.opRep = opRep;
        this.accRep = accRep;
        this.dps = dps;
        this.sas = sas;
    }

    @Test
    public void getCatsTest() {
        long id = 13l;
        System.out.println(sas.getUserCategories(id));
    }

    @Test
    public void getinfoTest() throws Exception {
        long id = 13l;
        String cat = "10% for youself";
        cat = "new apartment";
        System.out.println("----------------------------");
        try {
            System.out.println(sas.fillSavingData(id, cat));
        } catch (Exception e) {
            System.out.println("<----- Problem.... ----->");
            e.printStackTrace();
        }
        System.out.println("----------------------------");
    }

    @Test
    public void getSavingsInfoTest(){
        long id = 13l;
        System.out.println(sas.getSavingsData(id));
    }


}
