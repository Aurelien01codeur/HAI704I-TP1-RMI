# HAI704I — TP 1 : Cabinet vétérinaire en Java RMI

Application distribuée de gestion d'un cabinet vétérinaire en **Java RMI natif** (Partie A, A0 à A8), réalisée dans le cadre de l'UE **HAI704I — Architectures logicielles distribuées** (Université de Montpellier, Master 1 Informatique — parcours **GL**, année universitaire 2026–2027) par **Jean-Marie Aurélien Wennlassida SILGA** (`22619832`).

## 1. Présentation et architecture des projets

L'application repose sur trois projets Java **non modulaires** (sans `module-info.java`), compilés sur le classpath :

- **`common`** : définit les interfaces distantes (`Animal`, `Cabinet`, `ObservateurCabinet` étendant `Remote`, méthodes déclarant `RemoteException`) et les classes sérialisables transmises par valeur (`Espece` et sa sous-classe `Dauphin` implémentant `Serializable`).
- **`server`** : implémente les objets distants (`AnimalImpl` et `CabinetImpl` étendant `UnicastRemoteObject`) et fournit le lanceur `ServeurCabinet`. Dépend de `common`, jamais de `client`.
- **`client`** : dépend uniquement de `common` (aucune référence à `server`). L'application finale (étape A8) est structurée en trois responsabilités :
  - **Point d'entrée** (`LanceurClientCLI`) : lit les arguments optionnels `[hote] [port]`, connecte la logique, démarre la console et garantit l'arrêt propre (`finally`).
  - **Logique client** (`LogiqueCabinetClient`) : encapsule les appels RMI, la gestion de l'observateur d'alertes (`UnicastRemoteObject.exportObject(..., 0)` / `unexportObject(..., true)`), la reconnexion sur échec distant et le formatage des erreurs sans interrompre la session.
  - **Interface console** (`InterfaceConsoleCabinet`) : affiche le menu, lit et valide les saisies via `Scanner` et affiche les alertes, sans aucun import ni appel `java.rmi`.

*(Classes utilitaires de validation des étapes intermédiaires présentes dans `client` : `ClientCabinet`, `TestAlerteA6` et `TestSerialisationA7`.)*

## 2. Environnement, dépendances et configuration

- **Environnement de développement** : Linux (`dptinfo-pret` / Ubuntu), éditeur/terminal en ligne de commande (`javac`, `java`, `rmiregistry`, `git`).
- **Version du JDK** : OpenJDK `17.0.21.1` (projets non modulaires sur le classpath).
- **Dépendances** : aucune bibliothèque externe ; uniquement la bibliothèque standard Java (`java.rmi.*`, `java.io.Serializable`, `java.util.Scanner`, etc.).
- **Configuration et registre RMI** : `ServeurCabinet` crée le registre interne sur le port **`1099`** (`LocateRegistry.createRegistry(1099)`), initialise deux patients de départ (`Fury` et `Rio`) et publie l'unique point d'entrée sous le nom **`"Cabinet"`** via `rebind`. Par défaut, le client cible `localhost` et le port `1099`.

## 3. Compilation

Depuis la racine du dépôt (`~/HAI704I-TP1-RMI`), compiler dans l'ordre `common`, puis `server` et `client` avec `common/out` dans le classpath :

    rm -rf common/out server/out client/out
    mkdir -p common/out server/out client/out
    javac -d common/out $(find common/src -name "*.java")
    javac -cp common/out -d server/out $(find server/src -name "*.java")
    javac -cp common/out -d client/out $(find client/src -name "*.java")

## 4. Ordre de démarrage, utilisation de la CLI et arrêt propre

1. **Démarrer le serveur en premier** (création du registre sur le port `1099` et publication de `"Cabinet"`) :

       java -cp common/out:server/out cabinet.serveur.ServeurCabinet

2. **Démarrer un ou plusieurs clients CLI** (dans un ou plusieurs terminaux séparés ; `[hote]` et `[port]` sont optionnels, défaut `localhost 1099`) :

       java -cp common/out:client/out cabinet.client.LanceurClientCLI [hote] [port]

3. **Utilisation du menu interactif (options `0` à `7`)** :
   - `1` : lister les patients enregistrés.
   - `2` : rechercher un patient par son nom (insensible à la casse) et afficher sa fiche.
   - `3` : enregistrer un nouveau patient (nom, nom du maître, race, espèce et espérance de vie moyenne strictement positive).
   - `4` : consulter le dossier de suivi d'un patient (état courant et historique).
   - `5` : mettre à jour le dossier de suivi d'un patient (modification partagée visible par les autres clients).
   - `6` : s'abonner aux alertes du cabinet (notifications aux seuils `100`, `500` et `1000` à la hausse et à la baisse).
   - `7` : se désabonner des alertes.
   - `0` : **arrêt propre** — désabonne le client si abonné, appelle `UnicastRemoteObject.unexportObject(..., true)` pour libérer les ressources RMI et ferme la JVM cliente.

4. **Gestion des erreurs** :
   - Les saisies invalides (champ vide, choix hors plage, entier nul/négatif ou non numérique) sont rejetées par un message explicite sans faire planter la CLI.
   - En cas d'arrêt du serveur ou d'échec d'appel distant (`RemoteException`), un message compréhensible est affiché, l'état de connexion est réinitialisé et une reconnexion est retentée lors de l'action suivante.

## 5. Liens et ressources

Les liens du projet (dépôt GitHub et vidéo de démonstration) sont récapitulés dans `liens.txt` :
- Dépôt Git : https://github.com/Aurelien01codeur/HAI704I-TP1-RMI.git
