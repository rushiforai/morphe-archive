# Patches

> Generated from `patches-list.json` — **v1.5.0** (`main`) · **6 patches** across **6 apps** · back to [README](README.md)

---

## Beeper (com.beeper.android)

**Supported versions:** `4.66.2`

| Patch | Details |
|---|---|
| **Unlock merged chats** | Removes the free-tier limit on how many chats can be merged, then completes each merge locally: a background watcher promotes the pending room union Beeper leaves dormant while it waits for a paid server confirmation, keeping Signal the active network, so the merged chat actually shows. |

---

## getcards (io.cards.getcards)

**Supported versions:** `6.3.1`

| Patch | Details |
|---|---|
| **Authenticator code prompt** | Asks for the authenticator app (TOTP) code when logging in. Without it, accounts with authenticator 2FA are rejected as "wrong email or password". |

---

## My Recipe Box (fr.recettetek)

**Supported versions:** `8.11.7`

| Patch | Details |
|---|---|
| **Unlock all features** | Unlocks every premium feature (unlimited recipes and imports, premium export and the ad-free app) by pinning the app's premium state to purchased: the state setter always reports premium and the state starts out premium, so every feature gate reads an active licence. Client-side only, for testing on your own device. |

---

## Pizzapp (fisico.pizzapp)

**Supported versions:** `1.9.8.0`

| Patch | Details |
|---|---|
| **Remove GDPR consent popup** | Stops the Google UMP / GDPR consent dialog from appearing on launch so the app opens straight to the menu. Reports consent as already obtained; client-side only. |

---

## Recipe Keeper (com.tudorspan.recipekeeper)

**Supported versions:** `3.46.1.0`

| Patch | Details |
|---|---|
| **Unlock Recipe Keeper Pro** | Unlocks all Pro features (unlimited recipes and cross-device sync) by forcing the licensing checks to report a Pro licence. For testing on your own device. |

---

## ÖBB (at.oebb.ts)

**Supported versions:** `5.2645.0.2313.27159`

| Patch | Details |
|---|---|
| **Reserved coach location** | Shows a live diagram of the train on the platform on tickets departing soon, with the reserved coach, its platform sector and the door closest to the reserved seat. |

---
