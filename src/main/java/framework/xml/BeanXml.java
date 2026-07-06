package framework.xml;

import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import java.util.ArrayList;
import java.util.List;

public class BeanXml {
    private String id;
    private String className;
    private List<PropertyXml> properties = new ArrayList<>();
    private List<ConstructorArgXml> constructorArgs = new ArrayList<>();

    @XmlAttribute(name = "id")
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @XmlAttribute(name = "class")
    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    @XmlElement(name = "property")
    public List<PropertyXml> getProperties() {
        return properties;
    }

    public void setProperties(List<PropertyXml> properties) {
        this.properties = properties;
    }

    @XmlElement(name = "constructor-arg")
    public List<ConstructorArgXml> getConstructorArgs() {
        return constructorArgs;
    }

    public void setConstructorArgs(List<ConstructorArgXml> constructorArgs) {
        this.constructorArgs = constructorArgs;
    }
}
