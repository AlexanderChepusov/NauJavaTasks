package ru.chepusov.NauJava;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.chepusov.NauJava.entities.Account;
import ru.chepusov.NauJava.entities.Category;
import ru.chepusov.NauJava.entities.Marketplace;
import ru.chepusov.NauJava.entities.User;
import ru.chepusov.NauJava.repository.AccountRepository;
import ru.chepusov.NauJava.repository.CategoryRepository;
import ru.chepusov.NauJava.repository.MarketplaceRepository;
import ru.chepusov.NauJava.repository.UserRepository;
import ru.chepusov.NauJava.service.DataPrepareService;

import java.util.List;

@SpringBootTest
public class DataPrepareServiceTest {

    private final UserRepository userRep;
    private final CategoryRepository catRep;
    private final MarketplaceRepository mpRep;
    private final AccountRepository accRep;
    private final DataPrepareService dps;

    @Autowired
    public DataPrepareServiceTest(CategoryRepository catRep, MarketplaceRepository mpRep
            , AccountRepository accRep, DataPrepareService dps, UserRepository userRep) {
        this.catRep = catRep;
        this.mpRep = mpRep;
        this.accRep = accRep;
        this.dps = dps;
        this.userRep = userRep;
    }

    @Test
    public void prepareCategoriesTest() {
        long correct = catRep.count(); //19
        List<Category> cats = dps.prepareCategories();
        int n = cats.size();
        Assertions.assertEquals(correct, n, "Не совпало количество категорий в базе!");
    }

    @Test
    public void prepareMarketplacesTest() {
        long correct = mpRep.count();
        List<Marketplace> mps = dps.prepareMarketplaces();
        int n = mps.size();
        Assertions.assertEquals(correct, n, "Не совпало количество магазинов!");
    }

    @Test
    public void getUserAccountsTest(){
        long id = 13;
        User user = userRep.findById(id);
        List<Account> userAccs = user.getAccounts();
        List<Account> serviceData = dps.getUserAccounts(id);
        System.out.println(userAccs.size() + " ---- " + serviceData.size());
        System.out.println(userAccs);
        System.out.println(serviceData);
        System.out.println(userAccs.equals(serviceData));
        Assertions.assertEquals(userAccs.size(), serviceData.size(), "Не совпал список счетов.");
    }
}
