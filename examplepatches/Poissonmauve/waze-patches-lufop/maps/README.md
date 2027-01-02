# Google Maps : les mêmes radars que dans notre Waze

*(English below.)* **Essayé sur un émulateur Android 15, pas encore sur un téléphone.** Si Maps est en arrière-plan, les bips sonnent et une notification montre le radar : Android empêche Maps de s'ouvrir seul.

Les [patchs Google Maps de v1rtu0s](https://github.com/v1rtu0s/morphe-googlemaps-blitzer) apportent Blitzer.de en direct sur la
carte et en navigation. Ce dossier y ajoute ce que notre Waze a en plus :

- **Radarbot** : radars fixes et emplacements habituels des mobiles, chargés tout seuls pour le pays où tu es ;
- **Lufop** : à partir du même fichier zip que pour Waze ;
- **une alerte pour la moto** : grande carte lisible d'un coup d'œil et cadre autour de l'écran, ambre sous la limite, rouge
  au-dessus ; trois bips aigus à l'approche et de nouveau à 500 m, le radar annoncé à voix haute avec sa distance et sa limite,
  une vibration ; puis, au-dessus de la limite, un bip toutes les 3 secondes, toutes les 2 à partir de 500 m, chaque seconde à
  partir de 200 m, jusqu'à ce qu'on ralentisse ou qu'il soit passé. La carte prévient si le volume est coupé ou faible ;
- pas d'alerte pour un radar connu pour surveiller l'autre sens.

## Installer

1. Morphe Manager → Sources → **+** → Remote, et coller :
   `https://raw.githubusercontent.com/Poissonmauve/waze-patches-lufop/main/maps/patches-bundle.json`
2. Patcher Google Maps, version **26.44.06.1006895251**, celle qui est marquée « universal, Android 12L+ ». Elle s'installe à côté
   du Google Maps d'origine.
3. Dans l'appli : photo de profil → **Waze & external data source** → activer **Enable live speed traps**. Plus bas, sous *Data
   sources* : une ligne **Radarbot** et une ligne **Lufop** (la toucher, puis **Mettre à jour**) ; une ligne **Mise à jour** ouvre Morphe.
4. Pour être averti sans itinéraire, activer aussi le mode **Watcher** : le bouton radar sur la carte. Accepter les notifications.

Avertir des contrôles de vitesse est interdit dans certains pays, dont la Suisse, la France et l'Allemagne : voir
[Avant de rouler](../README.fr.md#avant-de-rouler). `lufop/exceptions.txt` met Blitzer.de en pause ici comme dans Waze.

## In English

v1rtu0s' Google Maps patches (live Blitzer.de), plus Radarbot, Lufop and the alerts of our Waze. Tried on an Android 15 emulator, not on a phone yet. With Maps in the background, the beeps play and a notification shows the camera: Android keeps Maps from opening by itself. Add the
address above to Morphe Manager as a remote source, patch Google Maps 26.44.06.1006895251, then switch on *Enable live speed traps*
in the app's *Waze & external data source* page.

## Upkeep

| File | What it does |
|---|---|
| `apply.py` | the lines of v1rtu0s' code we change, each with its reason; adds the files below |
| `MoreCameras.java` | Radarbot and Lufop: loading, merging, settings rows |
| `OverLimit.java` | when it beeps |
| `Loud.java` | the beeps themselves, the voice, the vibration |
| `BigAlert.java` | the large card and the frame round the screen |
| `AlertCard.java` | the alert notification: its permission, and its distance kept up to date |
| `test/MoreCamerasTest.java` | drives v1rtu0s' real code past every kind of camera, with and without a route, and counts the beeps |

[The workflow](../.github/workflows/maps.yml) follows v1rtu0s every 6 hours. When a line no longer fits, `apply.py` names it.
Start commit messages with `maps:`, not `feat:` or `fix:`, which go into Waze's changelog.
GPLv3; the country outlines and Radarbot's format come from [Forsigh](https://github.com/Forsigh/waze-patches).
