# 👋🧩 Ch4s3r Morphe Patches

Personal Morphe patches.

## ❓ About

Personal patches for apps I use.

| App | Patch | What it does |
|-----|-------|--------------|
| getcards (`io.cards.getcards`) | Authenticator code prompt | Asks for the authenticator app (TOTP) code when logging in. The stock app has no code field and rejects accounts with authenticator 2FA as "wrong email or password". |
| ÖBB (`at.oebb.ts`) | Reserved coach location | Shows the reserved coach and seats under the train on the ticket, plus the platform, sector and position of the coach in the train, using the live train formation from ÖBB Live. Below it, a plan of the reserved coach marks your seats, from ÖBB's seat map (fetched automatically for your reservation, including Railjets) or, when ÖBB has no seat map for that day, a matching coach layout learned earlier on your device. The seating stays on screen while the card refreshes, so it no longer blanks out mid-load. |
| Pizzapp (`fisico.pizzapp`) | Remove GDPR consent popup | Stops the Google UMP / GDPR consent dialog from appearing on launch so the app opens straight to the menu. Reports consent as already obtained; client-side only. |
| Beeper (`com.beeper.android`) | Unlock merged chats | Removes the free-tier limit on how many chats can be merged **and completes each merge locally**. Beeper normally leaves a new merge's room union `dormant`, waiting for a paid server confirmation that never arrives on a free account, so the merged chat never appears. The patch forces the quota to report an unlimited maximum and injects a background watcher (started from `BooperApplication.onCreate`) that promotes any pending union itself: it marks the Signal side as the primary/active network, flags its preview as merged, hides the other networks' duplicate inbox rows, and **repoints every member room's `relatedChatId` to the primary chat so both networks' messages interleave into one real timeline** (Beeper loads a chat's messages by `relatedChatId`, so this is the same join a paid, server-confirmed merge produces). Fully client-side; no server calls. |
| Recipe Keeper (`com.tudorspan.recipekeeper`) | Unlock Recipe Keeper Pro | Unlocks all Pro features — unlimited recipes (past the 20-recipe free cap) and cross-device sync. Recipe Keeper is a .NET-for-Android app: the patch rewrites the `IsPro` and `MaxRecipes` licensing checks in the `RecipeKeeper.Core` managed assembly inside `libassembly-store.so`. The app's AOT startup images are left in place, as it does not start without them. The patch also makes the .NET runtime read its assemblies from `base.apk`, so it works with root mount when the app is installed as split APKs. Client-side only, for testing on your own device. |
| My Recipe Box (`fr.recettetek`) | Unlock all features | Unlocks every premium feature by pinning the app's premium state to purchased: the RevenueCat-driven premium state setter always reports premium and the state starts out premium, so every feature gate reads an active licence (the plan menu shows Premium and the upgrade prompts disappear). Anchored on stable app strings and the unminified `MyApplication` class, so it keeps applying to future releases. Client-side only, for testing on your own device. |

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/Ch4s3r/morphe-patches

<a href="https://morphe.software/add-source?github=Ch4s3r/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.5.0](https://github.com/Ch4s3r/morphe-patches/releases/tag/v1.5.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**6 patches** across **6 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Beeper**](PATCHES.md#beeper-combeeperandroid) | 1 | `4.66.2` | [`com.beeper.android`](https://play.google.com/store/apps/details?id=com.beeper.android) |
| 2 | [**getcards**](PATCHES.md#getcards-iocardsgetcards) | 1 | `6.3.1` | [`io.cards.getcards`](https://play.google.com/store/apps/details?id=io.cards.getcards) |
| 3 | [**My Recipe Box**](PATCHES.md#my-recipe-box-frrecettetek) | 1 | `8.11.7` | [`fr.recettetek`](https://play.google.com/store/apps/details?id=fr.recettetek) |
| 4 | [**Pizzapp**](PATCHES.md#pizzapp-fisicopizzapp) | 1 | `1.9.8.0` | [`fisico.pizzapp`](https://play.google.com/store/apps/details?id=fisico.pizzapp) |
| 5 | [**Recipe Keeper**](PATCHES.md#recipe-keeper-comtudorspanrecipekeeper) | 1 | `3.46.1.0` | [`com.tudorspan.recipekeeper`](https://play.google.com/store/apps/details?id=com.tudorspan.recipekeeper) |
| 6 | [**ÖBB**](PATCHES.md#öbb-atoebbts) | 1 | `5.2645.0.2313.27159` | [`at.oebb.ts`](https://play.google.com/store/apps/details?id=at.oebb.ts) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Enter the dev environment with `devenv shell` (JDK 21 and Android SDK 36). The Morphe Gradle plugin comes from GitHub Packages, so set `GITHUB_ACTOR` and a `GITHUB_TOKEN` with `read:packages`.
- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

### 📱 Testing patches in an emulator

Every patch gets an end-to-end emulator test under `emulator-tests/`, driven entirely from the dev environment (`devenv --profile emulator shell`, which provides the Android emulator, system image, Python and the Morphe Desktop CLI):

```bash
devenv --profile emulator shell -- test-myrecipebox path/to/my-recipe-box-8.11.7.apks patches/build/libs/patches-<version>.mpp
devenv --profile emulator shell -- test-recipekeeper path/to/recipekeeper-3.46.1.0.apks patches/build/libs/patches-<version>.mpp
```

The test patches the app with the Morphe Desktop CLI, installs it in an Android emulator, and checks the unlocked feature in the app's UI (for My Recipe Box: the plan menu must show Premium instead of Free). `--keep-emulator` leaves the emulator running, which makes the next run faster; the first run prepares the emulator and saves a snapshot. New apps: copy `emulator-tests/myrecipebox.py`, adapt the constants and the assertion, and add a `scripts.test-<app>` entry in `devenv.nix`.

## 📜 License

Ch4s3r Patches are licensed under the [GNU General Public License v3.0](LICENSE)
