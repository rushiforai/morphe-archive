<div align="center">

# 🧠 Gboard Learn Patch

### The keyboard that finally learns *you*.

Gboard remembers every word you type and suggests it after just a couple of letters.
Arabic-smart. 100% on-device. A different keyboard language for every app.

[![Add to Morphe](.github/assets/add-to-morphe.svg)](https://morphe.software/add-source?github=richomeless/gboard-learn-patch)

</div>

---

## ✨ Why you'll love it

### 🧠 It actually learns your words
Type a word once and it's yours. From the second time, it shows up as a suggestion after the first two letters, **most used and most recent first**. No more retyping the same names, phrases and slang forever. SwiftKey-style smarts, inside Gboard.

### 🇸🇦 Arabic done right
Arabic matching ignores tashkeel and tatweel, and treats `أ إ آ ا`, `ى ي` and `ة ه` as the same letter when looking words up. So typing `اسل` finds `إسلام`. English works too.

### 🔒 Private by design
Everything stays **on your phone**. Learned words live in a private Gboard database (`learned_words.db`, up to 20,000 words). Nothing is uploaded, nothing is synced, nothing ever leaves your device. Want a fresh start? Clear Gboard's storage and every learned word is gone.

### 🌐 A default language for every app
Pick a keyboard language per app, and Gboard switches automatically the moment you open it. Termux always opens in English, your chat apps open in Arabic. No more switching by hand, ever.

### 🛡️ Smart about what it learns
Passwords, e-mail and URL fields, fields that ask for no suggestions or no personalized learning, and words containing digits are **never** learned.

---

## 📦 Patches

| Patch | App | Version |
| ----- | --- | ------- |
| Learn typed words | Gboard (`com.google.android.inputmethod.latin`) | `18.5.4.993608717-release-arm64-v8a` |

---

## 🚀 How to use

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-documentation).
2. Tap the **Add to Morphe** button above, or add this repo URL as a patch source:
   ```
   https://github.com/richomeless/gboard-learn-patch
   ```
3. Add the [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches) source too. Gboard needs its Package Rename / signature patches before a patched copy can be installed.
4. Select the patches from both sources and patch Gboard.
5. Open Gboard settings and look for **LW patch** to manage your learned words and per-app languages.

---

## ⚙️ How it works

Three hooks on Gboard's input service (`onStartInputView`, `onUpdateSelection`, `onWindowHidden`) plus a small Java extension that reads the text before the cursor. A word is learned when you finish it with a space or punctuation, and suggestions appear in a bar drawn over Gboard's suggestion row. When nothing matches, Gboard's own suggestions show as usual.

The overlay approach is the one used by the Simple Calculator patch of [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches) (GPL-3.0).

---

## 🛠️ Building locally

```
./gradlew buildAndroid
```

The built patches file is in `patches/build/libs/patches-*.mpp`.
See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more.

---

## 📄 License

Licensed under the [GNU General Public License v3.0](LICENSE).
