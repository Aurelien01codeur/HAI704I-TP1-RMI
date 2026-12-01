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
