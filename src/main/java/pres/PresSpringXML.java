package pres;

import metier.IMetier;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class PresSpringXML {
    public static void main(String[] args) {
        /*
         * Spring XML-based dependency injection:
         * Instantiating the ApplicationContext using config.xml and obtaining the wired beans.
         */
        ApplicationContext context = new ClassPathXmlApplicationContext("config.xml");
        IMetier metier = (IMetier) context.getBean("metier");
        System.out.println("Résultat (Spring Version XML) = " + metier.calcul());
    }
}
