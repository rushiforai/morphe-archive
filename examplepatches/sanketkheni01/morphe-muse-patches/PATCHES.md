# Patches

> Generated from `patches-list.json` — **v1.0.0** (`main`) · **2 patches** across **1 app** · back to [README](README.md)

---

## Meta AI (com.facebook.aura)

| Patch | Details |
|---|---|
| **Force country as US** | Replaces the SIM/network country resolver with "us" so region-gated features do not see an unsupported country. |
| **Force glasses connect as offered** | Makes the glasses feature report NOT_SET_UP instead of hidden or unavailable, so the setup flow can be started outside the US beta. |

---
