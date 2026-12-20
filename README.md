# MéloBilles

Un jeu Android **relaxant et sans fin** : on lâche des billes qui rebondissent sur des plots en jouant des notes de musique, puis tombent dans l'une des 7 cases du bas. Chaque case rapporte des **Billets**, qui servent à acheter d'autres billes.

- Aucune pression : pas de timer, pas de défi, pas de score à battre.
- Gratuit, sans publicité, sans gain hors ligne.
- Un tableau unique dont le thème, la grille et la musique changent avec les niveaux.
- Portrait uniquement, en français et en anglais.

## État du projet

![Logo MéloBilles](logo/logo-sombre.svg)

Étape 1 terminée : prototype jouable de la physique. On lâche des billes au doigt (au plus une toutes les 0,5 s), elles rebondissent sur les plots en jouant des notes de la gamme pentatonique, retombent dans l'une des 7 cases (note plus aiguë pour un gain plus élevé), et le téléphone vibre. Pas encore de Billets, de boutique ni de niveaux.

**Commandes du prototype** : un doigt = lâcher une bille ; un second doigt (ou la touche `S` sur ordinateur) = rafale de 40 billes pour le test de charge ; l'écran affiche les images par seconde et le nombre de billes.

- [CAHIER_DES_CHARGES.md](CAHIER_DES_CHARGES.md) : ce que le jeu doit faire.
- [ARCHITECTURE.md](ARCHITECTURE.md) : choix techniques et feuille de route.

## Construire et lancer

Prérequis : JDK 17 ou plus, et pour l'APK l'Android SDK (plateforme 36, build-tools 36.0.0) avec `ANDROID_HOME` défini.

```
./gradlew :core:test :game:test      # tests de la logique et de la physique du jeu
./gradlew :desktop:run               # lancer le jeu sur bureau (fenêtre portrait)
./gradlew :desktop:run --args=--demo # idem, avec lâcher automatique de billes
./gradlew :android:assembleDebug     # fabriquer l'APK de test
```

L'APK est produit dans `android/build/outputs/apk/debug/android-debug.apk`. Il est aussi fabriqué à chaque envoi sur `main` par GitHub Actions (onglet *Actions*, artefact `melobilles-debug-apk`).

Pour l'installer : copier l'APK sur le téléphone, l'ouvrir, et autoriser l'installation depuis cette source si Android le demande.

## État

- Étape 1 : tableau, physique, sons, vibrations (fait).
- Étape 2 : économie (Billets, stock, boutique, niveaux, bille de secours) et sauvegarde locale (fait, v0.2.0).
- Prix d'une bille : `15·(1+n/1500)^1,5` Billets ; gains des cases ×1,5 par niveau (unité de base 5 Billets) ; départ : 25 Billets et 5 billes.
- Étape 3 : thèmes (Papier, Forêt, Plage, Montagne) avec décors dessinés par le code, couleurs de billes/plots/cases, instrument par thème, modes clair et sombre (v0.3.0). Changement de thème tous les 5 niveaux. Provisoire : toucher la barre du haut, à gauche = thème suivant, à droite = clair/sombre. Bureau : `--theme=N --dark`.
- Rythme (v0.3.1) : environ 60 billes pour le niveau 2, puis +20 % de billes à chaque niveau (≈ 450 billes au niveau 6 cumulées, ≈ 1 600 au niveau 11, ≈ 11 000 au niveau 21).
- Mélodie (v0.4.0) : chaque choc de bille sur un plot joue la note suivante de Frère Jacques ; le rythme vient des billes. Pas encore de couches d'instruments ni d'autres morceaux.
- Mélodies (v0.5.0) : une mélodie par niveau, 10 morceaux pour l'instant (Frère Jacques à Peer Gynt), puis la liste recommence.
