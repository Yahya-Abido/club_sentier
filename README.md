# Club Sentiers Nature

Application Android faite en équipe de quatre pendant mon DEC en informatique, développée avec l'aide de Claude (IA) pour le code. J'ai testé l'app sur émulateur et présenté la fonction d'enregistrement.

Elle sert à garder la trace de ses randonnées : on crée un profil, on choisit un sentier, puis on note sa sortie. Elle est en Kotlin, avec Jetpack Compose et Room (MVVM).

## Ouvrir le projet
1. Dans Android Studio (Ladybug ou plus récent), **File > Open**, puis choisir le dossier du projet.
2. Laisser Gradle synchroniser. La première fois, ça prend quelques minutes et il faut Internet.
3. **Run 'app'** sur un émulateur (API 26 ou plus, avec une image *Google APIs* ou *Google Play* pour la géolocalisation).

Pour un APK signé : **Build > Generate Signed App Bundle / APK > APK**, variante **release**.

## Où se trouve quoi
```
data/             profils, sentiers, randonnées et base de données Room
util/             validation de la saisie, GPS, photo de profil
ui/profils/       écran 1 : choisir ou créer un profil
ui/randonnees/    écran 2 : liste des randonnées, recherche, filtre de difficulté
ui/formulaire/    écran 3 : ajouter ou modifier une randonnée
ui/detail/        écran 4 : détails et suppression
test/             tests unitaires de la validation
```

## Tester la géolocalisation
- Choisir une position : dans l'émulateur, **⋯ (Extended controls) > Location**, un point sur la carte, puis *Set location*.
- Refuser la permission : un message rouge s'affiche, mais on peut quand même enregistrer.
- Couper le GPS : un message s'affiche avec un bouton « Ouvrir les paramètres ».
