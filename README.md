# CascadingMelody

CascadingMelody est un moteur de jeu 2D développé avec LibGDX, concu pour demontrer comment enrichier un jeu grace a des fichiers donnees (ici notamment les cartes Tiled et JSON) sans avoir besoin de modifier le code source Java.

Le moteur assure la separation claire entre la logique du moteur et le contenu specifique au jeu, ce qui permet aau concepteurs de :

-- Creer de nouvelles cartes,
-- Ajouter de nouveaux ennemis
-- Configurer les obstacles et les dangers

directement a partir des fichiers configuration de Tiled et JSON. Ce projet a été developpé dans le cadre de notre cours en Programmation Orienté Objet.

## Platforms

- `core`: module principal contenant la logique du moteur partagéé par toutes les platforms pour les chargements de cartes, le systeme d'entites, la gestion des collisions et les regles et comportements du jeu.
- `lwjgl3`: L'implementation pour platforme de bureau, utilisant LWJGL3 et permettant d'executer et de tester le moteur sur PC.

## Structure

CascadingMelody/
├── core/
│   ├── src/main/java/
│   │   └── com/cascadingmelody/
│   │       ├── engine/        # Generic game engine code
│   │       └── game/          # Game-specific implementation
│   └── assets/
│       ├── maps/              # Tiled maps (.tmx)
│       └── defs/
│           └── entities.json  # Entity definitions (JSON)
│
├── lwjgl3/
│   └── src/main/java/         # Desktop launcher
│
├── build.gradle
├── settings.gradle
├── gradlew
├── gradlew.bat
└── README.md

## Instructions

### Etape 1: Clone/Download

Pour commencer, vous avez deux options:

Option 1 - Clone avec git

```
git clone <repository-url>
cd CascadingMelody
```

Option 2 - Telecharger le ZIP

- Installer l'archive ZIP de Github
- Extraire

### Etape 2: Importer le projet dans une IDE

En utilisant IntelliJ IDEA:
- Lancer IntelliJ
- Cliquer sur Open
- Selectionner le fichier racine Cascading Melody
- Laisser IntelliJ l'importer sous projet Gradle
- Attendre que les dependances soient resolus

### Etape 3: Lancer le jeu Example

Il faut executer le launcher:

```
lwjgl3/src/main/java/.../Lwjgl3Launcher.java
```

Ou par ligne de commande:

```
./gradlew lwjgl3:run
```

## Ajouter du Contenu sans Modifier le Code

### Ajouter une nouvelle map
1. Creer un nouveau fichier .tmx avec Tiled
2. placer le dans:
```
core/assets/maps/
```
3. Utiliser les Layers prédéfinis:
- Solids
- Entities


### Ajouter de nouveaux entités
1. Dans Tiled, ajoutez un rectangle dans le layer des Entities
2. Ajoutez une propriété custom:
```
defId = <entity_id>
```
Example:
```
defId = slime
```

## Configurer le comportement des entities

Ouvrir
```
core/assets/defs/entities.json
```
Example:
```
{
  "id": "slime",
  "moveSpeed": 80,
  "damage": 15
}
```

Une entité a damage > 0 ferait des degats automatiquement au joueur par contact, selon ses degats

## Configuration du Patrol d'ennemis (avec Tiled)

Le mouvement des ennemis est configuré directement avec Tiled en utilisand les custom properties:
```
patrolMinX = 200
patrolMaxX = 600
```
Ca nous permet de changer le comportement sans recompiler le jeu

## Gradle

The project uses Gradle for dependency management and builds.

Useful tasks:

clean – Removes generated build files

build – Compiles all modules

lwjgl3:run – Runs the desktop version

lwjgl3:jar – Generates an executable JAR

Gradle Wrapper scripts are included for portability.

## Objectifs Réalisés

Ce projet demontre:
- La Programmation Orienté Objet sur Java
- L'architecture orienté Moteur
- La Separation entre logique de moteur et de jeu
- Un design de gameplay basés sur des fichiers de data
- File parsing (JSON, cartes Tiled)
- Un apprentissage autonome de LibGDX

La concentration a ete sur le design du moteur et de l'extensibilité

## Licence
Ce projet est réalisé a but educatif avec une licence MIT, veuiller consulter le fichier LICENSE pour plus d'information












