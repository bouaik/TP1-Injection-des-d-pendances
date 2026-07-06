package dao;

import org.springframework.stereotype.Component;

@Component("daoV2")
public class DaoImplV2 implements IDao {
    @Override
    public double getData() {
        System.out.println("Version Web Service / Capteurs");
        double temp = 15.4;
        return temp;
    }
}
