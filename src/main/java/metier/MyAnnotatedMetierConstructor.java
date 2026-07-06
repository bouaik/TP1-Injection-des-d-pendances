package metier;

import dao.IDao;
import framework.annotations.MyAutowired;
import framework.annotations.MyComponent;
import framework.annotations.MyQualifier;

@MyComponent("myMetierConstructor")
public class MyAnnotatedMetierConstructor implements IMetier {
    private final IDao dao;

    @MyAutowired
    public MyAnnotatedMetierConstructor(@MyQualifier("myDaoV2") IDao dao) {
        this.dao = dao;
    }

    @Override
    public double calcul() {
        if (dao == null) {
            throw new IllegalStateException("IDao dependency is not injected!");
        }
        return dao.getData() * 2;
    }
}
