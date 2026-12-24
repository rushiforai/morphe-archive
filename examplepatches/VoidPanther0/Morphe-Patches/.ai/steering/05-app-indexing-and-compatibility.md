# App Indexing and Compatibility

`morphe-patches.software` builds one app card per package. It reads the patch
metadata from `patches-list.json` and scrapes the app icon, title and
description from Google Play using the package ID. A patch that cannot be
attributed to a real package is not indexed, even when it builds and runs.

## Third-party indexer cache vs. official website

`morphe-patches.software` is an external third-party crawler. It caches releases
on its own schedule, so its app cards can lag behind the latest release. The
official site is `MorpheApp/morphe-website`; it is not the same service and may
show a different version.

When an external site shows a stale release:

1. Confirm the local bundle is current:

   ```bash
   ./gradlew buildAndroid
   ./gradlew generatePatchesList
   jq -r '.[].name' patches-list.json | sort -u
   ```

2. Load the MPP with the `morphe-desktop` CLI or with `morphe-manager` on a
   device. If the patches list and versions are correct there, the bundle is
   valid.
3. Compare the external card's version with the latest release tag. If the card
   is older, it is a cache delay.
4. Do not change valid metadata just to force a crawl. Wait for the next crawl
   or contact the third-party site maintainer.
5. If the external card shows a wrong package or title, re-check the Play ID
   mapping in the section below before blaming the crawler.

Local verification is the source of truth. A stale external cache is not a
patch bug.

## Required metadata

## Required metadata

Every app-specific patch must produce a `patches-list.json` entry with:

- a non-empty, unique `name`
- a non-empty `description` that ends with a period
- a non-empty `compatiblePackages` list
- each `compatiblePackages` entry with the exact package name and at least one
  exact version string
- a `minSdk` on every `AppTarget` equal to the APK's `minSdkVersion`

`compatiblePackages = null` or `[]` means universal. Do not use it for a patch
that targets one app. In Morphe 2.9.0 this metadata comes from
`compatibleWith(COMPATIBILITY_<APP>)`, where the `Compatibility` declares
`packageName` and explicit `AppTarget(version = "...")` entries. If a bundle
uses a `CompatiblePackage("<package>", setOf("<version>"))` list form instead,
fill both the package and versions there. Check `docs/4_apis.md` for the API of
the patcher version in use; never mix forms.

## APK package versus Google Play ID

The package in `AndroidManifest.xml` is what the patcher matches. The Play
listing ID is what the indexer scrapes. They are often the same, but not always:

| App | APK package | Play listing ID |
|---|---|---|
| Hamro Patro | `com.hamropatro` | `com.hamropatro.android` |

Always verify both:

```bash
# Manifest package
aapt dump badging "<apk>" | rg "^package:"

# Play listing (open in a browser or fetch it)
# https://play.google.com/store/apps/details?id=<manifest-package>
```

If the manifest package URL does not resolve to the same app, search the Play
Store for the real listing ID and record it.

Rules:

- Declare `Compatibility.packageName` with the APK manifest package, because
  that is what the patcher sees.
- Record the Play listing ID in `analysis/<app>/notes/recon.md` so the indexer
  side can be checked.
- If the Play listing is missing or private, say so in recon. Do not invent an
  ID.
- If two apps share a package or one app ships several form factors, declare one
  `Compatibility` per build with the correct `formFactor`.

## Validating `patches-list.json`

After `./gradlew buildAndroid`:

```bash
./gradlew generatePatchesList
```

Then check every entry:

```bash
# Names must be unique.
jq -r '.[].name' patches-list.json | sort | uniq -d

# Empty name, description or compatibility is a failure.
jq -e '.[] | select(
  ((.name // "") == "") or
  ((.description // "") == "") or
  ((.compatiblePackages // []) == [])
)' patches-list.json
```

Adapt the field names to the actual file shape if the schema differs. The rule
is the same: no empty value, no `null`, no duplicate name.

Version strings must match the APK's `versionName` exactly. Reject empty
strings, `"latest"`, ranges such as `">=1.0"`, and whitespace.

## Namespace detection

Never assume `app.template`. Detect the real package root from the tree:

```bash
find patches/src/main/kotlin -maxdepth 4 -type d
find extensions/extension/src/main/java -maxdepth 4 -type d
```

Write new code under the detected `<group-path>/patches/...` and
`<group-path>/extension/...`. A stale path compiles into the wrong package and
breaks patch discovery.

## Checklist

- [ ] APK manifest package recorded.
- [ ] Play listing ID verified and recorded, or documented as unavailable.
- [ ] `Compatibility` uses the APK package and exact versions.
- [ ] Every `AppTarget` sets `minSdk` from the manifest, never `null`.
- [ ] `compatiblePackages` is non-empty for every app-specific patch.
- [ ] `patches-list.json` names are unique.
- [ ] Descriptions are non-empty.
- [ ] Version strings are exact and well formed.
- [ ] Package root was detected, not hardcoded.
