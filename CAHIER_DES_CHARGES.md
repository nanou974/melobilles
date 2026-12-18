# Cahier des charges — MéloBilles (jeu de billes relaxant pour Android)

> Version 0.2 — document de travail. Aucun choix technique à ce stade.
> Les éléments marqués **[proposition]** sont des idées de ma part, à valider ou à modifier.

## 1. Vision

Un jeu Android **relaxant, sans pression et sans fin**. Le joueur lâche des billes qui rebondissent sur des plots fixes en produisant des notes de musique, puis tombent dans l'une des 7 cases du bas. Chaque case rapporte des **Billets**, la monnaie du jeu, qui servent à acheter d'autres billes (blanches ou spéciales). L'expérience gagnée fait monter le niveau, ce qui change le thème, la forme de la grille, la musique et les gains.

**Principes directeurs**
- Aucune pression : pas de timer, pas de défi, pas de score à battre, pas de game over.
- Aucun gain hors ligne : le jeu ne pousse jamais à revenir.
- Gratuit, sans publicité, sans achat intégré.
- Visuel minimaliste, doux, "puriste". Le son est le cœur de l'expérience.

## 2. Boucle de jeu

1. Le joueur **achète** des billes avec ses Billets. Elles vont dans son **stock**.
2. Il touche le haut de l'écran : une bille du stock est lâchée **à la position du doigt**.
3. **Délai minimum de 0,5 s** entre deux lâchers manuels, pour éviter les appuis accidentels.
4. La bille tombe, rebondit sur les plots (une note à chaque contact) et atterrit dans une case.
5. La case rapporte des **Billets** et de l'**expérience**, et joue sa propre note.
6. Les Billets servent à racheter des billes. L'expérience fait monter le niveau.

**Une bille achetée ne sert qu'une seule fois.** Elle est consommée dès qu'on la lâche.

**Automate**
- Achetable une fois assez de Billets accumulés.
- Lâche une bille du stock automatiquement **toutes les 10 s** au départ, à une position aléatoire en haut du tableau.
- Améliorable pour réduire ce délai (voir §8).

## 3. Billes

- Départ : billes **blanches, toutes identiques**.
- Physique **réaliste** (gravité, rebonds, collisions bille/bille et bille/plot).
- **Billes spéciales** : achetables et améliorables (catalogue au §7).
- **Disparition** : une bille totalement immobile pendant 10 s est retirée. Si une autre bille lui tombe dessus et la fait rebondir, le compteur repart.
- Pas de limite fixe du nombre de billes simultanées, sinon celle des performances de l'appareil.

## 4. Tableau

- **Un seul tableau**, en **portrait uniquement**, adapté aux téléphones comme aux tablettes (le tableau s'ajuste aux proportions de l'écran).
- **Plots** : disposés en grille régulière fixe. La forme de la grille change selon le thème. Ils n'ont **aucun effet de jeu**, seulement un rôle sonore et visuel.
- **7 cases** en bas :
  - la case centrale a le gain le plus élevé ;
  - les gains décroissent vers les bords ;
  - les montants augmentent avec les niveaux.
- Le tableau n'évolue pas (pas de plots ou de cases à acheter).

## 5. Économie

### 5.1 Monnaie
- Une seule monnaie : le **Billet** (pluriel : des Billets). Le nom rappelle les billes et évoque immédiatement l'argent.

### 5.2 Prix des billes
- Chaque bille achetée coûte **un peu plus cher que la précédente** (augmentation progressive, quelques pour cent par achat).
- Les montants des cases montent avec les niveaux, et le jeu est réglé pour que **le gain moyen d'une bille dépasse toujours son prix**. Le solde augmente donc régulièrement et la progression paraît **inarrêtable**.
- Les valeurs précises (prix de départ, pente, gains) seront calibrées par simulation lors de la phase technique.

### 5.3 Filet de sécurité : ne jamais être bloqué
Le joueur ne doit jamais se retrouver sans pouvoir acheter de bille.
- **Règle de secours** : si le stock est vide, qu'aucune bille n'est en jeu et que le solde ne permet pas d'acheter une bille blanche, le jeu offre automatiquement une **bille de secours** (blanche, gratuite).
- Chaque bille de secours rapporte au moins la valeur de la case la plus faible, donc le solde remonte toujours et finit par permettre un achat.
- Cette règle s'applique aussi à l'automate : il ne reste jamais en panne faute de stock et de moyens.

