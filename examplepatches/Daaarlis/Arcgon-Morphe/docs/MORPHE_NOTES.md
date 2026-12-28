# Morphe full bundle 0.2.0 — Desktop-applied, testable (2026-12-27)

Darlis approved continuing. Morphe stays an option alongside the private
clone pipeline; stock Arc and reference build hashes unchanged, nothing installed
on the phone.

## Bundle

`morphe/full/arcgon-0.2.0.mpp` — 99,056,127 bytes,
sha256 `6f8ca20df9add69960be47328c60be1a79fe97b995fb970ff83af95b1e1518b9`.
Built by `morphe/full/build_bundle.py` from the reference build reference;
patch source `morphe/full/src/app/arcgon/patches/ArcgonPatch.java`
(Java 17 bytecode, patcher 2.9.1). Three patches, all default-on,
compatible only with `company.thebrowser.arc` 1.12.11:

1. **Arcgon Gecko engine** (bytecode): extension dexes classes3–7
   (payload + GeckoView + shaded duplicates) plus the 9 `arc/gecko`
   helper classes; the 36 modified Arc host classes are replaced from an
   embedded hooks dex assembled from the reference build smali diff vs stock
   (classes2 was byte-identical to stock, untouched).
2. **Arcgon resources**: manifest replaced with the Arcgon manifest
   (package `company.thebrowser.arc.gecko`, label Arcgon, 89 Gecko
   services, icon aliases, permissions/queries, versionCode 191,
   versionName 1.12.11, uses-sdk 29/36), clone-only `res/` files copied,
   values files merged entry-by-entry (including `public.xml` additions).
3. **Arcgon native libraries** (raw): 15 Gecko `.so`, `assets/omni.ja`,
   arc-bridge built-in extension assets.

## Desktop apply + verification

Applied with Morphe Desktop 2.8.0 to stock Arc antisplit APK in ~19s.
Output `morphe/full/arcgon-morphe-0.2.0.apk` — 123,624,441 bytes,
sha256 `0a1d0a6fe87a2e2f4032fda78e2e0a5eb3d27c7a0b3636f2e6348075451b155b`,
signed with the Morphe default keystore (v2 scheme verifies).

`morphe/full/verify.py` → `verify-result.json`:

- Resources: patched 2,907 = reference build 2,907; **zero ID changes** vs both
  stock (2,850) and reference build; no missing/extra resources. (First attempt
  shifted `id/icon|showTitle|title`; root cause was the values-merge key
  ignoring the `type` attribute of `<public>` entries — fixed.)
- Classes: 32,431 in both patched and reference build, no duplicates, no
  missing/extra class definitions.
