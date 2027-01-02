<p align="center">
  <img src="assets/museIcon.png" width="96" alt="Muse icon">
</p>

<h1 align="center">Muse Patches</h1>

<p align="center">
  Morphe patches for Muse: side-by-side clone, MC Debug, internal settings long-press, MobileConfig JSON import/export, local trust and crash log copy.
</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=luvztroy/muse-patches"><img src="https://img.shields.io/badge/Add_to-Morphe-1f6feb?style=for-the-badge" alt="Add to Morphe"></a>
  <a href="https://github.com/luvztroy/muse-patches/releases"><img src="https://img.shields.io/badge/Download-Releases-0f172a?style=for-the-badge" alt="Releases"></a>
</p>

## Install

1. Install [Morphe Manager](https://morphe.software).
2. Tap **Add to Morphe** above, or add this repository manually in Morphe Manager under **Sources > +**:

   ```text
   https://github.com/luvztroy/muse-patches
   ```

3. Pick Muse, select the patches you want, and patch the Muse APK.
4. Install the patched APK. The clone installs side-by-side with the stock app, and it is signed with a different key than the original.

You can also download the `.mpp` bundle from [Releases](https://github.com/luvztroy/muse-patches/releases) and import it manually. The remote source updates automatically, imported bundles do not.

## Patches

| Patch | Description |
|---|---|
| Copy crash log | Copies the crash log to the clipboard when the app crashes. |
| Debug settings long-press | Open Internal Settings by long-pressing the top-left menu button. |
| Enable MC Debug | Enable internal settings. |
| Import/export Mobile Config overrides | Copy the app's mc_overrides.json file in and out. |
| Local trust | Relax local caller checks. Reduces caller protection. |
| Side-by-side clone | Change package and app name; fix standalone install. |

All patches are enabled by default.

## Supported version

| App | Package | Version | Bundle |
|---|---|---|---|
| Muse | `com.facebook.aura` | 21.0.0.30.138 | 1.3.11 |

## Notes

- Long-press the top-left menu button in the patched app to open Internal Settings. A normal tap still works as usual.
- MobileConfig overrides can be imported and exported as JSON from the MC Debug menu. Restart the app after importing.
- Local trust relaxes local caller checks so the clone works standalone. This reduces caller protection, so only use it if you understand the trade-off.
- If the app crashes, the crash log is copied to your clipboard so you can paste it into a bug report.

## Building

```bash
./build.sh
```

The bundle is written to `build/libs/muse-patches-1.3.11.mpp`. Set `AUDIT_APK_21=/path/to/muse.apk` to also verify every patch reference resolves in that APK before building.

## License

GPL-3.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).

Not affiliated with Meta or the Morphe project.
