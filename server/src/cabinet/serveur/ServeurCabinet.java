package cabinet.serveur;

import cabinet.commun.Espece;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServeurCabinet {
    public static void main(String[] args) {
        int port = 1099;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("[Argument invalide] Port '" + args[0] + "' incorrect, utilisation du port 1099.");
            }
        }
        try {
            CabinetImpl cabinet = new CabinetImpl();
            cabinet.enregistrerAnimal("Fury", "Auguste", "Malinois", new Espece("Chien", 12));
            cabinet.enregistrerAnimal("Rio", "Audrey", "Perroquet gris", new Espece("Oiseau", 50));

            // Registre interne : seul le service "Cabinet" est publie comme point d'entree
            Registry registre = LocateRegistry.createRegistry(port);
            registre.rebind("Cabinet", cabinet);
            System.out.println("Serveur cabinet demarre sur le port " + port + ".");
        } catch (Exception e) {
            System.err.println("Erreur serveur : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