- Native libs / omni.ja / extension assets byte-identical to reference build;
  only `assets/dexopt/baseline.prof{,m}` differ (Morphe re-carries the
  baseline profile for its dex layout; output has 9 dexes vs reference build's 7).
- `resources.arsc` stored, zipalign `-p 4` OK, package
  `company.thebrowser.arc.gecko`, vc191, minSdk 29, targetSdk 36,
  arm64-v8a, label Arcgon.
- Manifest semantically equal to reference build (xmltree diff = line numbers).

Not phone-installed, not phone-verified. The output is signed with the
Morphe keystore, so it cannot update over the installed reference build
(different signer, same package): phone test needs uninstalling reference build
first (loses its data) or testing on a clean profile. Darlis decides.

## Honest limits / before any public release

- The bundle still carries transplanted pieces: the 36 modified Arc host
  classes as a hooks dex, the full Arcgon manifest, and Gecko binaries
  (~99 MB bundle). That is fine for a private test, not yet the clean
  public shape: host hooks must become instruction-level diffs, the
  manifest additions-only, and Gecko binaries fetched from Mozilla Maven
  at bundle-build time instead of committed.
- On-device Morphe Manager patching is untested (RAM/time for a 117 MB
  app); Desktop is the proven route.
- Split (.apks) input is untested; antisplit single APK is proven.

## 0.2.1 — Manager classes.dex fix (2026-12-27)

Darlis: Arc Search did not appear in Morphe Manager's app list.
Cause: 0.2.0 carried only JVM `.class` patch files. Desktop loads
`.class`; Manager on Android loads `classes.dex` at the bundle root,
so the local source imported silently with zero patches/apps.
Compatibility metadata was correct all along (Desktop `list-patches`:
`company.thebrowser.arc` 1.12.11, 3 patches).

Fix in `build_bundle.py`: d8 (build-tools 36, min-api 26) dexes
`ArcgonPatch.class` to bundle-root `classes.dex`, asserted present.
`arcgon-0.2.1.mpp` — 99,062,557 bytes, sha256
`6921dcbf11694de9903a3a30265124b0f9782bb3b18a012a301b1919515d30d0`;
entry diff vs 0.2.0 is exactly `+classes.dex` (13,804 bytes).
Desktop `list-patches` unchanged. Not phone-verified: delete the old
local source in Manager, add 0.2.1 via Sources → + → Local.

## 0.2.2 — missing locale values file fix (2026-12-27)

Darlis phone test (Manager 2.13.0-dev.1, patcher 2.9.1, installed Arc
Search 1.12.11, libraries stripped): "Arcgon resources" failed with
`PatchException: .../apk/resources/package_1/res/values-es-rUS/strings.xml
(No such file or directory)` at `ArcgonPatch.mergeValues`.

Cause: the installed split set does not carry every locale values file
the antisplit has — only the delivered language split(s) are present
(en variants merged fine, es-rUS absent). `mergeValues` assumed the
target file always exists and opened it with `document(path)`.

Fix in `ArcgonPatch.mergeValues`: catch the failure, and if the cause
chain contains `FileNotFoundException`, create the values file from the
bundle's added entries alone (the stock entries for that locale were
never on the device either). Two traps found while fixing:
`resourceFile(path, false).exists()` cannot probe presence (decoding is
lazy; present-but-undecoded files are not on disk yet — probing that
way overwrote decoded files and broke rebuild with "Missing 'package'
attribute"), and `PatchException` extends `Exception`, sneaky-thrown by
Kotlin, so catching `RuntimeException` misses it.

`arcgon-0.2.2.mpp` — 99,062,873 bytes, sha256
`9c08660239ff8f0b83ab29f0b4eddf42e799058c8ecc47d1507837005c52c178`.
Verified: Desktop apply to stock antisplit produces output byte-identical
to 0.2.0's (`arcgon-morphe-0.2.2.apk` sha256 `0a1d0a6f...`, same as
0.2.0). Simulation: stock tree rebuilt without `values-es`/`values-es-rUS`
reproduced the exact phone error with the unfixed catch, and patches
cleanly with 0.2.2; aapt2 shows the created `(es)`/`(es-rUS)` strings in
the output. Stock + reference build hashes unchanged, nothing phone-installed.
Not phone-verified: Darlis replaces the local source with 0.2.2 and
retries; the Morphe-signer vs reference build update conflict still applies at
install time.

## 0.2.3 — separate package identity, installs alongside reference build (2026-12-27)

Darlis hit the expected install conflict: Morphe output had the same
package as installed reference build (`company.thebrowser.arc.gecko`) but the
Morphe signer, so Android demanded uninstalling reference build (data loss).
He asked to change the Morphe identity instead.

