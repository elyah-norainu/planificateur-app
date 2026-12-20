# Planificateur d'études

Application Android hors ligne pour organiser ses études : matières, tâches, planning, échéances et suivi de la progression.

## Captures d'écran

À ajouter : tableau de bord, matières, tâches, planning, échéances, formulaire de tâche.

## Technologies

- Kotlin
- Jetpack Compose et Material 3
- Architecture MVVM
- Hilt (injection de dépendances)
- Room (entités `Subject` et `StudyTask` liées par une clé étrangère, requêtes en Flow)
- Navigation Compose (5 onglets et un écran de formulaire)

## Structure

- `data/` : entités, DAO, base Room, repositories
- `di/` : module Hilt
- `ui/viewmodel/` : un ViewModel par écran
- `ui/screens/` : écrans Compose
- `ui/theme/` : thème (règle 60 / 30 / 10)

## Compiler et lancer

1. Ouvrir le dossier dans Android Studio (version récente, JDK 17).
2. Attendre la synchronisation Gradle.
3. Lancer la configuration `app` sur un émulateur ou un téléphone (Android 8.0 minimum).

## Fonctionnalités

- Matières : créer, modifier, supprimer, progression par matière
- Tâches : créer, modifier, supprimer, statut, priorité, filtres et tri
- Planning : vue jour et semaine, planification d'une tâche sur un jour
- Échéances : tri par date, tâches en retard signalées
- Tableau de bord : progression globale et par matière
- Validation des formulaires et confirmation avant suppression
- Bonus : thème sombre automatique

## Design

- Style « verre » : cartes translucides, bordures lumineuses, coins très arrondis
- Fond dégradé avec halos lumineux, clair ou sombre selon le téléphone
- Boutons dégradés avec lueur, barre de navigation flottante
- Palette 60 / 30 / 10 : fond neutre, indigo et violet, orange en accent
# planificateur-app
