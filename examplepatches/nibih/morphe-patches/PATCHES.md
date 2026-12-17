# Patches

> Generated from `patches-list.json` — **v1.13.0** (`main`) · **14 patches** across **2 apps** · back to [README](README.md)

---

## Clue Period & Cycle Tracker (com.clue.android)

**Supported versions:** `282.0` `281.0` `275.0`

| Patch | Details |
|---|---|
| **Better widgets** | Adds Clue-styled home-screen widgets (Clue Compact, Clue Dashboard, and Clue Discreet) with live previews and an on-device theme &amp; opacity configurator.<br><sub>Options: Default widget theme</sub> |
| **Custom app name** | Changes Clue's launcher and app name (e.g. to a discreet label like Journal or Notes).<br><sub>Options: App name</sub> |
| **Disable trackers and analytics** | Disables Adjust, Braze telemetry, Datadog RUM, Firebase Analytics collection, and strips the AD_ID permission. |
| **GmsCore support** | Routes Google Play Services (Google Sign-In, push notifications) through Morphe or ReVanced MicroG/GmsCore. Health Connect is left untouched.<br><sub>Options: MicroG / GmsCore package, Original certificate SHA-1 (optional)</sub> |
| **Hide promotional popups and sales** | Blocks Braze in-app promotional modals and clears sale/promo banners. |
| **Unlock Plus** | Forces Clue Plus subscription active, unlocking all premium features. |

---

## MovingLife (com.moving.movinglife)

**Supported versions:** `5.13.1`

| Patch | Details |
|---|---|
| **Accurate body composition** | Upgrades MovingLife 8-electrode &amp; 4-electrode calculations with clinical BMR/TDEE (Katch-McArdle / Mifflin-St Jeor / Cunningham), locale &amp; activity fixes, exact BMI, and optional calibration offset.<br><sub>Options: BMR &amp; TDEE formula, Activity level override, BIA population profile, +2 more</sub> |
| **Better charts** | Adds a 7-day EMA trend line overlay, smooth bezier curves, smart Y-axis auto-scaling, and pinch-to-zoom/drag on MovingLife charts.<br><sub>Options: 7-day EMA trend overlay, Smooth bezier curves, Pinch-to-zoom &amp; smart Y-axis</sub> |
| **Better plans &amp; body insights** | Adds Smart Plan Coach (dynamic calories, protein, EMA ETA), Metabolic/Bone/Muscle Ages, and Cardiac Index/BSA/FFMI insights to MovingLife Plans &amp; Reports. |
| **Body Composition Companion UI** | Adds a first-party Material 3 Body Composition Companion (Today, Trends, Body, Goals) with Auto Light/Dark/AMOLED theming, tappable Healthy Range metric explainers, US Navy tape fusion, live settings, and native scale companion bridge.<br><sub>Options: Surface theme, Accent color, Open into Body Composition Companion</sub> |
| **Disable telemetry &amp; trackers** | Disables Umeng analytics, Tencent Bugly crash reporting, and Facebook auto-initialization in MovingLife. |
| **Full Health Connect body-comp sync** | Declares and actively syncs Lean Body Mass, Bone Mass, Body Water, and BMR to Android Health Connect whenever MovingLife uploads a weigh-in. |
| **Skip onboarding &amp; nags** | Skips MovingLife's repetitive guide/onboarding screen when local weigh-in history already exists on the device. |
| **Weight &amp; trend widgets** | Adds two configurable MovingLife 2.0 home-screen widgets (Full Weight &amp; EMA Trend + Compact 4x1 Bar) with AMOLED/Midnight/Light/Transparent theming, opacity slider, and kg/lb support. |

---
