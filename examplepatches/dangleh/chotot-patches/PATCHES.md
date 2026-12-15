# Patches

> Generated from `patches-list.json` — **v1.1.1** (`main`) · **11 patches** across **1 app** · back to [README](README.md)

---

## Cho Tot (com.chotot.vn)

**Supported versions:** `5.58.0` `5.59.0`

| Patch | Details |
|---|---|
| **Clean share links** | Removes tracking parameters (utm_*, fbclid, ...) from links the app shares or copies. Ad links become https://www.chotot.com/&lt;id&gt;.htm. Switchable in 'Cài đặt patch'. |
| **Customize bottom navigation** | Lets you hide bottom navigation tabs (except Home) in the 'Cài đặt patch' shortcut. |
| **Dark mode** | Adds a dark mode using Android Force Dark. Choose Off / Follow system / Always in the 'Cài đặt patch' shortcut. |
| **Disable Firebase Performance Monitoring** | Turns off Firebase Performance traces (network request and screen frame instrumentation) and its logcat output, which is enabled in the release build. |
| **Disable home feed video autoplay** | Stops video/GIF previews from auto-playing while scrolling the home feed. Videos still play when a listing is opened. Can be switched off in 'Cài đặt patch'. |
| **Hide ads** | Stops Google banner and interstitial ads from loading, hides their views, and stops sponsored ad slots from being inserted into listing feeds. Can be switched off in the 'Cài đặt patch' shortcut. |
| **Hide floating buttons** | Hides the floating 'Điểm danh nhận quà' rewards button on the home page and the floating button on the Jobs home page. Switchable in 'Cài đặt patch'. |
| **Hide viewed ads** | Stops the home 'Dành cho bạn' feed from recommending ads you already opened. Viewed ids are sent as exclude_list_ids (the app's own parameter) and filtered on the client. Switchable, with a 'clear history' button, in 'Cài đặt patch'. |
| **Patch settings in Account menu** | Adds 'Cài đặt patch' to Tài khoản → Khác (before Đăng xuất). |
| **Remove telemetry** | Stops analytics, marketing attribution and crash-report uploads (Chợ Tốt ECS/CTS, Firebase Analytics, Google Tag Manager forwarding, Airbridge, Facebook App Events, Google Ads conversion tracking, Crashlytics). Login, anti-fraud and Remote Config are not touched. Switchable at runtime in 'Cài đặt patch'. |
| **Skip Google Ads SDK initialization** | Does not initialize the Google Mobile Ads SDK while ads are hidden. Can be switched off in the 'Cài đặt patch' shortcut. |

---
