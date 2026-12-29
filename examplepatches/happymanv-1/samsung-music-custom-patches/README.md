# Samsung Music Custom Patches

An independent community-made **Morphe patch source** that gives Samsung Music a cleaner, more modern look while keeping the familiar music experience.

This is a third-party project maintained separately from Samsung and the Morphe team. It is not an official Samsung or Morphe product.

**Target app:** Samsung Music  
**Android package:** `com.sec.android.app.music`  
**Verified version:** `16.2.46.0` (`1624600200`)

<a href="https://morphe.software/add-source?github=happymanv-1/samsung-music-custom-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add this patch source to Morphe" height="48">
</a>

Or add the repository manually in Morphe Manager:

```text
https://github.com/happymanv-1/samsung-music-custom-patches
```

## What you get

The bundle contains five independent, user-selectable patches. The three visual patches and **Custom Library Header** are enabled by default; **Non-One UI Compatibility** is optional and disabled by default. You can enable or disable every patch separately in Morphe Manager.

### 1. Redesigned Full Player

Modern Full Player with dynamic album-art colors, synced inline lyrics, floating hearts animation, and rounded glass controls.

The complete Full Player experience combines the redesigned player, synchronized lyrics, artwork-aware refinements, and the rounded transport layout.

### 2. Dynamic Library Theme

Calm artwork-tinted matte Library cards with a Theme picker and live preview inside Happy Man settings.

The Library card keeps its rounded shape and offers six styles: Dynamic Matte, Charcoal Matte, Midnight, Warm Dark, Deep Forest, and AMOLED Black. The preview updates as you choose a style.

### 3. Mini Player Liquid Glass

Adds a subtle artwork-tinted frosted glass style to the floating Mini Player.

This is a standalone appearance option, so you can enable or disable it independently of the Full Player and Library themes.

### 4. Custom Library Header

Set a custom title for the Samsung Music Library toolbar from the **Happy Man** settings category. The field is empty by default, so the original **Samsung Music** title remains unchanged. The example text **Happy Man** is only a placeholder; it is not applied unless you type and save a name. Leave the field empty to restore the original title.

### 5. Non-One UI Compatibility

Adds compatibility shims and fallbacks for Samsung Music **16.2.46.0** on non-One UI Android ROMs. Enable this patch alongside whichever visual patches you use when running Samsung Music on a non-One UI device or ROM. It is a separate switch and can be turned off at any time.

Samsung One UI users can leave this patch disabled; it is intended for devices that do not provide Samsung's One UI framework additions.

## Add the source to Morphe Manager

**One tap:** open the [Add to Morphe link](https://morphe.software/add-source?github=happymanv-1/samsung-music-custom-patches). Morphe Manager will ask you to confirm adding this repository as a patch source.

**Manual method:**
1. Open Morphe Manager and go to **Sources**.
2. Tap **+**, choose **Remote**, and enter the repository URL above.
3. Confirm the source, then open it to view the available patches for Samsung Music.

When you add the GitHub repository as a remote source, Morphe Manager can retrieve later bundle updates from the same source.

## Compatibility

- Verified against Samsung Music **16.2.46.0** (`1624600200`).
- Other Samsung Music versions have not been declared compatible unless a future release says so.
- Non-One UI support is provided by the separate **Non-One UI Compatibility** patch. Enable it manually in Morphe Manager only when needed. It has not yet been validated on every non-Samsung ROM/device; reports from different Android vendors and versions are welcome.
- Use a compatible Samsung Music APK in Morphe Manager and review the patch choices before applying them.

## Patch catalogue

<!-- PATCHES_START -->
> **[v1.2.0](https://github.com/happymanv-1/samsung-music-custom-patches/releases/tag/v1.2.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**5 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Samsung Music**](PATCHES.md#samsung-music-comsecandroidappmusic) | 5 | `16.2.46.0` | [`com.sec.android.app.music`](https://play.google.com/store/apps/details?id=com.sec.android.app.music) |
<!-- PATCHES_END -->

## Support and trust

For a bug report or suggestion, use the [GitHub Issues](https://github.com/happymanv-1/samsung-music-custom-patches/issues) page.

This repository is an independently maintained third-party patch source. Community patches are maintained by their authors; Morphe does not review or take responsibility for third-party bundles. Only add sources you trust.

## License

GPL-3.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
