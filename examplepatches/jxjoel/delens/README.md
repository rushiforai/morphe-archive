# Lens Enhanced

**DeLens** · Android · [GPLv3](LICENSE) · [Privacy](PRIVACY.md)

Capture or share a photo, adjust the crop and choose where to search.
With the default patches, the image stays in review until you tap Search.
QR and barcode detection runs on the device.

## Install

**[Add to Morphe](https://morphe.software/add-source?github=jxjoel/delens)** <!-- source-link -->

1. Install [Morphe Manager](https://morphe.software/). Use the link above after release and confirm the source.
2. Select your own unmodified **Google Lens 1.18.250731009** single arm64 APK (250731009). [Check the input](docs/research.md).
3. Keep the defaults for DeLens. Patch, sign and install the result. Keep the same signing key for updates.

The default ID is `app.lensenhanced.delens`. Earlier IDs keep separate settings.
Untick **Change package name** only if the original ID is available.

## Preview

| Camera | Review and crop | Settings |
|:---:|:---:|:---:|
| Screenshot pending | Screenshot pending | Screenshot pending |

## Patches

| Name | Description | Default |
|---|---|:---:|
| AMOLED review screen | Use a black background in the local review interface. | On |
| Allow screenshots | Allow screenshots and screen recording in Lens Enhanced review, its dialogs and local camera. Other apps and system policies are unchanged. | On |
| Bing Visual Search | Experimental Bing form upload. Open validated results in a Custom Tab. | On |
| Change package name | Install as DeLens alongside Lens. Use a unique package name. Untick to keep the original package and app name. | On |
| Compact review screen | Hide the introductory help and shorten local controls. Keep destination warnings. | On |
| Google Lens | Add Google Lens to the provider box. Only Search shares the cropped JPEG with the installed Google app. Requires a compatible image receiver. | On |
| Liquid glass (translucent fallback) | Adds Settings → Liquid glass. Starts on when patched. Translucent camera controls and review sheet, without live blur or refraction. | On |
| Local camera | Open directly in the rear camera. Capture the preview for local cropping. Only the separate Search button sends a photo. | On |
| Offline QR and barcode scan | Automatically detect QR codes and barcodes offline in the camera and on gallery images. Results appear as a chip. Links open only after a tap. | On |
| Offline only | Remove INTERNET and all online options, including the browser shortcut. Overrides provider selections. Includes local code scanning. | Off |
| Reduce launcher telemetry | Remove advertising ID and GServices permissions, measurement services and the Primes receiver. Does not change other apps. | On |
| Search provider selector | Review shared or picked images full screen. Adjust the crop and choose a patched provider. Only the named Search button sends the cleaned selection. | On |
| Strict privacy mode | Remove stock startup, secondary activities and background components. Google photo sharing requires the separate Google Lens patch and a Search tap. | On |
| TinEye website | Open the TinEye website manually. No pixels, files or search terms are sent by the patch. | On |
| Yandex Images | Send the reviewed JPEG directly to Yandex. Open results in a Custom Tab. | On |

## Known limitations

- Experimental target. Installation, live services and network behavior need [device checks](docs/testing.md). This project is **not affiliated with Google**.
- Google Lens requires a compatible Google app. Search grants it temporary access to the crop. Browsers and providers control subsequent processing.
- A system copy of Lens can reserve its original ID even after per-user removal. Keep the rename patch for side-by-side installation.
- Keep **Search provider selector** and **Strict privacy mode** for the reviewed path. Stock components can run without them. Screenshots are enabled by default.
- Camera capture uses a preview frame. Browser sheet support varies. Upload Retry can resend a crop.

[Build](docs/build.md) · [Release setup](docs/release.md) · [Provider details](docs/providers.md) · [Security](SECURITY.md) · [Review notes](AUDIT.md)

## Credits

Thanks to the Morphe template authors, AKS-Labs for CircleToSearch, and the
ZXing, JetBrains, Lucide, Feather and Material Color Utilities contributors.
Development and review were AI-assisted.
[All sources and licences](THIRD_PARTY_NOTICES.md) · [Naming terms](NOTICE)
