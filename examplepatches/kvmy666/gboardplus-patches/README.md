# Gboard+ patches

Gboard+ patches add practical extras to Gboard through a Morphe patch. This is an independent GPLv3 project, not affiliated with Google or the Morphe project.

## Add to Morphe

[Add to Morphe](https://morphe.software/add-source?github=kvmy666/gboardplus-patches)

Or add this URL manually in Morphe Manager:

```
https://github.com/kvmy666/gboardplus-patches
```

## Supported Gboard

| Field | Value |
| --- | --- |
| Package | `com.google.android.inputmethod.latin` |
| Version | `18.6.7.1002251336-release-arm64-v8a` |
| Version code (arm64-v8a) | `176071990` |
| File type | APKM bundle |

Get exactly this version from [APKMirror](https://www.apkmirror.com/apk/google-inc/gboard/): choose the version above and download the APKM bundle (not a single APK). Other versions are not supported.

## Install

- **Root (mount):** Morphe Manager mounts the patched app over the installed Gboard. Google's original Gboard stays on the device and is used again if the patch is turned off.
- **Non-root:** the patched app replaces Google's Gboard, so uninstall Gboard first. Android will not update it in place because the patched build uses a different signing key.

Patched in Morphe Manager, the single `Gboard+` patch is enabled by default.

## Features

- Toolbar under the keyboard
- Clipboard history
- Trackpad
- Select tools (select all and select mode)
- Undo (toolbar button and shake)
- Gboard+ settings inside Gboard's settings screen

## LSPosed module

If you use the Gboard+ LSPosed module, turn it off while using this patched build. Both provide the toolbar, and running both is unnecessary.

## License

This project is licensed under the GNU General Public License v3.0 (GPLv3). See [LICENSE](LICENSE) and [NOTICE](NOTICE). Icon licences are listed in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
