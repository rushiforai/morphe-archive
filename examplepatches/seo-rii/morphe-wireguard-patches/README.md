# Unofficial app-local WireGuard patches for Morphe

The [v2.8.1 release](https://github.com/seo-rii/morphe-wireguard-patches/releases/tag/v2.8.1)
includes app-local WireGuard proxy patches for YouTube and YouTube Music. It is
an independent, experimental build based on the Morphe Patches `main` branch
at `99002f12e624a9003d5379faf25a22adb9d04aa1`. That commit contains the
official v2.8.0 release and its published patch metadata.

## Add this source in Morphe

Open [Add this patch source](https://morphe.software/add-source?github=seo-rii/morphe-wireguard-patches)
on Android, or add `https://github.com/seo-rii/morphe-wireguard-patches` under
**Morphe → Sources → + → Remote**. Update the source, then patch and reinstall
the target app. Use one patch source per app because this bundle already
includes the upstream patches.

Morphe selects both `Network proxy` and `WireGuard proxy (experimental)` by
default when patching either app. Both routing settings default to off inside the
patched apps. To start WireGuard routing, import a supported `.conf`, enable
WireGuard, and restart. YouTube and YouTube Music store their profiles
independently. The custom settings have English fallback and Korean, Japanese,
simplified and traditional Chinese, Spanish, French, German, and Brazilian
Portuguese translations.

## Supported scope

- The proxy routes intercepted requests through a userspace WireGuard stack.
  Unhooked requests and separate processes may use other routes. A ready local
  proxy only confirms that its listener is available.
- Universal APKs can include both 32-bit and 64-bit libraries. Patching keeps all
  original app ABIs. WireGuard routing requires a 64-bit `arm64-v8a` or
  `x86_64` process. Use a regular APK installation.
- Profiles support one interface and one peer, with numeric endpoint and DNS
  addresses. The DNS address must be covered by `AllowedIPs` and match an
  interface address family.
- See the [v2.8.1 validation report](docs/wireguard-upstream-2.8.1.md) for tested
  behavior and the [device checklist](docs/wireguard-device-acceptance.md) for
  target-app checks.

## Release files and source

- `morphe-wireguard-youtube-music-preview-2.8.1.mpp` is the unsigned patch bundle.
- `morphe-wireguard-prototype-source.zip` contains the corresponding source,
  pinned public dependency snapshots, build instructions, and licenses.
- `RELEASE-SHA256SUMS.txt` lists SHA-256 hashes for both files.

The [review patch](wireguard-prototype.patch) applies to the upstream `main`
commit above. The source archive records the exact source commit and dependency
pins in `SOURCE-PROVENANCE.json`.
[Frozen custom source](https://github.com/seo-rii/morphe-patches/tree/62786b8eb27484996541dd293deda0bf0b335b06)

See the [source build instructions](docs/wireguard-source-build.md) and
[archive packager](scripts/package-wireguard-source.py).

The bundled libass JNI library has an upstream archive with locked dependency
sources, licenses, and relink objects. [Download libass-jni 0.1.2 source and relink files](https://github.com/MorpheApp/libass-jni/releases/download/v0.1.2/libass-jni-0.1.2-source.tar.gz).

The project preserves the original [GPL-3.0 license](LICENSE), [NOTICE](NOTICE),
and dependency notices. The previous [v2.8.0 release](https://github.com/seo-rii/morphe-wireguard-patches/releases/tag/v2.8.0)
and its [validation report](docs/wireguard-upstream-2.8.0.md) remain available.
