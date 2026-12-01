# HAI704I — TP 1 : Cabinet vétérinaire en Java RMI

Application distribuée de gestion d'un cabinet vétérinaire en **Java RMI natif** (Partie A, UE HAI704I, 2026–2027), réalisée par **Jean-Marie Aurélien Wennlassida SILGA** (n° étudiant : `22619832`, Master 1 Informatique — parcours **GL**).

## 1. Architecture et rôle des projets

Trois projets non modulaires (sans `module-info.java`), compilés sur le classpath :

* **`common`** : contrats distants (`Animal`, `Cabinet`, `ObservateurCabinet` étendant `Remote`) et objets transmis par valeur (`Espece`, `Dauphin` implémentant `Serializable`).
* **`server`** : objets distants (`AnimalImpl`, `CabinetImpl` étendant `UnicastRemoteObject`) et lanceur `ServeurCabinet`. Dépend de `common`, jamais de `client`.
* **`client`** : dépend uniquement de `common` (aucune référence à `server`). Structuré en trois responsabilités :
  * **Point d'entrée** (`LanceurClientCLI`) : lit les arguments (`hote`, `port`), initialise la logique et la console, et gère l'arrêt propre.
  * **Logique client** (`LogiqueCabinetClient`) : encapsule les appels RMI, l'observateur d'alertes et la gestion des erreurs distantes.
  * **Interface console** (`InterfaceConsoleCabinet`) : menu interactif avec `Scanner`, sans aucun appel `java.rmi`.

*(Classes de test présentes dans `client` : `ClientCabinet`, `TestAlerteA6`, `TestSerialisationA7`.)*

## 2. Environnement et compilation

- Environnement : Linux (dptinfo-pret / Ubuntu), terminal (javac, java, git).
- JDK : OpenJDK 17.0.21.1 (non modulaire, sans module-info.java).
- Dependances : aucune dependance externe.
- Registre RMI : demarre en interne par le serveur sur le port 1099, nom publie "Cabinet".

Commandes de compilation :

    rm -rf common/out server/out client/out
    mkdir -p common/out server/out client/out
    javac -d common/out $(find common/src -name "*.java")
    javac -cp common/out -d server/out $(find server/src -name "*.java")
    javac -cp common/out -d client/out $(find client/src -name "*.java")

## 3. Ordre de demarrage, CLI et arret propre

1. Demarrer le serveur en premier (il cree le registre sur le port 1099 et publie "Cabinet") :

    java -cp common/out:server/out cabinet.serveur.ServeurCabinet

2. Demarrer un ou plusieurs clients CLI (hote et port optionnels, defaut : localhost 1099) :

    java -cp common/out:client/out cabinet.client.LanceurClientCLI [hote] [port]

Menu et conventions de saisie :
- Options 1 a 7 : lister, rechercher, enregistrer un patient (nom, maitre, race, espece, duree de vie > 0), consulter ou mettre a jour un dossier de suivi, s'abonner ou se desabonner aux alertes (seuils 100, 500, 1000 a la hausse et a la baisse).
- Saisies invalides (champ vide, choix hors plage, entier <= 0 ou non numerique) : rejetees avec un message explicite sans interrompre le client.
- Option 0 (Quitter) : desabonne et desexporte l'observateur puis termine proprement la JVM cliente.
