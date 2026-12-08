package cabinet.client;

import cabinet.commun.Cabinet;
import cabinet.commun.Espece;
import cabinet.commun.ObservateurCabinet;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class TestAlerteA6 {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Usage : TestAlerteA6 <observateur-id|pilote> [hote] [port]");
            return;
        }
        String mode = args[0];
        String hote = (args.length > 1) ? args[1] : "localhost";
        int port = 1099;
        if (args.length > 2) {
            try {
                port = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                System.err.println("[Argument invalide] Port '" + args[2] + "' incorrect, utilisation du port 1099.");
            }
        }

        Registry registre = LocateRegistry.getRegistry(hote, port);
        Cabinet cabinet = (Cabinet) registre.lookup("Cabinet");

        if ("pilote".equals(mode)) {
            List<String> existants = cabinet.listerNomsAnimaux();
            int courant = existants.size();
            int cibleHausse = 100;
            int index = 1;

            while (courant < cibleHausse) {
                String nom = "Boss-" + index;
                if (cabinet.rechercherAnimal(nom) == null) {
                    cabinet.enregistrerAnimal(nom, "Boris", "Macaque", new Espece("Singe", 25));
                    courant = cabinet.listerNomsAnimaux().size();
                }
                index++;
            }
            Thread.sleep(600);

            // Franchissement du seuil 100 a la baisse (100 -> 99)
            String dernierAjoute = "Boss-" + (index - 1);
            cabinet.supprimerAnimal(dernierAjoute);
            Thread.sleep(600);

            // Nouveau franchissement a la hausse (99 -> 100) apres arret brutal d'un client
            cabinet.enregistrerAnimal(dernierAjoute, "Boris", "Macaque", new Espece("Singe", 25));
            Thread.sleep(600);

            // Nouvelle baisse (100 -> 99) pour verifier que le second client recoit encore
            cabinet.supprimerAnimal(dernierAjoute);
            Thread.sleep(600);
            return;
        }

        ObservateurCabinet obs = message ->
                System.out.println("[" + mode + "] " + message);
        ObservateurCabinet stub = (ObservateurCabinet) UnicastRemoteObject.exportObject(obs, 0);
        cabinet.abonner(stub);
        System.out.println("[" + mode + "] Abonne aux alertes.");

        if ("obs2".equals(mode)) {
            // Attend que les alertes passent, puis se desabonne proprement
            Thread.sleep(2800);
            cabinet.desabonner(stub);
            System.out.println("[" + mode + "] Desabonne proprement.");
            UnicastRemoteObject.unexportObject(obs, true);
            System.out.println("[" + mode + "] Arret propre.");
            return;
        }

        // obs1 reste en attente jusqu'a fermeture brutale par le script de test
        while (true) {
            Thread.sleep(1000);
        }
    }
}
