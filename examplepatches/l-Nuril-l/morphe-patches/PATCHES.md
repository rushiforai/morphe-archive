# Patches

> Generated from `patches-list.json` — **v1.3.0** (`main`) · **4 patches** across **2 apps** · back to [README](README.md)

---

## PC Remote (com.monect.portable)

**Supported versions:** `9.1.4` `9.1.5`

| Patch | Details |
|---|---|
| **Fix Remote Desktop codec crash** | Lowers the hardcoded MediaCodec operating-rate from 1000 to 360 fps. Fixes Remote Desktop closing immediately with 'codec failed to configure: err -12' on devices whose codec rejects operating-rate 1000 (e.g. Qualcomm msm_vidc on Android 15). |
| **Fix Remote Desktop network stalls** | Stops WebRTC's periodic 2-second network interface polling in libjingle_peerconnection_so.so. On some Qualcomm devices getifaddrs blocks while cnd holds rtnl_mutex, freezing Remote Desktop video for 1-2 seconds every few seconds. |
| **Unlock Premium** | Unlocks premium features and removes ads by making the premium expiration check always succeed. |

---

## ReWord: Learn English Language (ru.poas.englishwords)

**Supported versions:** `4.5.0`

| Patch | Details |
|---|---|
| **Unlock Full Version** | Unlocks the full version (premium features, no ads, full-version UI state) by making the premium state check return true and every plan lookup report a lifetime purchase. |

---
