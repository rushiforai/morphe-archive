# Patches

> Generated from `patches-list.json` — **v1.1.0** (`main`) · **8 patches** across **1 app** · back to [README](README.md)

---

## Moovit (com.tranzmate)

**Supported versions:** `5.207.1.1819`

| Patch | Details |
|---|---|
| **Block Telemetry &amp; Trackers** | Neutralizes AppsFlyer, Braze, and Inneractive DEX dispatchers, disables analytics services/providers, and strips advertising permissions. |
| **Branding** | Customize the app name, launcher icons and splash screen independently.<br><sub>Options: Change app name, Change app icon, Change splash screen, +1 more</sub> |
| **GmsCore support** | Uses MicroG-RE for maps. By default keeps Moovit's original app ID and Google Play services for other features.<br><sub>Options: MicroG package name, Use MicroG-RE for maps only, Use Google Play services for location</sub> |
| **Remove Rate Us Prompts** | Suppresses the in-app rating prompt and its store redirect. |
| **Spoof Signature** | Restores search by spoofing the original package signature. |
| **Unlock Moovit+** | Uses the same local subscription state for startup, live updates, one-time checks and the Moovit+ tab. Does not grant server-side access. |
| **Use Android location provider** | Use Moovit's built-in Android LocationManager for navigation and background updates. Leave off for automatic provider selection. |
| **Use Places API (New)** | Switches search autocomplete from Places API (Legacy) to Places API (New). Legacy Places is not available in new Cloud projects. Requires Places API (New) to be enabled for the API key. |

---
