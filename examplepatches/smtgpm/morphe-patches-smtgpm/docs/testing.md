# Testing patches

From the repository root, use the normal Android build environment with JDK 21,
Python 3.11+ and Lua 5.4. Set `LUA` to select another compatible interpreter.

```sh
bash tools/test-patches.sh
```

The release workflow runs this command before semantic-release. Any failure blocks publication.
It builds the Android bundle, checks API compatibility, parses both DEX payloads, verifies the
compiled patch catalog against the expected packages, defaults, options and dependency counts,
and runs the Lua, Python and local archive tests. New patches need an entry in
[PatchTests.kt](../patches/src/test/kotlin/PatchTests.kt). The checks use the current build,
so they work before the release job updates the generated patch list.

## Apply patches to local APKs

Pass a directory of original APKs to test patch execution. Keep these files outside the
repository. CI has no private app binaries and runs only the checks above.

```sh
# One patch on one APK
bash tools/test-patches.sh -Pfixtures="$HOME/patch-apks" -Ppatch="an1/Offline sandbox"

# All patches for one fixture, individually and together
bash tools/test-patches.sh -Pfixtures="$HOME/patch-apks" -Ppatch=belote

# One patch name across every matching fixture
bash tools/test-patches.sh -Pfixtures="$HOME/patch-apks" -Ppatch="Remove ads"

# Full matrix
bash tools/test-patches.sh -Pfixtures="$HOME/patch-apks"
```

Only selected fixtures are required. The name before `.apk` is the filter key.
Use the [tested versions](../README.md#-patched-apps). For split packages, extract
`base.apk` first. Belote also needs the ARM64 libraries from its config split in the APK.

| File | Input |
|---|---|
| `an1.apk` | Balatro AN1 |
| `apkvision.apk` | Balatro APKVision |
| `playstore.apk` | Balatro 1.8 build 47, original Play Store base APK (patch execution only) |
| `belote.apk` | Belote.com with ARM64 libraries |
| `coinche.apk` | French Coinche |
| `tarot.apk` | French Tarot |
| `monde.apk` | Le Monde |
| `weather.apk` | WeatherPro |
| `doctolib.apk` | Doctolib |

Each case checks the app ID and version, applies the patch with its dependencies and
Morphe validation enabled, writes a temporary APK and checks the expected changes.
The full run checks the defaults and all patches together. Apps with optional patches
get a separate defaults-only build. Pokermon needs a verified cache or about 55 MB
of downloads on first use. Original APKs are read only. Test outputs are deleted after
inspection. The tests do not install apps, sign APKs or exercise live services.

For a faster repeat after setup, use `./gradlew :patches:testPatches` with the same
properties to skip the standalone Python and Lua suites. A filter without fixtures runs catalog
checks only. Always run the full local matrix before publishing changes to app-specific
patch logic, and smoke-test UI and service changes on a suitable device.

## Adding a Balatro mod

1. Give the mod a stable ID and add it to a filter. The menu tests discover new entries and exercise each toggle and option cycle through its save callback.
2. Add a case to [settings.lua](../patches/src/test/lua/balatro/settings.lua). Check the effect with the mod on and off. Use the actual choices supplied to the callback.
3. Run `bash tools/test-patches.sh`. For changes to injected game code, also run with `-Pfixtures="$HOME/patch-apks" -Ppatch=an1` and repeat for `apkvision`.

For example, the Wheel test checks every offered probability and verifies that disabling it restores the original odds.

```lua
test('wheel', function(options, menu)
    for _, odds in ipairs(menu.odds) do
        options.odds = odds
        assert(F.morphe_wheel(9) == odds)
    end
    options.enabled = false
    assert(F.morphe_wheel(9) == 9)
end)
```

[Catalog tests](../patches/src/test/lua/balatro/catalog.lua) cover interactions and saved runs.
[APK tests](../patches/src/test/lua/balatro/apk.lua) run the injected expressions and Pokermon settings builders with simulated game services. Register cases that need those environments in the `separate` table in `settings.lua`. Only use trusted local inputs.
