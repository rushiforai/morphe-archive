# Patches

> Generated from `patches-list.json` — **v1.15.0** (`main`) · **6 patches** across **1 app** · back to [README](README.md)

---

## Gboard (com.google.android.inputmethod.latin)

**Supported versions:** `18.8.3.1022711984-release-arm64-v8a`

| Patch | Details |
|---|---|
| **Auto unblock microphone** | When you tap Gboard's voice typing key, unblocks the microphone through Shizuku (cmd sensor_privacy) and blocks it again 90 seconds after voice typing ends, or shortly after the keyboard closes. If the keyboard drops right after a voice session aborts, it is reopened once automatically. Needs Shizuku running and Gboard allowed in Shizuku. |
| **English digits on Arabic keyboard** | The Arabic keyboard shows and types English digits (123) instead of Arabic-Indic digits (١٢٣), and the Arabic-Indic digit becomes the first long-press alternative of the key. Covers the number row, the symbols page and the digits on the top letter row. Can be turned off under "LW patch" in Gboard settings. |
| **Learn typed words** | Gboard remembers the words you type (Arabic and English), stores them only on the phone, and suggests them first, ahead of Gboard's own suggestions, from the first letters once you have typed a word twice. |
| **Learned words backup** | Adds a "Learned words" screen (under "LW patch" in Gboard settings) to export the words learned by "Learn typed words" to a file, import them back (merged, nothing is lost) and view them. |
| **OTP auto copy** | Adds an "OTP auto copy" screen (under "LW patch" in Gboard settings): pick the apps whose notifications Gboard watches, and it copies the verification code to the clipboard as plain text, shown normally. Years, birth dates, addresses, order numbers and amounts are not mistaken for codes. Gboard needs notification access. |
| **Per-app keyboard language** | Adds an "App keyboard language" screen (under "LW patch" in Gboard settings): pick, for each installed app, which of your Gboard languages the keyboard switches to when it opens there (or Default to leave it). Apps set to Default get the previous language back. |

---
