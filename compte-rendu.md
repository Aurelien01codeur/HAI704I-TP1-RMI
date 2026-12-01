# Compte rendu — TP 1 : Java RMI (Cabinet vétérinaire)

- **Université / Formation** : Université de Montpellier — Master 1 Informatique, parcours **GL** (Génie Logiciel)
- **UE** : HAI704I — Architectures logicielles distribuées
- **TP** : TP 1 — Java RMI natif (Partie A)
- **Enseignant responsable** : Bachar Rima
- **Année universitaire** : 2026–2027
- **Date** : Décembre 2026
- **Auteur** : Jean-Marie Aurélien Wennlassida SILGA — N° étudiant : `22619832`
- **Dépôt Git** : https://github.com/Aurelien01codeur/HAI704I-TP1-RMI.git

## Table des matières

1. Objectifs du TP
2. Étapes A0 à A3 (environnement, `Animal`, `Espece`, dossier de suivi)
3. Étapes A4 à A6 (`Cabinet`, ajout distant, alertes et observateurs)
4. Étapes A7 et A8 (expérience de sérialisation et interface CLI)
5. Schémas et extraits de code significatifs
6. Synthèse et regard critique
7. Usage des outils d'intelligence artificielle générative
8. Références

## 1. Objectifs du TP

L'objectif de ce TP est de concevoir et valider de bout en bout une application distribuée en **Java RMI natif** modélisant un cabinet vétérinaire dont les patients vivent dans la JVM du serveur et sont manipulés à distance par plusieurs clients. Chaque étape soulève une question d'architecture répartie — maintenir l'objet chez son hôte et l'invoquer à distance via un stub, ou en transmettre une copie par sérialisation — et se conclut par un point de contrôle observable prouvant le comportement attendu en exécution multi-processus.

## 2. Étapes A0 à A3

### A0 — Environnement et structure multi-projets
- **Implémentation et démarche** : travail réalisé sous Linux (`dptinfo-pret` / Ubuntu) avec OpenJDK `17.0.21.1` (`javac`, `java`, `rmiregistry`, `git`), en compilation classique sur le classpath sans fichier `module-info.java`. Le projet est découpé en trois dossiers indépendants : `common` (contrats et types partagés), `server` (implémentations distantes et lanceur) et `client` (tests et interface utilisateur).
- **Décision de conception** : `client` et `server` dépendent tous deux de `common`, mais `client` ne référence jamais `server`. Ce découplage garantit que le client ne manipule que les interfaces distantes et ignore tout des classes d'implémentation.
- **Validation (Point de contrôle 0)** : compilation et exécution réussies des exemples `hello-rmi-single-project` et `hello-rmi-multi-project` (modes registre externe et registre interne) avant le développement du cabinet.

### A1 — Premier objet distant : Animal
- **Implémentation** : définition du contrat `cabinet.commun.Animal` étendant `java.rmi.Remote` (toutes les méthodes déclarent `RemoteException`) et de son servant `cabinet.serveur.AnimalImpl` étendant `UnicastRemoteObject`.
- **Justification** : un patient représente une entité métier persistante du cabinet dont l'identité et l'état doivent résider dans la JVM serveur et non être dupliqués chez chaque client.
- **Validation (Point de contrôle A)** : depuis un processus client distinct, récupération du stub et vérification via `stub.getClass().getName()` (`jdk.proxy1.$Proxy0`) et `Proxy.isProxyClass(...) == true`, confirmant l'interception dynamique des appels vers le servant.

### A2 — Espèce : passage par valeur
- **Implémentation** : création de la classe `cabinet.commun.Espece` implémentant `Serializable` (avec `serialVersionUID = 1L`) dans le projet `common`.
- **Justification** : `Espece` doit être placée dans `common` pour être connue des deux JVM et traverser le réseau par copie sérialisée. L'espèce décrit une caractéristique consultative du patient ; l'envoyer par valeur évite de multiplier inutilement des objets distants pour une donnée descriptive.
- **Validation (Point de contrôle B)** : affichage de `System.identityHashCode(...)` côté serveur et côté client (valeurs distinctes). Après mutation locale de la copie reçue par le client (`setNom`, `setDureeVieMoyenne`), une nouvelle invocation de `getEspece()` renvoie toujours l'espèce d'origine détenue par le serveur.

