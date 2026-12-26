# Anchored AI Captions

**Translate YouTube subtitles in real time using your own OpenAI-compatible API.** Anchored AI Captions is an independent, open-source patch bundle for Morphe that adds customizable captions to regular videos, fullscreen playback and Shorts.

**Upgrading from v2.0.3 or earlier?** AI translation starts off after the upgrade. Your API profiles and keys are retained. Turn AI back on manually to confirm use of your API.

[中文说明](docs/README.zh-CN.md) · [Add to Morphe](https://morphe.software/add-source?github=YYDarlinker/morphe-ai-caption-translator) · [Releases](https://github.com/YYDarlinker/morphe-ai-caption-translator/releases) · [Report a problem](https://github.com/YYDarlinker/morphe-ai-caption-translator/issues)

<a id="ai-caption-translator"></a>

## What it does

- Choosing the original track uses no AI calls. For Auto-translate, the add-on first tries an existing uploaded track in the target language. If it loads, no AI call is needed. If a network error, expired signature or parsing failure prevents loading, translation automatically falls back to your configured API and may incur charges. Uploaded captions retain their line breaks.
- With bilingual captions enabled, the second line uses the original text or an existing subtitle track when available. This also works when the main line displays the original track or an uploaded translation directly. If online translation fails, the second line stays blank and the main line continues.
- Long-press and drag the caption box to reposition it. On regular videos it moves above visible playback controls and returns when they hide.
- Adjusts the caption layout to the available video area, including when the Shorts comments sheet opens.
- Uses rounded Morphe-style settings dialogs and supports 14 languages. You can switch, rename and delete API profiles directly in the list, and set an endpoint, key and model for each profile.

You need a video with an available subtitle track and an OpenAI-compatible chat-completion API. The patch translates subtitles and does not transcribe audio.

## Supported versions

Use **Morphe Patches 2.7.0 or 2.8.0** with **Manager 2.11.0+** or **Desktop 2.7.0+** and **Morphe Patcher 2.9.0** on **Android 10 (API 29+)**. The stable YouTube target is **21.35.448**. Experimental targets are **21.47.485** (Patches 2.7.0 only), **21.49.128** and **21.50.524**. See the [compatibility guide](docs/COMPATIBILITY.md).

## Install

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases/tag/v2.11.0) or [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop/releases/tag/v2.7.0). In Manager, enable **Expert mode**.
2. In Manager, use **Add to Morphe** above or paste `https://github.com/YYDarlinker/morphe-ai-caption-translator` under **Patch sources → Add → Remote**. In Desktop, download the add-on `.mpp` from **Releases** and load it alongside the official Morphe patch bundle.
3. Select a matching original YouTube APK. Keep the official **Captions** patch selected and add **AI caption translator** from this source. Avoid other caption add-ons that overlap with it.
4. Follow Morphe’s instructions to patch, sign and install the app. Set up GmsCore if your official patch selection requires it.

## Configure and translate

1. Open **YouTube → Settings → Morphe → Playback → Captions → AI caption translation**.
2. Enter your API endpoint, key and model, then select **Test API**. Save separate named profiles if you use more than one provider.
3. Enable AI captions. In the video’s subtitle menu, choose **Auto-translate → your target language**.
4. Caption style controls follow the active source as you change settings. Adjust Morphe styles in Captions, system styles in Android caption preferences, or the add-on’s own size and background in the AI preview when local controls are active.

Turn off AI captions to return to YouTube’s native subtitle display.

## Costs, privacy and limits

- Your configured provider receives subtitles and limited context. Translation, prefetch and automatic fallback after a failed target track load may cost money.
- **Bilingual captions** use no paid AI calls for the second line. When you enable bilingual captions and select a secondary language other than Off, a missing track can trigger free online translation. Even when displaying an original or uploaded track directly, the add-on sends excerpts from that track to Google and, if needed, Microsoft. For an AI-translated main line it sends excerpts from the source track, even with a local model. The client sends no cookies, AI API key or account information. Turn off bilingual captions or select Off to disable this fallback.
- Use HTTPS for remote endpoints. Plain HTTP can expose your key and subtitles. Enter keys only in the key field, never in URL query parameters.
- Android Keystore encrypts API keys on your device. Review diagnostic exports before sharing them. They can include video identifiers, caption text, provider responses and endpoint information even when credentials are redacted.
- Translation quality and delay depend on the source subtitles, your network and your provider.

## Troubleshooting and updates

- If **Test API** fails, check the endpoint, key and model before trying again.
- If a language is missing, check YouTube’s native **Auto-translate** list. The official **Captions** patch manages that list.
- If captions are missing or slow to appear, check that the video has subtitles and that the API and network are available. You can export diagnostics from the AI caption settings and share a redacted copy when reporting a problem.
- To update the patch, refresh the remote source in Manager or download the new `.mpp` for Desktop, then patch YouTube again. Reuse the same signing key to install it over the existing app and keep your data.

## Available patches

The table below is generated from the latest published patch metadata.

<!-- PATCHES_START EXPANDED -->
> **[v2.1.1](https://github.com/YYDarlinker/morphe-ai-caption-translator/releases/tag/v2.1.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;1 patch total
<details open>
<summary>📦 YouTube&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 🧪&nbsp;21.50.524 | 🧪&nbsp;21.49.128 | 🧪&nbsp;21.47.485 (2.7.0 only) | 21.35.448 |
| :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [AI caption translator](#ai-caption-translator) | Translates the selected YouTube Auto-translate language in real time through your OpenAI-compatible API. |  |

</details>

<!-- PATCHES_END -->

## Development and license

See the [documentation index](docs/README.md), the [development guide](docs/DEVELOPMENT.md) and the [release process](docs/RELEASING.md).

Anchored AI Captions is independently maintained by YYDarlinker and licensed under GPLv3.
