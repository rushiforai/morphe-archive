# Translating the settings menu

These files translate the southstar21 Patches settings menu in Instagram: its pages, sheets, studios and notes. Instagram itself keeps its own language.

The menu follows the phone's language. If there's no translation for it, it shows English. In the menu, App > Language picks another one: the phone's language, Instagram's, English or any language here. It only changes the menu.

## The files

- `languages.json`: every language, by code, with its name in itself (`"tr": "Türkçe"`).
- `<code>.json`: one language. Each key is the English text as the code has it, and its value is the translation. An empty value shows the English.

## Editing in the browser

Open `i18n/editor.html` in Chrome or Edge, then Open a language file and pick `<code>.json`. Every string is a row with the English and its translation: change the translation, and Save writes it back to the file. Search finds English or translation, and the filters show what you changed, what's empty and what has a problem (a placeholder lost, or a space at the start or end that the English has). Other browsers download the edited file instead, to put in its place.

## Adding a language

1. Add it to `languages.json`, for example `"de": "Deutsch"`. Use the language code Android uses (`de`, `pt`, `zh-TW`). A code with a region (`pt-BR`) is matched first, then the language alone (`pt`).
2. Run `node .github/scripts/i18n.mjs sync`. It makes `<code>.json` with every string and an empty value.
3. Fill in the values and open a pull request against `dev`.

## Rules for a translation

- Keep the placeholders. `%s` is a number or a name, and `%1$s`, `%2$s` are several in a fixed order: you can move them where your grammar wants them, but every one has to stay. A translation that loses one is left out at build time, and the English shows.
- `%%` is a percent sign in a string with placeholders, for example `%1$s, %2$s%% size`. Keep it doubled there.
- `\n` is a line break.
- Keep these as they are: southstar21, Liquid Glass, Morphe Manager, GitHub, Google, HushGram, Piko and the names of HushGram's and Piko's own settings (like `Glass tab bar`), since people look for them in those apps.
- Some strings are pieces put next to each other on screen, like `Tap` and `at the top right` around an icon. Translate them so they read right in that order.
- `1 star` and `%s stars` are the two forms of one string. If your language has more plural forms, pick the closest; Turkish needs only one.

## When the code changes

`node .github/scripts/i18n.mjs check` lists strings that are new in the code or no longer used, and CI runs it on every branch. `sync` adds the new ones to every language (empty) and drops the old ones. New strings show in English until someone translates them.

`node .github/scripts/i18n.mjs pieces` lists text glued together with `+` around a value. Those can't be translated as they are: write them with `Tr.f("... %s ...", value)` instead.

## How it works

The build turns these files into `TrData.java` (see `buildSrc/src/main/kotlin/Translations.kt`). In the extension, `Tr` in the shared settings kit looks the English up: the kit's text views translate whatever they show, and code that builds a sentence uses `Tr.f` or `Tr.n`.
