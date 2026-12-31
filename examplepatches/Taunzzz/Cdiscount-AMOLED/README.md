# Cdiscount AMOLED

Deux patchs indépendants pour Cdiscount sur Android, à utiliser avec Morphe Manager.

- **Cdiscount AMOLED** : fond noir, contraste amélioré, couleurs de marque préservées, photos arrondies. Panier et espace client inclus ; connexion et paiement exclus.
- **Scroll to top** : bouton flottant pour revenir en haut des pages longues, avec ou sans AMOLED.

Les deux patchs utilisent la WebView de secours intégrée à Cdiscount et conservent la navigation Retour Android. Aucun APK modifié n'est distribué. Le code du patch n'ajoute ni télémétrie ni collecte de saisies.

## Aperçu / Preview

| Original | AMOLED |
| --- | --- |
| <img src="docs/screenshots/original.webp" alt="Cdiscount original" width="300"> | <img src="docs/screenshots/amoled.webp" alt="Cdiscount AMOLED" width="300"> |

## Installation / Installation

Version cible : **4.40.0-twa (build 1176)**. Les autres versions ne sont pas validées.

Ajoutez ce dépôt dans Morphe Manager, choisissez Cdiscount, puis sélectionnez les patchs souhaités.

<a href="https://morphe.software/add-source?github=Taunzzz/Cdiscount-AMOLED">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

English: AMOLED darkens browsing, cart and account while preserving brand colors and excluding login/payment. Scroll to top is independently selectable. This is an unofficial community project, not affiliated with Cdiscount.

## Patches

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/Taunzzz/Cdiscount-AMOLED/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Cdiscount**](PATCHES.md#cdiscount-cdiscountmobile) | 2 | `4.40.0-twa` | [`cdiscount.mobile`](https://play.google.com/store/apps/details?id=cdiscount.mobile) |
<!-- PATCHES_END -->

## Build

Run `./gradlew buildAndroid`. The MPP bundle is generated in `patches/build/libs/`.

## License

[GNU General Public License v3.0](LICENSE). Built using the [Morphe Patches template](https://github.com/MorpheApp/morphe-patches-template).
