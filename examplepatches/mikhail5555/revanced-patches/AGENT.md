# Working on these patches

One `.mpp` bundle with patches for two apps. The patches change the bytecode of the original app.

## Where things are

- `src/`: the patches (Kotlin, run in the patch manager). `app/cleanplaats` is Marktplaats, `app/pepper` is Pepper.
- `extension/`: Java that is added to Marktplaats and runs inside it: `ListingFilter` (hiding, loading more), `PageLoader` (pages in parallel), `MicroGMaps`.
- `stubs/`: empty versions of Android and Marktplaats classes, only to compile the extension. Add a class or method here when the extension needs a new one.
- `test/`: runs the patched Marktplaats code on a normal computer against a fake server.
- `VERSION`: the bundle version.

## Build and test

Set these to where you downloaded the tools (versions that work): `MORPHE` (morphe-desktop 2.8.0 all.jar), `D8` (jadx-1.5.1-all.jar or r8.jar), `KOTLINC` (Kotlin 2.5.0), `APKTOOL` (2.11.1), `DEX2JAR` (dex-tools 2.4 folder). Needs JDK 21 and Python 3. Optional: `MICROG_APK` (Morphe MicroG 8) for the map tests.

```sh
./build.sh
test/test.sh Marktplaats.apk Pepper.apk   # patches the apps and converts Marktplaats first, takes minutes
test/test.sh --tests-only                 # after changing only the tests
```

| Test in `test/cases` | Checks |
| --- | --- |
| `SearchTest` | the app's own search code: loading pages, order, totals, sorting, errors |
| `FilterTest` | what each switch hides, also the optional ones, and the homepage |
| `NotificationTest` | the certificate that is sent when registering for notifications |
| `MapsTest` | whether maps come from MicroG-RE or Google |

`test/android` has stand-ins for Android and app classes that can't run on a computer, `test/tools` converts the app. Write a test that fails before you fix a bug.

The tests don't cover drawing on screen or the real servers. Try those on a phone.

## Update for a new app version

1. Get the original app and decompile it with jadx and `apktool d`.
2. Change the version in `COMPATIBILITY_MARKTPLAATS` or `COMPATIBILITY_PEPPER`, build, and apply the bundle. A patch that no longer fits stops with an error that names it.
3. Marktplaats: the short names change with every version. Look each one up again, in the patches **and** in `test/`:

| Name in 16.23.0 | What it is | How to find it |
| --- | --- | --- |
| `Loo8;->f` | request to the search server | `"lrp/v2/items/fetch"` |
| `Lhfd;->b` | body of a response | return type of the methods of `oo8` |
| `search/api/b;` | handles search responses | `"LrpBffApi.flexibleSearch("` |
| `search/c;`, `->q`, `->S` | view model, its actions, "is loading" | `LrpViewModel$endOfListReached$1` |
| `Lyj9;`, `Lqj9;`, `Lhnf;` | new search, next page, list state | used in `c.q`, and `"SrpListState("` |
| `LrpActivity` `o0`, `v0`, `k0`, `d0`, `e0`, `S`, `U` | show results, "no results", is map, columns, view model, session, adapter | read `LrpActivity` |
| `Lv84;->v` | saved search to search parameters | takes `GetSavedSearchBffResponse` |
| `Ls16;` | Firebase registration | `"X-Android-Cert"` with `"x-goog-api-key"` |

4. Pepper: found by two texts that are not obfuscated, so often only the version needs to change.
5. Compare the patched smali with the original. Only the intended lines should differ.

## Keep in mind

- Find code by texts, types and unobfuscated names where possible, not by short names.
- Extension code must never crash the app: catch everything and fall back to what the app does itself.
- `ListingFilter` switches (`hideTopAds()` and so on) return false. Each patch turns its own switch on.
- When a page is hidden completely, the total must stay the server's total, or the app stops loading.
- `ORIGINAL_CERTIFICATE_SHA1` belongs to the certificate in https://www.marktplaats.nl/.well-known/assetlinks.json (that lists its SHA-256). Check it if notifications stop.
- Only load MicroG code after checking its certificate, as `MicroGMaps` does.
- Use patcher functions that exist in version 2.9.0, the oldest one that UPM may use.
- Never commit APKs, decompiled app code, tokens or signing keys.

## Publish a new version

Patch managers read `patches-bundle.json` in the root of the `main` branch and download the file it points to.

1. Raise `VERSION`. Without a higher version, installed bundles don't update.
2. Run `./build.sh` and the tests.
3. Run `./publish.sh "What changed"`. It writes `patches-bundle.json` and `bundle/`.
4. Commit and push to `main`.

Don't also make GitHub releases with an `.mpp` file: UPM prefers a release over `patches-bundle.json`, so it would stay on that release when a newer version is only pushed.
