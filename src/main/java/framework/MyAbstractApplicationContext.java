package framework;

import java.util.HashMap;
import java.util.Map;

public abstract class MyAbstractApplicationContext implements MyApplicationContext {
    protected Map<String, Object> beans = new HashMap<>();

    @Override
    public Object getBean(String name) {
        return beans.get(name);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getBean(Class<T> requiredType) {
        for (Object bean : beans.values()) {
            if (requiredType.isInstance(bean)) {
                return (T) bean;
            }
        }
        return null;
    }

    // Helper to convert String values to standard types
    protected Object convertType(String value, Class<?> targetType) {
        if (value == null) return null;
        if (targetType == String.class) return value;
        if (targetType == int.class || targetType == Integer.class) return Integer.parseInt(value);
        if (targetType == double.class || targetType == Double.class) return Double.parseDouble(value);
        if (targetType == boolean.class || targetType == Boolean.class) return Boolean.parseBoolean(value);
        if (targetType == long.class || targetType == Long.class) return Long.parseLong(value);
        if (targetType == float.class || targetType == Float.class) return Float.parseFloat(value);
        return value;
    }
}
