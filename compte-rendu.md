# Compte rendu — TP 1 : Java RMI (Cabinet vétérinaire)

* **Université / Formation** : Université de Montpellier — Master 1 Informatique, parcours **GL** (Génie Logiciel)
* **UE** : HAI704I — Architectures logicielles distribuées
* **TP** : TP 1 — Java RMI natif (Partie A)
* **Enseignant responsable** : Bachar Rima
* **Année universitaire** : 2026–2027
* **Date** : Décembre 2026
* **Auteur** : Jean-Marie Aurélien Wennlassida SILGA — N° étudiant : `22619832`
* **Dépôt Git** : https://github.com/Aurelien01codeur/HAI704I-TP1-RMI.git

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

L'objectif de la Partie A est de concevoir et valider une application distribuée en **Java RMI natif** modélisant un cabinet vétérinaire dont les patients et leurs dossiers vivent dans la JVM serveur[cite: 1, 3, 4]. Chaque étape clarifie la sémantique de passage (objet distant par référence via stub vs donnée sérialisable copiée par valeur) et se clôt par un point de contrôle observable[cite: 1, 3, 4].

## 2. Étapes A0 à A3

### A0 — Environnement et structure modulaire
- Environnement sous Linux (`dptinfo-pret` / Ubuntu) avec OpenJDK `17.0.21.1` (`javac`, `java`, `rmiregistry`, `git`).
- Trois projets non modulaires (`common`, `server`, `client`, sans `module-info.java`) sur le classpath ; `client` ne dépend jamais de `server`.
- Validation des exemples `hello-rmi-single-project` et `hello-rmi-multi-project` (registres externe et interne) avant de démarrer le cabinet.

### A1 — Premier objet distant : Animal
- Contrat `cabinet.commun.Animal` étendant `Remote` avec méthodes déclarant `RemoteException` (`getNom`, `getNomMaitre`, `getRace`, `getEspece`, `getDescription`).
- Servant `cabinet.serveur.AnimalImpl` étendant `UnicastRemoteObject`, publié via `rebind` sur le registre RMI (port `1099`).
- Validation (Point de contrôle A) : stub dynamique (`jdk.proxy1.$Proxy0`, `Proxy.isProxyClass` à `true`) et exécution de la logique côté serveur.

### A2 — Espèce : passage par valeur
- Classe `cabinet.commun.Espece` (`Serializable`) dans `common` pour être connue du client et du serveur et transmise par copie sérialisée.
- Validation (Point de contrôle B) : `System.identityHashCode(...)` différent entre client et serveur ; la mutation locale de la copie côté client n'affecte pas la valeur conservée côté serveur.

