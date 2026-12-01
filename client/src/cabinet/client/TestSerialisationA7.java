package cabinet.client;

import cabinet.commun.Animal;
import cabinet.commun.Cabinet;
import cabinet.commun.Dauphin;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class TestSerialisationA7 {
    public static void main(String[] args) {
        String hote = (args.length > 0) ? args[0] : "localhost";
        try {
            Registry registre = LocateRegistry.getRegistry(hote, 1099);
            Cabinet cabinet = (Cabinet) registre.lookup("Cabinet");
            cabinet.enregistrerAnimal("Cristal", "Boris", "Grand dauphin", new Dauphin(40));
            Animal cristal = cabinet.rechercherAnimal("Cristal");
            if (cristal != null) {
                System.out.println("Enregistrement reussi : " + cristal.getDescription()
                        + " | Espece : " + cristal.getEspece());
            }
        } catch (Exception e) {
            System.err.println("Exception attrapee : " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
        }
    }
}
