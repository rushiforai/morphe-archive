# Patches

> Generated from `patches-list.json` — **v1.0.0** (`main`) · **1 patch** across **1 app** · back to [README](README.md)

---

## Parsec (tv.parsec.client)

**Supported versions:** `3.150.097.05`

| Patch | Details |
|---|---|
| **Video freeze fix** | Fixes the video-only freeze where a stream works for a few seconds and then stops updating while input keeps working. Replaces the AMediaCodec dequeue calls in libmain.so with a draining loop. Verified on Parsec 3.150.097.05 (arm64-v8a). |

---
