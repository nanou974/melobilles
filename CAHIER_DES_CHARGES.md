# Cahier des charges — MéloBilles (jeu de billes relaxant pour Android)

> Version 0.4 — document de travail. Aucun choix technique à ce stade.
> Les éléments marqués **[décision]** ont été tranchés par défaut (les six points ouverts de la v0.2). Ils pourront être révisés après les premiers essais en jeu.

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
- Physique **réaliste** (gravité, rebonds, collisions bille/bille et bille/plot), avec un **air légèrement épais** **[décision]** : les billes descendent lentement (environ 4 à 8 s pour traverser le tableau) et chaque rebond s'amortit vite. C'est ce qui rend la chute apaisante, et qui donne une répartition en cloche autour du point de chute plutôt qu'un éparpillement sur les côtés.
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
- **[décision]** Valeurs de départ indicatives, à calibrer par simulation lors de la phase technique :

| Élément | Valeur de départ |
|---|---|
| Solde initial | 5 Billets |
| Stock initial | 5 billes blanches offertes |
| Prix de la 1re bille blanche | 3 Billets |
| Hausse du prix par achat | environ +2 % |
| Gains des 7 cases au niveau 1 (bord → centre → bord) | 1 · 2 · 4 · 8 · 4 · 2 · 1 |
| Hausse des gains par niveau | environ ×1,3 |
| Expérience par bille | proportionnelle au gain de la case |
| Premier niveau | atteint après une dizaine de billes |

  **Mesure par simulation (étape 1)** : pour une bille lâchée près du centre, le gain moyen au niveau 1 est d'environ 4 Billets, pour un prix de 3 : la marge reste positive tant que les gains montent plus vite que le prix. **Où l'on lâche compte** : près d'un bord, la bille finit surtout dans les cases de bord (gain faible).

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
- Un changement de thème se produit **tous les 5 niveaux** **[décision]**. Le niveau dans le thème fait monter les gains.
- Après le dernier thème, la liste reprend depuis le début avec une **variante** (autre tonalité, palette légèrement différente), pour que le jeu soit réellement sans fin.

### 6.2 Thèmes **[décision, révisée v0.5]**

Chaque thème est un **décor complet**, pas seulement une palette : un **fond d'écran** (dessiné par le code, sans fichier image, avec une légère animation), une **couleur de billes**, une **couleur et une forme de plots**, des **couleurs de cases**, un **instrument** et une **gamme**. Tout change ensemble au passage de thème.

| # | Thème | Fond d'écran | Billes | Plots | Son |
|---|---|---|---|---|---|
| 1 | **Papier** (le puriste) | blanc cassé, traits fins | blanches | gris encre | piano doux |
| 2 | **Forêt** | sous-bois, troncs, lucioles | vert tendre | champignons / mousse | boîte à musique, carillons |
| 3 | **Plage** | sable, mer, soleil, mouettes | coquillage rosé | galets | handpan, gouttes d'eau |
| 4 | Papier | Berceuse (Brahms) — remplace « Fais dodo », dont je ne suis pas sûr de la mélodie |
| 5 | Papier | Vive le vent (Jingle Bells) — remplace « Sur le pont d'Avignon » |
| 6 | Forêt | Menuet en sol (Petzold) |
| 7 | Forêt | Ode à la joie (Beethoven) — avancée depuis le niveau 20 |
| 8 | Forêt | Greensleeves |
| 9 | Forêt | Canon (Pachelbel) — avancé depuis le niveau 23 |
| 10 | Forêt | Au matin, *Peer Gynt* (Grieg) |
| 11 | **Beatbox** | noir et blanc contrasté | rouge vif | damier | percussions vocales |
| 12 | **Cosmos** | violet profond, nébuleuses | arc-en-ciel | planètes | ambient, synthé calme |

Les thèmes ne changent **pas** la physique : même grille de base validée par simulation (variantes de forme possibles plus tard, après test). Le thème se change tous les 5 niveaux et le cycle reprend avec variantes (§6.1). Le thème 1 (**Papier**) reste le thème de départ. Les thèmes aident aussi à **lire** le jeu : les billes spéciales (§7) gardent une couleur propre, toujours distincte de celle des plots du thème.

**Contrainte découverte à l'étape 1** : une grille qui ne remplit pas la largeur du tableau (un triangle par exemple) **éjecte les billes vers les côtés**, car elles glissent le long du bord oblique puis tombent tout droit dans les cases des bords. Chaque forme de grille des thèmes doit donc être **validée par simulation** (répartition des billes, absence de billes coincées) avant d'être retenue. Les formes qui laissent des plots sur toute la largeur (losange plein, vagues, damier, hexagones) conviennent mieux que celles qui s'étrécissent.

### 6.2 bis Mélodies **[décision, v0.6]**

