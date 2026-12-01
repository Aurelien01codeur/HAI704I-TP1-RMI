package cabinet.serveur;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServeurCabinet {
    public static void main(String[] args) {
        try {
            CabinetImpl cabinet = new CabinetImpl();
            cabinet.enregistrerAnimal("Fury", "Auguste", "Malinois", "Chien");
            cabinet.enregistrerAnimal("Rio", "Audrey", "Perroquet gris", "Oiseau");

            Registry registre = LocateRegistry.createRegistry(1099);
            registre.rebind("Cabinet", cabinet);
            System.out.println("Serveur cabinet demarre sur le port 1099.");
        } catch (Exception e) {
            System.err.println("Erreur serveur : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
