# Anchored AI Captions documentation

[Installation and usage](../README.md) · [中文说明](README.zh-CN.md)

Use **Morphe Patches 2.7.0 or 2.8.0** with **Manager 2.11.0+** or **Desktop 2.7.0+** and **Morphe Patcher 2.9.0** on **Android 10 (API 29+)**. The stable YouTube target is **21.35.448**. Experimental targets are **21.47.485** (Patches 2.7.0 only), **21.49.128** and **21.50.524**.

Load the official and add-on bundles together, select Captions and AI caption translator, then patch an original YouTube APK. Open **YouTube → Settings → Morphe → Playback → Captions → AI caption translation**.

**Upgrading from v2.0.3 or earlier?** AI translation starts off after the upgrade. Your API profiles and keys are retained. Turn AI back on manually to confirm use of your API.

Choosing the original track uses no AI calls. For Auto-translate, the add-on first tries an existing uploaded track in the target language. If it loads, no AI call is needed. If a network error, expired signature or parsing failure prevents loading, translation automatically falls back to your configured API and may incur charges.

With bilingual captions enabled, the second line uses the original text or an existing subtitle track when available. This also works when the main line displays the original track or an uploaded translation directly. If online translation fails, the second line stays blank and the main line continues.

Caption style controls follow the active source as you change settings. Adjust Morphe styles in Captions, system styles in Android caption preferences, or the add-on’s own size and background in the AI preview when local controls are active.

## Privacy and costs

**Bilingual captions** use no paid AI calls for the second line. When you enable bilingual captions and select a secondary language other than Off, a missing track can trigger free online translation. Even when displaying an original or uploaded track directly, the add-on sends excerpts from that track to Google and, if needed, Microsoft. For an AI-translated main line it sends excerpts from the source track, even with a local model. The client sends no cookies, AI API key or account information. Turn off bilingual captions or select Off to disable this fallback. Use HTTPS for remote endpoints. Plain HTTP can expose your key and subtitles. Enter keys only in the key field, never in URL query parameters.

- [Compatibility](COMPATIBILITY.md) covers APK requirements and composition checks.
- [Development](DEVELOPMENT.md) covers the toolchain, settings registration and local verification.
- [Releasing](RELEASING.md) and [project state](PROJECT-STATE.md) cover the release process and verification evidence.
