# Patches

> Generated from `patches-list.json` — **v1.0.3** (`main`) · **3 patches** across **1 app** · back to [README](README.md)

---

## Google News (com.google.android.apps.magazines)

**Supported versions:** `5.172.0.1046319940` `5.172.0.1036439826` `5.171.0.1009119516` `5.170.0.999208975`

| Patch | Details |
|---|---|
| **Disable device account notification sync** | Stops the notification SDK from requesting a token for every Google account on the device, which under MicroG shows an "Account ... requested by Google News" notification per account. Account-bound push notifications are no longer registered. |
| **Enable CustomTabs** | Opens articles in your default browser through Custom Tabs instead of the in-app WebView, so the browser's ad blocking and extensions apply. |
| **GmsCore support** | Renames the app and routes Google sign-in through Morphe MicroG 8.0 or newer instead of Google Play Services, so the patched app installs next to the stock app.<br><sub>Options: Spoofed signature</sub> |

---
