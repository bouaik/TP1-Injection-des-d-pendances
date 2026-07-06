package metier;

import dao.IDao;

public class MetierImplConstructor implements IMetier {
    private final IDao dao;

    public MetierImplConstructor(IDao dao) {
        this.dao = dao;
    }

    @Override
    public double calcul() {
        if (dao == null) {
            throw new IllegalStateException("IDao dependency is not injected!");
        }
        return dao.getData() * 2.0;
    }
}
