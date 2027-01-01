# Prism Patches

Save posts from NewX on Android to your own Prism instance. Prism Patches is an independent Morphe patch source that can be applied alongside upstream Piko. [Prism](https://github.com/annalhq/prism) · [Morphe](https://morphe.software/)

## Current support

<!-- PATCHES_START -->
> **[v1.1.1](https://github.com/annalhq/prism-morphe-patches/releases/tag/v1.1.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**NewX**](PATCHES.md#newx-comtwitterandroid) | 1 | `experimental 12.54.3-prod.01`, `experimental 12.53.0-prod.01` | [`com.twitter.android`](https://play.google.com/store/apps/details?id=com.twitter.android) |
<!-- PATCHES_END -->

## Install with Morphe Manager

1. Add Piko and Prism as separate patch sources. Import a [locally built](#build-locally) Prism `.mpp` from **Patch sources** or use the Prism GitHub source once a release is available. [Add Piko](https://morphe.software/add-source?github=crimera/piko) · [Add Prism](https://morphe.software/add-source?github=annalhq/prism-morphe-patches)
2. Turn on **Experimental app versions** for the Prism source. In Expert mode, select both sources for a supported stock NewX arm64 XAPK. Enable **Prism inline action** and Piko’s NewX settings, then patch and install. [Morphe patch source guide](https://github.com/MorpheApp/morphe-manager/blob/main/docs/patch-sources.md)
3. Generate a pairing code in **Account** on your Prism instance. In NewX, open **Piko Settings → Prism → Connection**, enter a device name, paste the code, and tap **Connect**.

Use **Connection** to rename the device, test the connection, or disconnect. The settings screens require a compatible Piko settings host. [Compatibility and validation](COMPATIBILITY.md)

## Save a post

Tap **Save to Prism** to queue a background save. On the inline button, press and hold to replace the suggested title, optionally **Add tag**, then tap **Save** or use the keyboard’s **Done** action. A filled icon marks posts confirmed by Prism during this session.

Set **Piko Settings → Prism → Title template** to customize quick saves. Tap `{username}` or `{display_name}` to insert a field. For example, `twt by {username}` becomes `twt by @example`.

## Placement

Choose **Inline action placement** in Morphe Manager when patching.

| Mode | Behavior |
| --- | --- |
| Replace Grok (default) | Uses the inline Grok slot where available. |
| Add dedicated Prism action (experimental) | Keeps Grok and adds Prism on supported main post rows with room for a 48 dp target. |
| Disabled | Leaves the post row unchanged. |

Under **Piko Settings → Prism**, toggle **Replace Grok** or **Show Prism button** and restart NewX to turn the installed mode off or on. Changing modes requires repatching.

**Show in share menu** is a separate Morphe option, off by default. It works with any inline mode. Leave at least one placement enabled to use Prism.

## Build locally

Use JDK 21, Android SDK Platform 37.0, and Android SDK Build Tools 36.0.0.

```sh
./gradlew :patches:buildAndroid
```

The bundle is written to `patches/build/libs/patches-*.mpp`. Import the main bundle, excluding the sources and Javadoc archives. [Integration API](extensions/extension/PRISM_API.md) · [NewX action hooks](docs/newx-inline-action-investigation.md)

## License

[GNU General Public License v3.0](LICENSE)
