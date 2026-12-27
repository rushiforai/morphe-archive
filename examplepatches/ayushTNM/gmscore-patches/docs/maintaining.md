# Maintaining

## Setup

You need bash, Temurin JDK 21.0.13.1+2 and these pinned files:

| File | SHA-256 |
|---|---|
| [`com.google.android.gms-252432038.apk`](https://github.com/microg/GmsCore/releases/download/v0.3.19.252432/com.google.android.gms-252432038.apk) | `9538d04e2a9dec0d4bc6bf1fdc6f10fa1d538633b5c2bef828f4225ab3fe2390` |
| [`com.google.android.gms-252432036.apk`](https://github.com/microg/GmsCore/releases/download/v0.3.18.252432/com.google.android.gms-252432036.apk) | `1094fa60ace2367ac52bd08d1bd4f33fa8144ba930e355121b28234b8ebbf382` |
| [`morphe-desktop-2.7.0-all.jar`](https://github.com/MorpheApp/morphe-desktop/releases/download/v2.7.0/morphe-desktop-2.7.0-all.jar) | `7d6a28a58bd772f80646f6c4aa3bf5fae7836ded0702705750a5bd5d6144b583` |

```bash
export JAVA_HOME=/path/to/temurin-21 PATH="$JAVA_HOME/bin:$PATH"
export APK=/path/to/com.google.android.gms-252432038.apk   # or -252432036
export DESKTOP=/path/to/morphe-desktop-2.7.0-all.jar
```

No Android SDK is needed. The build stops when it finds a signing key (`MORPHE_SIGNING_KEY`, `morphe-signing.key` or
`morphe-signing.pub`), because releases aren't signed.

## Check a change

```bash
tools/check /new/directory quick   # while you work
tools/check /new/directory         # before a release
```

Run it once for each supported microG version, with `APK` set to that file. It works on the version it finds there.

Both build the bundle, patch the APK six times through the real bundle loader and compare each result with the reviewed
changes. The full run adds the unit tests, the format check and the audit's self test. `GRADLE_ARGS` passes extra
arguments to Gradle, such as `--offline`. The bundle, the APKs and the logs end up in the directory.

| Selection | Patches |
|---|---|
| `base` | the companion and the sign-in theme |
| `full` | `base` and the accounts patch: what users get by default |
| `huawei` | `full` and Huawei sign-in |
| `login` | `full` with the option Ask Google for its dark page |
| `plain` | `full` without the sign-in theme |
| `alone` | the sign-in theme and Huawei sign-in without the companion. The accounts patch is selected too, and has to skip itself |

What each part catches:

| Part | Catches |
|---|---|
| Unit tests | wrong logic; they run the patched methods in a small DEX interpreter |
| `tools/audit verify` | any difference from the official APK that isn't in the version's `changes.txt`; a broken ZIP, resource table or startup profile |
| `tools/audit types` | code that Android's verifier would reject when the app runs. The accepted lines in the version's `types.txt` all concern framework types, which the checker doesn't know |
| `tools/audit selftest` | an audit that lets damage through: it damages a good APK in many ways and expects each one to fail |

None of this proves that the app works on a phone. Test sign-in, playback and the Cloud Messaging list in both apps.

## When the output changes on purpose

```bash
tools/audit changes "$APK" out/full.apk > inventory/0.3.19/changes.txt   # the directory of the version in APK
git diff inventory
```

Read that diff line by line and commit it with the code. It is the review: `verify` only proves that the APK has the
changes in this file, not that they are right. The `base` expectation is derived from the same file, because the two
outputs differ in one method body (`AuthManager.accountClient`). `huawei` is derived too: it adds two manifest entries. Do the same with `tools/audit types` and
`types.txt`.

`login.diff` and `plain.diff` hold what those two selections change on top of `changes.txt`. Make them again whenever
`changes.txt` or the sign-in theme changes:

```bash
for s in login plain; do
  tools/audit changes "$APK" out/$s.apk | diff -u --label changes.txt --label $s.txt inventory/0.3.19/changes.txt - > inventory/0.3.19/$s.diff
done
```

`alone.txt` and `alone-types.txt` are complete lists: the output of `tools/audit changes` and `tools/audit types` for
`out/alone.apk`.

## Check an APK from Morphe Manager

```bash
tools/phase1 signed manager.apk    # prints the signer, refuses anything unusual in the signature
MANAGER_SIGNER_SHA256=<that signer> tools/audit verify "$APK" manager.apk inventory/0.3.19/changes.txt manager full
```

If Manager removed native libraries for other processors, use `manager:arm64-v8a` (or the ABI it kept) as the mode.

## Add a microG version

The patches refuse every version that isn't in `core/Version.kt`. The expected values are in `core/Release.kt` and
`dex/CodeSites.kt`, one table for all versions. Where 0.3.19 differs, the table says so with `since19(before, after)`,
`added19(...)` and `removed19(...)`. For a new version:

1. Add it to `core/Version.kt`, `entry/Entry.kt`, `patches/build.gradle.kts`, `tools/check` and the `Pins.java` files.
2. Compare it with the previous version: `tools/audit changes` also works on two official files.
3. List the uses of Google and microG names in both with `tools/sites scan` and decide about every new or moved one.
   [`inventory/routing.md`](../inventory/routing.md) has the reasoning so far. `sites.json` holds the result per version.
4. Review each edited method against the new code before you add its fingerprint. A fingerprint includes line numbers, so
   it can change while the code doesn't. Never loosen a match to get past an error.
5. Generate the version's `changes.txt` and `types.txt`, compare them with those of the previous version, run the full
   check for every version, and test on a phone.

`tools/sites check` and `selftest` still cover 0.3.18 only. For the other versions the unit test `CodeLedgerDexTest`
compares `sites.json` with the APK.

## Release

1. Set the version in `gradle.properties` and `Pins.java`, and run the full check for every microG version.
2. Take `patches.mpp` from one of those runs. Two builds of the same code differ, because the manifest holds the build
   time, so patch and audit the other microG versions with that same file.
3. Test it on a phone.
4. Publish it as `patches-<version>.mpp` in a GitHub release with the tag `v<version>`.
5. Point `patches-bundle.json` on `main` to that file. Do this last: Morphe Manager reads it and offers the download to
   everyone who added this repository. A source with "Pre-release patches" on reads the file on `dev` instead.
