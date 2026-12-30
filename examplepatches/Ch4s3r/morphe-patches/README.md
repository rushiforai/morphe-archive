# 👋🧩 Ch4s3r Morphe Patches

Personal Morphe patches.

## ❓ About

Personal patches for apps I use.

| App | Patch | What it does |
|-----|-------|--------------|
| getcards (`io.cards.getcards`) | Authenticator code prompt | Asks for the authenticator app (TOTP) code when logging in. The stock app has no code field and rejects accounts with authenticator 2FA as "wrong email or password". |
| ÖBB (`at.oebb.ts`) | Reserved coach location | Shows the reserved coach and seats under the train on the ticket, plus the platform, sector and position of the coach in the train, using the live train formation from ÖBB Live. Below it, a plan of the reserved coach marks your seats, from ÖBB's seat map (fetched automatically for your reservation, including Railjets) or, when ÖBB has no seat map for that day, a matching coach layout learned earlier on your device. The seating stays on screen while the card refreshes, so it no longer blanks out mid-load. |
| Pizzapp (`fisico.pizzapp`) | Remove GDPR consent popup | Stops the Google UMP / GDPR consent dialog from appearing on launch so the app opens straight to the menu. Reports consent as already obtained; client-side only. |

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/Ch4s3r/morphe-patches

<a href="https://morphe.software/add-source?github=Ch4s3r/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/Ch4s3r/morphe-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**3 patches** across **3 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**getcards**](PATCHES.md#getcards-iocardsgetcards) | 1 | `6.3.1` | [`io.cards.getcards`](https://play.google.com/store/apps/details?id=io.cards.getcards) |
| 2 | [**Pizzapp**](PATCHES.md#pizzapp-fisicopizzapp) | 1 | `1.9.8.0` | [`fisico.pizzapp`](https://play.google.com/store/apps/details?id=fisico.pizzapp) |
| 3 | [**ÖBB**](PATCHES.md#öbb-atoebbts) | 1 | `5.2645.0.2313.27159` | [`at.oebb.ts`](https://play.google.com/store/apps/details?id=at.oebb.ts) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Enter the dev environment with `devenv shell` (JDK 21 and Android SDK 36). The Morphe Gradle plugin comes from GitHub Packages, so set `GITHUB_ACTOR` and a `GITHUB_TOKEN` with `read:packages`.
- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Ch4s3r Patches are licensed under the [GNU General Public License v3.0](LICENSE)
