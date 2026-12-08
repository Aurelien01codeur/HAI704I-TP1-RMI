package cabinet.serveur;

import cabinet.commun.Animal;
import cabinet.commun.Cabinet;
import cabinet.commun.Espece;
import cabinet.commun.ObservateurCabinet;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CabinetImpl extends UnicastRemoteObject implements Cabinet {
    private static final int[] SEUILS = {100, 500, 1000};

    private final Map<String, Animal> patients = new LinkedHashMap<>();
    // CopyOnWriteArrayList evite ConcurrentModificationException si un client se desabonne pendant un rappel
    private final List<ObservateurCabinet> observateurs = new CopyOnWriteArrayList<>();

    public CabinetImpl() throws RemoteException {
        super();
    }

    public synchronized void enregistrerAnimal(String nom, String nomMaitre, String race, Espece espece)
            throws RemoteException {
        int avant = patients.size();
        AnimalImpl nouveau = new AnimalImpl(nom, nomMaitre, race, espece);
        // Cle en minuscules pour une recherche insensible a la casse
        patients.put(nom.toLowerCase(), nouveau);
        int apres = patients.size();

        String description = nouveau.getDescription();
        System.out.println("[Cabinet] Enregistrement de : " + description + " (total : " + apres + ")");
        verifierFranchissementSeuils(avant, apres);
    }

    public synchronized boolean supprimerAnimal(String nom) throws RemoteException {
        if (nom == null) {
            return false;
        }
        int avant = patients.size();
        Animal retire = patients.remove(nom.toLowerCase());
        if (retire == null) {
            return false;
        }
        int apres = patients.size();
        System.out.println("[Cabinet] Suppression de : " + nom + " (total : " + apres + ")");
        verifierFranchissementSeuils(avant, apres);
        return true;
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

    public synchronized void desabonner(ObservateurCabinet observateur) throws RemoteException {
        if (observateur != null && observateurs.remove(observateur)) {
            System.out.println("[Cabinet] Observateur desabonne (" + observateurs.size() + " actif(s)).");
        }
    }

    private void verifierFranchissementSeuils(int avant, int apres) {
        if (avant == apres) {
            return;
        }
        for (int seuil : SEUILS) {
            if (avant < seuil && apres >= seuil) {
                diffuserNotification("Alerte seuil franchi a la HAUSSE : " + apres
                        + " patients (seuil : " + seuil + ").");
            } else if (avant >= seuil && apres < seuil) {
                diffuserNotification("Alerte seuil franchi a la BAISSE : " + apres
                        + " patients (seuil : " + seuil + ").");
            }
        }
    }

    private void diffuserNotification(String message) {
        // Isole chaque rappel pour eviter de bloquer les autres clients si un stub est mort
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
