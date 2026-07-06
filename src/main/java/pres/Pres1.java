package pres;

import dao.DaoImpl;
import metier.MetierImpl;

public class Pres1 {
    public static void main(String[] args) {
        /*
         * Static instantiation:
         * Instantiating dependencies and injecting them manually.
         * High coupling to the implementation classes (DaoImpl, MetierImpl).
         */
        DaoImpl dao = new DaoImpl();
        MetierImpl metier = new MetierImpl();
        metier.setDao(dao); // Injection via setter
        System.out.println("Résultat (Statique) = " + metier.calcul());
    }
}
