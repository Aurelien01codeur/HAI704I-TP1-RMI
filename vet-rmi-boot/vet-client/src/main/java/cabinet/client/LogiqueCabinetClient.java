package cabinet.client;

import cabinet.commun.Animal;
import cabinet.commun.Cabinet;
import cabinet.commun.Espece;
import cabinet.commun.ObservateurCabinet;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

@org.springframework.stereotype.Service
public class LogiqueCabinetClient {
    private final String hote;
    private final int port;
    private final String nomService;
    private Cabinet cabinet;
    private ObservateurCabinet observateurExportable;
    private ObservateurCabinet stubObservateur;
    private boolean abonne = false;
    private Consumer<String> gestionnaireAlerte;

    @org.springframework.beans.factory.annotation.Autowired
    public LogiqueCabinetClient(ProprietesClientCabinet proprietes, org.springframework.beans.factory.ObjectProvider<Cabinet> stubProvider) {
        this.hote = proprietes.getHost();
        this.port = proprietes.getPort();
        this.nomService = proprietes.getServiceName();
        this.cabinet = stubProvider.getIfAvailable();
    }

    public LogiqueCabinetClient(String hote, int port) {
        this(hote, port, "Cabinet");
    }

    public LogiqueCabinetClient(String hote, int port, String nomService) {
        this.hote = hote;
        this.port = port;
        this.nomService = nomService;
    }

    public boolean connecter() {
        try {
            Registry registre = LocateRegistry.getRegistry(hote, port);
            this.cabinet = (Cabinet) registre.lookup("Cabinet");
            return true;
        } catch (Exception e) {
            System.err.println("[Erreur reseau] Impossible de joindre le registre/cabinet ("
                    + hote + ":" + port + ") : " + e.getMessage());
            this.cabinet = null;
            return false;
        }
    }

    public void definirGestionnaireAlerte(Consumer<String> gestionnaireAlerte) {
        this.gestionnaireAlerte = gestionnaireAlerte;
    }

    public boolean estConnecte() {
        return cabinet != null;
    }

    public boolean estAbonne() {
        return abonne;
    }

    public List<String> listerPatients() {
        if (!verifierConnexion()) {
            return Collections.emptyList();
        }
        try {
            return cabinet.listerNomsAnimaux();
        } catch (RemoteException e) {
            gererEchecDistant("liste des patients", e);
            return Collections.emptyList();
        }
    }

    public String rechercherFichePatient(String nom) {
        if (!verifierConnexion()) {
            return null;
        }
        try {
            Animal animal = cabinet.rechercherAnimal(nom);
            if (animal == null) {
                return null;
            }
            Espece esp = animal.getEspece();
            return "Nom : " + animal.getNom()
                    + " | Maitre : " + animal.getNomMaitre()
                    + " | Race : " + animal.getRace()
                    + " | Espece : " + esp;
        } catch (RemoteException e) {
            gererEchecDistant("recherche du patient '" + nom + "'", e);
            return null;
        }
    }

    public boolean enregistrerPatient(String nom, String maitre, String race, String nomEspece, int dureeVie) {
        if (!verifierConnexion()) {
            return false;
        }
        try {
            cabinet.enregistrerAnimal(nom, maitre, race, new Espece(nomEspece, dureeVie));
            return true;
        } catch (RemoteException e) {
            gererEchecDistant("enregistrement du patient '" + nom + "'", e);
            return false;
        }
    }

    public String consulterDossier(String nom) {
        if (!verifierConnexion()) {
            return null;
        }
        try {
            Animal animal = cabinet.rechercherAnimal(nom);
            if (animal == null) {
                return null;
            }
            return animal.getDossierSuivi();
        } catch (RemoteException e) {
            gererEchecDistant("consultation du dossier de '" + nom + "'", e);
            return null;
        }
    }

    public boolean mettreAJourDossier(String nom, String nouvelleObservation) {
        if (!verifierConnexion()) {
            return false;
        }
        try {
            Animal animal = cabinet.rechercherAnimal(nom);
            if (animal == null) {
                System.out.println("[Info] Aucun patient trouve sous le nom '" + nom + "'.");
                return false;
            }
            animal.setDossierSuivi(nouvelleObservation);
            return true;
        } catch (RemoteException e) {
            gererEchecDistant("mise a jour du dossier de '" + nom + "'", e);
            return false;
        }
    }

    public boolean abonnerAlertes() {
        if (!verifierConnexion()) {
            return false;
        }
        if (abonne) {
            System.out.println("[Info] Deja abonne aux alertes.");
            return true;
        }
        try {
            if (observateurExportable == null) {
                observateurExportable = message -> {
                    if (gestionnaireAlerte != null) {
                        gestionnaireAlerte.accept(message);
                    } else {
                        System.out.println("\n[ALERTE CABINET] " + message);
                    }
                };
                // Port 0 : port anonyme alloue par le runtime RMI pour recevoir les rappels
                stubObservateur = (ObservateurCabinet) UnicastRemoteObject.exportObject(observateurExportable, 0);
            }
            cabinet.abonner(stubObservateur);
            abonne = true;
            return true;
        } catch (RemoteException e) {
            gererEchecDistant("abonnement aux alertes", e);
            return false;
        }
    }

    public boolean desabonnerAlertes() {
        if (!abonne) {
            System.out.println("[Info] Non abonne aux alertes.");
            return true;
        }
        try {
            if (cabinet != null && stubObservateur != null) {
                cabinet.desabonner(stubObservateur);
            }
            abonne = false;
            return true;
        } catch (RemoteException e) {
            gererEchecDistant("desabonnement des alertes", e);
            return false;
        }
    }

    public void arreterProprement() {
        if (abonne && cabinet != null && stubObservateur != null) {
            try {
                cabinet.desabonner(stubObservateur);
            } catch (Exception ignored) {
            }
            abonne = false;
        }
        // Libere le thread d'ecoute RMI associe a l'observateur
        if (observateurExportable != null) {
            try {
                UnicastRemoteObject.unexportObject(observateurExportable, true);
            } catch (Exception ignored) {
            }
            observateurExportable = null;
            stubObservateur = null;
        }
    }

    // Tente une reconnexion paresseuse si le stub n'est pas encore charge ou apres panne
    private boolean verifierConnexion() {
        if (cabinet == null) {
            System.out.println("[Info] Non connecte au cabinet. Tentative de reconnexion...");
            return connecter();
        }
        return true;
    }

    private void gererEchecDistant(String action, RemoteException e) {
        this.cabinet = null;
        this.abonne = false;
        System.err.println("[Erreur distante] Echec lors de : " + action + " (" + e.getMessage() + ").");
    }
}
