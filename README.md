# MéloBilles

Un jeu Android **relaxant et sans fin** : on lâche des billes qui rebondissent sur des plots en jouant des notes de musique, puis tombent dans l'une des 7 cases du bas. Chaque case rapporte des **Billets**, qui servent à acheter d'autres billes.

- Aucune pression : pas de timer, pas de défi, pas de score à battre.
- Gratuit, sans publicité, sans gain hors ligne.
- Un tableau unique dont le thème, la grille et la musique changent avec les niveaux.
- Portrait uniquement, en français et en anglais.

## État du projet

![Logo MéloBilles](logo/logo-sombre.svg)

Étape 0 terminée : le squelette du projet et un APK de test (fond bleu nuit, bille blanche qui tombe).

- [CAHIER_DES_CHARGES.md](CAHIER_DES_CHARGES.md) : ce que le jeu doit faire.
- [ARCHITECTURE.md](ARCHITECTURE.md) : choix techniques et feuille de route.

## Construire et lancer

Prérequis : JDK 17 ou plus, et pour l'APK l'Android SDK (plateforme 36, build-tools 36.0.0) avec `ANDROID_HOME` défini.

```
./gradlew :core:test                 # tests de la logique du jeu
./gradlew :desktop:run               # lancer le jeu sur bureau (fenêtre portrait)
./gradlew :android:assembleDebug     # fabriquer l'APK de test
```

L'APK est produit dans `android/build/outputs/apk/debug/android-debug.apk`. Il est aussi fabriqué à chaque envoi sur `main` par GitHub Actions (onglet *Actions*, artefact `melobilles-debug-apk`).

Pour l'installer : copier l'APK sur le téléphone, l'ouvrir, et autoriser l'installation depuis cette source si Android le demande.
