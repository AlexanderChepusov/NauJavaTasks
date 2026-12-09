package ru.chepusov.NauJava;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.chepusov.NauJava.repository.AccountRepository;
import ru.chepusov.NauJava.repository.OperationRepository;
import ru.chepusov.NauJava.repository.UserRepository;
import ru.chepusov.NauJava.service.DataPrepareService;
import ru.chepusov.NauJava.service.SavingsAnalysisService;

import java.util.List;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class SavingsAnalTest {

    @Mock
    private final UserRepository userRep;
    @Mock
    private final OperationRepository opRep;
    @Mock
    private final AccountRepository accRep;
    @Mock
    private final DataPrepareService dps;

    @InjectMocks
    private final SavingsAnalysisService sas;
    //@Autowired
    //public SavingsAnalTest(SavingsAnalysisService sas) {
//        this.sas = sas;
//    }

    @Autowired
    public SavingsAnalTest(UserRepository userRep, OperationRepository opRep, AccountRepository accRep, DataPrepareService dps, SavingsAnalysisService sas) {
        this.userRep = userRep;
        this.opRep = opRep;
        this.accRep = accRep;
        this.dps = dps;
        this.sas = sas;
    }

    @Test
    public void getCatsTest() {
        int id = 13;
        List<String> list = sas.getUserCategories(13);
        System.out.println(list);
    }
/*
    @Test
    public void t1() {
        // Вернуть конкретное значение
        when(userRep.findById(1L)).thenReturn(new User("Alice"));

// Вернуть значение для любых аргументов (матчеры)
        when(userRepository.findById(anyLong())).thenReturn(new User("Default"));

// Выбросить исключение
        when(userRepository.findById(-1L)).thenThrow(new IllegalArgumentException("Invalid ID"));

// Для void-методов используется doThrow / doNothing
        doThrow(new RuntimeException()).when(mockList).clear();
    }

 */
}
