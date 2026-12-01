package cabinet.serveur;

import cabinet.commun.Animal;
import cabinet.commun.Cabinet;
import cabinet.commun.ObservateurCabinet;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CabinetImpl extends UnicastRemoteObject implements Cabinet {
    private final Map<String, Animal> patients = new LinkedHashMap<>();
    private final List<ObservateurCabinet> observateurs = new ArrayList<>();
    private int seuilAlerte = 3;

    public CabinetImpl() throws RemoteException {
        super();
    }

    public synchronized void enregistrerAnimal(String nom, String nomMaitre, String race, String espece)
            throws RemoteException {
        AnimalImpl nouveau = new AnimalImpl(nom, nomMaitre, race, espece);
        patients.put(nom.toLowerCase(), nouveau);
        String description = nouveau.getDescription();
        System.out.println("[Cabinet] Enregistrement de : " + description);

        diffuserNotification("Nouvel animal enregistre : " + description);
        if (patients.size() >= seuilAlerte) {
            diffuserNotification("Alerte seuil atteint : " + patients.size()
                    + " patients enregistres (seuil : " + seuilAlerte + ").");
        }
    }

    public synchronized Animal rechercherAnimal(String nom) throws RemoteException {
        if (nom == null) {
            return null;
        }
        Animal trouve = patients.get(nom.toLowerCase());
        System.out.println("[Cabinet] Recherche de '" + nom + "' -> " + (trouve != null ? "trouve" : "absent"));
        return trouve;
    }

    public synchronized List<String> listerNomsAnimaux() throws RemoteException {
        List<String> noms = new ArrayList<>();
        for (Animal a : patients.values()) {
            noms.add(a.getNom());
        }
        return noms;
    }

    public synchronized void abonner(ObservateurCabinet observateur) throws RemoteException {
        if (observateur != null && !observateurs.contains(observateur)) {
            observateurs.add(observateur);
            System.out.println("[Cabinet] Nouvel observateur abonne (" + observateurs.size() + " actif(s)).");
        }
    }

    public synchronized void definirSeuilAlerte(int seuil) throws RemoteException {
        this.seuilAlerte = seuil;
        System.out.println("[Cabinet] Seuil d'alerte fixe a " + seuil + " patients.");
    }

    private void diffuserNotification(String message) {
        List<ObservateurCabinet> injoignables = new ArrayList<>();
        for (ObservateurCabinet obs : observateurs) {
            try {
                obs.notifierEvenement(message);
            } catch (RemoteException e) {
                injoignables.add(obs);
                System.err.println("[Cabinet] Observateur injoignable, retrait : " + e.getMessage());
            }
        }
        observateurs.removeAll(injoignables);
    }
}
