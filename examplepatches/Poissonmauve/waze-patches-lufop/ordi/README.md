# Tout mettre à jour, en un clic et sans Claude

## Sur l'ordinateur (Mac)

`update.py`, posé sur le Bureau sous le nom `Tout mettre à jour.command`. Brancher le téléphone, le déverrouiller, double-cliquer.

Il prend les dernières versions publiées ici, prépare Waze et Google Maps avec les mêmes patchs et la même clé que Morphe Manager,
les installe par-dessus (les données restent) et importe dans les deux applis le zip Lufop aux données les plus récentes, pris dans *Téléchargements* ou dans
le dossier *Download* du téléphone. Il
ne désinstalle jamais rien. Chaque appli déjà à jour est sautée.

**Une seule fois :** dans Morphe Manager, Paramètres → Clé de signature → **Exporter**, dans le dossier *Download* du téléphone. Le
script la range dans `~/Library/Application Support/Patchs`, lisible par toi seul. Sans la même clé, Android refuse la mise à jour.
**Ne donne cette clé à personne et ne la mets jamais dans ce dépôt.** Supprime ensuite la copie du téléphone. Pour d'autres patchs
que ceux conseillés : exporter aussi Paramètres → Sélections de patchs.

Il faut `adb`, Python 3 et Homebrew (le script installe lui-même `morphe`).

**Ce qui reste à la main**, parce que ces sites demandent une vérification humaine : télécharger le zip Lufop, et le fichier
d'origine de Waze ou Maps quand une version en demande un nouveau. Le script ouvre la bonne page et le dit.

Morphe Manager ne sait pas ce que l'ordinateur a installé : il peut encore proposer la même mise à jour. Et si tu
installes une autre version par Morphe, l'ordinateur ne le voit pas : il compare avec ce qu'il a installé lui-même.

## Sur le téléphone

1. Une seule fois, dans Morphe Manager : Paramètres → Patcheur → **Autoriser les déclencheurs externes**.
2. Ensuite, dans Waze (Forsigh Patches → Alerts) ou dans Maps : ligne **Mise à jour**. Morphe s'ouvre avec la liste des applis en
   retard : **Commencer**, avec « Installer une fois terminé » coché.

Sans passer par une appli : appui long sur l'icône de Morphe → « Re-patcher les applications obsolètes », à glisser sur l'écran d'accueil.

Lufop : même page, ligne **Lufop** → **Mettre à jour**. Le site s'ouvre dans l'appli ; après sa vérification éventuelle, les zones
s'importent toutes seules. Le fichier gratuit change environ une fois par mois ; les plus récents sont réservés à ses membres VIP.

---

*In English: `update.py` updates Waze, Google Maps and Lufop on the phone plugged into a Mac, with Morphe Manager's own exported key,
over the installed apps. The key stays on the Mac. Tests: `python3 -m unittest discover ordi/test`.*
