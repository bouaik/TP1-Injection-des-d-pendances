package pres;

import metier.IMetier;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class PresSpringAnnotations {
    public static void main(String[] args) {
        /*
         * Spring Annotation-based dependency injection:
         * Instantiating the AnnotationConfigApplicationContext by specifying packages to scan for components
         * (e.g., @Component, @Autowired, @Qualifier).
         */
        ApplicationContext context = new AnnotationConfigApplicationContext("dao", "metier");
        IMetier metier = context.getBean(IMetier.class);
        System.out.println("Résultat (Spring Version Annotations) = " + metier.calcul());
    }
}
