# DevLink Mobile

Application Android Kotlin / Jetpack Compose qui adapte le projet web **DevLink** en version mobile.

## Fonctionnalites

- Authentification multi-utilisateur avec trois roles:
  - `client`
  - `developer`
  - `admin`
- Base de donnees locale `Room`
- Catalogue de projets avec filtres
- Publication de projets par les clients
- Candidatures des developpeurs
- Acceptation / rejet des candidatures
- Workspace prive avec:
  - messages
  - livrables fichiers
  - partage de position GPS
- Avis client sur le developpeur apres livraison
- Supervision admin des utilisateurs et projets
- UI Jetpack Compose avec animations `AnimatedContent` / `AnimatedVisibility`
- Tests unitaires sur les regles metier

## Comptes de demo

Mot de passe pour tous les comptes:

```text
password123
```

Comptes:

```text
admin@example.com
client1@example.com
client2@example.com
dev1@example.com
dev2@example.com
dev3@example.com
```

## Ouvrir dans Android Studio

1. Ouvrir le dossier `DevLinkMobile`
2. Laisser Android Studio synchroniser Gradle
3. Lancer l'application sur emulateur ou appareil Android

## Build local

Depuis le dossier `DevLinkMobile`:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
```

## Mapping avec les consignes Kotlin

- `Kotlin`: oui
- `Jetpack Compose`: oui
- `Base de donnees`: Room locale
- `Multi-user`: oui, trois roles et comptes multiples
- `Animations`: oui
- `Capteur / service appareil`: GPS via partage de position
- `Tests`: unit tests inclus

## Notes de demo

- Pour la soutenance, le flux le plus fort est:
  1. connexion client
  2. creation / ouverture d'un projet
  3. connexion developpeur
  4. candidature
  5. retour client et acceptation
  6. workspace prive avec message, fichier, position GPS
  7. cloture du projet et avis final

