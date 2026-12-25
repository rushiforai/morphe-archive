# Patches

> Generated from `patches-list.json` — **v1.1.0** (`main`) · **4 patches** across **1 app** · back to [README](README.md)

---

## Yahoo Mail (com.yahoo.mobile.client.android.mail)

**Supported versions:** `26.49.3`

| Patch | Details |
|---|---|
| **Find ad code (debug)** | Changes nothing. Lists where this version of Yahoo Mail loads ads, to help update the "Hide ads" patch. Use it with Morphe Desktop and read the log. |
| **Fix notifications (experimental)** | Google refuses to register a patched app for new mail notifications. This tells Google that the app still has Yahoo's original signature, in that one request only. It may stop working at any time. |
| **Help with sign-in** | Android 12 and newer stop a patched app from finishing the Yahoo sign-in until you allow a link. This shows what to do, opens the right settings screen, and then continues the sign-in. |
| **Hide ads** | Stops the ad SDKs in Yahoo Mail from loading or showing ads, so ads in the inbox, in messages and full screen ads are not shown.<br><sub>Options: More ad packages</sub> |

---
