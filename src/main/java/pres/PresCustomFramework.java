package pres;

import framework.MyApplicationContext;
import framework.MyXmlXmlApplicationContext;
import framework.MyAnnotationConfigApplicationContext;
import metier.IMetier;

public class PresCustomFramework {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("TESTING MINI IOC FRAMEWORK - XML CONFIGURATION");
        System.out.println("==================================================");
        try {
            MyApplicationContext xmlContext = new MyXmlXmlApplicationContext("custom-config.xml");


            IMetier metierSetter = (IMetier) xmlContext.getBean("metierSetter");
            System.out.println("Résultat (XML Setter Injection) = " + metierSetter.calcul());


            IMetier metierConstructor = (IMetier) xmlContext.getBean("metierConstructor");
            System.out.println("Résultat (XML Constructor Injection) = " + metierConstructor.calcul());


            IMetier metierField = (IMetier) xmlContext.getBean("metierField");
            System.out.println("Résultat (XML Field Injection) = " + metierField.calcul());

        } catch (Exception e) {
            System.err.println("Error in XML custom context: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("\n==================================================");
        System.out.println("TESTING MINI IOC FRAMEWORK - ANNOTATION CONFIGURATION");
        System.out.println("==================================================");
        try {
            MyApplicationContext annotationContext = new MyAnnotationConfigApplicationContext("dao", "metier");


            IMetier myMetierField = (IMetier) annotationContext.getBean("myMetierField");
            System.out.println("Résultat (Annotation Field Injection) = " + myMetierField.calcul());


            IMetier myMetierConstructor = (IMetier) annotationContext.getBean("myMetierConstructor");
            System.out.println("Résultat (Annotation Constructor Injection) = " + myMetierConstructor.calcul());


            IMetier myMetierSetter = (IMetier) annotationContext.getBean("myMetierSetter");
            System.out.println("Résultat (Annotation Setter Injection) = " + myMetierSetter.calcul());

        } catch (Exception e) {
            System.err.println("Error in Annotation custom context: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
