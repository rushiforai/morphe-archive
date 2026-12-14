# Patches

> Generated from `patches-list.json` — **v1.0.0** (`main`) · **3 patches** across **2 apps** · [Korean](README.md) · [English](README.en.md)

---

## KakaoTalk (com.kakao.talk)

**Supported versions:** `11.0.0` `11.0.1` `11.0.2` `11.0.3` `11.1.0` `11.1.1` `11.1.2` `11.2.0` `11.2.1` `11.2.2` `11.3.0` `11.3.1` `11.3.2` `11.4.0` `11.4.1` `11.4.2` `25.2.0` `25.2.1` `25.3.0` `25.3.5` `25.4.0` `25.4.1` `25.4.2` `25.4.3` `25.5.1` `25.6.0` `25.6.1` `25.6.2` `25.6.5` `25.6.6` `25.7.0` `25.7.1` `25.7.2` `25.7.3` `25.8.1` `25.8.2` `25.8.3` `25.9.0` `25.9.1` `25.9.2` `25.10.0` `25.10.1` `25.11.0` `25.11.1` `25.11.2` `26.1.0` `26.1.1` `26.1.2` `26.1.3` `26.2.0` `26.2.1` `26.2.2` `26.3.0` `26.3.1` `26.3.2` `26.4.0` `26.4.1` `26.4.2` `26.5.1` `26.5.2` `26.5.3` `26.6.0` `26.6.1` `26.6.2` `26.6.3` `26.7.0` `26.7.1` `26.7.2` `26.8.0` `26.8.1` `26.8.2` `26.8.3` `26.9.0` `26.9.1` `26.9.2` `26.10.0` `26.10.1` `26.10.2`

| Patch | Details |
|---|---|
| **Add shared user ID** | Sets the same shared user ID for KakaoTalk and Termux so they can access each other's data. Both apps must be signed with the same key. |
| **Provide Original app certificate** | Automatically saves the app's original signing certificate in the patched APK for Hayul to use. |
| **Spoof app signature** | Returns the original signing certificate when the app checks its own signature after Morphe re-signs the APK. |

---

## Termux (com.termux)

**Supported versions:** `googleplay.2025.01.18` `googleplay.2025.10.05` `googleplay.2026.01.07` `googleplay.2026.02.11` `googleplay.2026.06.21` `googleplay.2026.10.09`

| Patch | Details |
|---|---|
| **Add shared user ID** | Sets the same shared user ID for KakaoTalk and Termux so they can access each other's data. Both apps must be signed with the same key. |
| **Provide Original app certificate** | Automatically saves the app's original signing certificate in the patched APK for Hayul to use. |
| **Spoof app signature** | Returns the original signing certificate when the app checks its own signature after Morphe re-signs the APK. |

---
