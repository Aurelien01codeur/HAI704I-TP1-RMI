# Compte rendu — TP 1 : Java RMI (Cabinet vétérinaire)

## Page de titre

- **Université et formation** : Université de Montpellier — Master 1 Informatique, parcours **GL** (Génie Logiciel)
- **UE** : HAI704I — Architectures logicielles distribuées
- **TP** : TP 1 — Java RMI natif (Partie A), RMI avec Spring Boot (Partie B) et interface graphique Swing (Partie C)
- **Enseignant responsable** : Bachar Rima
- **Année universitaire** : 2026–2027
- **Date** : 8 décembre 2026
- **Auteur** : Jean-Marie Aurélien Wennlassida SILGA — Numéro étudiant : `22619832` — Parcours : **GL** (Travail individuel)
- **Dépôt Git** : https://github.com/Aurelien01codeur/HAI704I-TP1-RMI.git
- **Vidéo de démonstration** : https://drive.google.com/file/d/1mknMW_U65nwhT758daRu6K9-QbTkawzk/view?usp=sharing

## Table des matières

1. Objectifs du TP
2. Étapes A0 à A3 (environnement, `Animal`, `Espece`, dossier de suivi)
3. Étapes A4 à A6 (`Cabinet`, ajout distant, alertes et observateurs)
4. Étapes A7 et A8 (expérience de sérialisation et interface CLI)
5. Schémas et extraits de code significatifs
6. Partie B — Java RMI piloté par Spring Boot (`vet-rmi-boot`) et comparaison
7. Partie C — Interface graphique Swing
8. Synthèse et regard critique
9. Usage des outils d'intelligence artificielle générative
10. Références

## 1. Objectifs du TP

L'objectif de ce TP est de concevoir et valider en exécution multi-processus une application distribuée en **Java RMI natif** modélisant un cabinet vétérinaire dont les patients résident dans la JVM serveur et sont manipulés à distance par des clients. À chaque étape, le choix porte sur le régime de passage (objet distant invoqué par stub ou donnée transmise par valeur via sérialisation) et se vérifie par un point de contrôle observable.

## 2. Étapes A0 à A3

### A0 — Environnement et structure multi-projets
- **Implémentation et démarche** : travail sous Linux (`dptinfo-pret` / Ubuntu) avec OpenJDK `17.0.21.1` (`javac`, `java`, `rmiregistry`, `git`), compilation classique sur le classpath sans `module-info.java`. Le projet est structuré en trois dossiers : `common`, `server` et `client`.
- **Décision de conception** : `server` et `client` dépendent de `common`, tandis que `client` ne référence aucune classe de `server`. Le client ne connaît que les interfaces distantes et les types sérialisables partagés.
- **Validation (Point de contrôle 0)** : exécution des exemples `hello-rmi-single-project` et `hello-rmi-multi-project` (registre externe et registre interne) et vérification de l'absence de dépendance `client -> server`.

### A1 — Premier objet distant : l'animal
- **Implémentation** : interface `cabinet.commun.Animal` étendant `java.rmi.Remote` (méthodes déclarant `RemoteException`) dans `common`, et implémentation `cabinet.serveur.AnimalImpl` étendant `UnicastRemoteObject` dans `server`.
- **Justification** : un patient représente une entité métier dont l'identité et l'état doivent être portés par le serveur et accessibles à distance via un stub.
- **Validation (Point de contrôle A)** : récupération d'un stub `Animal` depuis un processus client distinct, affichage de son nom et vérification de `Proxy.isProxyClass(...) == true` (`jdk.proxy1.$Proxy0`).

### A2 — L'espèce : passage par valeur
- **Implémentation** : classe `cabinet.commun.Espece` implémentant `Serializable` (`serialVersionUID = 1L`) dans `common`, exposée par `Animal.getEspece()`.
- **Justification** : `Espece` est placée dans `common` afin d'être connue des deux JVM et copiée par sérialisation lors des échanges réseau. Une modification locale côté client ne doit pas altérer l'état détenu par le serveur.
- **Validation (Point de contrôle B)** : comparaison de `System.identityHashCode(...)` côté serveur et côté client (valeurs différentes) ; après modification locale (`setNom`, `setDureeVieMoyenne`), un nouvel appel à `getEspece()` retourne toujours la valeur d'origine du serveur.

### A3 — Le dossier de suivi : décision de conception
- **Décision retenue** : le dossier de suivi (état courant et liste `historiqueObservations`) reste dans `AnimalImpl` côté serveur et est consulté/modifié à distance via `getDossierSuivi()` et `setDossierSuivi(String)`.
- **Justification** : si le dossier était copié par valeur chez chaque client, les mises à jour locales resteraient isolées et feraient diverger les vues. En le conservant côté serveur avec des méthodes `synchronized` dans `AnimalImpl`, plusieurs clients observent et complètent le même historique partagé.
- **Validation (Point de contrôle C)** : mise à jour du dossier depuis un client puis relecture distante montrant la nouvelle observation et l'historique mis à jour.

