package cabinet.serveur;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServeurCabinet {
    public static void main(String[] args) {
        try {
            AnimalImpl animal = new AnimalImpl("Fury", "Auguste", "Malinois", "Chien");
            Registry registre = LocateRegistry.createRegistry(1099);
            registre.rebind("Animal", animal);
            System.out.println("Serveur demarre sur le port 1099.");
        } catch (Exception e) {
            System.err.println("Erreur serveur : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
