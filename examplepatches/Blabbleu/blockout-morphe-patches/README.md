# Block Out! Morphe Patches

Morphe patches for **Block Out! - Color Sort Puzzle** (`com.grandgames.catblockjam`).

## Patches

| Patch | Description |
| --- | --- |
| **Unlimited currencies** | Makes all currencies (coins, lives and boosters) unlimited and prevents them from being spent. |
| **Clone as Block Out! MOD** | Renames the package to `com.grandgames.catblockjam.mod` and the app to `Block Out! MOD` so it installs alongside the original. |

## Add as a Morphe source

In Morphe Manager go to **Sources → + → Remote** and paste:

```
github.com/Blabbleu/blockout-morphe-patches
```

Or open the deep link on the phone: <https://morphe.software/add-source?github=Blabbleu/blockout-morphe-patches>

Then apply the patches to the `.apks` / `.xapk` bundle (arm64-v8a) of Block Out! 1533 or newer.

## How it works

The game logic lives in native IL2CPP code, so the patch edits `lib/arm64-v8a/libil2cpp.so` directly:

- `InventoryService.GetVisibleCurrencyAmountByType` → returns `999,999,999`
- `InventoryService.GetCurrencyAmountByTypeIncludingPending` → returns `999,999,999`
- `InventoryService.Spend` → `ret` (no-op, nothing is ever deducted)

Offsets change on every update, so the patch does **not** use fixed addresses. It embeds a masked
ARM64 fingerprint (opcodes + registers exact, immediates/addresses wildcarded) of each method
body and scans the library at patch time. The three method bodies were byte-identical between
1446 and 1533 apart from addresses, so the same bundle works on new versions with no changes.

If Grand Games ever rewrites those methods (or the IL2CPP compiler changes codegen), the patch
fails with a clear message that the fingerprint did not match. Refresh it with:

```
# dump the new libil2cpp.so + global-metadata.dat with Il2CppDumper, then:
python3 tools/refresh_fingerprints.py \
  --so libil2cpp.so --dump dump.cs \
  --out patches/src/main/kotlin/app/template/patches/blockout/UnlimitedCurrencyPatch.kt
./gradlew buildAndroid
```

## Build

```
./gradlew clean buildAndroid
# -> patches/build/libs/patches-1.0.1.mpp
```

Always run `clean` first: an incremental `buildAndroid` can skip D8 and produce an `.mpp` without
`classes.dex`, which Morphe Manager refuses with "no patches Morphe can load". Check with
`unzip -l patches/build/libs/patches-*.mpp | grep classes.dex`.

When releasing, bump `version` in `gradle.properties`, update `patches-bundle.json` (`version`,
`created_at`, `download_url`) and attach the new `.mpp` to a matching GitHub release.

## License

GPLv3, based on the Morphe patches template.
