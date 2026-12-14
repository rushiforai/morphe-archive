# Patches

> Generated from `patches-list.json` — **v1.1.0** (`main`) · **9 patches** across **2 apps** · back to [README](README.md)

---

## Asana Rebel (com.asanayoga.asanarebel)

**Supported versions:** `6.29.0.7409`

| Patch | Details |
|---|---|
| **Skip privacy consent screen** | A fresh guest account has no privacyPolicy/termsOfService flags, so the app would open the consent screen right after the splash. This disables that check. |
| **Skip sign up and login** | Lands on the home screen instead of the onboarding funnel: the app keeps using the anonymous guest account it already creates in the background. |
| **Unlock Asana Rebel Pro** | Makes the app always behave as if an active subscription exists: premium workouts, yoga stories, recipes, songs and downloads are unlocked. |

---

## Wim Hof Method (nl.deckeron.apps.innerfire)

**Supported versions:** `80.1.37`

| Patch | Details |
|---|---|
| **Disable Facebook app events** | Neutralise l'envoi des events applicatifs vers le SDK Facebook. |
| **Disable Sentry** | Empêche l'initialisation du SDK Sentry (crash reporting et télémétrie). |
| **Disable tracking defaults** | Désactive Firebase Analytics, Crashlytics et les events Facebook par défaut, et retire la permission AD_ID. |
| **Make app debuggable (dev)** | Active android:debuggable pour inspecter les données locales avec run-as. À réserver au debug, ne pas publier. |
| **Remove PairIP license check** | Désactive le contrôle de licence PairIP qui ferme l'application lorsqu'elle n'est pas installée par le Play Store. |
| **Skip onboarding** | Marque l'introduction sécurité, les demandes Health Connect et les notifications comme déjà faites, pour ne plus les revoir à chaque installation. |

---
