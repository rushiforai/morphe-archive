# Wim Hof Method — notes d'analyse

Cible : `nl.deckeron.apps.innerfire`, versionName `80.1.37`, versionCode `12000534`
(minSdk 26, targetSdk 36). Écrit et validé contre l'APKS arm64 (base + `config.arm64_v8a` +
`config.en` + `config.xxhdpi`), base APK `sha256 2b430f1e…` (identique en 32 et 64 bits).

## Ce qu'est l'app

- **Flutter** (Flutter 3.41.8 / Dart 3.11.5), pas de logique métier en Java : tout est AOT
  dans `lib/arm64-v8a/libapp.so`.
- Java/smali = plugins et SDK uniquement (Firebase, Sentry, Facebook, Spotify, Apple Music,
  Play Billing, Health Connect, Tuya/ThingClips BLE, widgets, Wear OS).
- API `https://api.wimhofmethod.com` + CMS Strapi `prod-app-cms.wimhofmethod.com`.
- SQLite `databases/whm_db/db.db` (profil, outils, exercices, e-learning), Hive
  (`app_flutter/hydrated_box.hive`) et `shared_prefs/FlutterSharedPreferences.xml`.
- Protection **PairIP** (contrôle de licence Play) — Java pur, sans lib native.

## Patches dans ce dépôt

| Patch | Type | Effet |
|---|---|---|
| Remove PairIP license check | bytecode | `com.pairip.application.Application.attachBaseContext` ne fait plus que `super` : l'app re-signée ne se ferme plus |
| Disable Sentry | bytecode | `SentryAndroid.init(Context, ILogger, OptionsConfiguration)` neutralisé |
| Disable Facebook app events | bytecode | surcharges `AppEventsLogger.logEvent/logPurchase/logPushNotificationOpen` neutralisées |
| Disable tracking defaults | resource | GA et Crashlytics désactivés, events Facebook auto coupés, permission `AD_ID` retirée |
| Skip onboarding | bytecode + extension | écrit les drapeaux `flutter.*` d'onboarding avant Flutter (sécurité, Health Connect, notifications) |
| Make app debuggable (dev) | resource | `android:debuggable=true`, `default = false` |

## Patch de `libapp.so` (hors Morphe)

Deux décisions du snapshot Dart ne sont pas atteignables depuis le manifeste. Elles sont
patchées à l'octet dans `libapp.so` (offsets valables **uniquement pour 80.1.37**) :

| Adresse | Origine | Patch | Effet |
|---|---|---|---|
| `0xda0edc` | `stp fp, lr, [sp, #-0x10]!` | `mov x0, #0x20 ; ret` | `AccessService.hasAccess` renvoie toujours `true` → plus de cadenas sur les tools premium (Cold Exposure, respiration, méditations…) |
| `0x14719f4` | `tbz w0, #4, 0x1471b98` | `b 0x1471b98` | après login, saute le questionnaire « What brings you here? » |
| `0x1471bb8` | `tbz w5, #4, 0x1471d8c` | `b 0x1471d8c` | après login, va directement à `/home` même si l'e-mail n'est pas dans `isOnboardingShown` |

Justification : dans `ExerciseCard.build`, le cadenas est calculé à partir de
`AccessService.hasAccess(state, profile)` (appel à `0xda0edc`). C'est l'unique juge, utilisé
par 10 fichiers (outils, exercices, e-learning, challenges). Le serveur renvoie
`state.isPremium` et `locked`, mais le client décide seul de l'affichage.

Vérifié sur émulateur arm64 (API 37) avec un compte **gratuit** : les deux tools Cold
Exposure (Guided Cold Shower, Guided Ice Bath) s'ouvrent, le réglage durée/température/musique
fonctionne et le timer démarre (audio embarqué dans l'APK).

## Ce qui reste côté serveur

- Le contenu e-learning premium peut rester inaccessible si l'API ne sert pas les fichiers aux
  comptes gratuits. Le patch ne fait que retirer le cadenas côté client.
- Le paywall peut apparaître une fois après le premier login ; il ne bloque plus les tools.

## Installation

```bash
# APKS (splits) — remplacer les 4 fichiers
adb install-multiple -r base.apk config.arm64_v8a.apk config.en.apk config.xxhdpi.apk

# ou APK fusionné unique
adb install -r WimHofMethod-80.1.37-mod.apk
```

Sur téléphone : installer l'APK fusionné avec un gestionnaire de splits (SAI) ou via ADB.
L'app originale doit être désinstallée (signature différente) — le compte est côté serveur,
la progression revient après login.

## Build

```bash
tools/whm-build.sh ~/Downloads/wimhof_arm64
# → out/WimHofMethod-80.1.37-mod.apk
```

Le script vérifie les octets d'origine de `libapp.so` avant de patcher : une autre version
échoue bruyamment au lieu de produire un APK silencieusement faux.

## Pièges rencontrés

- `config.armeabi_v7a` seul → `INSTALL_FAILED_NO_MATCHING_ABIS` sur émulateur arm64.
- La densité `mdpi` du premier téléchargement venait du profil de l'appareil, pas de l'app.
- La base SQLite est réécrite à chaque ouverture de l'écran Cold Exposure : patcher
  `tools_table_updated` ne tient pas. Le gate est bien dans `libapp.so`.
- `pm clear` remet `isOnboardingComplete=false` ; l'extension réécrit les drapeaux à chaque
  démarrage, donc le tutoriel pré-login reste absent.
- Le dialogue système « 16 KB page size » (API 37) est bénin : l'app tourne en mode compat.
