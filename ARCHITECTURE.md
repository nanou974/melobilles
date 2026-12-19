# Architecture technique — MéloBilles

> Version 0.3. Complète le [cahier des charges](CAHIER_DES_CHARGES.md). Aucun code pour l'instant.

## 1. Choix retenus

| Sujet | Choix |
|---|---|
| Langage | **Kotlin** |
| Moteur | **libGDX** (rendu 2D, entrées, audio, Box2D) |
| Physique | **Box2D** (extension libGDX, version exacte à confirmer au démarrage) |
| Cible | Android 8.0 et plus (`minSdk 26`, `compileSdk` et `targetSdk` 36), portrait uniquement, téléphones et tablettes |
| Build | **Gradle** (wrapper) |
| Test pendant le développement | **APK installé à la main** (fabriqué sur place et par GitHub Actions) |
| Identifiant d'application | `fr.nanou974.melobilles` (à confirmer) |

Versions disponibles au moment de l'écriture : libGDX 1.14.2, Kotlin 2.5.0, ZXing 3.5.4, Gradle 9.9.

## 2. Environnement de développement

- L'Android SDK est installé dans l'environnement de développement de Claude (après autorisation du réseau vers `dl.google.com`). L'APK peut donc être **fabriqué sur place** et aussi par **GitHub Actions**.
- Le dépôt Maven `repo.maven.apache.org` renvoie des erreurs de limite de débit dans cet environnement : le projet utilise le miroir officiel `repo1.maven.org`. Si un téléchargement échoue avec une erreur 429, relancer la commande suffit (les fichiers déjà reçus sont conservés).
- Il n'y a **pas d'émulateur Android**. La logique du jeu et l'affichage sont testés sur la version **bureau** (LWJGL3, sous écran virtuel) et par des tests unitaires JVM.
- Ce qui ne se vérifie que sur ton téléphone : vibrations, latence réelle du son, fluidité, scan du QR code.

## 3. Découpage en modules

```
melobilles/
├── core/       Kotlin pur (sans libGDX) : règles, économie, progression, données
├── game/       libGDX : rendu, physique, audio, interface
├── android/    lanceur Android : vibrations, scan QR, langue
└── desktop/    lanceur bureau : développement, captures d'écran, tests
```

### `core` (testable sans écran ni téléphone)
- **État du jeu** : solde de Billets, stock par type de bille, niveau, expérience, améliorations, automate, rang de Renaissance.
- **Économie** : prix des billes (+2 % par achat), gains des cases, expérience, **filet de sécurité** (bille de secours).
- **Données des thèmes** : couleurs, forme de grille, gamme, instrument.
- **Données des billes spéciales** : prix, niveau de déblocage, effets.
- **Statistiques** : compteurs, billes par minute.
- **Sauvegarde** : sérialisation JSON versionnée, code de sauvegarde (voir §6).
- **Tests unitaires** : simulation de milliers d'achats pour vérifier que le joueur n'est jamais bloqué, et que le gain moyen reste supérieur au prix.

