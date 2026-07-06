package dao;

import framework.annotations.MyComponent;

@MyComponent("myDaoV2")
public class MyAnnotatedDaoV2 implements IDao {
    @Override
    public double getData() {
        System.out.println("MyAnnotatedDaoV2 (Mini Framework Annotations)");
        return 20.5;
    }
}