Les plots jouent une mélodie : **chaque choc de bille joue la note suivante**, en boucle, et le rythme vient des billes. **La mélodie change à chaque niveau** (la position dans la mélodie repart du début) ; le thème change tous les 5 niveaux. Les morceaux vont du plus simple au plus ambitieux, jusqu'à la symphonie. Seules des œuvres du **domaine public** sont retenues, jouées par synthèse (aucun enregistrement). Chaque morceau est réduit à sa ligne mélodique principale (une trentaine de notes avant de boucler) et transposé si besoin ; les droits de chaque œuvre sont à revérifier avant son intégration.

| Niveau | Thème | Mélodie |
|---|---|---|
| 1 | Papier | Frère Jacques |
| 2 | Papier | Au clair de la lune |
| 3 | Papier | Ah ! vous dirai-je, maman |
| 4 | Papier | Fais dodo, Colas mon petit frère |
| 5 | Papier | Sur le pont d'Avignon |
| 6 | Forêt | Une souris verte |
| 7 | Forêt | Promenons-nous dans les bois |
| 8 | Forêt | Il était un petit navire |
| 9 | Forêt | La Truite (Schubert) |
| 10 | Forêt | Au matin, *Peer Gynt* (Grieg) |
| 11 | Plage | Aloha ʻOe (Liliʻuokalani) |
| 12 | Plage | Santa Lucia |
| 13 | Plage | Sailor's Hornpipe |
| 14 | Plage | Barcarolle, *Les Contes d'Hoffmann* (Offenbach) |
| 15 | Plage | Le Beau Danube bleu (J. Strauss) |
| 16 | Montagne | Ranz des vaches (traditionnel suisse) |
| 17 | Montagne | Dans l'antre du roi de la montagne (Grieg) |
| 18 | Montagne | Largo, *Symphonie du Nouveau Monde* (Dvořák) |
| 19 | Montagne | Symphonie n° 5, thème d'ouverture (Beethoven) |
| 20 | Montagne | À choisir (l'Ode à la joie est passée au niveau 7) |
| 21 | Aube | Le Printemps, *Les Quatre Saisons* (Vivaldi) |
| 22 | Aube | Air sur la corde de sol (Bach) |
| 23 | Aube | À choisir (le Canon de Pachelbel est passé au niveau 9) |
| 24 | Aube | Le Lac des cygnes, thème (Tchaïkovski) |
| 25 | Aube | Le Danube… reprise symphonique : Symphonie n° 40 (Mozart) |
| 26 | Désert | Dans les steppes de l'Asie centrale (Borodine) |
| 27 | Désert | Danse arabe, *Casse-noisette* (Tchaïkovski) |
| 28 | Désert | Shéhérazade, thème (Rimski-Korsakov) |
| 29 | Désert | Marche triomphale, *Aïda* (Verdi) |
| 30 | Désert | Boléro (Ravel) : aboutissement, au niveau de la Renaissance |

Au-delà du niveau 30 (thèmes Océan, Nuit étoilée, Neige, Jazz, Beatbox, Cosmos) : suite de grandes pages du domaine public (Clair de lune de Debussy, Gymnopédie n° 1 de Satie, Casse-noisette, La Chevauchée des Walkyries, Rhapsodie hongroise n° 2, Les Planètes de Holst, etc.), à fixer plus tard. Le niveau 25 sera revu : une œuvre moins redondante pourra le remplacer.

**Réserve** (à replacer plus tard) : Une souris verte, Promenons-nous dans les bois, Il était un petit navire, La Truite (Schubert), Fais dodo, Sur le pont d'Avignon. Il faudra environ autant de morceaux en plus pour éviter les redites.

**Couches d'orchestre** (idée à valider) : au fil des niveaux d'un même thème, des instruments s'ajoutent (basse, accords, percussions douces), pour que le jeu sonne de plus en plus comme un orchestre.

### 6.3 Son
- Chaque contact bille/plot joue une note. Chaque thème a sa **gamme** et son **instrument**, choisis pour que le résultat reste mélodieux quoi qu'il arrive.
- La note d'un plot dépend de sa position dans la grille, de sorte que la grille forme un "clavier".
- Chaque case atteinte joue une note de cloche douce dont la **hauteur est proportionnelle à son montant** (de Do5 à Sol5, adoucie après les premiers essais : les premières cloches, une octave plus haut, étaient trop aiguës).
- Le style musical change avec le thème. Le thème **Beatbox** remplace les notes par des sons de percussions vocales.

### 6.4 Retours visuels
Les seuls retours animés :
- le plot **grossit puis reprend sa taille** au contact d'une bille (aucun effet sur la trajectoire) ;
- la case **vibre** quand une bille y atterrit.

Style minimaliste, doux et non agressif, avec **mode sombre et mode clair**.

### 6.5 Vibrations
- Une **courte vibration** à chaque contact bille/plot.
- Une vibration **plus longue**, proportionnelle au gain, quand une bille atterrit dans une case.
- **[décision]** Pour que le téléphone ne vibre pas en continu quand beaucoup de billes sont en jeu :
  - la vibration d'un plot dure environ 10 ms, et deux vibrations de plot sont espacées d'au moins 50 ms ;
  - la vibration d'une case dure de 60 ms (gain le plus faible) à 400 ms (gain le plus élevé), à une intensité de 170 à 255 sur 255, et prend le dessus sur celles des plots : pendant une secousse de case, les tics de plot sont suspendus pour ne pas la couper *(renforcé après les premiers essais sur téléphone)*.
- Désactivables dans les paramètres.

## 7. Billes spéciales **[décision]**

Chaque bille spéciale s'achète à l'unité (consommable, comme la blanche), avec un prix supérieur à celui de la blanche. Elle débloque aussi une amélioration permanente achetable avec des Billets (par exemple +10 % à son effet par niveau d'amélioration, plafonné).

| Bille | Capacité | Intérêt | Débloquée au niveau | Prix (× la blanche) |
|---|---|---|---|---|
| **Blanche** | aucune | la base, la moins chère | 1 | ×1 |
| **Dorée** | gain de la case ×2 | simple et gratifiant | 3 | ×3 |
| **Plume** | très légère, flotte et touche beaucoup de plots | génère de longues mélodies, plus d'expérience | 6 | ×2 |
| **Acier** | plus lourde, tombe plus vite et pousse les autres billes | joue avec la physique | 9 | ×3 |
| **Caoutchouc** | rebonds très vifs | trajectoires imprévisibles | 12 | ×2 |
| **Jumelle** | se divise en deux billes au premier plot touché | double la mélodie et le gain potentiel | 15 | ×5 |
| **Aimant** | légèrement attirée vers le centre | plus de chances d'atteindre les cases rentables | 18 | ×4 |
| **Arc-en-ciel** | gain qui augmente avec le nombre de plots touchés | récompense les longs trajets | 22 | ×6 |

Les billes spéciales sont débloquées une par une, environ tous les 3 niveaux, pour introduire la variété sans surcharger. Le prix de chaque type monte de façon progressive, comme celui de la blanche.

## 8. Automate

- **[décision]** Débloqué au **niveau 2**, achetable une seule fois, à un prix accessible après quelques minutes de jeu.
- Délai de départ : 10 s. Améliorations successives : 8 s, 6 s, 4 s, 3 s, 2 s, 1,5 s, 1 s, avec un prix croissant.
- **[décision]** Il puise dans le **stock** du joueur, comme un lâcher manuel. Le joueur choisit le type de bille qu'il utilise.
- **[décision]** Option **"Réapprovisionnement automatique"** (activée par défaut, désactivable) : quand le stock du type choisi est vide, l'automate achète lui-même une bille de ce type si le solde le permet. Sans cela, l'automate s'arrêterait dès que le stock serait vide, ce qui irait contre l'esprit détente.
- L'automate lâche ses billes **près du centre**, avec un écart aléatoire d'environ ±1,5 unité **[décision, étape 1]** : une position totalement aléatoire enverrait trop de billes dans les cases de bord.

## 9. Prestige **[décision]**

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

### 10.1 Statistiques **[décision]**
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

## 12. Décisions prises par défaut (v0.3)

Ces six points étaient ouverts dans la v0.2. Ils sont tranchés pour pouvoir avancer, et pourront être révisés après les premiers essais en jeu.

1. **Automate et stock** (§8) : il puise dans le stock et peut réapprovisionner automatiquement, option désactivable.
2. **Catalogue des billes spéciales** (§7) : 8 billes, débloquées de façon progressive entre les niveaux 1 et 22.
3. **Thèmes** (§6.2) : 12 thèmes, un changement tous les 5 niveaux, puis un nouveau cycle avec variantes.
4. **Prestige** (§9) : *Renaissance*, optionnelle, à partir du niveau 30, +20 % de Billets par rang.
5. **Statistiques** (§10.1) : liste retenue telle quelle.
6. **Vibrations** (§6.5) : 10 ms par plot (espacées de 50 ms au moins), 30 à 200 ms par case selon le gain.

## 12 bis. Identité visuelle

- **Nom** : **MéloBilles**.
- **Logo** : plots en forme de notes de musique, disposés en triangle, avec une bille blanche qui tombe au milieu. Fichiers dans `logo/` (versions sombre et claire, esquisses écartées dans `logo/esquisses/`).
- **Palette** de départ : bleu nuit `#1c2541`, bleu lavande `#8da2d8`, blanc cassé `#f4efe6`, or doux `#ffd98a`.

## 13. Hors périmètre (pour l'instant)

Publicités, achats intégrés, comptes en ligne, classements, mode photo ou capture, gains hors ligne, défis ou objectifs.
