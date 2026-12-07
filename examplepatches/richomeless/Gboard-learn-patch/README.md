# Gboard Learn Patches (compatible with Morphe)

Patches for Gboard that make it learn the words you type, like SwiftKey does.

### How to use these patches

Add this repo URL as a patch source in Morphe Manager: https://github.com/richomeless/gboard-learn-patch

<a href="https://morphe.software/add-source?github=richomeless/gboard-learn-patch">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

It works together with other Gboard patch sources: add both sources in Morphe and select patches
from each (for example the Package Rename / signature patches of
[jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches), which Gboard needs
before a patched copy can be installed).

## Patches

| Patch | App | Version |
|---|---|---|
| Learn typed words | Gboard (`com.google.android.inputmethod.latin`) | `18.5.4.993608717-release-arm64-v8a` |

### Learn typed words

- Learns a word when you finish it (space or punctuation). From the second time you type a word,
  it is suggested after the first two letters, most used and most recent first.
- Arabic and English. Arabic matching ignores tashkeel and tatweel and treats أ إ آ ا, ى ي and ة ه
  as the same letter when looking words up, so `اسل` finds `إسلام`.
- A bar with up to three words is drawn over Gboard's suggestion row while something matches.
  Tap a word to replace what you typed with it plus a space. When nothing matches, Gboard's own
  suggestions show as usual.
- Everything stays on the phone, in a private database of Gboard (`learned_words.db`, at most
  20,000 words). Clear Gboard's storage in Android settings to forget all learned words.
- Not learned: password, e-mail and URL fields, fields that ask for no suggestions or no
  personalized learning, and fields with a digit in the word.
- Gboard's own Incognito mode is not detected by this patch yet.

How it works: three hooks on Gboard's input service (`onStartInputView`, `onUpdateSelection`,
`onWindowHidden`), and a small Java extension that reads the text before the cursor.
The overlay approach is the one used by the Simple Calculator patch of
jasonwu1994/Gboard-patches (GPL-3.0).

### Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## License

Gboard Learn Patches are licensed under the [GNU General Public License v3.0](LICENSE)
