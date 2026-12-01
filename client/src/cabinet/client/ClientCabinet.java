package cabinet.client;

import cabinet.commun.Animal;
import cabinet.commun.Cabinet;
import cabinet.commun.ObservateurCabinet;
import java.lang.reflect.Proxy;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class ClientCabinet {
    public static void main(String[] args) {
        String hote = (args.length > 0) ? args[0] : "localhost";
        ObservateurCabinet observateurLocal = null;
        try {
            Registry registre = LocateRegistry.getRegistry(hote, 1099);
            Cabinet cabinet = (Cabinet) registre.lookup("Cabinet");

            observateurLocal = message ->
                    System.out.println("[Notification client] " + message);
            ObservateurCabinet stubObservateur =
                    (ObservateurCabinet) UnicastRemoteObject.exportObject(observateurLocal, 0);
            cabinet.abonner(stubObservateur);

            System.out.println("Classe du stub cabinet : " + cabinet.getClass().getName());
            System.out.println("Patients initiaux : " + cabinet.listerNomsAnimaux());

            Animal fury = cabinet.rechercherAnimal("Fury");
            if (fury != null) {
                System.out.println("Fiche Fury : " + fury.getDescription());
                System.out.println("Dossier Fury : " + fury.getDossierSuivi());
            }

            Animal rio = cabinet.rechercherAnimal("Rio");
            if (rio != null) {
                System.out.println("Fiche Rio : " + rio.getDescription());
            }

            cabinet.enregistrerAnimal("Balthazar", "Camille", "Chartreux", "Chat");
            System.out.println("Patients apres ajout : " + cabinet.listerNomsAnimaux());

            Animal balthazar = cabinet.rechercherAnimal("Balthazar");
            if (balthazar != null) {
                System.out.println("Proxy dynamique Balthazar ? " + Proxy.isProxyClass(balthazar.getClass()));
                System.out.println("Fiche Balthazar : " + balthazar.getDescription());
                balthazar.setDossierSuivi("Premiere visite : carnet a jour.");
                System.out.println("Dossier Balthazar : " + balthazar.getDossierSuivi());
            }
        } catch (Exception e) {
            System.err.println("Erreur client : " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (observateurLocal != null) {
                try {
                    UnicastRemoteObject.unexportObject(observateurLocal, true);
                } catch (Exception ignored) {
                }
            }
        }
    }
}
