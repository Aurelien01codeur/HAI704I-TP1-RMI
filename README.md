# HAI704I — TP 1 : Cabinet vétérinaire en Java RMI

Application distribuée de gestion d'un cabinet vétérinaire en **Java RMI natif** (Partie A), étendue avec une migration **Spring Boot** multi-modules (Partie B) et une **interface graphique Swing** (Partie C), réalisée dans le cadre de l'UE **HAI704I — Architectures logicielles distribuées** (Université de Montpellier, Master 1 Informatique — parcours **GL**, année universitaire 2026–2027) par **Jean-Marie Aurélien Wennlassida SILGA** (`22619832`, `jean-marie.silga@etu.umontpellier.fr`, travail individuel).

## 1. Architecture du dépôt

### Partie A et Partie C (`common`, `server`, `client`)
Trois projets Java non modulaires compilés sur le classpath :
- **`common`** : interfaces distantes (`Animal`, `Cabinet`, `ObservateurCabinet` étendant `Remote`, méthodes déclarant `RemoteException`) et classe sérialisable transmise par valeur (`Espece`).
- **`server`** : implémentations distantes (`AnimalImpl`, `CabinetImpl` étendant `UnicastRemoteObject`) et lanceur `ServeurCabinet`. Dépend de `common`, jamais de `client`.
- **`client`** : dépend uniquement de `common` (aucune référence à `server`).
  - **CLI (A8)** : `LanceurClientCLI` (arguments optionnels `[hote] [port]`, cycle de vie et arrêt propre), `LogiqueCabinetClient` (appels RMI, callback d'alerte sur port `0`, `unexportObject(..., true)`, reconnexion), `InterfaceConsoleCabinet` (menu `0` à `7`, validation des saisies).
  - **GUI Swing (Partie C)** : `LanceurClientGUI` et `InterfaceGraphiqueCabinet`, réutilisant `LogiqueCabinetClient` avec mise à jour Swing via `SwingUtilities.invokeLater` et arrêt propre à la fermeture de la fenêtre.
  - **Scripts de validation** : `ClientCabinet`, `TestAlerteA6` (seuils `100`, `500`, `1000` hausse/baisse, arrêt brutal/propre d'observateurs) et `TestSerialisationA7` avec `Dauphin` isolé côté `client` pour tester l'échec de désérialisation côté serveur.

### Partie B (`vet-rmi-boot`)
Projet Maven multi-modules (`pom.xml` parent en `4.1.1` / `spring-boot-starter`, Java `17`, sans module web) :
- **`vet-common`** : interfaces distantes et `Espece` (aligné sur `common`).
- **`vet-server`** : `ServeurCabinetBoot`, `ConfigurationServeurCabinet`, `ProprietesServeurCabinet` (`vet.rmi.port`, `vet.rmi.service-name`) et `application.properties` (`spring.main.web-application-type=none`, `spring.main.keep-alive=true`).
- **`vet-client`** : `LanceurClientBoot`, `ConfigurationClientCabinet`, `ProprietesClientCabinet` (`vet.rmi.host`, `vet.rmi.port`, `vet.rmi.service-name`), `LogiqueCabinetClient` et `InterfaceConsoleCabinet`.

## 2. Environnement et configuration

- **Environnement** : Linux (`dptinfo-pret` / Ubuntu), OpenJDK `17.0.21.1`, Maven `3.9.6` (`mvn`) pour la Partie B.
- **Registre et service** : port par défaut `1099` (configurable via argument `[port]` en Partie A/C ou `vet.rmi.port` en Partie B), hôte `localhost` par défaut (`[hote]` en Partie A/C ou `vet.rmi.host` en Partie B), nom de service `"Cabinet"` (`vet.rmi.service-name` en Partie B).
- **État initial et alertes** : deux patients initiaux (`Fury` et `Rio`) en mémoire au démarrage du serveur ; diffusion d'alertes aux observateurs abonnés lors du franchissement des seuils `100`, `500` et `1000` à la hausse ou à la baisse.

## 3. Compilation

### Partie A et Partie C
Depuis la racine du dépôt (`~/HAI704I-TP1-RMI`) :

    rm -rf common/out server/out client/out
    mkdir -p common/out server/out client/out
    javac -d common/out $(find common/src -name "*.java")
    javac -cp common/out -d server/out $(find server/src -name "*.java")
    javac -cp common/out -d client/out $(find client/src -name "*.java")

### Partie B (`vet-rmi-boot`)
Depuis la racine du dépôt :

    mvn -f vet-rmi-boot/pom.xml clean package -DskipTests

## 4. Exécution et arrêt propre

- **Serveur Partie A / C** (`[port]` optionnel, défaut `1099`) :

      java -cp common/out:server/out cabinet.serveur.ServeurCabinet [port]

- **Client CLI Partie A** (`[hote] [port]` optionnels, défaut `localhost 1099`) :

      java -cp common/out:client/out cabinet.client.LanceurClientCLI [hote] [port]

- **Menu CLI (`0` à `7`)** : `1` lister les patients, `2` rechercher par nom, `3` enregistrer un patient, `4` consulter un dossier de suivi, `5` mettre à jour un dossier de suivi, `6` s'abonner aux alertes, `7` se désabonner des alertes, `0` quitter proprement.

- **Client GUI Partie C** (`[hote] [port]` optionnels, défaut `localhost 1099`) :

      java -cp common/out:client/out cabinet.client.LanceurClientGUI [hote] [port]

- **Serveur et client Partie B** :

      java -jar vet-rmi-boot/vet-server/target/vet-server-1.0.0.jar
      java -jar vet-rmi-boot/vet-client/target/vet-client-1.0.0.jar

- **Scripts de test Partie A** : `TestAlerteA6` et `TestSerialisationA7` (lancement via `java -cp common/out:client/out ...` après démarrage du serveur).

- **Arrêt propre** : option `0` ou fermeture de la fenêtre Swing déclenche le désabonnement si actif et `UnicastRemoteObject.unexportObject(..., true)` ; côté `LanceurClientBoot`, le contexte Spring est fermé et son code de sortie est propagé.

## 5. Liens et ressources

Récapitulés dans `liens.txt` :
- Dépôt Git : https://github.com/Aurelien01codeur/HAI704I-TP1-RMI.git
- Vidéo de démonstration (Google Drive) : https://drive.google.com/file/d/1mknMW_U65nwhT758daRu6K9-QbTkawzk/view?usp=sharing
