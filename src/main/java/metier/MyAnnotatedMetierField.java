package metier;

import dao.IDao;
import framework.annotations.MyAutowired;
import framework.annotations.MyComponent;
import framework.annotations.MyQualifier;

@MyComponent("myMetierField")
public class MyAnnotatedMetierField implements IMetier {
    
    @MyAutowired
    @MyQualifier("myDao")
    private IDao dao;

    @Override
    public double calcul() {
        if (dao == null) {
            throw new IllegalStateException("IDao dependency is not injected!");
        }
        return dao.getData() * 3;
    }
}
