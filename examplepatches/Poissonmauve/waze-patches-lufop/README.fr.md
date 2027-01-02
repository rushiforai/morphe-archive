# Forsigh + Lufop + Blitzer.de : tous les radars dans Waze

**[English](README.md)** · [Changements](CHANGELOG.md) · [Signaler un problème](../../issues/new/choose)

Les [patchs Waze de Forsigh](https://github.com/Forsigh/waze-patches), avec deux sources de radars en plus, sur la carte de
Waze et avec les mêmes alertes :

| Source | Ce qu'elle apporte | En direct ? |
|---|---|---|
| **Waze** | les signalements de ses conducteurs, inchangés | oui |
| **Blitzer.de** | les radars mobiles signalés en ce moment, actualisés toutes les 4 minutes sur la route | oui |
| **Radarbot** (par Forsigh) | radars fixes et emplacements habituels des mobiles, listes mises à jour presque chaque jour | non |
| **Lufop** | zones de danger, à partir d'un fichier à importer | non |

Un seul radar par endroit : ceux de Radarbot ne sont jamais modifiés, un radar en direct passe devant une zone Lufop.

**Les alertes sont les mêmes pour toutes les sources et tous les types de radars :** un bip et une carte (type, limite,
distance, source) à l'approche. Au-dessus de la limite, un bip toutes les 3 secondes, toutes les 2 à partir de 500 m, chaque
seconde à partir de 200 m, jusqu'à ce qu'on ralentisse ou qu'il soit passé. Si la limite du radar n'est pas connue, c'est
celle de la route dans Waze qui compte.

## Installer

1. Dans [Morphe Manager](https://morphe.software), ajouter cette source :
   **[en un geste depuis le téléphone](https://morphe.software/add-source?github=Poissonmauve/waze-patches-lufop)**, ou
   Sources → **+** → Remote → `https://github.com/Poissonmauve/waze-patches-lufop`.
2. Si la source de Forsigh est déjà là, la désactiver pour Waze : celle-ci contient tous ses patchs.
3. Patcher Waze (version conseillée par Morphe) avec au moins **Speed cameras**, **Lufop danger zones** et **Driving
   assistant** (c'est lui qui connaît la limite de la route).
4. Dans Waze : Réglages → **Forsigh Patches** → **Alerts**. Activer **Speed cameras** : l'option est coupée au départ, et sans
   elle aucune source ne marche. Trois lignes, Radarbot, Lufop et Blitzer.de, disent combien de
   radars chacune a et de quand ils datent. Toucher **Lufop**, puis **Mettre à jour** : son site
   s'ouvre dans Waze et, après sa vérification éventuelle, les zones s'importent toutes seules.

Une quatrième ligne, **Mise à jour / Update**, dit si la version est la dernière, et la toucher ouvre dans Morphe la liste des
applis à mettre à jour (une seule fois, dans Morphe : Paramètres → Patcheur → **Autoriser les déclencheurs externes**). Morphe Manager prévient aussi des mises à jour. L'option « Pre-release » de la source donne tout de suite la dernière version de
Forsigh ; sans elle, une version arrive après trois jours sans histoire.

## Avant de rouler

**Avertir un conducteur des contrôles de vitesse est interdit dans certains pays**, au moins la Suisse, le Liechtenstein,
l'Allemagne, la France, l'Irlande, Chypre, la Slovaquie et la Macédoine du Nord (vérifié en décembre 2026 ; les lois changent).
Pour mettre Blitzer.de en pause dans un pays, écrire son code dans Waze : Forsigh Patches → Alerts → Blitzer.de (`CH DE FR`, ou
`ALL` pour tout couper). Les pays en pause dès le départ sont dans [`lufop/exceptions.txt`](lufop/exceptions.txt) ; **une liste
vide veut dire aucun**. Radarbot et Lufop ne sont pas filtrés par pays. Chacun répond de l'usage qu'il en fait.

Un radar peut manquer, avoir bougé ou être faux. C'est le panneau sur la route qui compte. Tout régler avant de partir.

## Tester sans rouler

Le téléphone reste sur la table, une fausse position lui fait parcourir un vrai trajet de dix minutes : un radar Radarbot sous la
limite, une zone Lufop trop vite puis plus lentement, un radar Blitzer.de **en direct** trop vite.

1. **Le circuit**, deux fichiers à télécharger sur le téléphone : [circuit.gpx](https://cdn.jsdelivr.net/gh/Poissonmauve/waze-patches-lufop@main/lufop/test/circuit/circuit.gpx) et
   [circuit-lufop.zip](https://github.com/Poissonmauve/waze-patches-lufop/raw/main/lufop/test/circuit/circuit-lufop.zip). Les radars en direct disparaissent vite : pour un circuit frais, Actions →
   [Test drive](../../actions/workflows/circuit.yml) → Run workflow, puis télécharger `circuit` au bas de la page (ou
   `python3 lufop/circuit.py` sur son ordinateur).
2. **L'application qui le rejoue :** [GPX Mock Location](https://f-droid.org/packages/su.mya.mocklock/) (libre), à choisir dans Options
   pour les développeurs → Application de position fictive.
3. **Dans Waze :** Forsigh Patches → mode fantôme activé, pour rester invisible des autres conducteurs. Alerts → Lufop : importer
   `circuit-lufop.zip`. Il remplace le vrai fichier, à réimporter ensuite.
4. Ouvrir `circuit.gpx` dans GPX Mock Location, **Start**, puis revenir aussitôt dans Waze. Suivre avec [circuit.md](lufop/test/circuit/circuit.md), qui dit quoi
   entendre et à quelle minute.

Si la flèche saute vers la vraie position, couper « Précision de la localisation » de Google le temps du test. À la fin, arrêter
l'application et remettre « Aucune » dans les options pour les développeurs : **ne jamais rouler avec une fausse position.** Sans
itinéraire, Forsigh ne regarde que droit devant : sur une route qui tourne, l'alerte arrive plus tard.

## Si quelque chose casse

| Quoi | Comment on le sait |
|---|---|
| Une source ne marche plus | sa ligne dans Forsigh Patches → Alerts le dit (⚠), et un ticket s'ouvre ici |
| Le code de Forsigh change, ou un test échoue | rien n'est publié, on garde la dernière bonne version, un ticket s'ouvre ici |
| Une mise à jour est mauvaise | en reprendre une plus ancienne dans [Releases](../../releases) : Morphe Manager → Sources → + → Local |

## Vie privée

Blitzer.de reçoit la zone autour de vous, arrondie à environ 5 km, jamais la position exacte, et rien du tout dans un pays en
pause. Le serveur de Radarbot voit seulement de quel pays on demande la liste. Ce projet n'a pas de serveur et ne collecte rien.

## Comment c'est fait

Toutes les 6 heures, une [action GitHub](.github/workflows/build.yml) prend Forsigh, applique [nos changements](lufop/apply.py),
compile, [roule vers chaque type de radar](lufop/test/Checks.java) de chaque source en comptant les bips, et ne publie que si tout
passe. [Une autre](.github/workflows/health.yml) vérifie que les vrais serveurs répondent toujours. Pour participer :
[CONTRIBUTING.md](CONTRIBUTING.md).

GPLv3, comme les projets d'origine ([crédits](CREDITS.md)). Sans lien avec Waze, Google, Radarbot, Lufop, Blitzer.de ou Morphe ;
leurs noms disent seulement avec quoi ceci fonctionne.
