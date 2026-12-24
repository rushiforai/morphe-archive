# Toolchain and API reference

Check the project's pinned versions and the installed/released Manager rather
than assuming the APIs below remain current. The working reference setup uses
`software.morphe.patches` 2.3.1, patcher 2.9.1, Gradle 9.9.4, Desktop 2.8.0,
APKEditor 1.4.9, and Manager 2.12.x. Android Studio's bundled JDK 25 worked; the
Morphe development guide requires JDK 21 or newer. A global Gradle install was
unnecessary. Patcher 2.6+ carries baseline profiles into patched APKs and 2.7
removed the bytecode mode option. Starting with plugin 2.3.0 and patcher 2.9.0,
dependencies resolve from Gradle Plugin Portal and Maven Central (no GitHub
Packages credentials required).

The official template supplies the wrapper, version catalog, patches module,
and build plugin. For a bytecode-only project, no extension module or Android
SDK project is required by this setup. The plugin's bundle manifest rejects null
About fields; supply name, description, source, author, contact, website, and
license. The template uses `na` for unspecified contact/website.

With patcher 2.3.0, `bytecodePatch`/`resourcePatch`/`rawResourcePatch` are
replaced by a single `patch(...)` whose `execute {}` block has no receiver.
Context access is via top-level functions in `app.morphe.patcher.patch`:
`packageMetadata`, `resourceFile(path)`, `classDefByStrings`,
`mutableClassDefBy`, and so on; each needs its own import. `get(path)` became
`resourceFile(path)` and `delete(name)` became `deleteResource(name)`.

The inspected API has `Fingerprint.matchAll(1..1)` for exact uniqueness,
`PackageMetadata.versionCode` as a string, `AppTarget(version, versionCode, ...)`,
and instruction access through `ReferenceInstruction`/`FieldReference`.
Use the actual fingerprinted reference instead of assuming an obfuscated type.
Same-width `replaceInstruction` with a builder instruction preserves registers
and control-flow layout more narrowly than deleting an entire body.

Build example, with the actor and credential supplied only for this invocation:

```sh
GITHUB_ACTOR="$build_actor" GITHUB_TOKEN="$packages_token" \
  ./gradlew buildAndroid --no-daemon
```

GitHub's Gradle registry currently uses a classic PAT with `read:packages` for
package downloads. Do not substitute the user's account-wide CLI token. A secure
local credential store such as Keychain can provide the token without printing
it. An isolated `GRADLE_USER_HOME` prevents unrelated global Gradle credentials
from taking precedence. A cached offline rebuild can use a non-secret placeholder
when the plugin requires credential variables during configuration.

Input and output examples:

```sh
java -jar APKEditor.jar info -i original.apk -package -version-name -version-code -min-sdk-version
java -jar APKEditor.jar m -validate-modules -i original.xapk -o merged.apk
apktool d --no-res --no-assets --no-debug-info -o original-smali merged.apk
java -jar morphe-desktop.jar patch --patches patches.mpp --bytecode-mode FULL \
  --out patched.apk --result-file patch-result.json --temporary-files-path scratch merged.apk
apktool d --no-res --no-assets --no-debug-info -o patched-smali patched.apk
```

Use fresh output directories; do not delete unrelated work to resolve path
collisions. `FULL` avoids metadata stripping during a preservation-focused
comparison. Signature inspection alone is not cryptographic verification;
the Desktop JAR includes Android `apksig.ApkVerifier` for independent verification.

Primary references:
- https://github.com/MorpheApp/morphe-patcher/tree/main/docs
- https://github.com/MorpheApp/morphe-documentation/tree/main/docs/morphe-development
- https://github.com/MorpheApp/morphe-patches-template
- https://github.com/REAndroid/APKEditor
- https://github.com/hoo-dles/morphe-patches/discussions/609
