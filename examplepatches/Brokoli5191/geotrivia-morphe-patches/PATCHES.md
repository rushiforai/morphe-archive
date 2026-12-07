# Patches

> Generated from `patches-list.json` — **v1.9.4** (`main`) · **9 patches** across **1 app** · back to [README](README.md)

---

## Geotrivia (com.geotrivia)

**Supported versions:** `3.3.1`

| Patch | Details |
|---|---|
| **AMOLED dark background** | Changes the dark-mode canvas background to pure black. Only the background is changed; cards, text and accents keep their colors. |
| **Ad privacy: auto-decline consent** | Skips the UMP consent form and reports all consent and legitimate-interest choices as off. Ads stay enabled and are requested as non-personalized. |
| **Disable PairIP license check** | Stops PairIP from validating the Play install/license. Required for every re-signed APK. |
| **Hide game action buttons** | Removes the randomize and archive buttons below each game tile on the home screen. The game cards remain playable. Disabled by default. |
| **Material You icon** | Adds a monochrome alpha silhouette of the real Geotrivia launcher artwork so Android 13+ can tint it with the Material You theme colors. The normal colored icon is unchanged. |
| **Pro + rewarded ads** | Keeps local Pro but enables ads so rewarded archive videos can load. Banners and interstitials may appear. Combine with the ad privacy patch for non-personalized ads. |
| **Remove randomize button** | Removes the randomize button from game action rows. The archive button expands into the freed space. |
| **Restore archive video button** | Makes the normal rewarded-video unlock action the primary archive button when server archive access is unavailable. Does not fake ad completion; a real video is still required. |
| **Unlock Geotrivia Pro (client-side)** | Unlocks the local Pro entitlement: removes ads and the Pro purchase prompt. Archive access is server-side and is NOT bypassed; archived puzzles still need a real Pro subscription or the normal ad unlock. |

---