## 3. Étapes A4 à A6

### A4 — Le cabinet vétérinaire : point d'entrée unique
- **Implémentation** : interface `cabinet.commun.Cabinet` (`Remote`) et servant `cabinet.serveur.CabinetImpl` (`UnicastRemoteObject`). `ServeurCabinet` crée un registre interne sur le port `1099` par défaut (`[port]` optionnel), initialise deux patients (`Fury` et `Rio`) et publie uniquement `"Cabinet"` via `rebind`.
- **Justification** : enregistrer chaque patient dans le registre ne permettrait pas de parcourir facilement l'ensemble des patients sans connaître leurs noms. Le cabinet centralise la liste (`listerNomsAnimaux()`) et la recherche (`rechercherAnimal(nom)`), avec clés en minuscules (`nom.toLowerCase()`) et retour `null` si absent.
- **Validation (Point de contrôle D)** : une seule liaison `"Cabinet"` dans le registre, navigation vers les stubs `Animal` et retour `null` maîtrisé sur recherche infructueuse.

### A5 — Créer un patient depuis le client
- **Implémentation** : méthode `enregistrerAnimal(String nom, String nomMaitre, String race, Espece espece)` sur `Cabinet`.
- **Justification** : `Espece` traverse le réseau par sérialisation, tandis que `AnimalImpl` est instancié et exporté dans la JVM du serveur afin que le nouvel animal soit un objet distant partagé par tous les clients.
- **Validation (Point de contrôle E)** : augmentation de la liste retournée par `listerNomsAnimaux()` et localisation distante du patient ajouté (`Balthazar`) via `rechercherAnimal`.

### A6 — Alertes : le serveur rappelle ses clients
- **Implémentation** : interface `cabinet.commun.ObservateurCabinet` (`Remote`) dans `common`, implémentée côté client et exportée sur un port anonyme (`UnicastRemoteObject.exportObject(..., 0)`) pour l'inscription via `abonner(stubObservateur)` et le retrait via `desabonner(stubObservateur)`. `CabinetImpl` contrôle les seuils `100`, `500` et `1000` à la hausse et à la baisse.
- **Robustesse** : la liste d'observateurs utilise `CopyOnWriteArrayList`, et chaque appel `obs.notifierEvenement(message)` est isolé dans un `try/catch (RemoteException)` qui retire les stubs injoignables afin qu'un client coupé brutalement ne bloque pas la diffusion aux autres.
- **Validation (Point de contrôle F)** : scénario multi-processus (`TestAlerteA6`) ajoutant des patients `Boss-<n>` (maître `Boris`) jusqu'au franchissement de `100` à la hausse puis `99` à la baisse, arrêt brutal (`kill -9`) d'`obs1` et vérification que `obs2` reçoit toujours les alertes avant de se désabonner proprement.

## 4. Étapes A7 et A8

### A7 — Ce qui traverse vraiment le réseau
- **Expérience et observation** : la classe `Dauphin` (sous-classe de `Espece`) est placée dans `client/src/cabinet/client/Dauphin.java` (hors de `common`). L'envoi d'un patient `Cristal` (maître `Boris`) par `TestSerialisationA7` échoue côté serveur avec `ClassNotFoundException` (`cabinet.client.Dauphin`), encapsulée dans `UnmarshalException` puis `ServerException` côté client (Point de contrôle G).
- **Explication** : un flux sérialisé Java transporte la description de classe (`ObjectStreamClass` : nom qualifié, `serialVersionUID`, champs) et les valeurs des champs, mais pas le bytecode de la classe. Le serveur n'ayant pas `Dauphin` sur son classpath (et le chargement distant par codebase/`SecurityManager` étant retiré en Java 17), il ne peut pas instancier la classe reçue.
- **Correction et état dans le dépôt** : déplacer `Dauphin` dans `common` (`cabinet.commun`) permet la désérialisation côté serveur et l'ajout du patient. Dans ce dépôt, `Dauphin` est volontairement maintenu dans `client` pour pouvoir rejouer l'échec A7 directement.

### A8 — Une application utilisable : l'interface en ligne de commande
- **Trois responsabilités** :
  - `LanceurClientCLI` : lit `[hote] [port]` (défaut `localhost:1099`), connecte la logique, lance la console et exécute `arreterProprement()` dans un bloc `finally`.
  - `LogiqueCabinetClient` : gère les appels RMI (`lookup`, accès aux `Animal`, abonnement/désabonnement), capture les `RemoteException` sans couper le programme, réinitialise la référence en cas de panne et retente une connexion via `verifierConnexion()` lors de l'action suivante.
  - `InterfaceConsoleCabinet` : affiche le menu (`0` à `7`), lit et valide les saisies avec `Scanner` et affiche les alertes, sans aucun import ni appel `java.rmi`.
