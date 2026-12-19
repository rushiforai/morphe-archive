# Patches

> Generated from `patches-list.json` — **v1.3.1** (`main`) · **2 patches** across **0 apps** · back to [README](README.md)

---

## Universal

| Patch | Details |
|---|---|
| **Disable tracker SDKs** | Turns off tracker SDKs that run inside the app: blocks AppsFlyer, E-goi and comScore reports, redirects known tracker endpoints, blocks Adobe Experience Platform network requests, Snowplow event tracking, Crashlytics data collection, Facebook app event uploads and advertising ID lookups, and sets the SDKs' own off switches for Firebase Analytics, Crashlytics and Facebook. |
| **Remove tracker components** | Removes the services, receivers and providers of analytics, attribution, crash reporting and advertising SDKs from the manifest, and logs which trackers the app contains and which of them are still active.<br><sub>Options: Report only</sub> |