### 5.4 Prestige
Voir §9.

### 5.5 Ce qu'on n'achète pas
Les thèmes, les sons et les valeurs de cases ne s'achètent pas : ils évoluent **avec les niveaux**.

## 6. Niveaux, thèmes, son et visuel

### 6.1 Niveaux
- Le niveau dépend de l'**expérience accumulée**, gagnée à chaque bille qui atterrit dans une case (plus la case est élevée, plus l'expérience est grande).
- Les seuils de niveau croissent de façon régulière, de sorte que les niveaux viennent à un rythme agréable sans jamais s'arrêter.
- Un changement de thème se produit **tous les 5 niveaux** **[proposition]**. Le niveau dans le thème fait monter les gains.
- Après le dernier thème, la liste reprend depuis le début avec une **variante** (autre tonalité, palette légèrement différente), pour que le jeu soit réellement sans fin.

### 6.2 Thèmes **[proposition]**

| # | Thème | Ambiance visuelle | Forme de la grille | Son |
|---|---|---|---|---|
| 1 | **Papier** (le puriste) | blanc cassé, traits fins, presque monochrome | quinconce classique (triangle) | piano doux, gamme pentatonique |
| 2 | **Bois** | tons chauds, texture discrète | grille carrée décalée | marimba, xylophone |
| 3 | **Aube** | dégradés pastel rose et pêche | losange | harpe, arpèges lents |
| 4 | **Océan** | bleus profonds, calme | vagues (rangées ondulées) | handpan, gouttes d'eau |
| 5 | **Forêt** | verts doux, sombres | arbre (ramifications) | boîte à musique, carillons |
| 6 | **Beatbox** | contrastes nets, noir et blanc | damier serré | percussions vocales (kick, hi-hat, snare, claps) |
| 7 | **Nuit étoilée** | bleu nuit, points lumineux | constellations (semis régulier) | célesta, nappes douces |
| 8 | **Jazz** | ambre, velours | spirale | vibraphone, contrebasse en pizzicato |
| 9 | **Cristal** | transparences, reflets froids | hexagones | cloches de verre |
| 10 | **Cosmos** | violet profond, minimaliste | anneaux concentriques | ambient, synthé calme |

Le thème 1 (**Papier**) est le thème de départ, volontairement le plus épuré.

### 6.3 Son
- Chaque contact bille/plot joue une note. Chaque thème a sa **gamme** et son **instrument**, choisis pour que le résultat reste mélodieux quoi qu'il arrive.
- La note d'un plot dépend de sa position dans la grille, de sorte que la grille forme un "clavier".
- Chaque case atteinte joue une note dont la **hauteur est proportionnelle à son montant**.
- Le style musical change avec le thème. Le thème **Beatbox** remplace les notes par des sons de percussions vocales.

### 6.4 Retours visuels
Les seuls retours animés :
- le plot **grossit puis reprend sa taille** au contact d'une bille (aucun effet sur la trajectoire) ;
- la case **vibre** quand une bille y atterrit.

Style minimaliste, doux et non agressif, avec **mode sombre et mode clair**.

### 6.5 Vibrations
- Une **courte vibration** à chaque contact bille/plot.
- Une vibration **plus longue**, proportionnelle au gain, quand une bille atterrit dans une case.
- **[proposition]** Pour que le téléphone ne vibre pas en continu quand beaucoup de billes sont en jeu, on limite la fréquence (par exemple une vibration de plot toutes les 50 ms au maximum).
- Désactivables dans les paramètres.

## 7. Billes spéciales **[proposition]**

