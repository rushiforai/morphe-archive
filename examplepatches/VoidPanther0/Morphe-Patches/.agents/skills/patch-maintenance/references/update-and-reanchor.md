# Update and Re-anchor

Step-by-step re-anchoring of broken fingerprints during `Update-app`.

## When fingerprints break after an app update
1. Decompile the new APK into a clean workspace:
   `jadx --no-debug-info --deobf-min 3 -d workspace/<app>/jadx new.apk`
   and `apktool d -f new.apk -o workspace/<app>/apktool`.
2. Compare existing `Fingerprints.kt` entries against the new smali.
3. For each broken fingerprint, locate the deciding method in the new
   decompilation and check whether its signature changed, its string constant
   was renamed, or its library-call pattern shifted.

## Re-anchor with update-surviving anchors
- **Unique string constants**: distinctive UI text or error messages. Use
  `rg -l` to find only matching smali files.
- **Stable library calls**: methods on rarely-changed libraries (for example
  platform or Play services APIs) survive obfuscation better than app code.
- **Field types**: prefer descriptors (`I`, `Z`, `Ljava/lang/String;`) over
  field names.
- **Interface loads**: `invoke-interface` on stable interfaces survives
  renaming of implementing classes.
- **Opcode neighbors**: instructions immediately before/after the target often
  survive minor updates.
- **Resource IDs**: stable resource identifiers where applicable.

## Re-anchoring procedure
1. Find a new unique string or stable call: `rg -n 'new_unique_text' workspace/<app>/apktool/smali*`.
2. Map the Java descriptor to its smali path:
   `com.example.new.AdGate -> smali/com/example/new/AdGate.smali`.
3. Verify the deciding method with `rg -n` on the new smali tree.
4. Update `Fingerprints.kt` with the new descriptor, keeping the same
   `<Behavior>` name when the purpose is unchanged.
5. Update `minSdk` in `shared/Constants.kt` if the new target needs a higher
   value.
6. Run `./gradlew generatePatchesList` and validate metadata.
7. Run `./gradlew test` and `./gradlew buildAndroid` to confirm the patch works.

## If no update-surviving anchor exists
- The feature was likely restructured. Mark the target `INCONCLUSIVE` in
  `targets.md` and stop rather than forcing an unstable patch.

## Placeholder policy
Use `com.example.app` only. Never hardcode third-party app package names.
