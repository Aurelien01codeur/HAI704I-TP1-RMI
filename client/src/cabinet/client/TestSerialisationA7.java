package cabinet.client;

import cabinet.commun.Animal;
import cabinet.commun.Cabinet;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class TestSerialisationA7 {
    public static void main(String[] args) {
        String hote = (args.length > 0) ? args[0] : "localhost";
        int port = 1099;
        if (args.length > 1) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("[Argument invalide] Port '" + args[1] + "' incorrect, utilisation du port 1099.");
            }
        }
        try {
            Registry registre = LocateRegistry.getRegistry(hote, port);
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
