# Edits Morphe Patches

Open-source client-side **Morphe** patches for **Edits, an Instagram app** (`com.instagram.basel`).

## About

Client-side patches for **Instagram Edits** (`com.instagram.basel`) focused on creator control, typography freedom, clean UX, and privacy:

- **Unrestricted audio export** — bypasses client-side copyright audio blocks when exporting or saving videos locally.
- **Export Instagram fonts** — long-press any font in the text editor font picker to save it to `Download/Edits Fonts/` or share it as `.ttf`/`.otf`.
- **Unlock custom font import and gated fonts** — unlocks custom font imports and gated typography presets.
- **Hide update banner** — removes annoying update prompts and banners inside the app.
- **Disable telemetry** — disables client telemetry and analytics reporting.
- **Restore Meta signature trust** — restores Meta app signature verification checks for patched builds.

## How to use

Click the button below to add this source directly to **Morphe Manager**, or copy the repository URL manually:
`https://github.com/supSugam/edits-morphe-patches`

<a href="https://morphe.software/add-source?github=supSugam/edits-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

### Target compatibility

- **Package:** `com.instagram.basel`
- **Target version:** `410.0.0.62.71` (`versionCode 861001207`)
- **Architecture:** `arm64-v8a` (`minSdk 28`)

## Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/supSugam/edits-morphe-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**6 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.instagram.basel" width="24" height="24" align="absmiddle" alt=""> [**Edits**](PATCHES.md#edits-cominstagrambasel) | 6 | `410.0.0.62.71` | [`com.instagram.basel`](https://play.google.com/store/apps/details?id=com.instagram.basel) |
<!-- PATCHES_END -->

## Building locally

- Run `./gradlew buildAndroid`
- Find the built `.mpp` bundle in `patches/build/libs/patches-*.mpp`
- Apply the bundle using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more details.

## Contributing

- Work on `dev` for changes intended for prereleases and testing, or open pull requests against `main` / `dev`.
- Releases are automated via GitHub Actions using conventional commits (`feat:`, `fix:`, `perf:`, `bump:`).

## License

supSugam Edits Patches are licensed under the [GNU General Public License v3.0](LICENSE).
