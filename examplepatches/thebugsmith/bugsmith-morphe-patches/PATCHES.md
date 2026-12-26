# Patches

> Generated from `patches-list.json` — **v1.4.1** (`main`) · **7 patches** across **4 apps** · back to [README](README.md)

---

## Chessbook (com.chessbook.android)

**Supported versions:** `1.3.54`

| Patch | Details |
|---|---|
| **Chessbook local gates** | Remove local move admission/locks, skip optional onboarding account/link prompts and disable automatic OTA. Server auth/billing and explicit login remain unchanged. |

---

## Collegia (com.anonymousaliens.cu)

**Supported versions:** `16.046`

| Patch | Details |
|---|---|
| **Collegia remove ads** | Removes the automatic fullscreen popup ads (interstitials and app open) and banner ads by failing the AdMob loads; opt-in rewarded ads keep working. Also passes the PairIP local installer check so the re-signed build starts without the license dialog. |

---

## Imposter (com.sokak.imposter)

**Supported versions:** `1.0.41`

| Patch | Details |
|---|---|
| **Imposter full access** | Unlocks premium/full access by adding an active premium access level to the Adapty profile the app reads, and passes the PairIP local installer check so a patched build starts. |

---

## Pingo (com.picoai.languageapp.android)

**Supported versions:** `5.4.10`

| Patch | Details |
|---|---|
| **Pingo Google login** | Replaces the signature-bound GMS Google Sign-In with a browser OAuth code flow (PKCE) against the app's own installed-app OAuth client so Google login works on a re-signed build. |
| **Pingo Google login (manifest)** | Registers the OAuth redirect activity and its com.googleusercontent.apps intent filter so the browser-based Google login can receive the authorization code. |
| **Pingo Premium** | Unlocks premium features by bypassing Superwall paywall checks. |

---

## Universal

| Patch | Details |
|---|---|
| **Remove ads and trackers** | Stops the ad, analytics and crash-reporting SDKs an app contains and drops the advertising ID. Universal: apps without those SDKs patch untouched.<br><sub>Options: Ads, Analytics and crash reporting, Advertising ID</sub> |
