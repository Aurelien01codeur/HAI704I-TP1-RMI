package cabinet.client;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

public class InterfaceGraphiqueCabinet {
    // Vue Swing deleguant tous les appels RMI et l'etat d'abonnement a LogiqueCabinetClient
    private final LogiqueCabinetClient logique;
    private final Runnable onFermeture;

    private JFrame fenetre;
    private DefaultListModel<String> modelePatients;
    private JList<String> listePatients;
    private JTextArea zoneDetails;
    private JTextArea zoneAlertes;
    private JLabel statutAbonnement;

    public InterfaceGraphiqueCabinet(LogiqueCabinetClient logique, Runnable onFermeture) {
        this.logique = logique;
        this.onFermeture = onFermeture;
        this.logique.definirGestionnaireAlerte(this::afficherAlerte);
    }

    public void afficher() {
        SwingUtilities.invokeLater(() -> {
            fenetre = new JFrame("Cabinet Veterinaire — Interface Graphique RMI");
            // Fermeture geree par windowClosing pour appeler arreterProprement()
            fenetre.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            fenetre.setSize(860, 560);
            fenetre.setLocationRelativeTo(null);

            fenetre.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    fermerProprement();
                }
            });

            fenetre.setLayout(new BorderLayout(8, 8));
            fenetre.add(construireBarreActions(), BorderLayout.NORTH);
            fenetre.add(construireZoneCentrale(), BorderLayout.CENTER);
            fenetre.add(construireZoneAlertes(), BorderLayout.SOUTH);

