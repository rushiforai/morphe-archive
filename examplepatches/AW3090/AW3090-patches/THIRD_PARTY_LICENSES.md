# Third-party licenses and credits

AW3090 Patches is based on [Nich87 Patches](https://github.com/Nich87/nich87-patches) and the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).
The [patch list generator](patches/src/main/kotlin/util/PatchListGenerator.kt)
is copyright 2025 Morphe. The project uses [GPLv3](LICENSE) with the naming
restrictions in [NOTICE](NOTICE).
The components below retain their own licenses and notices.

In Apple Music, open **Settings → AW3090 Patches → Third-party licenses** to
read the original documents offline. The entry appears when you apply any of
the patches below, including USB DAC bit-perfect output on its own.

The `.mpp` bundle contains this index, `LICENSE` and `NOTICE` in `licenses/`.
Each patch below copies those three files to `assets/voidhack/licenses/` and
includes its own documents in the directory shown below. Both archives can
be opened as ZIP files.

| Apple Music patch | Directory in the `.mpp` | Directory in the patched APK |
| --- | --- | --- |
| On-device pronunciation guides | `applemusic/lyrics/kuromoji/META-INF/` | `assets/voidhack/lyrics/kuromoji/` |
| USB DAC bit-perfect output | `applemusic/quality/notices/` | `assets/voidhack/quality/` |
| Spotify Canvas | `applemusic/canvas/notices/` | `assets/voidhack/canvas/` |
| On-device vocal separation | `applemusic/sing-runtime/notices/` | `assets/voidhack/sing/` |

## Spotify Canvas data sources

The Spotify Canvas patch bundles no Canvas videos and no Spotify code or SDK.
It requests them from Spotify while you use the app:

| Data | Source |
| --- | --- |
| Sign-in and access token | Spotify web pages (`accounts.spotify.com`, `open.spotify.com`) in an in-app WebView |
| Track matching by title, artist and duration | `api-partner.spotify.com/pathfinder` |
| Canvas video address | `spclient.wg.spotify.com/canvaz-cache` |
| Synced lyric line under the artist name | Apple Music lyrics, or [LRCLIB](https://lrclib.net) |

These Spotify endpoints are internal and undocumented. Using them is not
authorized by Spotify, and they may change or stop working at any time.
Canvas videos belong to their respective rights holders. AW3090 Patches is not
affiliated with or endorsed by Spotify.

## Kuromoji and IPADIC

The pronunciation patch uses [Kuromoji](https://github.com/atilika/kuromoji)
(`kuromoji-core` and `kuromoji-ipadic`), copyright 2010–2015 Atilika Inc. and
contributors, under the [Apache License 2.0](https://github.com/atilika/kuromoji/blob/0.9.0/LICENSE.md).
The authors are Gaute Lambertsen, Masaru Hasegawa and Christian Moen.
[CONTRIBUTORS.md](https://github.com/atilika/kuromoji/blob/0.9.0/CONTRIBUTORS.md)
also credits Dawid Weiss, Gerrard Hocks, Yong-woon Lee and Yungho Yu.

The patch bundles the tokenizer. Japanese readings require a separate dictionary
download from [Maven Central](https://repo.maven.apache.org/maven2/com/atilika/kuromoji/kuromoji-ipadic/).
The MeCab IPADIC data carries the Nara Institute of Science and Technology
(NAIST) notice and ICOT Free Software terms, including the no-warranty provision.
See [NOTICE.md](https://github.com/atilika/kuromoji/blob/0.9.0/kuromoji-ipadic/NOTICE.md)
alongside `LICENSE.md` and `CONTRIBUTORS.md` in the archive.

## Decent USB Audio

The bundled USB audio driver adapts
[`decent-usb-audio-driver` from decent-player](https://github.com/Ma145/decent-player/tree/main/libs/decent-usb-audio-driver), copyright 2026
Marcelo Silva. See the [MIT license and attribution](patches/src/main/resources/applemusic/quality/notices/LICENSE-DecentUsbAudio.txt).

## ONNX Runtime and UVR-MDX-NET 3

Vocal separation bundles [ONNX Runtime for Android](https://github.com/microsoft/onnxruntime),
copyright Microsoft Corporation. See the [MIT license](patches/src/main/resources/applemusic/sing-runtime/notices/LICENSE-ONNXRuntime.txt)
and the [third-party notices for ONNX Runtime](patches/src/main/resources/applemusic/sing-runtime/notices/ThirdPartyNotices-ONNXRuntime.txt).

**Prepare model** downloads [UVR-MDX-NET 3](https://github.com/TRvlvr/model_repo/releases/tag/all_public_uvr_models)
separately. Credit goes to Ultimate Vocal Remover (UVR) and its core developers
Anjok07 and aufr33, as requested in [UVR’s MIT attribution guidance](https://github.com/Anjok07/ultimatevocalremovergui/tree/v5.6#license).
UVR’s [current guidance](https://github.com/Anjok07/ultimatevocalremovergui#license)
distinguishes model licenses from the license for its code.
The [model notice](patches/src/main/resources/applemusic/sing-runtime/notices/NOTICE-UVR-MDX-NET.txt)
records the original filename, the [download mirror’s filename](https://huggingface.co/Francasio/sing-android-weights-db/blob/988da1f91b7941690aefa892c44cb4ffe5af8f8c/UVR_MDXNET_1_9703.onnx)
and the SHA-256 digest. [Sing for Android](https://github.com/22cms/sing-for-android/tree/v1.2)
served as a model compatibility reference.

## Other credits

- The [Liquid Glass shaders](extensions/extension/src/main/java/app/voidhack/extension/applemusic/glass/GlassShaders.java) port QuartzCore shader effects to Android. The reference files do not specify a license.
- The settings page uses the [GitHub mark](https://github.com/logos) for links to GitHub.
- External lyrics come from [LRCLIB](https://lrclib.net). Recommendations use [MusicBrainz data](https://musicbrainz.org/doc/About/Data_License) and optional release credits from Discogs. See the [Discogs attribution and API terms](DEVELOPMENT.md#music-recommendations).

## apple-music-rust (reverb)

- Project: apple-music-rust, https://github.com/cheditx/apple-music-rust
- Author account: https://github.com/cheditx
- Copyright (c) 2026 apple-music-rust contributors
- Source file: `crates/am-audio/src/effect.rs`
- Design credit given by that file: a feedback delay network after J. Stautner and M. Puckette
- Changes: ported from Rust to Java (`effects/Reverb.java`) for Android
- License: MIT OR Apache-2.0; used here under the MIT License:

```
MIT License

Copyright (c) 2026 apple-music-rust contributors

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