### `game` (libGDX)
- **Physique** : monde Box2D, pas de temps fixe de 1/60 s. Les billes sont des corps dynamiques "balle" (détection continue des collisions), les plots des corps statiques, les 7 cases des capteurs en bas du tableau.
- **Événements** : un `ContactListener` ne fait qu'empiler des événements (plot touché, case atteinte). La logique de jeu, le son, la vibration et l'animation les consomment ensuite, hors du pas de physique.
- **Billes immobiles** : suivi de la vitesse, retrait après 10 s d'immobilité totale.
- **Rendu** : cercles et formes simples préparés une fois (textures lisses), animations des plots et des cases. Thèmes interchangeables.
- **Interface** : HUD (solde, stock, bouton d'achat), boutique, paramètres, statistiques, tutoriel, avec Scene2D.
- **Langues** : fichiers de textes français et anglais.

### `android`
- Vibrations (courte par plot, longue par case) derrière une interface commune.
- Affichage du QR code de sauvegarde (ZXing) et scan (lecteur de code de Google, sans permission caméra), avec saisie manuelle du code en secours.
- Lecture de la langue du téléphone.

### `desktop`
- Lanceur avec souris et clavier, pour développer vite, faire des captures d'écran et des tests de fluidité.

Les différences entre plateformes passent par une petite interface (`PlatformServices`) : vibration, affichage et scan du QR code, langue.

## 4. Son

Le son est le cœur de l'expérience. Choix proposé :
- **Synthèse par le code** (pas de fichiers audio à fournir) : notes d'instruments simples (marimba, piano doux, harpe, handpan, cloches…), sons percussifs pour le thème Beatbox.
- Les notes sont **générées au chargement d'un thème**, puis jouées avec `Sound` de libGDX.
- **Limite de voix simultanées** (par exemple 16), avec abandon des plus anciennes, pour garder un son propre quand beaucoup de billes tombent.
- **Gamme et note** : chaque plot reçoit une note de la gamme du thème selon sa position ; chaque case reçoit une note plus aiguë quand elle rapporte plus.
- **Risque à vérifier tôt** : la latence du son sur Android. Plan B : mélangeur audio maison sur `AudioDevice`, plus réactif.

## 5. Performances

- Objectif : **60 images par seconde** avec plusieurs centaines de billes.
- Corps Box2D qui s'endorment quand ils sont immobiles, plafond de billes à l'écran selon l'appareil (adaptatif).
- Un **test de charge** sera fait dès le premier prototype, pour mesurer sur ton téléphone avant d'investir plus.

## 6. Sauvegarde et synchronisation

- Sauvegarde **locale** (fichier privé de l'application), écrite régulièrement et à chaque événement important.
- **Code de sauvegarde** : JSON → compression → base64 (avec somme de contrôle) → affiché en texte et en **QR code**. L'état de jeu est petit, donc le QR reste lisible.
- Restauration : scan du QR code, ou collage du code. Le fichier de sauvegarde porte un numéro de version pour pouvoir évoluer.
- Avant d'écraser une sauvegarde, une confirmation est demandée.

## 7. Intégration continue (GitHub Actions)

- À chaque envoi sur `main` : tests unitaires + construction d'un **APK de test** signé en mode debug, téléchargeable depuis la page de l'exécution.
- Pour l'instant, pas de publication sur le Play Store.

## 8. Feuille de route technique

| Étape | Contenu | Ce que tu peux essayer |
|---|---|---|
| **0. Squelette** (fait) | Projet Gradle, modules, CI, APK qui affiche un écran vide | Installer l'APK, voir l'icône et l'écran |
| **1. Prototype physique** (fait) | Tableau, plots, 7 cases, lâcher au doigt, son de base, test de charge | Lâcher des billes, juger le rebond et la fluidité |
| **2. Cœur du jeu** | Économie, stock, boutique, niveaux, filet de sécurité, sauvegarde locale | Jouer la boucle complète |
| **3. Son et thèmes** | Moteur sonore, vibrations, thèmes 1 à 3, mode sombre et clair | Écouter les mélodies |
| **4. Interface complète** | Paramètres, statistiques, tutoriel, FR/EN, QR code | Tout le menu |
| **5. Contenu** | Billes spéciales, automate, prestige, thèmes 4 à 10 | Le jeu complet |
| **6. Finitions** | Icône adaptative, réglages de performance, correction de bugs | Version finale |

## 9. Enseignements de l'étape 1 (prototype physique)

Réglages validés par simulation (tests dans `game/src/test`) :

| Réglage | Valeur | Pourquoi |
|---|---|---|
| Gravité | 24 unités/s² | chute dynamique malgré l'amortissement |
| Amortissement de l'air | 4 | vitesse latérale éteinte à chaque rangée : chute lente et répartition en cloche |
| Rebond bille / plot | 0,4 / 0,9 | rebond vif sur les plots (0,3 était jugé « mou » sur téléphone) ; la répartition reste en cloche |
| Frottement | bille 0,2, plot 0,1 | sans effet notable sur la répartition |
| Grille | 11 rangées en quinconce sur toute la largeur | un triangle éjecte les billes sur les côtés |
| Marge paroi → plot | 0,6 | à moins de 0,42, une bille se coince entre paroi et plot |
| Décalage de lâcher | ± 0,05 | évite l'équilibre parfait sur un plot et casse la régularité du réseau |

Résultats mesurés (sur le serveur de développement, physique seule, sans rendu) :
- Lâcher près du centre : plus de 60 % des billes dans les 3 cases du milieu, moins de 15 % dans les 2 cases des bords.
- Gain moyen d'une bille blanche lâchée près du centre : environ 4 Billets (prix de départ : 3).
- Durée de chute d'une bille : entre 2 et 9 s.
- Coût de la simulation par image : 0,13 ms avec 100 billes, 0,5 ms avec 300, 2,6 ms avec 600, 17,6 ms avec 1000 (budget : 16,7 ms). Un téléphone est plus lent : **plafond de billes adaptatif autour de 300 à 400** à prévoir.
- Aucune bille coincée sur des centaines de lâchers, y compris aux extrêmes gauche et droit.

À mesurer sur téléphone : fluidité avec une rafale de billes, latence des notes, ressenti des vibrations.

## 10. Points à confirmer

1. Identifiant d'application (`fr.nanou974.melobilles` ?).
2. Version minimale d'Android (8.0 proposé).
3. Version exacte de Box2D à utiliser avec libGDX.
4. Latence audio : vérifier sur ton téléphone dès l'étape 1.
