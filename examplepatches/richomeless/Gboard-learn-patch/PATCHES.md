# Patches

> Generated from `patches-list.json` — **v1.7.2** (`main`) · **3 patches** across **1 app** · back to [README](README.md)

---

## Gboard (com.google.android.inputmethod.latin)

**Supported versions:** `18.8.3.1022711984-release-arm64-v8a`

| Patch | Details |
|---|---|
| **Auto unblock microphone** | When you tap Gboard's voice typing key, unblocks the microphone through Shizuku (cmd sensor_privacy) and blocks it again when voice typing ends. Needs Shizuku running and Gboard allowed in Shizuku. |
| **Learn typed words** | Gboard remembers the words you type (Arabic and English), stores them only on the phone, and suggests them first, ahead of Gboard's own suggestions, from the first letters once you have typed a word twice. |
| **Learned words backup** | Adds a "Learned words" entry to Gboard settings to export the words learned by "Learn typed words" to a file and import them back (merged, nothing is lost). |

---
