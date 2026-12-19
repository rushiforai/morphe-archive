# Patches

> Generated from `patches-list.json` — **v1.1.0** (`main`) · **8 patches** across **2 apps** · back to [README](README.md)

---

## Google Phone (com.google.android.dialer)

**Supported versions:** `251.0.1043207106-publicbeta-downloadable` `experimental 249.0.1032220020-publicbeta-pixel2026` `248.0.1033038984-downloadable` `248.0.1022333004`

| Patch | Details |
|---|---|
| **Do not require telephony hardware (optional)** | Sets android:required="false" on &lt;uses-feature android:name="android.hardware.telephony" /&gt; when it is declared. |
| **Handle rejected DroidGuard connection (clone crash fix)** | Reports a rejected DroidGuard broker connection as DEVELOPER_ERROR instead of crashing a renamed clone. |
| **Incoming call speed and delay reduction** | Bounds non-critical caller ID, spam, photo, remote flag and DroidGuard waits and caps hardcoded incoming-call delays at 50 ms where identifiable. |
| **Material 3 in-call buttons and end-call press effect** | Adds safe ripple, pressed state and touch-target styling to in-call and end-call buttons, with optional pressed scale feedback. |
| **Optional ShizuCallRecorder gate + redirect (experimental)** | Enables Google Phone's existing manual recording gate and redirects the manual Record action to ShizuCallRecorder when a unique call site is found. |
| **Performance and UI smoothness** | Skips non-critical blur work, halves animation scales and durations without setting them to zero, and avoids blocking contact sync on startup. |
| **Remove dialer support library declaration (optional)** | Removes &lt;uses-library android:name="com.google.android.dialer.support" /&gt; from the manifest when it is present. |

---

## Google Phone (Morphe clone) (com.google.android.dialer.morphe)

| Patch | Details |
|---|---|
| **Handle rejected DroidGuard connection (clone crash fix)** | Reports a rejected DroidGuard broker connection as DEVELOPER_ERROR instead of crashing a renamed clone. |

---
