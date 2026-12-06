<p align="center">
  <img src="assets/apk-patches.svg" alt="apk-patches logo" width="160" height="160">
</p>
<h1 align="center">apk-patches</h1>
<p align="center"><strong>Signed patches for Android apps, for Morphe and Reseam.</strong></p>
<p align="center">
  <a href="https://github.com/edbfi/apk-patches/blob/main/LICENSE">
    <img src="https://img.shields.io/badge/license-AGPL--3.0--or--later-blue?style=flat" alt="License: AGPL-3.0-or-later">
  </a>
  <a href="https://github.com/JetBrains/kotlin" title="Kotlin source">
    <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=flat&amp;logo=kotlin&amp;logoColor=white" alt="Kotlin">
  </a>
  <a href="https://github.com/MorpheApp/morphe-patcher" title="Morphe Patcher framework source">
    <img src="https://img.shields.io/badge/Morphe-1C1B1F?style=flat" alt="Morphe">
  </a>
  <a href="https://android.googlesource.com/platform/manifest" title="Android Open Source Project source manifest">
    <img src="https://img.shields.io/badge/Android-3DDC84?style=flat&amp;logo=android&amp;logoColor=black" alt="Android">
  </a>
  <a href="https://github.com/edbfi/apk-patches/actions/workflows/ci.yml?query=branch%3Amain"><img src="https://img.shields.io/github/actions/workflow/status/edbfi/apk-patches/ci.yml?branch=main&amp;event=push&amp;label=CI&amp;style=flat" alt="CI"></a>
</p>

## Supported apps

| App | Package | Morphe | Reseam preview |
| --- | --- | --- | --- |
| rif is fun | `com.andrewshu.android.reddit` | [12 patches](docs/rifisfun.md) | [12 patches](docs/rifisfun.md) |
| Sync for Reddit | `com.laurencedawson.reddit_sync` | [15 patches](docs/syncforreddit.md) | [15 patches](docs/syncforreddit.md) |

## Install

Patch a fresh copy of the original APK for the version listed on the app's page.
Follow the [Morphe](docs/install/morphe.md) or [Reseam preview](docs/install/reseam.md) guide.

**Updating?** Keep the app installed, sign the new APK with the same key and reuse your **Spoof client** settings
(OAuth client ID, redirect URI and User-Agent) to preserve your data and Reddit login.

ReVanced patches are retired. Through `0.x`, the ReVanced Manager feed points to the signed
[v0.4.0 archive](https://github.com/edbfi/apk-patches/releases/tag/v0.4.0). [Import your signing key in Morphe](docs/install/morphe.md#already-have-a-patched-version).

## Support

[Report a patch or app problem, or request a patch](https://github.com/edbfi/apk-patches/issues/new/choose).
For Manager or CLI issues, contact [Morphe](https://github.com/MorpheApp) or [Reseam](https://github.com/Reseam).

## Contribute

Build commands, patch rules and commit conventions are in [AGENTS.md](AGENTS.md).

## License

Original code and artwork by edbfi are licensed under the [GNU Affero General Public License](LICENSE),
version 3 or (at your option) any later version (`AGPL-3.0-or-later`).

The vendored [REA skill](.agents/skills/reverse-engineer-anything.LICENSE) remains MIT-licensed. The Gradle
wrapper remains Apache-2.0-licensed, and dependencies retain their respective licenses.