### A3 — Dossier de suivi : décision de conception
- **Choix retenu** : dossier de suivi maintenu côté serveur dans `AnimalImpl` (avec historique d'observations), accessible et modifiable à distance via `Animal`.
- **Justification** : plusieurs vétérinaires (clients) doivent partager et voir les mises à jour d'un même patient ; une copie locale sérialisée désynchroniserait les vues concurrentes.
- Validation (Point de contrôle C) : modification effectuée depuis un client visible lors d'une relecture distante.

## 3. Étapes A4 à A6

### A4 — Cabinet vétérinaire : point d'entrée unique
- Contrat `cabinet.commun.Cabinet` (`Remote`) et servant `cabinet.serveur.CabinetImpl` (`UnicastRemoteObject`), seul objet publié dans le registre sous le nom `"Cabinet"` (port `1099`).
- Les clients interrogent `Cabinet` (`listerNomsAnimaux`, `rechercherAnimal`) pour naviguer vers les stubs `Animal` ; une recherche inexistante retourne `null`.
- Validation (Point de contrôle D) : une seule liaison dans le registre, navigation vers les patients et comportement clair en cas d'absence.

### A5 — Créer un patient depuis le client
- Ajout de `enregistrerAnimal(String nom, String nomMaitre, String race, Espece espece)` sur `Cabinet` : `Espece` traverse le réseau par valeur (copie) et `AnimalImpl` est instancié directement dans la JVM du serveur.
- Validation (Point de contrôle E) : augmentation du nombre de patients et recherche distante retrouvant le patient ajouté.

### A6 — Alertes : le serveur rappelle ses clients
- Contrat `cabinet.commun.ObservateurCabinet` (`Remote`) dans `common`, exporté côté client via `UnicastRemoteObject.exportObject(..., 0)` et inscrit/retiré via `abonner` et `desabonner`.
- `CabinetImpl` surveille le franchissement des seuils `100`, `500` et `1000` (à la hausse et à la baisse) et retire les observateurs levant `RemoteException` lors d'une notification.
- Validation (Point de contrôle F) : test multi-observateurs avec singes nommés `Boss-<n>` (maître `Boris`) atteignant `100` patients, descente à `99`, arrêt brutal (`kill -9`) d'un client puis maintien des notifications pour le second client.

## 4. Étapes A7 et A8

### A7 — Expérience de sérialisation
- Création d'une sous-classe `Dauphin` de `Espece` uniquement dans `client` et envoi d'un patient `Cristal` (maître `Boris`) : échec attendu avec `ClassNotFoundException` (`cabinet.client.Dauphin`), encapsulée dans `UnmarshalException` puis `ServerException` (Point de contrôle G).
- **Explication** : un flux sérialisé transporte les métadonnées des classes et les valeurs des champs, mais pas le bytecode des classes ; sans classpath commun ni codebase/SecurityManager actif, le serveur ne peut charger `cabinet.client.Dauphin`.
- **Correction** : déplacement de `Dauphin` dans `cabinet.commun` (`common`), permettant l'enregistrement effectif de `Cristal` côté serveur.

### A8 — Interface CLI en trois responsabilités
- `LanceurClientCLI` : analyse `[hote] [port]`, lance la logique et la console, et garantit le nettoyage final.
- `LogiqueCabinetClient` : encapsule les appels RMI, la gestion de l'observateur d'alertes et la traduction des `RemoteException` sans faire planter l'application.
- `InterfaceConsoleCabinet` : menu interactif avec `Scanner` et validation des saisies, sans aucun import ou appel `java.rmi`.
- Validation (Point de contrôle H) : saisies invalides rejetées sans exception, partage entre deux clients CLI (ajout de `Milo`, mise à jour du dossier), gestion de l'arrêt du serveur et arrêt propre sur `0`.

## 5. Schemas et extraits de code significatifs

### Architecture et flux d'alerte (Observer RMI)
    [Client CLI] --(Scanner, sans java.rmi)--> [LogiqueCabinetClient]
         |                                                |
         | <--(callback notifierEvenement)--- [Stub Observateur]
         |                                                ^
         +---(lookup / enregistrer / dossier)---> [Stub Cabinet] ---> [CabinetImpl (port 1099)]
                                                                           |---> [AnimalImpl (dossier + historique)]

### Extraits de code choisis
- Passage par valeur (`Espece`) vs reference (`AnimalImpl`) : `Espece` implemente `Serializable` et est copiee a chaque appel (`getEspece()` / `enregistrerAnimal(...)`), tandis que `AnimalImpl` et `CabinetImpl` etendent `UnicastRemoteObject` et restent dans la JVM du serveur.
- Resilience aux observateurs deconnectes (`CabinetImpl.diffuserNotification`) : chaque appel `obs.notifierEvenement(message)` est protege par `try/catch (RemoteException)` et les observateurs injoignables sont retires de la liste active sans interrompre le serveur ni les autres clients.

## 6. Synthese et regard critique

### Ce qui fonctionne et difficultes rencontrees
- La Partie A (points de controle 0 et A a H) fonctionne en processus separes (`ServeurCabinet` et plusieurs clients CLI).
- Difficultes rencontrees et resolues : comprehension de la serialisation (`ClassNotFoundException` lorsque `Dauphin` etait isole dans `client`), nettoyage propre de l'observateur RMI a la sortie (`unexportObject` pour liberer la JVM) et separation nette entre console (`Scanner`) et appels RMI.

### Regard critique et ameliorations possibles
- Persistance : les donnees sont en memoire vive ; une persistence fichier ou base de donnees permettrait de conserver les patients apres un redemarrage du serveur.
- Robustesse et concurrence : apres une `RemoteException`, la reference `cabinet` est remise a `null` pour permettre une reconnexion, mais un reabonnement automatique apres redemarrage serveur resterait a ajouter.

## 7. Usage des outils d'intelligence artificielle generative

- Utilisation : oui, un assistant d'IA generative a ete utilise comme appui ponctuel.
- Taches et sollicitations : clarification de notions RMI (passage par valeur vs reference, cycle de vie d'un stub / observateur, lecture de traces d'exception de serialisation), structuration de la CLI en trois responsabilites, aide a la redaction et verification de coherence entre le code, le `README` et ce compte rendu.
- Verification et part personnelle : l'ensemble du code, des tests multi-processus et des points de controle (0 et A a H) a ete compile, execute et verifie manuellement dans l'environnement Java 17. L'architecture, les choix de conception, les tests et la validation finale relèvent de ma responsabilite.

## 8. References

- Sujet officiel : *HAI704I — Architectures logicielles distribuées : TP 1 Java RMI* (Année 2026–2027, Bachar Rima).
- Supports de cours : CM 01 (patrons d'intergiciels, dont *Observer*), CM 02 (RMI, stubs, servants, sémantiques de passage), TD 1 (*hello-rmi-single-project* et *hello-rmi-multi-project*).
- Documentation officielle Java SE 17 (`java.rmi`, `java.rmi.registry`, `java.rmi.server.UnicastRemoteObject`, `java.io.Serializable`).
- Dépôt Git du projet : https://github.com/Aurelien01codeur/HAI704I-TP1-RMI.git (vidéo de démonstration : à joindre dans `video/demonstration.mp4` ou via lien dédié dans `liens.txt` / le dépôt).
