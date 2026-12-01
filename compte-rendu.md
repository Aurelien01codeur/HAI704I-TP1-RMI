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
