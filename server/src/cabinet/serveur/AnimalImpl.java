package cabinet.serveur;

import cabinet.commun.Animal;
import cabinet.commun.Espece;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class AnimalImpl extends UnicastRemoteObject implements Animal {
    private final String nom;
    private final String nomMaitre;
    private final String race;
    private final Espece espece;
    private String dossierSuivi;
    private final List<String> historiqueObservations = new ArrayList<>();

    public AnimalImpl(String nom, String nomMaitre, String race, Espece espece) throws RemoteException {
        super();
        this.nom = nom;
        this.nomMaitre = nomMaitre;
        this.race = race;
        this.espece = espece;
        this.dossierSuivi = "Dossier initial : controle general.";
        this.historiqueObservations.add(this.dossierSuivi);
    }

    public String getNom() throws RemoteException {
        return nom;
    }

    public String getNomMaitre() throws RemoteException {
        return nomMaitre;
    }

    public String getRace() throws RemoteException {
        return race;
    }

    public Espece getEspece() throws RemoteException {
        System.out.println("[Serveur] Envoi copie Espece de " + nom
                + " (identityHashCode=" + System.identityHashCode(espece) + ")");
        return espece;
    }

    public String getDescription() throws RemoteException {
        String description = nom + " (" + espece.getNom() + ", race : " + race + ", maitre : " + nomMaitre + ")";
        System.out.println("[Serveur] Consultation de : " + description);
        return description;
    }

    public synchronized String getDossierSuivi() throws RemoteException {
        System.out.println("[Serveur] Lecture dossier de " + nom);
        StringBuilder sb = new StringBuilder();
        sb.append("Etat actuel : ").append(dossierSuivi);
        sb.append(" | Historique (").append(historiqueObservations.size()).append(") : ");
        sb.append(String.join(" -> ", historiqueObservations));
        return sb.toString();
    }

    public synchronized void setDossierSuivi(String nouveauDossier) throws RemoteException {
        this.dossierSuivi = nouveauDossier;
        this.historiqueObservations.add(nouveauDossier);
        System.out.println("[Serveur] Mise a jour dossier de " + nom + " -> " + nouveauDossier);
    }
}
