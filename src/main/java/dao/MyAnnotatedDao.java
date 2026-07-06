package dao;

import framework.annotations.MyComponent;

@MyComponent("myDao")
public class MyAnnotatedDao implements IDao {
    @Override
    public double getData() {
        System.out.println("MyAnnotatedDao (Mini Framework Annotations)");
        return 10.5;
    }
}
