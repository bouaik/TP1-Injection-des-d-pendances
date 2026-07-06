package framework;

import framework.annotations.MyAutowired;
import framework.annotations.MyComponent;
import framework.annotations.MyQualifier;

import java.io.File;
import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

public class MyAnnotationConfigApplicationContext extends MyAbstractApplicationContext {
    private Map<String, Class<?>> componentClasses = new HashMap<>();

    public MyAnnotationConfigApplicationContext(String... packageNames) {
        try {
            for (String pkg : packageNames) {
                scanPackage(pkg);
            }
            instantiateComponents();
            populateComponents();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize annotation context", e);
        }
    }

    private void scanPackage(String packageName) throws Exception {
        String path = packageName.replace('.', '/');
        URL resource = Thread.currentThread().getContextClassLoader().getResource(path);
        if (resource != null) {
            String decodedPath = URLDecoder.decode(resource.getFile(), "UTF-8");
            File directory = new File(decodedPath);
            if (directory.exists() && directory.isDirectory()) {
                scanDirectory(directory, packageName);
            }
        }
    }

    private void scanDirectory(File directory, String packageName) throws Exception {
        File[] files = directory.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                scanDirectory(file, packageName + "." + file.getName());
            } else if (file.getName().endsWith(".class")) {
                String className = packageName + "." + file.getName().substring(0, file.getName().length() - 6);
                Class<?> clazz = Class.forName(className);
                if (clazz.isAnnotationPresent(MyComponent.class)) {
                    MyComponent myComponent = clazz.getAnnotation(MyComponent.class);
                    String beanId = myComponent.value();
                    if (beanId.isEmpty()) {
                        String simpleName = clazz.getSimpleName();
                        beanId = simpleName.substring(0, 1).toLowerCase() + simpleName.substring(1);
                    }
                    componentClasses.put(beanId, clazz);
                }
            }
        }
    }

    private void instantiateComponents() throws Exception {
        for (String beanId : componentClasses.keySet()) {
            getOrInstantiate(beanId);
        }
    }

    private Object getOrInstantiate(String beanId) throws Exception {
        if (beans.containsKey(beanId)) {
            return beans.get(beanId);
        }

        Class<?> clazz = componentClasses.get(beanId);
        if (clazz == null) {
            throw new RuntimeException("No component class registered for bean ID: " + beanId);
        }

        Constructor<?> autowiredConstructor = null;
        for (Constructor<?> c : clazz.getDeclaredConstructors()) {
            if (c.isAnnotationPresent(MyAutowired.class)) {
                autowiredConstructor = c;
                break;
            }
        }

        Object instance;
        if (autowiredConstructor != null) {
            Class<?>[] paramTypes = autowiredConstructor.getParameterTypes();
            Annotation[][] paramAnnotations = autowiredConstructor.getParameterAnnotations();
            Object[] args = new Object[paramTypes.length];

            for (int i = 0; i < paramTypes.length; i++) {
                String refId = null;
                for (Annotation ann : paramAnnotations[i]) {
                    if (ann instanceof MyQualifier) {
                        refId = ((MyQualifier) ann).value();
                        break;
                    }
                }
                if (refId != null) {
                    args[i] = getOrInstantiate(refId);
                } else {
                    args[i] = getBeanByType(paramTypes[i]);
                }
            }
            autowiredConstructor.setAccessible(true);
            instance = autowiredConstructor.newInstance(args);
        } else {
            Constructor<?> defaultConstructor = clazz.getDeclaredConstructor();
            defaultConstructor.setAccessible(true);
            instance = defaultConstructor.newInstance();
        }

        beans.put(beanId, instance);
        return instance;
    }

    private Object getBeanByType(Class<?> type) throws Exception {
        for (Object bean : beans.values()) {
            if (type.isInstance(bean)) {
                return bean;
            }
        }
        for (Map.Entry<String, Class<?>> entry : componentClasses.entrySet()) {
            if (type.isAssignableFrom(entry.getValue())) {
                return getOrInstantiate(entry.getKey());
            }
        }
        throw new RuntimeException("No bean of type found: " + type.getName());
    }

    private void populateComponents() throws Exception {
        for (String beanId : componentClasses.keySet()) {
            Object instance = beans.get(beanId);
            if (instance == null) continue;

            Class<?> clazz = instance.getClass();

            // 1. Direct Field (attribute) injection
            Class<?> current = clazz;
            while (current != null) {
                for (Field field : current.getDeclaredFields()) {
                    if (field.isAnnotationPresent(MyAutowired.class)) {
                        Object dependency;
                        if (field.isAnnotationPresent(MyQualifier.class)) {
                            String qualifierValue = field.getAnnotation(MyQualifier.class).value();
                            dependency = getOrInstantiate(qualifierValue);
                        } else {
                            dependency = getBeanByType(field.getType());
                        }
                        field.setAccessible(true);
                        field.set(instance, dependency);
                    }
                }
                current = current.getSuperclass();
            }

            // 2. Method/Setter injection
            for (Method method : clazz.getMethods()) {
                if (method.isAnnotationPresent(MyAutowired.class)) {
                    Class<?>[] paramTypes = method.getParameterTypes();
                    Annotation[][] paramAnnotations = method.getParameterAnnotations();
                    Object[] args = new Object[paramTypes.length];

                    for (int i = 0; i < paramTypes.length; i++) {
                        String refId = null;
                        for (Annotation ann : paramAnnotations[i]) {
                            if (ann instanceof MyQualifier) {
                                refId = ((MyQualifier) ann).value();
                                break;
                            }
                        }
                        if (refId != null) {
                            args[i] = getOrInstantiate(refId);
                        } else {
                            args[i] = getBeanByType(paramTypes[i]);
                        }
                    }
                    method.setAccessible(true);
                    method.invoke(instance, args);
                }
            }
        }
    }
}