            rafraichirListePatients();
            fenetre.setVisible(true);
        });
    }

    private JPanel construireBarreActions() {
        JPanel barre = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));

        JButton btnLister = new JButton("Lister / Rafraichir");
        btnLister.addActionListener(e -> rafraichirListePatients());

        JButton btnRechercher = new JButton("Rechercher fiche");
        btnRechercher.addActionListener(e -> actionRechercherFiche());

        JButton btnAjouter = new JButton("Nouveau patient");
        btnAjouter.addActionListener(e -> actionEnregistrerPatient());

        JButton btnConsulterDossier = new JButton("Consulter dossier");
        btnConsulterDossier.addActionListener(e -> actionConsulterDossier());

        JButton btnMajDossier = new JButton("Maj dossier");
        btnMajDossier.addActionListener(e -> actionMettreAJourDossier());

        JButton btnAbonner = new JButton("S'abonner");
        btnAbonner.addActionListener(e -> {
            if (logique.abonnerAlertes()) {
                mettreAJourEtatAbonnement();
                ajouterJournal("Abonnement aux alertes actif.");
            }
        });

        JButton btnDesabonner = new JButton("Se desabonner");
        btnDesabonner.addActionListener(e -> {
            if (logique.desabonnerAlertes()) {
                mettreAJourEtatAbonnement();
                ajouterJournal("Desabonnement des alertes effectue.");
            }
        });

        statutAbonnement = new JLabel("Alertes : " + (logique.estAbonne() ? "ABONNE" : "NON ABONNE"));

        barre.add(btnLister);
        barre.add(btnRechercher);
        barre.add(btnAjouter);
        barre.add(btnConsulterDossier);
        barre.add(btnMajDossier);
        barre.add(btnAbonner);
        barre.add(btnDesabonner);
        barre.add(statutAbonnement);
        return barre;
    }

    private JSplitPane construireZoneCentrale() {
        modelePatients = new DefaultListModel<>();
        listePatients = new JList<>(modelePatients);
        listePatients.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listePatients.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selection = listePatients.getSelectedValue();
                if (selection != null) {
                    String fiche = logique.rechercherFichePatient(selection);
                    zoneDetails.setText(fiche != null ? fiche : "Aucune fiche trouvee pour " + selection);
                }
            }
        });

        JScrollPane scrollListe = new JScrollPane(listePatients);
        scrollListe.setBorder(BorderFactory.createTitledBorder("Patients (liste)"));
        scrollListe.setPreferredSize(new Dimension(240, 260));

        zoneDetails = new JTextArea();
        zoneDetails.setEditable(false);
        zoneDetails.setLineWrap(true);
        zoneDetails.setWrapStyleWord(true);

        JScrollPane scrollDetails = new JScrollPane(zoneDetails);
        scrollDetails.setBorder(BorderFactory.createTitledBorder("Fiche / Dossier de suivi"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollListe, scrollDetails);
        split.setDividerLocation(250);
        return split;
    }

    private JPanel construireZoneAlertes() {
        JPanel panneau = new JPanel(new BorderLayout());
        panneau.setBorder(BorderFactory.createTitledBorder("Journal et alertes serveur"));
        panneau.setPreferredSize(new Dimension(840, 140));

        zoneAlertes = new JTextArea();
        zoneAlertes.setEditable(false);
        zoneAlertes.setLineWrap(true);
        zoneAlertes.setWrapStyleWord(true);

        panneau.add(new JScrollPane(zoneAlertes), BorderLayout.CENTER);
        return panneau;
    }

    private void rafraichirListePatients() {
        List<String> noms = logique.listerPatients();
        modelePatients.clear();
        for (String nom : noms) {
            modelePatients.addElement(nom);
        }
        ajouterJournal("Liste rafraichie (" + noms.size() + " patient(s)).");
    }

    private String nomCibleOuSaisie(String titre) {
        String selection = listePatients.getSelectedValue();
        if (selection != null && !selection.isBlank()) {
            return selection;
        }
        String saisi = JOptionPane.showInputDialog(fenetre, "Nom du patient :", titre, JOptionPane.QUESTION_MESSAGE);
        if (saisi == null) {
            return null;
        }
        String nettoye = saisi.trim();
        if (nettoye.isEmpty()) {
            JOptionPane.showMessageDialog(fenetre, "Le nom du patient ne peut pas etre vide.",
                    "Saisie invalide", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return nettoye;
    }

    private void actionRechercherFiche() {
        String nom = nomCibleOuSaisie("Rechercher un patient");
        if (nom == null) {
            return;
        }
        String fiche = logique.rechercherFichePatient(nom);
        if (fiche != null) {
            zoneDetails.setText(fiche);
        } else {
            zoneDetails.setText("Aucun patient trouve avec le nom '" + nom + "'.");
        }
    }

    private void actionConsulterDossier() {
        String nom = nomCibleOuSaisie("Consulter le dossier");
        if (nom == null) {
            return;
        }
        String dossier = logique.consulterDossier(nom);
        if (dossier != null) {
            zoneDetails.setText("Dossier de '" + nom + "' :\n" + dossier);
        } else {
            zoneDetails.setText("Aucun dossier trouve pour '" + nom + "'.");
        }
    }

    private void actionMettreAJourDossier() {
        String nom = nomCibleOuSaisie("Mettre a jour le dossier");
        if (nom == null) {
            return;
        }
        String obs = JOptionPane.showInputDialog(fenetre, "Nouvelle observation / etat :",
                "Mise a jour dossier", JOptionPane.PLAIN_MESSAGE);
        if (obs == null) {
            return;
        }
        String nettoye = obs.trim();
        if (nettoye.isEmpty()) {
            JOptionPane.showMessageDialog(fenetre, "L'observation ne peut pas etre vide.",
                    "Saisie invalide", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (logique.mettreAJourDossier(nom, nettoye)) {
            zoneDetails.setText("Dossier de '" + nom + "' mis a jour :\n" + nettoye);
            ajouterJournal("Dossier mis a jour pour '" + nom + "'.");
        } else {
            ajouterJournal("Echec de la mise a jour du dossier pour '" + nom + "'.");
        }
    }

    private void actionEnregistrerPatient() {
        JTextField champNom = new JTextField();
        JTextField champMaitre = new JTextField();
        JTextField champRace = new JTextField();
        JTextField champEspece = new JTextField();
        JTextField champDuree = new JTextField();

        JPanel formulaire = new JPanel(new GridLayout(5, 2, 6, 6));
        formulaire.add(new JLabel("Nom du patient :"));
        formulaire.add(champNom);
        formulaire.add(new JLabel("Nom du maitre :"));
        formulaire.add(champMaitre);
        formulaire.add(new JLabel("Race :"));
        formulaire.add(champRace);
        formulaire.add(new JLabel("Espece :"));
        formulaire.add(champEspece);
        formulaire.add(new JLabel("Esperance de vie (annees) :"));
        formulaire.add(champDuree);

        int resultat = JOptionPane.showConfirmDialog(fenetre, formulaire,
                "Enregistrer un patient", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (resultat != JOptionPane.OK_OPTION) {
            return;
        }

        String nom = champNom.getText().trim();
        String maitre = champMaitre.getText().trim();
        String race = champRace.getText().trim();
        String espece = champEspece.getText().trim();
        String dureeTexte = champDuree.getText().trim();

        if (nom.isEmpty() || maitre.isEmpty() || race.isEmpty() || espece.isEmpty()) {
            JOptionPane.showMessageDialog(fenetre, "Tous les champs texte sont obligatoires.",
                    "Saisie invalide", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int dureeVie;
        try {
            dureeVie = Integer.parseInt(dureeTexte);
            if (dureeVie <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(fenetre, "L'esperance de vie doit etre un entier strictement positif.",
                    "Saisie invalide", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (logique.enregistrerPatient(nom, maitre, race, espece, dureeVie)) {
            rafraichirListePatients();
            ajouterJournal("Patient '" + nom + "' enregistre.");
        } else {
            ajouterJournal("Echec de l'enregistrement pour '" + nom + "' (verifier connexion ou serveur).");
        }
    }

    // Repasse sur l'EDT Swing car l'alerte arrive depuis un thread RMI
    private void afficherAlerte(String message) {
        SwingUtilities.invokeLater(() -> {
            ajouterJournal("[ALERTE] " + message);
            mettreAJourEtatAbonnement();
        });
    }

    private void ajouterJournal(String ligne) {
        if (zoneAlertes != null) {
            zoneAlertes.append(ligne + "\n");
        }
    }

    private void mettreAJourEtatAbonnement() {
        if (statutAbonnement != null) {
            statutAbonnement.setText("Alertes : " + (logique.estAbonne() ? "ABONNE" : "NON ABONNE"));
        }
    }

    private void fermerProprement() {
        if (onFermeture != null) {
            onFermeture.run();
        }
        if (fenetre != null) {
            fenetre.dispose();
        }
    }
}