- **Notifications asynchrones et arrêt propre** : les alertes arrivent sur un thread RMI pendant que le thread principal attend sur `Scanner` ; `afficherAlerte` est `synchronized` pour éviter le mélange des affichages. Au choix `0`, `arreterProprement()` désabonne le stub si actif et appelle `UnicastRemoteObject.unexportObject(observateurExportable, true)` pour libérer le thread RMI et terminer la JVM.
- **Validation (Point de contrôle H)** : saisies invalides rejetées par message sans exception, partage d'état entre deux clients CLI en terminaux séparés, gestion de l'arrêt du serveur (y compris registre absent / nom non lié) et fermeture effective sur `0`.

## 5. Schémas et extraits de code significatifs

### Architecture des projets et échanges RMI
    +---------------------------------+        +------------------------------------+
    |          Projet client          |        |           Projet server            |
    |                                 |        |                                    |
    |  LanceurClientCLI / GUI         |        |  ServeurCabinet (registre :port)   |
    |         |                       |        |         |                          |
    |         v                       |        |         v                          |
    |  InterfaceConsole / Graphique   |        |  CabinetImpl ("Cabinet")           |
    |   (sans appel java.rmi)         |        |    |-- patients : Map<String,Animal>|
    |         |                       |        |    |-- observateurs : CopyOnWrite... |
    |         v                       |        |    +--> AnimalImpl (dossier + hist.)|
    |  LogiqueCabinetClient           |        +------------------------------------+
    |    |-- stub Cabinet ----------->|----------------> appels distants RMI
    |    +-- observateurExportable <--|<--------------- rappels notifierEvenement()
    +---------------------------------+
                     ^                                          ^
                     |____________ Projet common _______________|
                     (Animal, Cabinet, ObservateurCabinet, Espece)

### Extraits de code choisis et justifications

1. **Retrait des observateurs injoignables dans `CabinetImpl.java`** :
   Lors de la diffusion d'une alerte de seuil (`100`, `500`, `1000`), isoler chaque appel `RemoteException` évite de bloquer les autres abonnés quand un client s'est arrêté sans se désabonner :

       for (ObservateurCabinet obs : observateurs) {
           try {
               obs.notifierEvenement(message);
           } catch (RemoteException e) {
               injoignables.add(obs);
           }
       }
       observateurs.removeAll(injoignables);

2. **Désexportation de l'observateur dans `LogiqueCabinetClient.java`** :
   Tant que l'observateur reste exporté, un thread réseau RMI maintient la JVM cliente active ; `unexportObject(..., true)` libère cette ressource à la fermeture :

       if (observateurExportable != null) {
           UnicastRemoteObject.unexportObject(observateurExportable, true);
       }

## 6. Partie B — Java RMI piloté par Spring Boot (`vet-rmi-boot`) et comparaison

- **Architecture** : projet Maven multi-modules (`vet-common`, `vet-server`, `vet-client`) sous Java 17 et Spring Boot `4.1.1` (`spring-boot-starter` uniquement, sans module web ni `RmiServiceExporter`), avec `vet-client` sans dépendance vers `vet-server`.
- **Assemblage et cycle de vie** : côté serveur, `ProprietesServeurCabinet`, `ConfigurationServeurCabinet` et `ServeurCabinetBoot` (avec `spring.main.web-application-type=none` et `spring.main.keep-alive=true`) créent le registre et publient `CabinetImpl` (`Fury` et `Rio`). Côté client, `ProprietesClientCabinet` et `ConfigurationClientCabinet` exposent le stub, `LogiqueCabinetClient` encapsule les appels RMI, `InterfaceConsoleCabinet` reste séparée de RMI et `LanceurClientBoot` ferme proprement le contexte Spring (`System.exit(SpringApplication.exit(contexte))`).
- **Comparaison Partie A / Partie B (assemblage/cycle de vie vs communication distante)** : Spring Boot simplifie la configuration externalisée (`vet.rmi.*`), l'instanciation des beans, le maintien du processus serveur non web (`keep-alive`) et la fermeture du contexte client. En revanche, la communication distante reste du Java RMI natif (`LocateRegistry`, `UnicastRemoteObject`, `rebind`, `lookup`, `RemoteException`, sérialisation de `Espece` et rappel via `ObservateurCabinet`) : Spring Boot gère l'assemblage et le cycle de vie des composants, pas le protocole d'invocation distante.

## 7. Partie C — Interface graphique Swing