### A3 — Dossier de suivi : décision de conception
- **Décision retenue** : le dossier de suivi (état médical courant et liste chronologique `historiqueObservations`) est conservé côté serveur au sein de `AnimalImpl` et exposé à distance via `getDossierSuivi()` et `setDossierSuivi(String)`.
- **Justification** : plusieurs vétérinaires connectés simultanément doivent consulter et enrichir le même dossier médical. Si le dossier était transmis par copie sérialisée, chaque client modifierait une copie locale isolée et les vues divergeraient. Le maintien côté serveur, protégé par `synchronized` sur les accès en lecture et écriture de `AnimalImpl`, garantit la cohérence partagée entre clients concurrents.
- **Validation (Point de contrôle C)** : mise à jour du dossier depuis un processus client suivie d'une relecture distante confirmant la prise en compte immédiate de la nouvelle observation et l'enrichissement de l'historique.

## 3. Étapes A4 à A6

### A4 — Cabinet vétérinaire : point d'entrée unique
- **Implémentation** : création du contrat `cabinet.commun.Cabinet` (`Remote`) et de `cabinet.serveur.CabinetImpl` (`UnicastRemoteObject`). `ServeurCabinet` crée un registre interne sur le port `1099` (`LocateRegistry.createRegistry(1099)`), initialise deux patients (`Fury` et `Rio`) et publie uniquement `"Cabinet"` via `rebind`.
- **Justification** : publier chaque patient individuellement dans le registre ne passe pas à l'échelle. Le cabinet joue le rôle de point d'entrée unique permettant de lister les noms (`listerNomsAnimaux()`) et de naviguer vers un stub `Animal` via `rechercherAnimal(nom)`. Les clés sont indexées en minuscules (`nom.toLowerCase()`) pour éviter les erreurs de casse, et une recherche infructueuse retourne `null`.
- **Validation (Point de contrôle D)** : une seule liaison dans le registre, navigation vers les stubs `Animal` et retour `null` maîtrisé lorsqu'un nom est inconnu.

### A5 — Créer un patient depuis le client
- **Implémentation** : méthode `enregistrerAnimal(String nom, String nomMaitre, String race, Espece espece)` sur `Cabinet`.
- **Justification** : `Espece` est transmise par valeur (copie sérialisée), tandis que `AnimalImpl` est instancié et exporté directement dans la JVM serveur afin que le nouveau patient soit immédiatement joignable par tous les clients via son stub.
- **Validation (Point de contrôle E)** : augmentation du nombre de patients renvoyé par `listerNomsAnimaux()` et localisation distante du nouveau patient (`Balthazar`) par `rechercherAnimal`.

### A6 — Alertes : le serveur rappelle ses clients
- **Implémentation** : contrat `cabinet.commun.ObservateurCabinet` (`Remote`) dans `common`, implémenté côté client et exporté sur un port anonyme via `UnicastRemoteObject.exportObject(..., 0)` avant inscription par `abonner(stubObservateur)`. `CabinetImpl` surveille le franchissement des seuils `100`, `500` et `1000` à la hausse comme à la baisse.
- **Robustesse** : lors de `diffuserNotification`, chaque rappel `obs.notifierEvenement(message)` est entouré d'un `try/catch (RemoteException)`. Les observateurs injoignables sont collectés et retirés de la liste active afin qu'un client arrêté brutalement ne bloque ni le serveur ni les autres abonnés.
- **Validation (Point de contrôle F)** : validation multi-processus (`TestAlerteA6`) par ajout de patients `Boss-<n>` (maître `Boris`) franchissant `100` à la hausse puis `99` à la baisse, suivie de l'arrêt brutal (`kill -9`) d'un premier client observateur et de la vérification que le second continue de recevoir les alertes avant de se désabonner proprement.

## 4. Étapes A7 et A8

### A7 — Expérience de sérialisation
- **Démarche et observation** : création d'une sous-classe `Dauphin` de `Espece` uniquement dans le projet `client`, puis envoi d'un patient `Cristal` (maître `Boris`) via `enregistrerAnimal` (`TestSerialisationA7`). L'appel échoue avec une `ClassNotFoundException` (`cabinet.client.Dauphin`), encapsulée côté serveur dans une `UnmarshalException` puis renvoyée au client dans une `ServerException` (Point de contrôle G).
- **Explication** : un flux de sérialisation Java (`ObjectOutputStream`) transporte le descripteur de classe (`ObjectStreamClass` : nom qualifié, `serialVersionUID`, métadonnées des champs) et les valeurs d'instance, mais jamais le bytecode `.class`. Le serveur ne disposant ni de `Dauphin` sur son classpath ni d'un chargement dynamique de code distant (`codebase` / `SecurityManager` retiré depuis Java 17), la désérialisation échoue.
- **Correction** : déplacement de `Dauphin` dans `cabinet.commun` (`common`), permettant la désérialisation côté serveur et l'enregistrement effectif de `Cristal`.

