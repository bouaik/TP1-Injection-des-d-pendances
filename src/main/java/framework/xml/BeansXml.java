package framework.xml;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "beans")
public class BeansXml {
    private List<BeanXml> beans = new ArrayList<>();

    @XmlElement(name = "bean")
    public List<BeanXml> getBeans() {
        return beans;
    }

    public void setBeans(List<BeanXml> beans) {
        this.beans = beans;
    }
}
