# Vector 2.10.2 native mod — feasibility notes

Exploration for issue #15 ("Support Version for 2.10.2"), following up on the
finding that a Morphe port is impossible: **2.10.2 is a native Unity IL2CPP
build** (`libil2cpp.so` + Addressables), while the Morphe patches target the
3.x HTML5/JS webview build (`level.js`). This doc assesses the only remaining
route — a separate native mod — and what it would take.

Analysis basis: `Vector_2.10.2_apkcube.apks` (153,556,304 bytes, APKCube
repack of `com.nekki.vector` 2.10.2), `split_config.arm64_v8a.apk`,
`assets/bin/Data/Managed/Metadata/global-metadata.dat` (metadata version 31,
Unity 2022.3-era; 153,450 unique strings in the heap).

## TL;DR verdict per feature

| Feature (3.x Morphe equivalent) | Native 2.10.2 verdict |
|---|---|
| Unlimited coins / gems / shards | **Feasible via method hooks** — `Wallet`, `Currencies`, `AwardCurrency`, `CurrencyAmount`, `Shards`, `AddShards`, `GetShardCount`, `ShardStorage` all present. Hook methods, don't poke memory (see anti-cheat below). |
| Unlock heroes (+ shards) | **Feasible via method hooks** — `IsHeroUnlocked` exists; forcing it + shard-count getters should unlock. |
| Premium unlock | **Plausible** — `Premium` property with `get_Premium`/`set_Premium` present on the profile/wallet type. |
| Developer mode / cheats | **Uncertain** — `DebugMenu` and a `_buttonCheat` field exist, but whether a usable dev/cheat menu ships in the release build is unverified. Needs dump.cs inspection. |
| Camera zoom fix (reporter's motivation) | **Uncertain** — no FOV/zoom knob found in metadata strings (zoom hits are UI animation curves). Needs inspection of the camera rig classes in a dump. |
| Bot menu (autoplay follower) | **Not realistic** — no bot/AI/input-automation system in the metadata (only UI tween `AutoPlay`). Native autoplay would mean reverse-engineering the player controller and synthesizing input — a large project of its own. |

## Anti-cheat reality check

- **CodeStage Anti-Cheat** is embedded (`CodeStage.AntiCheat.*`): `ObscuredTypes`
  (encrypted values for currencies etc.), `ObscuredCheatingDetector`,
  `TimeCheatingDetector`, `CheatDetected` events. Memory-editing values will
  likely be detected/corrupted; the viable surface is **method hooks**
  (e.g. make `GetShardCount` return a huge number, `IsHeroUnlocked` return
  true) that leave stored values untouched.
- Native libs include `libpglarmor.so` / `libbuffer_pgl.so` (PGL protection)
  and `libbanzai-v8.so` (Nekki Banzai platform: accounts/`Banzai.PlayerPrefs`,
  cloud save). Tamper/hook detection and server-side save validation are
  possible; **ban/save-wipe risk exists** — a modded 2.10.2 should be treated
  as use-at-your-own-risk, ideally on a throwaway profile.
- Any sideloaded mod APK is re-signed: it replaces the installed game rather
  than coexisting, and loses Play integrity signals.

## Recommended architecture (separate repo, CI-built)

A native mod cannot be built in a bare sandbox (no .NET/JDK/NDK locally), but
GitHub Actions runners have all of it. Recommended shape, mirroring how the
BitLife bundle was split out:

1. **Separate repo** (e.g. `Vector2102-Native-Mod`) so it never entangles the
   Morphe bundle.
2. **CI dump step**: Il2CppDumper (via `actions/setup-dotnet`) against
   `libil2cpp.so` + `global-metadata.dat` → publish `dump.cs` + `script.json`
   as build artifacts/reference. This is the first milestone: it converts the
   string-level evidence above into exact class/method/RVA tables.
3. **Hook library**: a small arm64 `.so` built with the NDK in CI
   (`Dobby` inline hooks), hooking the dumped methods:
   `GetShardCount` → large value, `AddShards`/`AwardCurrency` → inflated
   amounts, `IsHeroUnlocked` → true, `get_Premium` → true.
4. **Loader**: smali addition in the Unity player activity
   (`System.loadLibrary("vector2102mod")`) applied by apktool in CI;
   add the `.so` to `lib/arm64-v8a/`, rebuild, zipalign + sign with a debug/
   release keystore secret, publish as a GitHub release APK.
5. **Alternative lighter route**: Frida Gadget (arm64 `.so` from
   frida/frida releases) + an embedded script via `frida-il2cpp-bridge`
   (hooks by class/method name — no RVA maintenance). Pros: no NDK compile,
   faster iteration. Cons: Gadget footprint is easier for anti-cheat to spot;
   script must survive CodeStage checks the same way.

Version-locked either way: hooks target the exact 2.10.2 `libil2cpp.so`
build. If Nekki re-ships 2.10.2 with different code, offsets must be re-dumped.

## Suggested first milestone (spike)

1. CI dumper run → `dump.cs` committed/published for 2.10.2.
2. Confirm exact signatures for: wallet/currency getters, `GetShardCount`,
   `IsHeroUnlocked`, `get_Premium`, and look for camera FOV + any dev-menu
   entry points while there.
3. One hook only (e.g. `IsHeroUnlocked` → true), built into a sideload APK,
   device-tested by the maintainer: does the game launch (PGL/CodeStage
   reactions?), does the hook fire, does the save stay intact?
4. Only then expand to currencies/premium.

## Sandbox limits hit during this exploration

- No `dotnet`/`mono` (Il2CppDumper can't run locally), no JDK (no apktool/
  apksigner), no NDK/clang (no arm64 cross-compile). Host `gcc` is x86_64 only.
- Outbound network in the sandbox is limited to GitHub/npm/PyPI, so the NDK
  and .NET runtimes can't be fetched locally — hence CI-based builds above.
- No Android device/emulator: every hook needs on-device validation.