Fix in `ArcgonPatch` resource patch: after importing the Arcgon
manifest, `rewriteIdentity` walks the DOM and rewrites every attribute
value containing `company.thebrowser.arc.gecko` to
`company.thebrowser.arc.gecko.morphe` — the package attribute, the
custom `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, and all five
provider authorities (firebaseinitprovider, androidx-startup,
SentryInitProvider, SentryPerformanceProvider, clipboard), which would
otherwise collide with reference build at install
(INSTALL_FAILED_CONFLICTING_PROVIDER / duplicate permission). Arc class
names (`company.thebrowser.arc.*`) are untouched; no payload code
hardcodes the clone package (only the arc-bridge extension ID string,
which is internal). Launcher label `Arcgon` → `Arcgon Morphe` so the
two icons are distinguishable. Data/profile are separate per package,
as intended for a side-by-side test.

`arcgon-0.2.3.mpp` — 99,063,603 bytes, sha256
`d344369295a2426bd91d697772beddcba1f4e6d56e58507b7a8d038e4e15e7e9`.
Desktop apply to stock antisplit: `arcgon-morphe-0.2.3.apk`
123,624,441 bytes, sha256
`b8a1ad6f9e7027a27064b19a58ac6c8dad2e7f48c23f3cdfba5dddc6613a4ca2`,
package `company.thebrowser.arc.gecko.morphe`, vc191, label
Arcgon Morphe, authorities/permission rewritten (aapt2 xmltree),
resources 2,907 zero ID changes vs stock+reference build (verify.py),
resources.arsc stored, zipalign OK, v2 Morphe signer verifies
(cert SHA-256 e9657800..., differs from clone key 2113ec81...).
Stock + reference build hashes unchanged, nothing phone-installed.
Not phone-verified: Darlis replaces the Manager local source with
0.2.3 and retries; it should now install alongside reference build with no
uninstall prompt.
## 0.3.1 — clean bundle: instruction diffs, additions-only manifest, Gecko from Maven (2026-12-27)

Darlis approved executing the cleanup before any public release. The
three transplanted pieces are gone:

1. **Hooks**: `hooks.dex` (36 whole modified Arc classes) replaced by
   `arcgon/hooks.txt` (9,454 bytes) — instruction-level diffs only:
   Arcgon's inserted/replaced instructions anchored by class + method
   signature + instruction index + expected opcode, plus unfinal, one
   added field, one annotation value, register growth, and one branch
   retarget. Generated by `morphe/full/gen_clean.py` from the private
   reference build reference; the generated file is the public source.
   Traps found: method/param annotation lines must not count as
   instructions (G1 index was off by 21); remove+add moves branch labels
   to the following instruction (replaceInstruction keeps them); one
   insert sits on a branch-target label that must land on the inserted
   block while a second label at the same index must not (retarget).
2. **Manifest**: full Arcgon manifest replaced by
   `arcgon/manifest-additions.xml` (23,918 bytes; 19 root + 95
   application additions). Stock manifest is edited in situ: package,
   versionCode 191, uses-sdk 29/36, dynamic-receiver permission swap,
   app label/zygotePreloadName/extractNativeLibs, alias labels, provider
   authorities, then the 0.2.3 identity rewrite. Clipboard authority
   double-rewrite caught by semantic compare and fixed.
3. **Gecko binaries**: 15 `.so` + `omni.ja` fetched at bundle-build time
   from Mozilla Maven `org.mozilla.geckoview:geckoview-arm64-v8a:
   162.0.20261218144139` AAR (sha256 pinned
   `969c696efa406e6319cbb0c14e6a9987239cdf7ca149d18590b85bcd43d1d4e9`,
   verified against Mozilla's published .sha256), extracted from the
   AAR, asserted byte-identical to reference build. Not committed anywhere;
   `morphe/full/cache/` is a local download cache only.

`arcgon-0.3.1.mpp` — 99,025,081 bytes, sha256
`450ac5d0c607a7aa0f72a993b60a8e30db4de980f2fb4cf5bd200d580ac370dc`;
no `hooks.dex`, no full manifest in the bundle; `classes.dex` present
for Manager. Desktop apply to stock antisplit:
`arcgon-morphe-0.3.1.apk` 123,624,441 bytes, sha256
`be8e9b3a109190f553cd5d507fb37f23c76c5a46e78c85debb45bf5acbf0be97`,
package `company.thebrowser.arc.gecko.morphe`, vc191, label Arcgon
Morphe. Verification: resources 2,907, zero ID changes vs stock and
reference build; class set 32,431 identical, no dup/missing/extra; **all 36
hook classes instruction-identical to reference build** (opcode, registers,
references, literals, branch targets, try blocks, fields, access
flags, annotations — dexlib2 compare, diffs=0); manifest semantically
identical to 0.2.3 output (xmltree multiset diff empty); native libs /
omni.ja byte-identical (only baseline.prof{,m} differ, as before);
resources.arsc stored, zipalign OK, v2 Morphe signer verifies.
Stock + reference build hashes unchanged, nothing phone-installed.

Honest remaining limit: payload/GeckoView extension dexes
(classes3–7 + helpers) and added resources still come from the private
reference build at bundle-build time, so a third party cannot yet
rebuild the bundle from this source alone; the bundle itself no longer
carries Arc class bodies or Arc's manifest. Not phone-verified:
Not phone-verified yet.
