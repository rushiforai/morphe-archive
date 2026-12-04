# 🧩 Axandel Patches

Patches [Morphe](https://morphe.software) pour deux applications :

- **Amazon Shopping** : un thème sombre **AMOLED (noir pur)** qui fonctionne vraiment (aussi Amazon India et Amazon Business, expérimental) ;
- **Discord** : les GIFs du sélecteur ne se lancent plus tous en même temps, pour un défilement plus fluide et moins de batterie consommée. Compatible avec les patches Venus.

### Ajouter ces patches à Morphe

Ajoute l'URL de ce dépôt comme source dans Morphe Manager : `https://github.com/Axandel/axandel-patches`

<a href="https://morphe.software/add-source?github=Axandel/axandel-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Liste des patches

<!-- PATCHES_START EXPANDED -->
> **[v1.2.2](https://github.com/Axandel/axandel-patches/releases/tag/v1.2.2)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **4 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Amazon Business**](PATCHES.md#amazon-business-comamazonmshopandroidbusinessshopping) | 1 | — | [`com.amazon.mShop.android.business.shopping`](https://play.google.com/store/apps/details?id=com.amazon.mShop.android.business.shopping) |
| 2 | [**Amazon India**](PATCHES.md#amazon-india-inamazonmshopandroidshopping) | 1 | `32.19.0.300` | [`in.amazon.mShop.android.shopping`](https://play.google.com/store/apps/details?id=in.amazon.mShop.android.shopping) |
| 3 | [**Amazon Shopping**](PATCHES.md#amazon-shopping-comamazonmshopandroidshopping) | 1 | `32.19.0.100` | [`com.amazon.mShop.android.shopping`](https://play.google.com/store/apps/details?id=com.amazon.mShop.android.shopping) |
| 4 | [**Discord**](PATCHES.md#discord-comdiscord) | 1 | `351.11 - Stable` | [`com.discord`](https://play.google.com/store/apps/details?id=com.discord) |
<!-- PATCHES_END -->

## 🛒 Amazon Shopping : thème AMOLED

### ⚙️ Options du patch

| Option | Valeurs | Par défaut |
|---|---|---|
| **When to use the dark theme** | `Always on` (toujours sombre, même si le téléphone est en mode clair) · `Follow the system theme` (suit le thème d'Android) | Always on |
| **Black native screens** | Repeint aussi en noir les écrans qui ne sont pas des pages web (menus, barres, réglages) | Activé |
| **Diagnostic mode** | Pour le dépannage seulement : écrit dans le journal Android (tag `AmazonAmoledDiag`) comment chaque écran est construit, et permet d'inspecter les pages web de l'app depuis un ordinateur (`chrome://inspect`) | Désactivé |

> ⚠️ N'active pas en même temps le patch **Dark mode** d'une autre source (celui de Doom, par exemple) : les deux se marcheraient dessus.

### 🔍 Pourquoi les autres patches « Dark mode » ne marchent pas bien

L'app Amazon est surtout une coquille native autour de **WebViews** : fiches produit, résultats de recherche, panier et compte sont des pages web.

Les patches existants comptent principalement sur le *Force Dark* d'Android (`android:forceDarkAllowed`) et sur l'assombrissement automatique de Chromium. Ces mécanismes présentent quatre défauts :

- ils ne s'activent que si le téléphone est déjà en mode sombre, donc l'option « toujours activé » ne fait presque rien ;
- l'assombrissement de Chromium est désactivé par les pages qui déclarent un schéma de couleurs clair, et il ne produit jamais du noir pur (au mieux du gris très foncé) ;
- le *Force Dark* d'Android inverse aussi les images claires, ce qui peut faire apparaître les photos produits sur fond blanc en négatif ;
- le CSS n'est injecté qu'à la fin du chargement de la page, d'où des flashs blancs.

### 🧠 Comment ce patch fonctionne

Seuls les **fonds** passent au noir. Le texte et les icônes sombres sont éclaircis pour rester lisibles. Les **photos ne sont jamais modifiées** : ni assombries, ni recolorées.

**Pages web** (le cœur de l'app)

- Une feuille de style est injectée **dès le début du chargement** de chaque page, par un script « document-start » de WebView quand il est disponible, puis à chaque étape du chargement par sécurité. Il n'y a pas de flash blanc et le fond du WebView est noir pendant le chargement.
- Toute la page passe par une **inversion de luminosité** faite avec un filtre SVG : `x − min(r,g,b) + 1 − max(r,g,b)`. Le blanc devient **noir pur** (#000000), le texte sombre devient clair, et la teinte est conservée (les liens restent bleu-vert, les prix restent rouges).
- Les photos, vidéos, bannières, boutons jaunes et orange « Ajouter au panier » / « Acheter maintenant » et les badges repassent une seconde fois dans le même filtre. Comme ce filtre redonne exactement l'original quand on l'applique deux fois, **ils s'affichent exactement comme Amazon les envoie** (testé au pixel près). Le fondu des photos dans leur vignette grise (`mix-blend-mode: multiply`) est désactivé, car sur une vignette noire il éclaircirait leurs ombres.
- Les images sont reconnues aussi quand elles arrivent en différé : une image chargée d'abord en vignette minuscule (chargement paresseux) puis remplacée par la vraie photo est réexaminée à chaque changement. Leur taille est lue dans la mise en page, pas à l'écran, pour qu'une animation d'apparition (carte qui grandit) ne les fasse pas passer pour des icônes. Les bannières dessinées en image de fond CSS sont repérées et gardent leurs couleurs, texte compris ; une carte qui contient beaucoup de texte (titre, prix) reste traitée comme un élément d'interface.
- Les composants web (*Shadow DOM*, ouverts ou fermés) reçoivent les mêmes règles et leur propre copie du filtre, car un filtre défini dans la page n'est pas visible depuis l'intérieur d'un composant.
- Pour chaque photo, bannière et bouton conservé, le script compte les inversions réellement appliquées au-dessus de lui (les siennes, celles de la page, à travers les composants) et corrige si le total est impair. Une photo dans un composant dont l'hôte est lui-même une bannière ressortait inversée, par exemple. La correction passe par le style propre de l'élément avec `!important`, qu'aucune règle de la page ne peut écraser, et elle est revérifiée plusieurs fois après le chargement (Amazon charge certains styles tard).
- Les blocs qu'Amazon marque lui-même pour garder leur apparence d'origine en mode sombre (`aok-sf-theme-mode-reset` : cartes de l'accueil avec vignettes produits) sont affichés tels quels, comme des bannières.
- Les pages intégrées (*iframes*) sont dessinées à l'intérieur de la page inversée, donc inversées avec elle. Le script y tourne aussi : il demande à la page autour s'il est inversé et, si oui, y remet les photos et boutons d'origine, sans filtre à lui. Une page intégrée déjà sombre est affichée telle quelle.
- Le script est enregistré dès la création de chaque WebView : Amazon charge certaines pages (l'accueil) avant même que le WebView soit affiché.
- Les petites icônes restent inversées, ce qui rend les icônes sombres claires. Les pages déjà sombres sont détectées et simplement passées sur fond noir.
- Le fond de la page est rendu transparent : tout ce que le filtre ne dessine pas laisse voir le fond noir du WebView, jamais du blanc. Le filtre reste exact sur les pixels semi-transparents (bords du texte, ombres).
- Si le WebView est plus haut que l'écran (page web insérée dans une liste native), un seul filtre sur toute la page dépasserait la taille maximale d'une texture GPU et le bas ne serait plus dessiné. Le filtre est alors appliqué bloc par bloc.
- L'assombrissement propre à Chromium est désactivé sur ces WebViews pour ne pas tout ré-éclaircir.
- La feuille de style est « constructible », ce qui fait que les règles CSP des pages ne la bloquent pas.

**Écrans natifs**

- Sur Android 12 et plus, l'app (et elle seule) est passée en **mode nuit** avec `UiModeManager.setApplicationNightMode`. Sur Android 10 et 11, chaque activité est marquée en mode nuit.
- Au démarrage, Amazon force le mode clair d'AppCompat (`AppCompatDelegate.setDefaultNightMode`, appelé par `NightModeInitTask` et par son propre mode sombre expérimental quand il est désactivé). Le patch intercepte cet appel et demande le mode nuit à la place (ou « suivre le système » dans ce mode-là).
- `android:forceDarkAllowed` est activé dans les thèmes, ce qui permet à Android d'assombrir ce que le patch ne repeint pas lui-même (vues dessinées à la main, écrans Jetpack Compose). Le patch ne compte pas dessus : tout ce qu'il sait repeindre, il le repeint lui-même.
- Les écrans **React Native** d'Amazon (menu, onglet « Moi », bien d'autres) ont des fonds qui ignorent les filtres de couleur : leur couleur est changée directement (`getColor`/`setColor`). Leurs couleurs de fond et de bordure sont traduites au moment même où React Native les pose (`CSSBackgroundDrawable.setColor` et `setBorderColor`), y compris lors d'un appui ou d'une sélection. Leurs couleurs de texte sont posées *dans* le texte (des *spans*) : elles sont éclaircies aussi. Les icônes SVG (`react-native-svg`) sombres sur fond sombre sont éclaircies d'un bloc. Les dégradés plein écran (`react-native-linear-gradient`, fond du menu) et la teinte des icônes (`tintColor`, chevrons) sont traduits de la même façon.
- Après chaque mise en page et chaque défilement, et au plus toutes les 150 ms quand des images sont dessinées sans mise en page (React Native ajoute des vues et change des couleurs sans en déclencher), l'arbre des vues est parcouru :
  - les fonds clairs deviennent noirs (le jaune et l'orange des boutons Amazon sont conservés) ;
  - le texte sombre posé sur un fond sombre devient clair, en gardant les différences d'état (onglet sélectionné, case cochée…) ;
  - les icônes sombres et monochromes deviennent claires, les photos ne sont jamais touchées : aucune image n'est confiée au *Force Dark*, qui les passerait en négatif ;
  - les surfaces colorées conservées (boutons jaunes) et les fonds-images (bannières) sont soustraits au *Force Dark*, pour ne pas virer au brun ou au négatif ;
  - la barre d'état et la barre de navigation passent au noir avec des icônes claires.

**Accroches dans l'app** (génériques, sans dépendre des noms internes d'une version précise d'Amazon)

- le début de `Application.onCreate()` (classe lue dans le manifeste) ;
- `onPageStarted`, `onPageCommitVisible` et `onPageFinished` de **toutes** les sous-classes de `WebViewClient` (les méthodes manquantes sont ajoutées) ;
- `onAttachedToWindow()` de toutes les sous-classes de `WebView`.

Toutes les injections ont lieu en tout début de méthode et ne lisent que des registres de paramètres. Elles ne peuvent donc pas écraser une variable de l'app. Le code de l'extension ne lève jamais d'exception vers l'app.

## 💬 Discord : GIFs en pause dans le sélecteur

Le patch **Pause GIFs in the GIF picker** fige les GIFs affichés en grille : résultats de recherche, catégories et favoris du sélecteur de GIFs. Ils ne s'animent plus tous en même temps. Pour voir un GIF bouger, fais un **appui long** dessus : l'aperçu qui s'ouvre est animé. Un simple toucher envoie le GIF, comme d'habitude.

| Option | Valeurs | Par défaut |
|---|---|---|
| **Animate the long-press preview** | Activé : un GIF affiché seul (l'aperçu de l'appui long) reste animé · Désactivé : tous les GIFs restent figés | Activé |

Version visée : **Discord 351.11 - Stable** (fichier APKM d'APKMirror), la même que les patches Venus.

### 🧠 Comment il fonctionne

- Les vignettes du sélecteur sont dessinées par la vue native d'images de Discord (`FastImage`), qui sait déjà mettre une animation en pause. Le code JavaScript du sélecteur ne s'en sert simplement pas.
- Le patch s'accroche à deux méthodes natives de `FastImageViewManager` : `setSource`, pour savoir quel média la vue affiche, et `onAfterUpdateTransaction`, appelée après chaque mise à jour des propriétés. Une image entourée d'autres images du même type (une grille) est mise en pause et garde sa première image affichée. Une image seule n'est pas touchée.
- Les ressources de Discord (emoji, stickers, avatars, badges, icônes de serveur) ne sont jamais concernées : Discord a déjà ses propres réglages pour leur animation.
- **Compatible avec Venus :** le patch ne modifie pas le bundle JavaScript de Discord (que Venus vérifie avant de s'appliquer) et ne touche à aucune classe utilisée par Venus.
- **Pas d'interrupteur dans les réglages de Discord :** ces écrans sont en JavaScript. Pour ajouter un interrupteur, il faudrait injecter du code dans le bundle, comme le fait Venus, ce qui empêcherait Venus de s'appliquer. Le réglage se fait donc dans Morphe, au moment du patch.

### ⚠️ Limites

- **Non testé sur un appareil réel** pour l'instant. Les deux méthodes visées ont été vérifiées dans l'APK 351.11, et l'extension compile contre l'API Android.
- **Effet de bord :** les GIFs des autres grilles de médias (par exemple l'onglet Médias d'un salon) sont figés aussi. Un GIF ouvert seul s'anime normalement.
- Pour diagnostiquer un problème, filtre logcat sur le tag `GifGridPause`. Le code est dans `extensions/discord/…/GifGridPause.java`.

## 📁 Structure du dépôt

Les patches Amazon et Discord sont séparés, jusque dans leurs extensions (un fichier `.mpe` chacun) :

```
patches/src/main/kotlin/app/axandel/patches/
├── amazon/                 Thème AMOLED d'Amazon Shopping
│   ├── AmoledThemePatch.kt     le patch et ses options
│   ├── AmazonResources.kt      manifeste et android:forceDarkAllowed
│   └── AmazonCompatibility.kt  apps et versions visées
├── discord/                GIFs en pause dans le sélecteur de Discord
│   ├── PauseGifPickerPatch.kt  le patch et son option
│   └── DiscordCompatibility.kt app et version visées
└── shared/                 Petits outils de bytecode communs aux deux
    └── BytecodeHelpers.kt

extensions/
├── amazon/                 Code ajouté à Amazon (extensions/amazon.mpe)
│   └── src/main/
│       ├── java/app/axandel/extension/amazon/  AmoledTheme, WebDarkener, NativeDarkener, Colors, WebAssets
│       └── js/amoled-dark.js                   script des pages web (source lisible)
└── discord/                Code ajouté à Discord (extensions/discord.mpe)
    └── src/main/java/app/axandel/extension/discord/  GifGridPause
```

## 🚀 Publier une nouvelle version

Le dépôt publie tout seul : chaque commit sur `main` dont le message commence par `feat:` (nouvelle fonction) ou `fix:` (correction) déclenche le workflow **Release** (onglet *Actions*). Il compile les patches, publie une release avec le fichier `patches-x.y.z.mpp` et met à jour la liste des patches de ce README. Morphe Manager propose ensuite la mise à jour.

### Compiler en local (optionnel)

```bash
./gradlew buildAndroid
```

Il faut un JDK 21 et un jeton GitHub (*classic*, droit `read:packages`) dans `~/.gradle/gradle.properties` (`gpr.user=<pseudo>` et `gpr.key=<jeton>`), car le plugin Gradle de Morphe est hébergé sur GitHub Packages. Le fichier produit est `patches/build/libs/patches-*.mpp`, à utiliser par exemple avec [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop).

## 🛠️ Modifier le thème Amazon

- Le script des pages web est lisible dans `extensions/amazon/src/main/js/amoled-dark.js`. Après une modification, régénère la version embarquée avec `python3 scripts/embed_js.py`.
- La liste `KEEP` du script contient les éléments qui gardent leurs couleurs d'origine (classes CSS d'Amazon). Ajoute-y un sélecteur si un élément coloré ressort mal.
- Les écrans natifs sont gérés dans `extensions/amazon/…/NativeDarkener.java`, les règles de couleur dans `Colors.java`.

## ⚠️ Limites connues du thème Amazon

- **Non testé sur un appareil réel** pour l'instant. Le script web a été testé dans Chrome (même moteur que WebView), l'extension compile contre l'API Android 34 et les accroches suivent l'API de Morphe Patcher 2.5.
- Les écrans en **Jetpack Compose** et les **boîtes de dialogue** sont assombris par Android : ils seront gris très foncé plutôt que noir pur.
- Les photos produits gardent leur **fond blanc** : c'est l'image elle-même, et le patch n'y touche volontairement pas.
- Au tout premier lancement après le patch, l'écran peut clignoter une fois, le temps qu'Android applique le mode nuit à l'app.
- Si le **thème sombre étendu** d'Android 16 (« rendre plus d'apps sombres ») est activé, il peut se superposer au patch. Désactive-le si les pages repassent en clair.
- Pour diagnostiquer un problème, filtre logcat sur le tag `AmazonAmoled`. Le journal de patch de Morphe indique aussi combien d'accroches ont été posées (`AMOLED dark theme: N WebViewClient callback(s)…`).

## 📜 Licence

Projet basé sur le [template de patches Morphe](https://github.com/MorpheApp/morphe-patches-template), sous licence [GNU General Public License v3.0](LICENSE). Ce projet n'est affilié ni à Amazon, ni à Discord, ni au projet Morphe.
