# Patches

> Generated from `patches-list.json` — **v1.3.0** (`main`) · **7 patches** across **3 apps** · back to [README](README.md)

---

## AdGuard (com.adguard.android)

**Supported versions:** `4.16.3`

| Patch | Details |
|---|---|
| **Indefinite pause duration** | Adds an indefinite duration to AdGuard's pause menu. |

---

## AttaPoll (com.requapp.requ)

**Supported versions:** `6.6.3`

| Patch | Details |
|---|---|
| **AttaPoll local VPN detection** | Changes local VPN status checks in AttaPoll and AppsFlyer for AttaPoll 6.6.3. Server-side checks may still apply. Use Morphe patches. Doesn't work alone. Google sign-in won't work, tried microgre - didnt work; use email sign-in instead |

---

## Redact (dev.redact.app)

**Supported versions:** `0.27.1`

| Patch | Details |
|---|---|
| **Bundled local runtime and modules** | Installs the local Hermes runtime, platform HBC modules, and local-redact assets so the app does not download them. |
| **Discord Leave servers** | Adds Leave servers to Discord New cleanup Scope using the native cleanup-v3 workflow. |
| **Local helper classes** | Merges LocalMode and Discord helper classes, initializes them, and serves Redact assets locally. |
| **Local premium and Play license** | Uses local ULTIMATE mapping, skips Play license checks, and keeps subscription gates local. |
| **Local profile and startup** | Creates a device-local profile, skips Redact login, and marks the bundled runtime COMPLETED. |

---
