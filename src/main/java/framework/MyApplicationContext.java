package framework;

public interface MyApplicationContext {
    Object getBean(String name);
    <T> T getBean(Class<T> requiredType);
}
