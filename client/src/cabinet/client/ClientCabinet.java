package cabinet.client;

import cabinet.commun.Animal;
import cabinet.commun.Cabinet;
import cabinet.commun.Espece;
import cabinet.commun.ObservateurCabinet;
import java.lang.reflect.Proxy;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class ClientCabinet {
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
        ObservateurCabinet observateurLocal = null;
        try {
            Registry registre = LocateRegistry.getRegistry(hote, port);
            Cabinet cabinet = (Cabinet) registre.lookup("Cabinet");

            observateurLocal = message ->
                    System.out.println("[Notification client] " + message);
            // Port 0 : attribution d'un port ephemere pour le rappel serveur -> client
            ObservateurCabinet stubObservateur =
                    (ObservateurCabinet) UnicastRemoteObject.exportObject(observateurLocal, 0);
            cabinet.abonner(stubObservateur);

            System.out.println("Classe du stub cabinet : " + cabinet.getClass().getName());
            List<String> patientsInitiaux = cabinet.listerNomsAnimaux();
            System.out.println("Patients initiaux (" + patientsInitiaux.size() + ") : " + patientsInitiaux);

            Animal fury = cabinet.rechercherAnimal("Fury");
            if (fury != null) {
                System.out.println("Fiche Fury : " + fury.getDescription());
                Espece especeCopie = fury.getEspece();
                System.out.println("Espece recue (client) : " + especeCopie
                        + " | identityHashCode=" + System.identityHashCode(especeCopie));

                especeCopie.setNom("EspeceModifieeLocalement");
                especeCopie.setDureeVieMoyenne(99);
                System.out.println("Apres mutation locale (client) : " + especeCopie
                        + " | identityHashCode=" + System.identityHashCode(especeCopie));

                Espece especeRelue = fury.getEspece();
                System.out.println("Espece redemandee au serveur : " + especeRelue
                        + " | identityHashCode=" + System.identityHashCode(especeRelue));
            }

            Animal rio = cabinet.rechercherAnimal("Rio");
            if (rio != null) {
                System.out.println("Fiche Rio : " + rio.getDescription());
            }

            cabinet.enregistrerAnimal("Balthazar", "Camille", "Chartreux", new Espece("Chat", 15));
            List<String> patientsApresAjout = cabinet.listerNomsAnimaux();
            System.out.println("Patients apres ajout (" + patientsApresAjout.size() + ") : " + patientsApresAjout);

            Animal balthazar = cabinet.rechercherAnimal("Balthazar");
            if (balthazar != null) {
                System.out.println("Patient retrouve a distance : " + balthazar.getNom()
                        + " (maitre : " + balthazar.getNomMaitre() + ")");
                System.out.println("Proxy dynamique Balthazar ? " + Proxy.isProxyClass(balthazar.getClass()));
                System.out.println("Fiche Balthazar : " + balthazar.getDescription());
                balthazar.setDossierSuivi("Premiere visite : carnet a jour.");
                System.out.println("Dossier Balthazar : " + balthazar.getDossierSuivi());
            }
        } catch (Exception e) {
            System.err.println("Erreur client : " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Desexporte l'observateur pour liberer le thread RMI avant la fin du main
            if (observateurLocal != null) {
                try {
                    UnicastRemoteObject.unexportObject(observateurLocal, true);
                } catch (Exception ignored) {
                }
            }
        }
    }
}
