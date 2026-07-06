package metier;

import dao.IDao;
import framework.annotations.MyAutowired;
import framework.annotations.MyComponent;
import framework.annotations.MyQualifier;

@MyComponent("myMetierSetter")
public class MyAnnotatedMetierSetter implements IMetier {
    private IDao dao;

    @MyAutowired
    public void setDao(@MyQualifier("myDaoV2") IDao dao) {
        this.dao = dao;
    }

    @Override
    public double calcul() {
        if (dao == null) {
            throw new IllegalStateException("IDao dependency is not injected!");
        }
        return dao.getData() * 4;
    }
}
