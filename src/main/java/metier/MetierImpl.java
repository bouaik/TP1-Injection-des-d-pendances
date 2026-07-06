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

    // Default constructor required for reflection and serialization/frameworks
    public MetierImpl() {
    }

    // Constructor with parameters for dependency injection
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

    // Setter for dependency injection (loose coupling)
    public void setDao(IDao dao) {
        this.dao = dao;
    }
}
