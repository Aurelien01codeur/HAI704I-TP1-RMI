package cabinet.serveur;

import cabinet.commun.Animal;
import cabinet.commun.Cabinet;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CabinetImpl extends UnicastRemoteObject implements Cabinet {
    private final Map<String, Animal> patients = new LinkedHashMap<>();

    public CabinetImpl() throws RemoteException {
        super();
    }

    public synchronized void enregistrerAnimal(String nom, String nomMaitre, String race, String espece)
            throws RemoteException {
        AnimalImpl nouveau = new AnimalImpl(nom, nomMaitre, race, espece);
        patients.put(nom.toLowerCase(), nouveau);
        System.out.println("[Cabinet] Enregistrement de : " + nouveau.getDescription());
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
}
