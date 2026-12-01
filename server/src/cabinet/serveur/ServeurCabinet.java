package cabinet.serveur;

import cabinet.commun.Espece;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServeurCabinet {
    public static void main(String[] args) {
        try {
            CabinetImpl cabinet = new CabinetImpl();
            cabinet.enregistrerAnimal("Fury", "Auguste", "Malinois", new Espece("Chien", 12));
            cabinet.enregistrerAnimal("Rio", "Audrey", "Perroquet gris", new Espece("Oiseau", 50));

            Registry registre = LocateRegistry.createRegistry(1099);
            registre.rebind("Cabinet", cabinet);
            System.out.println("Serveur cabinet demarre sur le port 1099.");
        } catch (Exception e) {
            System.err.println("Erreur serveur : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
