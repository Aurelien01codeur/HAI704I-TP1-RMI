# Compte rendu — TP 1 : Java RMI (Cabinet vétérinaire)

- **UE** : HAI704I — Architectures logicielles distribuées
- **Enseignant** : Bachar Rima
- **Année universitaire** : 2026–2027
- **Auteur** : Jean-Marie Aurélien Wennlassida SILGA

## 0. Préparation et environnement (A0)

### Environnement et structure
- Environnement vérifié en ligne de commande sous Ubuntu avec OpenJDK `17.0.21.1` (`java`, `javac`, `rmiregistry`) et `git`.
- Espace de travail initialisé dans `~/HAI704I-TP1-RMI` avec trois projets non modulaires (`common`, `server`, `client`, sans `module-info.java`) et lié au dépôt GitHub dédié. Les dossiers `common` et `client` n'ont aucun lien vers `server`.

### Tests des exemples fournis
- **`hello-rmi-single-project`** : compilation en `out/` et exécution séquentielle `rmiregistry` (lancé depuis `out/`), `Server`, puis `Client`. Le client reçoit `response: Hello, world!` et le serveur affiche `The server prints : Hello, world!`.
- **`hello-rmi-multi-project`** : compilation séparée (`common/out`, `server/out` et `client/out` avec `common/out` sur le classpath). Validé en mode registre externe (`rmiregistry` lancé depuis `common/out`) et en mode registre interne (`--embedded`, port `1099`), avec vérification du stub dynamique (`jdk.proxy1.$Proxy0`, `Proxy.isProxyClass` à `true`).

## 1. Premier objet distant — Animal (A1)

### Conception et mise en œuvre
- Interface distante `cabinet.commun.Animal` dans `common` (`getNom`, `getNomMaitre`, `getRace`, `getEspece`, `getDescription`), chaque méthode déclarant `RemoteException`.
- Servant `cabinet.serveur.AnimalImpl` dans `server`, étendant `UnicastRemoteObject` pour l'exportation automatique.
- Lanceur `cabinet.serveur.ServeurCabinet` instanciant un animal (`Fury`, maître `Auguste`, espèce `Chien`, race `Malinois`), créant le registre sur le port `1099` (`LocateRegistry.createRegistry(1099)`) et publiant l'objet sous le nom `Animal` via `rebind`.
- Client `cabinet.client.ClientCabinet` récupérant le stub par `lookup("Animal")` et invoquant les méthodes distantes.

### Vérification (Point de contrôle A)
- Le client affiche `Classe du stub : jdk.proxy1.$Proxy0`, `Proxy dynamique ? true`, `Nom : Fury` et la description complète.
- L'exécution de `getDescription()` produit l'affichage côté serveur (`[Serveur] Consultation de : ...`), confirmant que le corps de la méthode s'exécute bien dans la JVM du servant.

## 2. Dossier de suivi et passage de paramètres (A2)

### Conception et mise en œuvre
- Ajout de `getDossierSuivi()` et `setDossierSuivi(String nouveauDossier)` dans `cabinet.commun.Animal`.
- Implémentation de la lecture et de la mise à jour du dossier dans `cabinet.serveur.AnimalImpl`, avec journalisation côté serveur.
- Mise à jour de `cabinet.client.ClientCabinet` pour lire le dossier initial, le modifier à distance puis relire le contenu mis à jour.

### Passage par valeur et par référence en RMI
- Les chaînes `String` implémentent `Serializable` (et sont immuables) : elles sont sérialisées et transmises **par valeur** (copie) entre les JVM du client et du serveur.
- Un objet métier non `Remote` passé ou retourné par une méthode distante doit implémenter `Serializable` pour être copié par valeur ; un objet exporté implémentant `Remote` est passé **par référence** via son stub.

### Vérification
- Exécution croisée `ServeurCabinet` / `ClientCabinet` validant la lecture initiale, la modification distante et la relecture du dossier de suivi de `Fury`.

## 3. Gestion centralisée du cabinet (A3)

### Conception et mise en œuvre
- Création de l'interface distante `cabinet.commun.Cabinet` (`rechercherAnimal`, `enregistrerAnimal`, `listerNomsAnimaux`) dans `common`.
- Implémentation `cabinet.serveur.CabinetImpl` dans `server` gérant la collection des patients (`Fury` et `Rio` au démarrage, puis ajout dynamique comme `Balthazar`) et retournant les stubs `Animal` exportés lors des recherches.
- Publication du service sous le nom `"Cabinet"` sur le port `1099` dans `ServeurCabinet`, et interrogation depuis `ClientCabinet`.

### Vérification
- Consultation de `Fury` et `Rio`, ajout distant de `Balthazar`, vérification que l'objet `Animal` retourné est bien un stub dynamique (`Proxy.isProxyClass` à `true`) et mise à jour de son dossier de suivi avec traces côté serveur.

## 4. Alertes et notifications distantes (A4)

### Conception et mise en œuvre
- Ajout de l'interface distante `cabinet.commun.ObservateurCabinet` (`notifierEvenement`) dans `common` et des méthodes `abonner` et `definirSeuilAlerte` dans `Cabinet`.
- Mise à jour de `CabinetImpl` pour notifier les observateurs abonnés lors de l'enregistrement d'un patient et émettre une alerte lorsque le seuil de patients est atteint.
- Exportation d'un observateur côté client dans `ClientCabinet` via `UnicastRemoteObject.exportObject(..., 0)` et abonnement auprès du cabinet.

### Vérification
- Lors de l'ajout de `Balthazar` (3e patient, atteignant le seuil par défaut de 3), le client reçoit en callback la notification d'enregistrement et l'alerte de seuil atteint, avec nettoyage propre (`unexportObject`) en fin d'exécution.
