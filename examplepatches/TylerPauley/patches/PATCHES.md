# Patches

> Generated from `patches-list.json` — **v1.1.0** (`main`) · **8 patches** across **2 apps** · back to [README](README.md)

---

## Paprika 4 (com.hindsightlabs.paprika.android.v3)

**Supported versions:** `4.0.19`

| Patch | Details |
|---|---|
| **Remove promo and review prompts** | Skips the sale prompt and the in-app review prompt. |
| **Remove tracking** | Disables Sentry reporting, the statistics upload and the billing experiment reports. |
| **Show hidden debug menu** | Reveals the hidden Debug entry in Settings. |
| **Unlock premium** | Reports the Premium purchase mode so every premium feature is unlocked. |

---

## Untappd (com.untappdllc.app)

**Supported versions:** `5.0.3`

| Patch | Details |
|---|---|
| **Remove ads** | Disables ad initialization and bundled ad SDK startup hooks so banners, MRECs and interstitials no longer load. |
| **Remove tracking** | Disables Sentry, Firebase Analytics/Performance and Microsoft Clarity reporting. |
| **Show hidden dev settings** | Reveals the hidden Dev Settings screen in Settings, including location override, promo/badge test toggles and onboarding resets. |
| **Unlock Insider UI** | Treats the account as an Insider in the client-side user state (app icons, flairs, saved check-in drafts, ad-free UI). Server-validated perks remain gated. |

---
