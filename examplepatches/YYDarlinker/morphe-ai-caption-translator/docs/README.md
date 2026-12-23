# Anchored AI Captions documentation

[Installation and usage](../README.md) · [中文说明](README.zh-CN.md)

Use **Morphe Patches 2.7.0** (stable release) with **Manager 2.11.0+** or **Desktop 2.7.0+** and **Morphe Patcher 2.9.0** on **Android 10 (API 29+)**. The stable YouTube target is **21.35.448**. Experimental targets are **21.47.485**, **21.49.128** and **21.50.524**.

Load the official and add-on bundles together, select Captions and AI caption translator, then patch an original YouTube APK. Open **YouTube → Settings → Morphe → Playback → Captions → AI caption translation**.

**Upgrading from v2.0.3 or earlier?** AI translation starts off after the upgrade. Your API profiles and keys are retained. Turn AI back on manually to confirm use of your API.

Choosing the original track uses no AI calls. For Auto-translate, the add-on first tries an existing uploaded track in the target language. If it loads, no AI call is needed. If a network error, expired signature or parsing failure prevents loading, translation automatically falls back to your configured API and may incur charges.

With bilingual captions enabled, the second line uses the source or an existing track when available. If the selected third language has no matching track, the add-on automatically sends portions of the original captions to Google or Microsoft for translation. This is best effort. On failure the second line stays blank without an alert.

Caption style controls follow the active source as you change settings. Adjust Morphe styles in Captions, system styles in Android caption preferences, or the add-on’s own size and background in the AI preview when local controls are active.

## Privacy and costs

**Bilingual captions** can send parts of the original subtitles to Google and, if needed, Microsoft when the selected third-language track is missing, even with a local AI provider. These requests never include your AI API key, cookies or account information. Turn off bilingual captions to avoid this fallback. Use HTTPS for remote endpoints. Plain HTTP can expose your key and subtitles. Enter keys only in the key field, never in URL query parameters.

- [Compatibility](COMPATIBILITY.md) covers APK requirements and composition checks.
- [Development](DEVELOPMENT.md) covers the toolchain, settings registration and local verification.
- [Releasing](RELEASING.md) and [project state](PROJECT-STATE.md) cover the release process and verification evidence.