- **Réutilisation sans duplication** : `InterfaceGraphiqueCabinet` et `LanceurClientGUI` (`[hote] [port]`, défaut `localhost:1099`) dans `client` s'appuient directement sur `LogiqueCabinetClient` sans dupliquer les appels RMI, la gestion des erreurs ni l'abonnement aux alertes.
- **Fonctionnement et fil graphique** : la fenêtre permet de lister/rafraîchir les patients, consulter une fiche, enregistrer un patient, consulter/mettre à jour un dossier et gérer l'abonnement aux alertes. Les mises à jour d'interface déclenchées par une alerte RMI passent par `SwingUtilities.invokeLater`, et la fermeture de la fenêtre déclenche `arreterProprement()`.

## 8. Synthèse et regard critique

### Ce qui fonctionne et difficultés rencontrées
- Les points de contrôle de la Partie A (`0` et `A` à `H`) ainsi que les extensions des Parties B et C sont compilés et testés en processus séparés.
- **Difficultés rencontrées et résolues** :
  1. Échec de désérialisation de `Dauphin` hors de `common` (`ServerException` -> `UnmarshalException` -> `ClassNotFoundException`), analysé via la pile d'exceptions.
  2. JVM cliente maintenue active après abonnement aux alertes, résolue par `UnicastRemoteObject.unexportObject(..., true)` dans `arreterProprement()`.
  3. Maintien de la séparation entre vues (`InterfaceConsoleCabinet`, `InterfaceGraphiqueCabinet`) et appels RMI via `LogiqueCabinetClient`.

### Regard critique et améliorations possibles
- **Persistance** : les données sont conservées en mémoire vive ; une persistance fichier ou base de données permettrait de survivre à un redémarrage du serveur.
- **Reconnexion et ergonomie** : après un redémarrage du serveur, il faut réactiver l'abonnement (`6`), et une alerte asynchrone peut s'imprimer en console pendant une saisie en cours.
- **Évolutions** : ajout d'une commande de suppression de patient dans la CLI/GUI (déjà présente dans `Cabinet.supprimerAnimal`) et tests unitaires sur `LogiqueCabinetClient`.

## 9. Usage des outils d'intelligence artificielle générative

- **Outil mobilisé** : un assistant conversationnel d'intelligence artificielle générative (Gemini) a été utilisé de manière ponctuelle comme appui méthodologique et rédactionnel.
- **Nature des sollicitations et tâches** : l'assistant a été sollicité pour clarifier certains mécanismes de Java RMI (distinction entre passage par référence via stub et passage par valeur par sérialisation, cycle de vie des objets exportés et désabonnement/désexportation d'un observateur), interpréter des traces d'exceptions liées à la sérialisation, et aider à la mise en forme et à la vérification de cohérence du `README` et du présent compte rendu.
- **Ce qui a réellement influencé le rendu** : les échanges ont surtout aidé à formuler plus nettement certaines justifications d'architecture (maintien du dossier de suivi côté serveur, gestion propre des pannes réseau et des saisies invalides dans la CLI) et à voir plus clair sur certains points techniques délicats du projet, comme la gestion des observateurs déconnectés lors des notifications et le nettoyage de l'observateur à la fermeture du client.
- **Vérification, adaptation et part personnelle** : aucune proposition n'a été acceptée sans contrôle. Chaque classe, commande de compilation et exécution multi-processus (`ServeurCabinet` et clients CLI) a été compilée, lancée et testée manuellement sous Linux avec OpenJDK 17 sur les différents points de contrôle (0 et A à H). La conception globale, le choix des sémantiques, les tests effectués et la validation finale de l'application relèvent entièrement de mon travail.

## 10. Références

- Rima, Bachar. *HAI704I — Architectures logicielles distribuées : TP 1 Java RMI*. Université de Montpellier, année universitaire 2026–2027.
- Rima, Bachar. *CM 01 — Patrons des intergiciels* (patron *Observer*) et *CM 02 — Java RMI* (objets distants, stubs, registre, régimes de passage). Université de Montpellier, 2026–2027.
- Rima, Bachar. *TD 1 — Exemples de référence `hello-rmi-single-project` et `hello-rmi-multi-project`*, *Annexe : RMI, workflow et aide graduée*, *Annexe : RMI avec Spring Boot* et *Annexe : Spring Boot Crash Course*. Université de Montpellier, 2026–2027.
- Oracle Corporation. *Java Platform, Standard Edition 17 API Specification* (`java.rmi`, `java.rmi.registry`, `java.rmi.server.UnicastRemoteObject`, `java.io.Serializable`). Disponible sur : https://docs.oracle.com/en/java/javase/17/docs/api/
- Dépôt Git du projet : https://github.com/Aurelien01codeur/HAI704I-TP1-RMI.git (vidéo de démonstration (Google Drive) : https://drive.google.com/file/d/1mknMW_U65nwhT758daRu6K9-QbTkawzk/view?usp=sharing, liens centralisés dans `liens.txt`).
