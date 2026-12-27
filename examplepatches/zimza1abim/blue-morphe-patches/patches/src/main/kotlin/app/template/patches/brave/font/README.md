# Brave webpage fonts

Experimental ARM64 port for `com.brave.browser`.
Stable was first checked against `1.97.57` (Chromium `155.0.8059.80`). Chromium
`159` uses the same stage field: offset 24, `kSystemFonts` 4. Chromium 159
compares stages 4, 5 and 6 as separate pairs instead of one ascending chain;
the locator accepts either shape. Version matching is unrestricted; structural
Java checks and native runtime validation still apply. Releases outside the
README version table have not been verified.

Morphe entries:

- **Brave custom webpage fonts**: native rendering hooks and FD transport.
- **Brave font picker in settings**: Appearance > Custom font;
  includes the rendering patch as a dependency. Supports installed-font APKs,
  TTF/OTF/TTC import, searchable previews and a separate restart process.

The internal native dependency is installed automatically. Font files remain
inside Brave's private storage; no separate Fontism app is required.

## Implementation

The patch and its structural Java fingerprints are shared by Brave, Bare and
Titanium: `../../shared/chromium`. This directory only holds Brave's names and
settings entry. The Java runtime is also shared:
`extensions/extension/src/main/java/app/fontism/extension/chromium`, where
`FontPort` lists what differs per browser and the patch writes the browser's key.
The independently built native engine is in `native/brave/font`.
The Titanium engine payload and its source paths are not replaced.

The native C source was recovered from historical source changes and its
unmodified build matched the existing 2.3.3 engine byte-for-byte (SHA-256
`bc34ee1b3c29253bc66d32f1e33d72466b6141ee6f9fcb4f1b77fe93107073d4`).
The Brave variant changes JNI binding/log identity and the fallback locator.
Selected-family registration, cmap checks, styles, emoji/PUA handling,
GSUB icon checks and missing-glyph fallback remain the 2.3.3 implementation.
Brave and Titanium builds define `FONTISM_SELECT_HAN`, so Chinese (Han) text
also uses the selected font when it has the glyphs; Bare keeps Han in the
page's font. `build-arm64.sh titanium` rebuilds the Titanium engine with the
2.3.3 prologue locator and the Chromium 159 stage-dispatch recognizer in
`titanium_locator.h`. That rebuild is no longer byte-identical to the
historical 2.3.3 engine.

The icon-font check reads Blink objects whose layout it discovers at run time.
Once two objects agree on where a member is, later checks try that place first
and scan the whole object only if validation fails there. Results are cached per
font by address and by a hash of its tables, because a freed font's address is
reused.

`fallback_locator.h` recognizes the iterator and hint arguments and the stage
field load. Chromium 158 and earlier then need three consecutive stage
comparisons, their conditional destinations, the hint-list read in the system
stage and the terminal state store. Chromium 159 compares
`kSystemFonts` (4), `kFirstCandidateForNotdefGlyph` (5) and `kOutOfLuck` (6)
as separate pairs and stores each of those three values back into the same
word field. The older shape is tried first. Register choices and the field
offset are decoded, not hard-coded APK addresses. The former Titanium
TLS/canary prologue is not required by Brave's compiler output.

The port routes native-only renderer selection through Chromium's existing
Java service and keeps RELRO private in both producer and consumer paths.
It reuses Chromium's child FD payload and activates after native FD ownership
registration, before renderer startup continues.

Brave Android's support for Titanium's `--load-extension` ligature helper has
not been established. This port does not load that helper; web-icon handling
is provided by the native engine. Logo cases that depended on the helper are
not covered by the static validation.

## Rebuild and checks

From the repository root, build the ARM64 engine with:

```sh
sh native/brave/font/build-arm64.sh        # Brave (default); `bare` or `titanium` builds that variant
./gradlew :patches:buildAndroid
```

The native build uses Android NDK 29.0.13599879 by default and accepts
`ANDROID_NDK_HOME`. ShadowHook 2.0.1's vendored public header retains its
upstream license; linking reuses the existing packaged `libshadowhook.so`.

Host-only locator validation (never executes the ELF):

```sh
clang -O2 scripts/brave/NativeLocatorCheck.c -o /tmp/brave-locator-check
/tmp/brave-locator-check /absolute/path/to/brave/libchrome.so
```

On Brave 1.100.59 and Bare 2.0.10 this found exactly one candidate each, with
stage field 24 and system stage 4; both matched only the consecutive shape.
Chromium 159 matched only the split-stage shape. Breaking the saved hint
argument or truncating input was rejected. Those reported values are test
observations, not locator constants.

`scripts/brave/smoke.init.gradle` adds the `:patches:braveSmoke` executable
check. Supply absolute `-Dbrave.apk`, `-Dbrave.out`, and `-Dbrave.sdk` paths.
It applies the picker and dependencies, compiles resources, verifies seven
DEX files and the cross-DEX hierarchy, and checks menu, manifest, native
payload and uncompressed-library metadata. It does not install the APK.
This executable check is not a JUnit suite; if combining list generation
with the smoke init script, exclude `:patches:test` (there are no JUnit tests
in this harness) and run `:patches:braveSmoke` explicitly.

Device rendering, font appearance, ligature behavior and restart behavior
remain to be validated on a patched installation. Static compilation success
is not evidence of successful live native hook activation.