### A8 — Interface CLI en trois responsabilités
- **Architecture client** :
  - `LanceurClientCLI` : analyse les arguments optionnels `[hote] [port]` (défaut `localhost:1099`), instancie la logique et la console, et garantit l'appel à `arreterProprement()` dans un bloc `finally`.
  - `LogiqueCabinetClient` : encapsule toutes les interactions RMI (`lookup`, navigation vers `Animal`, abonnement/désabonnement) et traduit toute `RemoteException` en message compréhensible sans interrompre l'application. En cas de perte de serveur, `cabinet` est remis à `null` et `verifierConnexion()` tente automatiquement une reconnexion lors de l'action suivante.
  - `InterfaceConsoleCabinet` : gère le menu interactif et la validation des saisies via `Scanner`, sans aucun import ni appel `java.rmi`.
- **Cycle de vie et concurrence** : les notifications arrivent sur un fil d'exécution du runtime RMI pendant que le fil principal attend sur `Scanner` ; la méthode `afficherAlerte` est synchronisée pour éviter l'entrelacement des messages. À la sortie (`0`), `arreterProprement()` désabonne le stub et appelle `UnicastRemoteObject.unexportObject(observateurExportable, true)` afin de libérer le thread réseau RMI et permettre la terminaison immédiate de la JVM cliente.
- **Validation (Point de contrôle H)** : saisies invalides (champ vide, choix hors `[0..7]`, durée de vie `<= 0` ou non numérique) rejetées proprement, partage entre deux clients CLI en terminaux séparés, réaction propre à l'arrêt du serveur et fermeture complète sur `0`.

## 5. Schémas et extraits de code significatifs

### Architecture des trois projets et flux d'alerte (Observer RMI)
    +---------------------------------+        +------------------------------------+
    |          Projet client          |        |           Projet server            |
    |                                 |        |                                    |
    |  LanceurClientCLI               |        |  ServeurCabinet (registre :1099)   |
    |         |                       |        |         |                          |
    |         v                       |        |         v                          |
    |  InterfaceConsoleCabinet        |        |  CabinetImpl ("Cabinet")           |
    |   (Scanner, sans java.rmi)      |        |    |-- patients : Map<String,Animal>|
    |         |                       |        |    |-- observateurs : List<...>    |
    |         v                       |        |    +--> AnimalImpl (dossier + hist.)|
    |  LogiqueCabinetClient           |        +------------------------------------+
    |    |-- stub Cabinet ----------->|----------------> appels distants RMI
    |    +-- observateurExportable <--|<--------------- rappels notifierEvenement()
    +---------------------------------+
                     ^                                          ^
                     |____________ Projet common _______________|
                     (Animal, Cabinet, ObservateurCabinet, Espece, Dauphin)

### Extraits de code choisis et justifications

1. **Résilience aux clients déconnectés dans `CabinetImpl.java`** :
   Lorsqu'un seuil (`100`, `500` ou `1000`) est franchi, chaque rappel distant est isolé afin de nettoyer automatiquement les stubs devenus injoignables :

       for (ObservateurCabinet obs : observateurs) {
           try {
               obs.notifierEvenement(message);
           } catch (RemoteException e) {
               injoignables.add(obs);
           }
       }
       observateurs.removeAll(injoignables);

2. **Nettoyage du runtime RMI à la fermeture dans `LogiqueCabinetClient.java`** :
   Un objet exporté côté client maintient un thread d'écoute actif dans la JVM ; le désabonnement seul ne suffit pas à arrêter le processus :

       if (observateurExportable != null) {
           UnicastRemoteObject.unexportObject(observateurExportable, true);
       }

*(Note : les classes `ClientCabinet`, `TestAlerteA6` et `TestSerialisationA7` sont conservées dans `client` en tant que scénarios de validation des étapes intermédiaires A1 à A7, tandis que `LanceurClientCLI` constitue l'application finale de l'étape A8.)*

## 6. Synthèse et regard critique