Chaque bille spéciale s'achète à l'unité (consommable, comme la blanche), avec un prix supérieur à celui de la blanche. Elle débloque aussi une amélioration permanente achetable avec des Billets (par exemple +10 % à son effet par niveau d'amélioration, plafonné).

| Bille | Capacité | Intérêt |
|---|---|---|
| **Blanche** | aucune | la base, la moins chère |
| **Dorée** | gain de la case ×2 | simple et gratifiant |
| **Acier** | plus lourde, tombe plus vite et pousse les autres billes | joue avec la physique |
| **Plume** | très légère, flotte et touche beaucoup de plots | génère de longues mélodies, plus d'expérience |
| **Caoutchouc** | rebonds très vifs | trajectoires imprévisibles |
| **Jumelle** | se divise en deux billes au premier plot touché | double la mélodie et le gain potentiel |
| **Aimant** | légèrement attirée vers le centre | plus de chances d'atteindre les cases rentables |
| **Arc-en-ciel** | gain qui augmente avec le nombre de plots touchés | récompense les longs trajets |

Les billes spéciales sont débloquées progressivement par niveau (une ou deux par palier de thème), pour introduire la variété sans surcharger.

## 8. Automate

- Prix d'achat unique, accessible après quelques minutes de jeu.
- Délai de départ : 10 s. Améliorations successives : 8 s, 6 s, 4 s, 3 s, 2 s, 1,5 s, 1 s **[proposition]**, avec un prix croissant.
- Il lâche une bille du stock, de préférence la dernière sélectionnée par le joueur. Le joueur choisit quel type de bille l'automate utilise.

## 9. Prestige **[proposition]**

Le prestige est **optionnel** et jamais obligatoire. Il s'appelle **Renaissance**.

- Disponible à partir du niveau 30 environ.
- Le joueur choisit de recommencer. Il perd : niveau, Billets, stock de billes, améliorations et automate.
- Il garde : son **rang de Renaissance**, ses statistiques, ses paramètres.
- À chaque Renaissance, il gagne un bonus permanent de **+20 % de Billets par bille** (cumulatif).
- Un écran de confirmation clair explique ce qu'on perd et ce qu'on gagne. Aucune pression pour le faire.
- Le rang de Renaissance est affiché dans les statistiques.

## 10. Interface et paramètres

- **Premier lancement** : courte série d'images expliquant comment jouer.
- **Menu paramètres** :
  - volume ;
  - vibrations (activées ou non) ;
  - mode sombre / clair ;
  - langue : **français** et **anglais** ;
  - statistiques ;
  - réinitialisation (reset), avec confirmation ;
  - **code de sauvegarde / QR code** pour transférer sa progression.

### 10.1 Statistiques **[proposition]**
- Nombre total de billes lancées.
- **Nombre moyen de billes par minute** (calculé sur le temps de jeu effectif).
- Temps de jeu total.
- Billets gagnés au total, et Billets dépensés.
- Plus gros gain obtenu avec une seule bille.
- Répartition des billes par case (histogramme des 7 cases).
- Nombre total de contacts avec des plots.
- Niveau actuel, niveau maximal atteint, thème actuel.
- Billes spéciales lancées, par type.
- Rang de Renaissance.

### 10.2 Évolution future (hors périmètre initial)
Tableau des meilleurs scores.

## 11. Plateforme, données, modèle

- Android, **portrait uniquement**, smartphones et tablettes.
- **Langues** : français et anglais (la langue par défaut suit celle du téléphone).
- **Sauvegarde locale** sur l'appareil, **synchronisation par code ou QR code** (pas de compte, pas de serveur).
- 100 % gratuit, sans publicité, sans achat intégré.
- Projet **personnel** : pas de publication commerciale prévue pour l'instant.

## 12. Points restant à valider

1. **Automate et stock** : l'automate prend-il ses billes dans le stock, comme le joueur ? (Hypothèse retenue ci-dessus.) Ou peut-on aussi lui acheter une option "achat automatique" ?
2. **Catalogue des billes spéciales** (§7) : à valider ou modifier.
3. **Liste des thèmes** (§6.2) et rythme d'un thème tous les 5 niveaux.
4. **Prestige** (§9) : forme et bonus.
5. **Statistiques** (§10.1) : à valider.
6. **Vibrations** : plafond de fréquence (§6.5).

## 13. Hors périmètre (pour l'instant)

Publicités, achats intégrés, comptes en ligne, classements, mode photo ou capture, gains hors ligne, défis ou objectifs.
