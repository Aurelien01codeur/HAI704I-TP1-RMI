package cabinet.client;

import java.util.List;
import java.util.Scanner;

public class InterfaceConsoleCabinet {
    private final LogiqueCabinetClient logique;
    private final Scanner scanner;

    public InterfaceConsoleCabinet(LogiqueCabinetClient logique) {
        this.logique = logique;
        this.scanner = new Scanner(System.in);
        this.logique.definirGestionnaireAlerte(this::afficherAlerte);
    }

    public void demarrer() {
        boolean continuer = true;
        while (continuer) {
            afficherMenu();
            System.out.print("Choix : ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String saisie = scanner.nextLine().trim();
            int choix = analyserEntier(saisie);

            switch (choix) {
                case 1 -> actionListerPatients();
                case 2 -> actionRechercherPatient();
                case 3 -> actionEnregistrerPatient();
                case 4 -> actionConsulterDossier();
                case 5 -> actionMettreAJourDossier();
                case 6 -> actionAbonnerAlertes();
                case 7 -> actionDesabonnerAlertes();
                case 0 -> {
                    continuer = false;
                    System.out.println("Fermeture de l'interface...");
                }
                default -> System.out.println("[Saisie invalide] Veuillez entrer un numero entre 0 et 7.");
            }
        }
    }

    private void afficherMenu() {
        System.out.println("\n=== CABINET VETERINAIRE - CLI ===");
        System.out.println("1. Lister les patients");
        System.out.println("2. Rechercher un patient par son nom");
        System.out.println("3. Enregistrer un nouveau patient");
        System.out.println("4. Consulter le dossier de suivi d'un patient");
        System.out.println("5. Mettre a jour le dossier de suivi d'un patient");
        System.out.println("6. S'abonner aux alertes (etat : " + (logique.estAbonne() ? "ABONNE" : "NON ABONNE") + ")");
        System.out.println("7. Se desabonner des alertes");
        System.out.println("0. Quitter");
    }

    private void actionListerPatients() {
        List<String> patients = logique.listerPatients();
        System.out.println("Patients (" + patients.size() + ") : " + patients);
    }

    private void actionRechercherPatient() {
        String nom = lireTexteNonVide("Nom du patient : ");
        if (nom == null) {
            return;
        }
        String fiche = logique.rechercherFichePatient(nom);
        if (fiche != null) {
            System.out.println("Patient trouve -> " + fiche);
        } else {
            System.out.println("Aucun patient trouve avec le nom '" + nom + "'.");
        }
    }

    private void actionEnregistrerPatient() {
        String nom = lireTexteNonVide("Nom du patient : ");
        if (nom == null) {
            return;
        }
        String maitre = lireTexteNonVide("Nom du maitre : ");
        if (maitre == null) {
            return;
        }
        String race = lireTexteNonVide("Race : ");
        if (race == null) {
            return;
        }
        String espece = lireTexteNonVide("Espece : ");
        if (espece == null) {
            return;
        }
        Integer dureeVie = lireEntierPositif("Esperance de vie moyenne (annees) : ");
        if (dureeVie == null) {
            return;
        }

        if (logique.enregistrerPatient(nom, maitre, race, espece, dureeVie)) {
            System.out.println("Patient '" + nom + "' enregistre avec succes.");
        }
    }

    private void actionConsulterDossier() {
        String nom = lireTexteNonVide("Nom du patient : ");
        if (nom == null) {
            return;
        }
        String dossier = logique.consulterDossier(nom);
        if (dossier != null) {
            System.out.println("Dossier de '" + nom + "' -> " + dossier);
        } else {
            System.out.println("Aucun patient ou dossier trouve pour '" + nom + "'.");
        }
    }

    private void actionMettreAJourDossier() {
        String nom = lireTexteNonVide("Nom du patient : ");
        if (nom == null) {
            return;
        }
        String observation = lireTexteNonVide("Nouvelle observation / etat : ");
        if (observation == null) {
            return;
        }
        if (logique.mettreAJourDossier(nom, observation)) {
            System.out.println("Dossier de '" + nom + "' mis a jour.");
        }
    }

    private void actionAbonnerAlertes() {
        if (logique.abonnerAlertes()) {
            System.out.println("Abonnement aux alertes actif.");
        }
    }

    private void actionDesabonnerAlertes() {
        if (logique.desabonnerAlertes()) {
            System.out.println("Desabonnement des alertes effectue.");
        }
    }

    // Synchronise l'ecriture console avec le thread de reception des alertes RMI
    private synchronized void afficherAlerte(String message) {
        System.out.println("\n>>> [ALERTE] " + message);
        System.out.print("Choix : ");
        System.out.flush();
    }

    private String lireTexteNonVide(String invite) {
        System.out.print(invite);
        if (!scanner.hasNextLine()) {
            return null;
        }
        String valeur = scanner.nextLine().trim();
        if (valeur.isEmpty()) {
            System.out.println("[Saisie invalide] Ce champ ne peut pas etre vide.");
            return null;
        }
        return valeur;
    }

    private Integer lireEntierPositif(String invite) {
        System.out.print(invite);
        if (!scanner.hasNextLine()) {
            return null;
        }
        String saisie = scanner.nextLine().trim();
        int valeur = analyserEntier(saisie);
        if (valeur <= 0) {
            System.out.println("[Saisie invalide] Veuillez saisir un entier strictement positif.");
            return null;
        }
        return valeur;
    }

    private int analyserEntier(String texte) {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
