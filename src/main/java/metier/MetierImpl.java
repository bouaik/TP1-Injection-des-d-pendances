package metier;

import dao.IDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component("metier")
public class MetierImpl implements IMetier {

    @Autowired
    @Qualifier("dao")
    private IDao dao;


    public MetierImpl() {
    }


    public MetierImpl(IDao dao) {
        this.dao = dao;
    }

    @Override
    public double calcul() {
        if (dao == null) {
            throw new IllegalStateException("IDao dependency is not injected!");
        }
        double data = dao.getData();
        double res = data * 5.4;
        return res;
    }


    public void setDao(IDao dao) {
        this.dao = dao;
    }
}
