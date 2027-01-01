# Patches

> Generated from `patches-list.json` — **v1.5.0** (`main`) · **15 patches** across **4 apps** · back to [README](README.md)

---

## 3B Meteo (com.Meteosolutions.Meteo3b)

**Supported versions:** `4.9.24`

| Patch | Details |
|---|---|
| **Block data collection** | Disables Sentry crash/telemetry upload so no diagnostic data leaves the device. |
| **Bypass consent manager** | Never launches the iubenda consent notice/popup activity. |
| **Remove ads** | Stops the in-app banner/promo slot from loading or adding any ad view. |
| **Unlock premium** | Reports the user as premium so premium maps, radar and features are enabled. |

---

## The New York Times (com.nytimes.android)

**Supported versions:** `12.5.0`

| Patch | Details |
|---|---|
| **Block data collection** | No-ops AppsFlyer and comScore tracking (events, sessions, locations, lifecycle) and disables Firebase auto-initialization, so no analytics data leaves the device. |
| **Bypass consent manager** | Neutralizes the Purr consent SDK: directive lookups return null and the consent UI never offers to show, so no cookie/privacy popup or blocking message appears. |
| **Remove ads** | Empties every ad placement flow so no ad is ever requested or rendered, and disables the Google Mobile Ads auto-init provider. |
| **Skip onboarding &amp; offers** | Immediately finishes the launch onboarding flow and the free-month offer interstitial instead of showing them. |
| **Unlock premium** | Forces every local entitlement check to succeed, unlocking the full paywall, metered articles and subscriber-only features. |

---

## WetterOnline (de.wetteronline.wetterapp)

**Supported versions:** `2026.23.1`

| Patch | Details |
|---|---|
| **Block data collection** | Stops AppsFlyer from starting or uploading events/sessions/locations and disables Firebase auto-initialization, so no analytics data leaves the device. |
| **Bypass consent manager** | Neutralizes the Sourcepoint consent flow so no cookie/privacy popup or blocking message is shown. |
| **Force dark theme** | Forces the Compose UI (and legacy night resources) to always use the Dark appearance, regardless of system or saved setting. |
| **Remove ads** | Blocks every gated ad placement (banner, stream, interstitial, ticker, radar slots) at the ad slot gate. |
| **Unlock premium** | Forces the local purchase check to always succeed, unlocking premium radar, stream customization and other subscriber features. |

---

## X (com.twitter.android)

**Supported versions:** `12.48.1-prod.01` `12.43.0-prod.01`

| Patch | Details |
|---|---|
| **App lock** | Asks for the fingerprint, face or screen lock when the app opens and when it returns after the chosen delay. The preview in recent apps stays blank.<br><sub>Options: Lock again after</sub> |

---
