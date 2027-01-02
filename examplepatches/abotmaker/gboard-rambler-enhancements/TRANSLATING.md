# Translating Gboard Rambler Enhancements

Contributions of new or improved translations are welcome! You do **not** need to edit any Java or Kotlin code to add a language — everything is generated automatically from standard Android XML string files at build time.

## Source Files

All user-facing strings live under:

```text
extensions/extension/src/main/settings-text/
├── values/
│   └── rambler_settings_strings.xml          # Base English strings (source of truth)
└── values-b+zh+Hant/
    └── rambler_settings_strings.xml          # Traditional Chinese (example partial translation)
```

When the project builds, the Gradle task `:extensions:extension:generateSettingsText` reads every `values*/rambler_settings_strings.xml` file and automatically:

1. Generates the in-code runtime lookup catalog (`RamblerTextCatalog.java`) used inside the Gboard extension with **automatic English fallback** for any untranslated keys.
2. Registers the new language in the **Language of these settings** selector on the Rambler Enhancements main screen (under **App settings**).
3. Exports Gboard's 7 native Voice Typing preference entries into `rambler-patch-strings.json` so Gboard's own Settings screen shows translated titles and summaries too.

## Adding a New Language

1. Create a folder under `extensions/extension/src/main/settings-text/` using standard Android locale qualifiers:
   - Russian: `values-ru/rambler_settings_strings.xml`
   - Ukrainian: `values-uk/rambler_settings_strings.xml`
   - German: `values-de/rambler_settings_strings.xml`
   - Spanish: `values-es/rambler_settings_strings.xml`
   - Polish: `values-pl/rambler_settings_strings.xml`
   - Brazilian Portuguese: `values-pt-rBR/rambler_settings_strings.xml`
   - Simplified Chinese: `values-b+zh+Hans/rambler_settings_strings.xml`
   - Traditional Chinese: `values-b+zh+Hant/rambler_settings_strings.xml`
2. Copy `values/rambler_settings_strings.xml` into your new folder (or include only the keys you want to translate first — **partial translations are supported** and any omitted key falls back to English automatically).
3. Translate the text inside `<string name="...">...</string>` and `<plurals name="...">...</plurals>` without changing any `name="..."` attributes.

## Rules & Formatting Guidelines

The build validates every translation XML file strictly and will report clear errors if anything is mismatched:

### 1. Keep format placeholders intact
- Preserve every printf placeholder (`%1$s`, `%2$d`, `%1$.1f`, etc.) and its argument type (`s` = text, `d` = integer, `f` = decimal).
- You may reorder numbered placeholders (`%2$s` before `%1$s`) to match natural grammar in your language.
- Do not add extra placeholders or drop required ones.

### 2. XML escaping
- Escape `&` as `&amp;`, `<` as `&lt;`, and `>` as `&gt;`.
- Apostrophes can be escaped as `\'` and quotes as `\"` (standard Android string XML).

### 3. Plurals (including Slavic `one` / `few` / `many` / `other`)
Android `<plurals>` blocks are evaluated at runtime using ICU `PluralRules` with a built-in CLDR fallback covering Slavic languages (`ru`, `uk`, `be`, `sr`, `hr`, `bs`, `pl`, `cs`, `sk`), East Asian languages, French, and English.

Every `<plurals>` entry you translate **must** include an `other` item, plus whichever quantities your language uses (`zero`, `one`, `two`, `few`, `many`, `other`).

Example for Russian (`values-ru/rambler_settings_strings.xml`):

```xml
<plurals name="rambler_count_word">
    <item quantity="one">%1$d слово</item>
    <item quantity="few">%1$d слова</item>
    <item quantity="many">%1$d слов</item>
    <item quantity="other">%1$d слов</item>
</plurals>
```

Example for Ukrainian (`values-uk/rambler_settings_strings.xml`):

```xml
<plurals name="rambler_count_word">
    <item quantity="one">%1$d слово</item>
    <item quantity="few">%1$d слова</item>
    <item quantity="many">%1$d слів</item>
    <item quantity="other">%1$d слів</item>
</plurals>
```

### 4. What to leave untranslated
- Product/brand/technical identifiers such as `Rambler`, `Gboard`, `Hex`, `MUSE_STATS`, `BYOK`, `Groq`, `Gemini`, `OpenRouter`, `OpenAI`, `Ollama`, `JSON`, `BCP-47`, `<DRAFT>`, and `@akhileshutup`.
- Starter prompt instructions inside AI Rewrite/Custom Instructions can be localized if helpful, while keeping technical tags or placeholders intact.

### 5. Search keywords
- In the settings search bar, English search terms remain indexed alongside your localized titles and summaries, so users can search in either your language or English.
- Translate `rambler_ui_language_search_keywords` to include common words for "language" / "translation" in your language.

## Verifying Your Translation Locally

Run the settings-text generator and unit tests to validate XML syntax, key names, placeholders, and plural rules:

```bash
./gradlew :extensions:extension:generateSettingsText :extensions:extension:testDebugUnitTest
```

If you also want to verify the full patch bundle build:

```bash
./gradlew :extensions:extension:syncExtension :patches:test :patches:build
```

Once checks pass, open a pull request targeting the `dev` branch!
