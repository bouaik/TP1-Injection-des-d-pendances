package framework;

import framework.xml.BeanXml;
import framework.xml.BeansXml;
import framework.xml.ConstructorArgXml;
import framework.xml.PropertyXml;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Unmarshaller;

import java.io.FileInputStream;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MyXmlXmlApplicationContext extends MyAbstractApplicationContext {
    private Map<String, BeanXml> definitions = new HashMap<>();

    public MyXmlXmlApplicationContext(String xmlConfigPath) {
        try {
            loadDefinitions(xmlConfigPath);
            instantiateBeans();
            populateBeans();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize XML context from path: " + xmlConfigPath, e);
        }
    }

    private void loadDefinitions(String configPath) throws Exception {
        JAXBContext jaxbContext = JAXBContext.newInstance(BeansXml.class);
        Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
        
        InputStream is = getClass().getClassLoader().getResourceAsStream(configPath);
        if (is == null) {
            is = new FileInputStream(configPath);
        }
        
        BeansXml beansXml = (BeansXml) unmarshaller.unmarshal(is);
        for (BeanXml bean : beansXml.getBeans()) {
            if (bean.getId() == null || bean.getId().isEmpty()) {
                // Generate default id if not specified
                String[] parts = bean.getClassName().split("\\.");
                String simpleName = parts[parts.length - 1];
                String id = simpleName.substring(0, 1).toLowerCase() + simpleName.substring(1);
                bean.setId(id);
            }
            definitions.put(bean.getId(), bean);
        }
    }

    private void instantiateBeans() throws Exception {
        for (String id : definitions.keySet()) {
            createBean(id);
        }
    }

    private Object createBean(String id) throws Exception {
        if (beans.containsKey(id)) {
            return beans.get(id);
        }

        BeanXml definition = definitions.get(id);
        if (definition == null) {
            throw new RuntimeException("No bean definition found for: " + id);
        }

        Class<?> clazz = Class.forName(definition.getClassName());
        List<ConstructorArgXml> constructorArgs = definition.getConstructorArgs();

        Object beanInstance;
        if (constructorArgs == null || constructorArgs.isEmpty()) {
            // Instantiate with default constructor
            Constructor<?> constructor = clazz.getDeclaredConstructor();
            constructor.setAccessible(true);
            beanInstance = constructor.newInstance();
        } else {
            // Constructor injection
            int argCount = constructorArgs.size();
            Object[] resolvedArgs = new Object[argCount];

            // Resolve argument references/values recursively
            for (int i = 0; i < argCount; i++) {
                ConstructorArgXml arg = constructorArgs.get(i);
                if (arg.getRef() != null) {
                    resolvedArgs[i] = createBean(arg.getRef());
                } else {
                    resolvedArgs[i] = arg.getValue();
                }
            }

            // Find matching constructor
            Constructor<?> matchingConstructor = null;
            Object[] finalArgs = null;

            for (Constructor<?> constructor : clazz.getDeclaredConstructors()) {
                if (constructor.getParameterCount() == argCount) {
                    Class<?>[] paramTypes = constructor.getParameterTypes();
                    boolean match = true;
                    Object[] tempArgs = new Object[argCount];

                    for (int j = 0; j < argCount; j++) {
                        Object resolved = resolvedArgs[j];
                        if (resolved instanceof String && constructorArgs.get(j).getRef() == null) {
                            // Convert String value to match constructor argument type
                            try {
                                tempArgs[j] = convertType((String) resolved, paramTypes[j]);
                            } catch (Exception e) {
                                match = false;
                                break;
                            }
                        } else {
                            // Check compatibility of injected bean
                            if (resolved != null && !isAssignable(paramTypes[j], resolved.getClass())) {
                                match = false;
                                break;
                            }
                            tempArgs[j] = resolved;
                        }
                    }

                    if (match) {
                        matchingConstructor = constructor;
                        finalArgs = tempArgs;
                        break;
                    }
                }
            }

            if (matchingConstructor == null) {
                throw new NoSuchMethodException("No matching constructor found for class: " + clazz.getName());
            }

            matchingConstructor.setAccessible(true);
            beanInstance = matchingConstructor.newInstance(finalArgs);
        }

        beans.put(id, beanInstance);
        return beanInstance;
    }

    private void populateBeans() throws Exception {
        for (String id : definitions.keySet()) {
            populateBean(id);
        }
    }

    private void populateBean(String id) throws Exception {
        Object beanInstance = beans.get(id);
        BeanXml definition = definitions.get(id);
        if (beanInstance == null || definition == null) return;

        Class<?> clazz = beanInstance.getClass();

        for (PropertyXml prop : definition.getProperties()) {
            String name = prop.getName();
            Object valueToInject;

            if (prop.getRef() != null) {
                valueToInject = createBean(prop.getRef());
            } else {
                valueToInject = prop.getValue();
            }

            // 1. Try Setter method first
            String setterName = "set" + name.substring(0, 1).toUpperCase() + name.substring(1);
            Method setterMethod = null;

            for (Method m : clazz.getMethods()) {
                if (m.getName().equals(setterName) && m.getParameterCount() == 1) {
                    setterMethod = m;
                    break;
                }
            }

            if (setterMethod != null) {
                Class<?> paramType = setterMethod.getParameterTypes()[0];
                if (prop.getRef() == null) {
                    valueToInject = convertType((String) valueToInject, paramType);
                }
                setterMethod.invoke(beanInstance, valueToInject);
            } else {
                // 2. Direct Field access if no setter method is found
                Field field = getDeclaredField(clazz, name);
                if (field != null) {
                    field.setAccessible(true);
                    Class<?> fieldType = field.getType();
                    if (prop.getRef() == null) {
                        valueToInject = convertType((String) valueToInject, fieldType);
                    }
                    field.set(beanInstance, valueToInject);
                } else {
                    throw new NoSuchFieldException("No setter or field found for property '" + name + "' in class " + clazz.getName());
                }
            }
        }
    }

    private Field getDeclaredField(Class<?> clazz, String fieldName) {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    private boolean isAssignable(Class<?> target, Class<?> source) {
        if (target.isAssignableFrom(source)) return true;
        if (target == int.class && source == Integer.class) return true;
        if (target == double.class && source == Double.class) return true;
        if (target == boolean.class && source == Boolean.class) return true;
        if (target == long.class && source == Long.class) return true;
        if (target == float.class && source == Float.class) return true;
        return false;
    }
}
