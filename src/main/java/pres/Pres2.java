package pres;

import dao.IDao;
import metier.IMetier;

import java.io.File;
import java.lang.reflect.Method;
import java.util.Scanner;

public class Pres2 {
    public static void main(String[] args) {
        try {

            Scanner scanner = new Scanner(new File("config.txt"));


            String daoClassName = scanner.nextLine().trim();
            Class<?> cDao = Class.forName(daoClassName);
            IDao dao = (IDao) cDao.getDeclaredConstructor().newInstance();


            String metierClassName = scanner.nextLine().trim();
            Class<?> cMetier = Class.forName(metierClassName);
            IMetier metier = (IMetier) cMetier.getDeclaredConstructor().newInstance();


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
