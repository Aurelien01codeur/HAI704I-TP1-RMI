package cabinet.serveur;

import cabinet.commun.Animal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class AnimalImpl extends UnicastRemoteObject implements Animal {
    private final String nom;
    private final String nomMaitre;
    private final String race;
    private final String espece;
    private String dossierSuivi;

    public AnimalImpl(String nom, String nomMaitre, String race, String espece) throws RemoteException {
        super();
        this.nom = nom;
        this.nomMaitre = nomMaitre;
        this.race = race;
        this.espece = espece;
        this.dossierSuivi = "Dossier initial : controle general.";
    }

    public String getNom() throws RemoteException { return nom; }
    public String getNomMaitre() throws RemoteException { return nomMaitre; }
    public String getRace() throws RemoteException { return race; }
    public String getEspece() throws RemoteException { return espece; }

    public String getDescription() throws RemoteException {
        String info = nom + " (" + espece + ", race : " + race + ", maitre : " + nomMaitre + ")";
        System.out.println("[Serveur] Consultation de : " + info);
        return info;
    }

    public String getDossierSuivi() throws RemoteException {
        System.out.println("[Serveur] Lecture dossier de " + nom);
        return dossierSuivi;
    }

    public void setDossierSuivi(String nouveauDossier) throws RemoteException {
        this.dossierSuivi = nouveauDossier;
        System.out.println("[Serveur] Mise a jour dossier de " + nom + " -> " + nouveauDossier);
    }
}
