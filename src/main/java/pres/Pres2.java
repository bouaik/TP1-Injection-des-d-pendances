package pres;

import dao.IDao;
import metier.IMetier;

import java.io.File;
import java.lang.reflect.Method;
import java.util.Scanner;

public class Pres2 {
    public static void main(String[] args) {
        try {
            /*
             * Dynamic instantiation:
             * Reading class names from configuration file, loading classes dynamically using reflection,
             * instantiating them, and calling the setter method to inject the dependency.
             * No compile-time dependency on implementation classes (loose coupling).
             */
            Scanner scanner = new Scanner(new File("config.txt"));

            // Load and instantiate DAO
            String daoClassName = scanner.nextLine().trim();
            Class<?> cDao = Class.forName(daoClassName);
            IDao dao = (IDao) cDao.getDeclaredConstructor().newInstance();

            // Load and instantiate Metier
            String metierClassName = scanner.nextLine().trim();
            Class<?> cMetier = Class.forName(metierClassName);
            IMetier metier = (IMetier) cMetier.getDeclaredConstructor().newInstance();

            // Inject DAO into Metier using reflection (setter method)
            Method method = cMetier.getMethod("setDao", IDao.class);
            method.invoke(metier, dao);

            System.out.println("Résultat (Dynamique) = " + metier.calcul());

            scanner.close();
        } catch (Exception e) {
            System.err.println("Erreur lors de l'instanciation dynamique : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
