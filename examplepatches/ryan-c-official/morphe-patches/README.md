# morphe-patches

Custom [Morphe](https://morphe.software) patch sources. Consumable by Morphe Manager as a
third-party patch source.

## Add this source

In Morphe Manager → Sources → Add source, paste:

```
https://morphe.software/add-source?github=ryan-c-official/morphe-patches&name=Ryan%27s%20Patches
```

The manager fetches `patches-bundle.json` from `main`, follows `download_url` to the release
asset, verifies it against `public_key`, and installs it.

## Patches

| Patch | App | What it does |
|---|---|---|
| Raise uploaded image quality | Perplexity `ai.perplexity.app.android` | Keeps uploaded images at full resolution (8192 px cap instead of 1080/512/1024) and JPEG quality 100 instead of 80/85. |

## Repo layout

```
patches/
  patch-bundle.properties              version + required patcher version
  src/main/kotlin/.../perplexity/      patch sources
scripts/
  SignBundle.java                      Ed25519 signer, mirrors PatchBundleSignature
  WriteBundleJson.java                 writes patches-bundle.json
  make-bundle-json.sh                  wrapper for the above
build.sh                               compile -> dex -> sign -> .mpp
patches-bundle.json                    what the manager reads from main
morphe-signing.pub                     Ed25519 public key the manager pins
CHANGELOG.md
```

## Building

```
./build.sh                              # -> build/morphe-patches-<version>.mpp
scripts/make-bundle-json.sh             # -> patches-bundle.json
```

Requirements (all under `/opt/data/home/.apkmod` on this sandbox):

| tool | path |
|---|---|
| Kotlin 2.5.0 | `lib/kotlin/kotlinc/bin/kotlinc` |
| JDK 17 (class file 61) | `jdk` |
| d8 9.6.0 | `lib/r8.jar` |
| patcher API + BouncyCastle | `lib/morphe-desktop-all.jar` |
| signing key (never committed) | `keystore/morphe-patches.pem` |

## What makes a bundle loadable

Morphe Manager loads patches from **dex**, not class files:

- `classes.dex` must exist and be non-empty, or the manager rejects the bundle with
  `Patch bundle is missing dex entries` before it can list anything.
- `META-INF/morphe/patch-classes` lists one `*PatchKt` FQCN per line after
  `version=1` / `max-class-file-version=61`.
- Class files must be Java 17 (`61`). The manager's own classes are `65` and run on JDK 21,
  but bundles compiled above 61 are rejected.
- The manifest needs `Patcher-Version`; a bundle declaring a newer patcher than the manager
  ships is refused rather than silently mispatching.
- The signature is Ed25519 over the whole archive, appended as a zip comment, verified by
  `PatchBundleSignature`. Unsigned bundles install only while a source has no pinned key —
  the first signed bundle pins it permanently.

## Signing key

The private key lives at `/opt/data/home/.apkmod/keystore/morphe-patches.pem` (mode 0600) and is
never committed. `morphe-signing.pub` holds the public half — rotating it requires users to
re-trust the source.
