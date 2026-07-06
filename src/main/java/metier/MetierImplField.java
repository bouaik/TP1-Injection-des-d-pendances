package metier;

import dao.IDao;

public class MetierImplField implements IMetier {
    private IDao dao; // No setter and no parameterized constructor

    @Override
    public double calcul() {
        if (dao == null) {
            throw new IllegalStateException("IDao dependency is not injected!");
        }
        return dao.getData() * 3.0;
    }
}
