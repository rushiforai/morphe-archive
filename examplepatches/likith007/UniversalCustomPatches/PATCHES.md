# Patches

> Generated from `patches-list.json` — **v1.0.2** (`main`) · **5 patches** across **1 apps** · back to [README](README.md)

---

## Bizom Next (co.bizom.apps)

**Supported versions:** `3.0.47.010`

| Patch | Details |
|---|---|
| **Bizom Next: bypass device checks** | Bypasses Bizom Next's developer options, automatic time zone, and mock location checks. |

---

## Universal

| Patch | Details |
|---|---|
| **Bypass automatic time and time zone check** | Makes apps read automatic time and automatic time zone as enabled. |
| **Bypass developer options check** | Makes apps read Android's developer options setting as disabled. Useful on devices where developer options are enabled for other reasons. |
| **Bypass device checks** | Applies the universal developer options, automatic time, and mock location bypasses in one patch. |
| **Hide mock location** | Makes app-owned Location.isFromMockProvider() and Location.isMock() checks report a real location. |