### Ce qui fonctionne et difficultés rencontrées
- L'ensemble des exigences et points de contrôle de la Partie A (`0` et `A` à `H`) est validé en processus séparés (`ServeurCabinet` et plusieurs clients CLI).
- **Difficultés rencontrées et résolues** :
  1. Compréhension de l'échec de sérialisation de `Dauphin` tant que la sous-classe restait confinée au projet `client`, résolue par analyse de la pile d'exceptions (`ServerException` -> `UnmarshalException` -> `ClassNotFoundException`) et déplacement dans `common`.
  2. Terminaison de la JVM cliente après un abonnement aux alertes : l'exportation via `UnicastRemoteObject.exportObject` maintenait le processus en vie jusqu'à l'ajout explicite de `unexportObject(..., true)` dans `arreterProprement()`.
  3. Découplage strict entre `InterfaceConsoleCabinet` et `java.rmi` via une interface fonctionnelle `Consumer<String>` pour remonter les alertes sans fuite d'abstraction.

### Regard critique et améliorations possibles
- **Persistance des données** : l'état du cabinet et les historiques médicaux sont conservés uniquement en mémoire vive dans `CabinetImpl` et `AnimalImpl`. L'ajout d'une persistance sur fichier ou base de données permettrait de restaurer les patients après un redémarrage du serveur.
- **Reprise automatique d'abonnement et ergonomie console** : après une reconnexion automatique consécutive à un redémarrage du serveur, le client doit actuellement relancer l'option `6` pour se réabonner aux alertes ; mémoriser l'intention d'abonnement permettrait de le restaurer automatiquement. De plus, en console standard, une alerte asynchrone peut s'imprimer pendant qu'une ligne est en cours de saisie.
- **Évolutions possibles** : exposition d'une opération de suppression de patient dans le menu CLI (déjà présente dans le contrat `Cabinet.supprimerAnimal`) et ajout de tests unitaires automatisés sur la logique métier.

## 7. Usage des outils d'intelligence artificielle générative

- **Outil mobilisé** : un assistant conversationnel d'intelligence artificielle générative (Gemini) a été utilisé de manière ponctuelle comme appui méthodologique et rédactionnel.
- **Nature des sollicitations et tâches** : l'assistant a été sollicité pour clarifier certains mécanismes de Java RMI (distinction entre passage par référence via stub et passage par valeur par sérialisation, cycle de vie des objets exportés et désabonnement/désexportation d'un observateur), interpréter des traces d'exceptions liées à la sérialisation, et aider à la mise en forme et à la vérification de cohérence du `README` et du présent compte rendu.
- **Ce qui a réellement influencé le rendu** : les échanges ont surtout aidé à formuler plus nettement certaines justifications d'architecture (maintien du dossier de suivi côté serveur, gestion propre des pannes réseau et des saisies invalides dans la CLI) et à voir plus clair sur certains points techniques délicats du projet, comme la gestion des observateurs déconnectés lors des notifications et le nettoyage de l'observateur à la fermeture du client.
- **Vérification, adaptation et part personnelle** : aucune proposition n'a été acceptée sans contrôle. Chaque classe, commande de compilation et exécution multi-processus (`ServeurCabinet` et clients CLI) a été compilée, lancée et testée manuellement sous Linux avec OpenJDK 17 sur les différents points de contrôle (0 et A à H). La conception globale, le choix des sémantiques, les tests effectués et la validation finale de l'application relèvent entièrement de mon travail.

## 8. Références

- Rima, Bachar. *HAI704I — Architectures logicielles distribuées : TP 1 Java RMI*. Université de Montpellier, année universitaire 2026–2027.
- Rima, Bachar. *CM 01 — Patrons des intergiciels* (patron *Observer*) et *CM 02 — Java RMI* (objets distants, stubs, registre, régimes de passage). Université de Montpellier, 2026–2027.
- Rima, Bachar. *TD 1 — Exemples de référence `hello-rmi-single-project` et `hello-rmi-multi-project`* et *Annexe : RMI, workflow et aide graduée*. Université de Montpellier, 2026–2027.
- Oracle Corporation. *Java Platform, Standard Edition 17 API Specification* (`java.rmi`, `java.rmi.registry`, `java.rmi.server.UnicastRemoteObject`, `java.io.Serializable`). Disponible sur : https://docs.oracle.com/en/java/javase/17/docs/api/
- Dépôt Git du projet : https://github.com/Aurelien01codeur/HAI704I-TP1-RMI.git (vidéo de démonstration : `video/demonstration.mp4`, liens centralisés dans `liens.txt`).
