# Agent quick-start — morphe-patches-samsung

Handoff doc for agents continuing work on **Samsung Health Morphe patches**. Read this before touching code.

## Project at a glance

| Item | Value |
|------|--------|
| **Repo** | https://github.com/bigyank/morphe-patches-samsung |
| **Latest release** | **v1.8.0** — `returnToAppAfterWebSignInPatch` device-verified (the browser tab closes after sign-in; Health 7.1.4.003, Knox 0x1); Knox/login path device-verified on earlier bundles; the v1.7.0 additions (diagnostics, sharing) are desktop-verified only |
| **Morphe plugin** | `software.morphe.patches` 2.3.1 (patcher **2.9.0**, no token needed — deps from Gradle Plugin Portal / Maven Central) |
| **Target app** | Samsung Health `com.sec.android.app.shealth` — **latest: 7.1.4.003** (also 7.00.6.011, 7.00.0.107, 6.32.0.001, 6.31.3.013), plus an experimental any-other-build target |
| **User scenario** | Knox tripped (0x1), **unrooted** Samsung phone; stock Health blocks Knox/integrity; patched Health must launch, login, and sync |
| **Patch source URL** | `https://github.com/bigyank/morphe-patches-samsung` |

**Working setup (device-verified on v1.0.16):** Morphe Manager, **all patches enabled**, process runtime **1280 MB**, default Morphe keystore (no custom JKS). Test device: SM-S911B, Android 16, Knox 0x1: launch, account sync, Galaxy Fit3 wearable sync confirmed.

---

## What we built (chat history summary)

### Goal

Patch Samsung Health **on-device** via [Morphe Manager](https://morphe.software/) so it runs on Knox-tripped phones without root — comparable login/sync behavior to a fully patched APK workflow.

### Patches (all default-on)

1. **Disable Knox integrity checks** — stubs 16 Knox/SAK/warranty SDK methods plus content-scanned OOBE gates (`OobeKnoxStubber.kt`).
2. **Bypass Samsung Account provider checks** — dex string replace + provider stubs so login does not hit Samsung Account’s signature-checked `AccountManagerProvider`.
3. **Hide home promotion panel** (v1.4.0+) — content-scanned stub of the Discover+ ad card load path (`PromotionPanelStubber.kt`); no-ops on builds without the promotion package.
4. **Disable Samsung diagnostics** (v1.7.0+) — null-routes the Samsung Analytics collector host (`.invalid` suffix) and no-ops the DiagMonAgent writers (`DiagnosticsPatch.kt`); string-anchored, no-ops on builds without the anchors.
5. **Health data sharing on non-Samsung phones** (v1.7.0+) — forces the device-maker result inside the sharing screens only (`HealthSharingPatch.kt`); no-op on Samsung phones, skips a drifted screen instead of failing the run.
6. **Return to Health after browser sign-in** (v1.8.0+) — the redirect receiver brings the waiting sign-in screen back to the front and dismisses the browser tab (`SignInReturnPatch.kt`); shape-anchored, skips itself when the hand-off differs.

### Root-cause journey (read this to avoid repeating mistakes)

| Symptom | Actual cause | Fix |
|---------|--------------|-----|
| Knox VerifyError / OOBE crash on launch | Stubbed methods kept stale try/catch tables | Full body replace + clear exception handlers (v1.0.4+) |
| Login “server error” after patch | Not cloud — `SignatureInfoDbHelper … mismatched` + `AccountManagerProvider … blocked application` for `app.shealth` | Provider stubs + dex string replace (v1.0.11+) |
| Browser tab stays open after signing in; closing it completes the login | Not the package rename. The `sasdk://samsunghealthhybridweb/login` redirect does arrive (`ResponseReceiverActivity` hands it to the sign-in screen, which exchanges the token in the background), but the browser tab sits in Health's own task on top of that screen and nothing dismisses it; the screen's completion handling only runs while it is started | `returnToAppAfterWebSignInPatch`: the receiver re-fronts the sign-in screen with `CLEAR_TOP \| SINGLE_TOP` (v1.8.0+) |
| Thought custom keystore was required | Red herring for Morphe; real blocker was provider path | Default Morphe keystore works with account patch |
| Morphe OOM / patch loop on device | `resourcePatch` decodes ~300 MB Health resources | **Dex-only** account patch; never re-add manifest/res decode (v1.0.10 was broken) |
| CI compile failures after refactor | Morphe 1.3 needs `BytecodePatchContext` for `fingerprint.method` and smali `addInstructions` | Extension functions on `BytecodePatchContext`, logic inside `fingerprint.method.apply { }` (v1.0.12) |
| OOBE fingerprint mismatch on 6.32 | Hardcoded `util/h.p` obfuscated per build | Content-scanned `OobeKnoxStubber.kt` (v1.0.15) |
| Health 7.x SAK fingerprint | Empty `c6r` class — hard fingerprint fails | Optional `c6r` fingerprint + `SakSupportedStubber.kt` dex scan |
| Health 7.x account API refactor | `getSamsungAccountId(Context)` removed; provider gate takes `Context` | `isAccountProviderSupported(Context)` fingerprint + `AccountProviderStubber.kt` scans `SamsungAccountDataSourceImpl` |
| CI compile fail on `$this$isRooted` string | Kotlin string interpolation in `isRootedFileCheck` | Escape dollars: `${'$'}this${'$'}isRooted` (v1.0.16) |

### Refactor completed (main branch)

- Split monolithic patch files into `BytecodeStubUtils.kt`, `SigninPackageReplacer.kt`, `AccountBypassPatch.kt`, `KnoxBypassPatch.kt`, `Fingerprints.kt`.
- Removed template `extensions/` and optional `signing/` keystore from repo.
- Docs cleaned for Morphe-only workflow (no desktop patcher references in user-facing text).
- Stubs fail loudly via `PatchException` instead of silent skip.

---

## Release / changelog narrative

Semantic-release on push to `main`. Conventional commits: `fix:`, `feat:`, `refactor:`, `chore:`.

Pre-releases come from the `dev` branch (`.releaserc`: `prerelease: true`). Pushing a release-worthy commit to `dev` publishes `X.Y.Z-dev.N` as a GitHub pre-release — the version is counted from the highest stable tag reachable from `dev`, so fast-forward `dev` onto `main` first (`git push origin <branch>:dev`) — and `open_pull_request.yml` is meant to open a draft PR `dev` → `main` for the stable promotion. It can only do so with the repository setting *Allow GitHub Actions to create and approve pull requests* switched on (it was off on 2026-12-26: 403, so the v1.8.0-dev.1 promotion PR #21 was opened by hand). `releases/latest` keeps pointing at the stable.

| Version | Milestone |
|---------|-----------|
| **1.0.0** | Initial Knox bypass Morphe port |
| **1.0.2–1.0.3** | Access flags, register-safe stubs, drop bad SAK fingerprint |
| **1.0.4–1.0.5** | Clear try/catch on stub; minimal return stubs |
| **1.0.6** | First Samsung Account bypass attempt |
| **1.0.7–1.0.9** | Dex-only string replace; read-only scan before mutate |
| **1.0.10** | **Broken** — restored `resourcePatch` → OOM on device |
| **1.0.11** | **Working** — provider stubs + dex-only; login/sync confirmed |
| **1.0.12** | Refactor + `BytecodePatchContext` extension helpers; CI green |
| **1.0.13** | Samsung Health 6.31.3.013 compatibility target |
| **1.0.14** | Extra Knox SDK stubs + OOBE fingerprints (OOBE hardcoded names failed on 6.32) |
| **1.0.15** | OOBE content scan fix; SM-S911B launch + account + Fit3 sync verified |
| **1.0.16** | `$this$isRooted` dex scan + AUDIT.md; full SamsungAppsPatcher Health parity (dex-only) |
| **1.1.0** | Stable bundle; 7.00.0.107 support |
| **1.2.0** | 7.00.0.107 promoted; account path covers the 7.x refactor |
| **1.3.0** | 7.00.6.011 support; obfuscated SAK classes handled by scan |
| **1.4.0** | `hideHomePromotionPanelPatch` (issue #6); dex-diff stage + version-watch automation |
| **1.5.0** | Patcher 2.9 migration (`patch { }` builder, prepend-only stubs); desktop-verified |
| **1.6.0** | 7.1.4.003 support (issue #18) |
| **1.7.0** | `disableSamsungDiagnosticsPatch`, `enableHealthDataSharingPatch`, experimental any-other-build `AppTarget` |
| **1.8.0-dev.1** | *Pre-release* — `returnToAppAfterWebSignInPatch`, the browser sign-in tab no longer stays on top of Health; shipped desktop-verified only and device-tested from this build |
| **1.8.0** | `dev` promoted to `main` after the device confirmation (PR #21) |

Full comparison with SamsungAppsPatcher: [AUDIT.md](./AUDIT.md).

Full machine-generated log: [CHANGELOG.md](./CHANGELOG.md).

---

## Repository layout

```
morphe-patches-samsung/
├── patches/src/main/kotlin/app/bigyank/patches/
│   ├── shared/Constants.kt          # AppTarget versions, package name
│   └── shealth/
│       ├── KnoxBypassPatch.kt       # val disableKnoxIntegrityChecksPatch
│       ├── AccountBypassPatch.kt    # val bypassSamsungAccountSignatureCheckPatch
│       ├── PromotionPatch.kt        # val hideHomePromotionPanelPatch (Discover+ ad card)
│       ├── DiagnosticsPatch.kt      # val disableSamsungDiagnosticsPatch (SA + DiagMon telemetry)
│       ├── HealthSharingPatch.kt    # val enableHealthDataSharingPatch (non-Samsung maker checks)
│       ├── SignInReturnPatch.kt     # val returnToAppAfterWebSignInPatch (browser sign-in tab closes itself)
│       ├── Fingerprints.kt          # All method fingerprints (Knox + account)
│       ├── BytecodeStubUtils.kt     # stub helpers, body replacement, instruction inspection
│       ├── OobeKnoxStubber.kt       # content-scanned OOBE Knox/root gate stubs
│       ├── SakSupportedStubber.kt   # content-scanned obfuscated isSakSupported stubs
│       ├── PromotionPanelStubber.kt # content-scanned Discover+ ad card display-path stub
│       ├── AccountProviderStubber.kt# content-scanned 7.x account fetch null stub
│       └── SigninPackageReplacer.kt # replaceSigninPackageInDex()
├── scripts/
│   ├── version-loop.sh              # single-loop version bump entrypoint (--patch, --rea, --diff stages)
│   ├── preflight_fingerprints.py    # fingerprint + heuristic pre-flight vs an APK
│   ├── verify_patched.py            # asserts stubs landed in a patched APK's dex
│   ├── dex_diff.py                  # old→new APK target-set delta (fingerprints + heuristic classes)
│   ├── rea.sh                       # REA wrapper; auto-downloads the jadx-headless-mcp engine
│   ├── rea_drift.py                 # decompiles every drifted fingerprint → rea-drift-<version>.md
│   └── tests/test_scripts.py        # unit tests: python↔kotlin coupling + dex checks (no APK needed)
├── .agents/skills/shealth-version-bump/SKILL.md  # full loop runbook for agents
├── patches/build.gradle.kts         # Morphe bundle metadata; -Xcontext-receivers
├── patches-list.json                # Auto-updated by release CI — do not hand-edit
├── .github/workflows/release.yml    # build + semantic-release
├── .github/workflows/version-watch.yml  # daily APKPure poll → auto-issue on new Health release
├── .github/workflows/patch-verify.yml # manual dispatch: patch released bundle + static verify on ubuntu
├── README.md                        # User docs
├── CONTRIBUTING.md                  # Contributor notes
├── AUDIT.md                         # Comparison vs SamsungAppsPatcher + roadmap
└── AGENTS.md                        # This file
```

### Patch bundle IDs (do not rename vals)

Morphe identifies patches by Kotlin `val` names:

- `disableKnoxIntegrityChecksPatch`
- `bypassSamsungAccountSignatureCheckPatch` ← name is historical; UI title is “Bypass Samsung Account provider checks”
- `hideHomePromotionPanelPatch` (v1.4.0+, default-on; no-ops on builds without the promotion package)
- `disableSamsungDiagnosticsPatch` (v1.7.0+, default-on)
- `enableHealthDataSharingPatch` (v1.7.0+, default-on)
- `returnToAppAfterWebSignInPatch` (v1.8.0+, default-on)

---

## Technical design

### Patch 1 — Knox (`KnoxBypassPatch.kt`)

Stubs **stable SDK methods** plus **content-scanned OOBE/root gates** (`OobeKnoxStubber.kt`):

- `KnoxAdapter` (9 methods incl. `checkKnoxInitMigCondition`, `isLicenseActivated`)
- `IcccAdapter.checkKnoxCompromised`
- `KnoxControl` (3 methods)
- `IKnoxControl$Stub$Proxy` (`isKnoxAvailable`, `requestKeyInitForKnox`)
- `SakChecker.isSupported`
- OOBE: content-scanned Knox popups, `HomeAppCloseActivity` root check, `KnoxHandlerViewModel` flag getter/setter, `$this$isRooted` file checks (see `OobeKnoxStubber.kt`)

**Out of scope:** manifest/res multiuser patches and custom cert allowlists.

### Patch 2 — Account (`AccountBypassPatch.kt`)

Three layers, **dex-only**:

1. **Provider bool stubs** → return false:
   - `SamsungAccountUtils.isAccountProviderSupported` (6.3x no-arg / 7.x Context variants)
   - `AccountCountryLookup.isAccountProviderSupported`
   - `Util.getSupportAccountManagerProvider`
   - `Util.isAccountSignedInFromAccountManagerProvider`

2. **Account-ID fetch stubs** → return null: 6.x `SamsungAccountUtils.getSamsungAccountId`
   (optional fingerprint) and the 7.x `SamsungAccountDataSourceImpl.invokeSuspend`
   ContentResolver provider call (`AccountProviderStubber.kt` content scan).

3. **Dex string replace** — all `com.osp.app.signin` → `com.notsamsung.dummy` in
   const-strings and static field defaults (`SigninPackageReplacer.kt`).

Manifest/res may still contain `com.osp.app.signin` in sync-adapter XML — **that is OK**; runtime provider calls were the login blocker.

Why the string replace stays even with the Knox bypass: it is what makes Health behave as on a phone without the Samsung Account app. On a Samsung phone that app is present, and both of its paths reject a re-signed Health by an allowlist of signing certificates that lives in the account app — the provider (`SignatureInfoDbHelper … mismatched`) and the sign-in hand-off (`SaSDKManager.startStandAloneSaApp` when `Util.isStandAloneSaAppInstalled` is true). That allowlist has nothing to do with Knox. With the rename `Util.getStandAloneApplicationInfo` throws `NameNotFoundException`, so the bundled SDK (`com.osp.app.signin.sasdk.*`, un-obfuscated) takes the browser path (`CommonAPIThread` → `CustomTabBrowser`) instead. Precise alternatives exist — stub `DataConfig`'s package check, `isStandAloneSaAppInstalled` and the account-type lookups individually (LibreWrist's `shealth-samsung-account-absent`, smortthings' `SamsungLoginPatch`) — but the rename is the path device-verified here since v1.0.11; switching would need a device re-test for no functional gain.

Historical note: v1.0.11–v1.4.0 wrote an `AccountManager.getAccountsByType` redirect here, but the signin string replace rewrote its account-type string too, so it always returned null on-device. The null stub makes that explicit; a real AccountManager lookup would need a device re-test before shipping.

### Patch 4 — Diagnostics (`DiagnosticsPatch.kt`)

Two string-anchored steps, both **fail soft** (each no-ops when its anchor is absent):

1. **Samsung Analytics null-route** — `replaceStrings(string("di.atlas.samsung.com", CONTAINS) to "di.atlas.samsung.com.invalid")`: every collector host (`dc.`, `regi.`, `dls.`, `dlstb.`) gets the reserved `.invalid` TLD, so uploads fail DNS. A path after the host is preserved (`…samsung.com.invalid/v3/sdk/stream`).
2. **DiagMonAgent writers** — prepends `return-void` to void methods whose string constants contain `com.sec.android.log.diagmonagent` (the SA SDK's DiagMon property/setting registration and send-result reports). `<init>` / `<clinit>` and non-void methods are exempt: a return before the superclass call is a VerifyError, and a value-returning method must not be emptied.

### Patch 5 — Health data sharing (`HealthSharingPatch.kt`)

Finds the sharing screens by the log line `isHealthSharingAvailable: Not Samsung Device` — R8 copied the check into three: the `HsFrameworkHService.onCheck(DeepLinkIntent)` deep-link check, the My Page tile coroutine and the set-up coroutine. Inside each, every `invoke-static` of a maker check (a static `()Z` reading `Build.MANUFACTURER` plus the string `"samsung"`, identified by shape, never by name) keeps its call, but the `move-result` after it becomes `const/16 vN, 0x1`. The app-wide check is untouched and the account-country check stays. Measured on 7.1.4.003: 5 maker checks in 3 screens (bearinmindcat measured the same on 7.1.3.001 and 7.00.6.011).

### Patch 6 — Browser sign-in return (`SignInReturnPatch.kt`)

The web sign-in on 7.x: `AuthenticatorActivity` (manifest class, stable name) calls `SaSDKManager.signIn(…, redirect_uri="sasdk://samsunghealthhybridweb/login", state, code_verifier)` with a callback; the SDK opens a **custom tab from the activity itself** (`CustomTabBrowser.launchCustomTab` → `activity.startActivity`), so the tab lives in Health's task above the sign-in screen. The page redirects to the `sasdk://` URI, Android starts `ResponseReceiverActivity` (exported, `BROWSABLE`, `noHistory`, manifest-declared), whose whole `onCreate` is: read the callback slot, `Function1.invoke(uri)`, `finish()`. The callback launches the token exchange in the sign-in screen's ViewModel scope; the screen's "done → finish()" collector runs under `repeatOnLifecycle(STARTED)`, so while the tab covers it nothing closes and the login only *appears* when the user closes the tab. Stock behaviour — the rename is not involved (the redirect URI is a literal; `Lr0x;->i` is written only by `AuthenticatorActivity`).

The patch injects a block after the receiver's callback dispatch: `instance-of` the function's base class → its public `getBoundReceiver()` → `instance-of AuthenticatorActivity` → `new Intent(this, AuthenticatorActivity.class)` with `0x64000000` (`CLEAR_TOP | SINGLE_TOP`) → `this.startActivity(…)` → own `finish()` + `return-void`. Everything stacked above the sign-in screen (the tab and the receiver) is dismissed and the screen resumes.

Shapes are read from the build, never hardcoded: the callback slot and holder field from the receiver's own dispatch (`sget-object` → `iget-object` → `invoke-interface Function1.invoke`); the function class from the method in `AuthenticatorActivity` that builds the holder and writes the slot; the captured-receiver field from that function's `invoke(Object)` (`iget-object` right before `check-cast AuthenticatorActivity`); and a public instance `()Ljava/lang/Object;` whose body is exactly `return <that field>` — the field itself is **protected** (`Lp54;->receiver`, flags `0x14`), so reading it from the receiver's package would not verify.

Design constraints baked into the block (each one is a verifier rule, not style):
- **One category per register.** `v1` only ever holds ints (`instance-of` results, the flags), `v0` and `v3` only references. A register that is a reference on one path into a join and an int on another is a type conflict.
- **Own `finish()`.** On the stock no-callback path the same registers hold a `String` and a `Uri`; the block therefore ends on its own `finish()` + `return-void` instead of the stock one, so those paths never merge with the patched ones.
- **`this` is the Context and the caller.** The receiver starts the sign-in screen on itself, which frees the function register for the `Class` object (only three registers exist besides `this`; no register is added).
- Both skips and the stock skip land on their `finish()` by offset — `scripts/verify_patched.py` recomputes the three targets from instruction lengths.

### Fail policy

It differs by what a patch protects. Knox and login stubs fail loudly (`PatchException`): a silently skipped gate is a broken login. Convenience patches (promotion, diagnostics, sharing, sign-in return) fail soft — a missing or drifted anchor skips that step and logs through `java.util.logging.Logger("SamsungHealth")` — because failing the run would also take the Knox and login patches away from someone on a new build. `scripts/verify_patched.py` turns such a skip into a failed *check*, so the drift still reaches a maintainer.

### Stub implementation rules (`BytecodeStubUtils.kt`)

Morphe patcher 2.9 API (migrated from 1.3):

- `bytecodePatch`/`BytecodePatchContext` are gone — patches use `patch(name, description, default) { }` and the scan/stub helpers are **plain top-level functions** (the context is global while an APK is patched).
- Fingerprint stubs: `XxxFingerprint.returnZero()` / `.returnNull()` (hard — throw on miss) and `.returnZeroIfPresent()` / `.returnNullIfPresent()` (tolerated miss) — thin wrappers over the patcher's `returnEarly(value)`. `returnZero` picks `false` for `Z` and `0` for `I` from the method's own return type: `returnEarly` type-checks, so four Knox targets that return `int` (`checkKnoxCompromisedInternal`, `IcccAdapter.checkKnoxCompromised`, `checkWarrantyBit`, `checkKnoxInitMigCondition`) fail with "Mismatch between override type and Method return type" if handed a boolean.
- **Stubs prepend, not wipe**: `returnEarly` inserts the constant return at index 0; the original body stays as dead code and every try block keeps covering its original range. The old wipe + try/catch-clearing reflection is gone (the v1.0.4 VerifyError class of bug is impossible by construction).
- Content-scan stubbers use `stubMatches(classGate, match)` — one shared scan/stub loop returning `StubReturn` (`ZERO` / `NULL` / `VOID`); stubbers only supply predicates. Classes without hits are never made mutable.
- The promotion stub returns the obfuscated Kotlin Unit singleton, so it prepends `sget-object v0, <field>` + `return-object v0` via `addInstructions(0, …)` with the field lifted from the method body — same prepend semantics as `returnEarly`.
- Const-string replacement uses the patcher's `replaceStrings(...)` (one pass, handles jumbo); static field defaults (which `replaceStrings` skips) are swept in `SigninPackageReplacer.kt`.
- Multi-instruction blocks go in with `addInstructions(index, smali)`; an inline `:label` inside the block is fine, a label at its very end is not (there is no instruction left to attach it to — give the block its own trailing instruction instead). Patcher 2.9 API facts that cost debugging time: `Opcode.name` is the smali mnemonic (`invoke-direct/range`), not the enum constant — compare opcode *families* by stripping `/range`; range invokes implement `RegisterRangeInstruction` (`startRegister`, `registerCount`), 35c invokes `FiveRegisterInstruction` (`registerC..G`); `ClassDef.methods` is an `Iterable` (`?.methods.orEmpty()` does not compile); and in `AuthenticatorActivity` `finish()` clears the callback slot and precedes `onCreate` in the class, so "the method that writes the slot" must be narrowed to the one that also builds the holder.

---

## Build & CI

### Local (no token needed)

```bash
./gradlew :patches:buildAndroid generatePatchesList clean
```

Output: `patches/build/libs/patches-*.mpp`

CI runs the same Gradle command on push to `main`, then semantic-release publishes GitHub release + updates `patches-list.json` and README patch table.

### Common compile errors

| Error | Fix |
|-------|-----|
| `Unresolved reference: returnEarly / findMutableMethodOf` | Import from `app.morphe.patcher.util`; `findMutableMethodOf` is a `MutableClass` extension: `mutableClass.findMutableMethodOf(method)` |
| `Unresolved reference: classDefBy / mutableClassDefBy / replaceStrings` | Top-level functions live in `app.morphe.patcher.patch` since patcher 2.3 |
| `checkAndroidApi` (AnimalSniffer) fails | Patch code used a JDK API missing on Android API 26 — rework with dexlib2/patcher types |

---

## Device testing checklist

1. Morphe Manager → process runtime **1280 MB**.
2. Add patch source; select the **latest** Health APK (currently **7.00.0.107** or **6.32.0.001** universal).
3. Enable **both** patches; patch on device.
4. Uninstall stock Health; install patched APK.
5. Verify:
   - App launches (no Knox OOBE loop)
   - Samsung Account login succeeds
   - Data syncs
6. Logcat signals:
   - **Bad:** `SignatureInfoDbHelper`, `AccountManagerProvider`, `blocked application`, `app.shealth`
   - **Good:** no provider signature mismatch after patch

---

## Debugging guide

### Login fails after patch

- Confirm all patches enabled and **[latest release](https://github.com/bigyank/morphe-patches-samsung/releases/latest)** (v1.4.0+).
- Capture logcat during login; search for `SignatureInfoDbHelper` / `AccountManagerProvider`.
- If provider lines appear → account patch did not apply (wrong version, patch disabled, or fingerprint mismatch on new Health build).

### Browser tab stays open after sign-in

- Expected with the stock flow and with bundles before v1.8.0-dev.1: the login completes behind the tab (`Health.Server.Account: Received sasdk://…` then `Received login response …` in logcat) and shows once the tab is closed. `returnToAppAfterWebSignInPatch` re-fronts the sign-in screen as soon as the redirect arrives.
- Confirm the patch applied: the Morphe log line `Sign-in return: ResponseReceiverActivity brings the sign-in screen back on redirect (…)`. A line starting `Sign-in return:` with `patch no-ops on this build` names the shape that drifted — fix the discovery step, do not hardcode names.
- If the log line is there but the tab still stays open, capture logcat around the redirect (`adb logcat -s Health.Server.Account ActivityTaskManager`) and check whether the tab really sits in Health's task (`adb shell dumpsys activity activities | grep -A12 <task id>`).

### Morphe OOM / infinite loop

- Force-stop Morphe; set 1280 MB runtime; close other apps.
- Ensure account patch is **bytecode-only** (no `resourcePatch`).
- Do not use v1.0.10-era builds that decode resources.

### VerifyError on launch

- Historical cause (pre-2.9 bundles): stale try/catch after a body wipe. Patcher 2.9 stubs prepend instead of wiping, so a freshly built bundle cannot have this bug — if it appears, suspect an old bundle or a patcher regression.
- Check Knox fingerprints match target APK (access flags, method names).

---

## Extending to a new Health version (single loop)

The whole flow is one loop, codified in `.agents/skills/shealth-version-bump/SKILL.md`:

```bash
scripts/version-loop.sh <version>                     # download → pre-flight → report (exit 0 = green)
scripts/version-loop.sh <version> --diff 7.00.6.011   # + target-set dex diff vs cached baseline
scripts/version-loop.sh <version> --rea               # + REA decompiles every drifted fingerprint
scripts/version-loop.sh <version> --patch             # + desktop patch via morphe-desktop CLI + stub verify
```

1. **Discover** — the version-watch workflow auto-opens an `app-update` issue when APKPure lists an untracked release; manually, `apkeep -a com.sec.android.app.shealth -l -d apk-pure /tmp` (newest may be a beta — target the newest **stable**, cross-check APKMirror via web tools).
2. **Run the loop** — downloads the APK via `apkeep` (APKPure) into `.cache/apks/`, then `preflight_fingerprints.py` verifies all fingerprints + scan heuristics against the dex without running Morphe. JSON report: `.cache/apks/preflight-<version>.json`.
3. **Interpret** — hard failures are non-optional fingerprint drift or `account_provider_fetch` with zero hits. Everything else (optional fingerprint variants, OOBE scans at 0 hits on 7.x) is expected; see the skill's interpretation table.
4. **Fix drift** — start with `--diff` (what actually moved on the patch surface) and `--rea` (decompiled evidence per drifted fingerprint). Fall back to androguard snippets (skill §3a) or jadx + `jadx-ai-mcp` / `jadx-morphe` plugins for live xref/smali inspection. **Drift policy:** prefer migrating a drifted target to a content-scanned stubber over re-pinning exact signatures (ReVanced v22 dropped fingerprints for matchers for the same reason). Extend `*Stubber.kt` heuristics — never hardcode obfuscated names.
5. **Add `AppTarget(version = "x.y.z")`** in `Constants.kt` — a concrete target is what marks a build verified. (Unlisted builds already patch through the experimental catch-all target at the end of the list; leave that one last.)
6. **Build** (`./gradlew :patches:buildAndroid generatePatchesList clean`), **device-test on Knox 0x1** (launch, login, sync), then PR with device model + Knox status + results.

No device verification → do not claim support in docs.

---

## Hard rules (do not break)

1. **Never re-add `resourcePatch`** for account manifest/res sed — OOM on ~300 MB APK on-device.
2. **Keep account patch dex-only** — string replace + provider stubs only.
3. **Keep all patches default-on** unless there is a proven reason not to.
4. **Do not rename** `bypassSamsungAccountSignatureCheckPatch` / `disableKnoxIntegrityChecksPatch` vals.
5. **Stubs go through `returnEarly` / the prepend pattern** — never wipe method bodies or clear try/catch tables by hand; never reintroduce reflection on patcher internals.
6. **Default Morphe keystore is sufficient** — do not require custom JKS in docs or patch metadata.
7. **Do not commit** unless the user asks.
8. **Knox/login stubs fail loudly, convenience patches fail soft** — do not turn the promotion, diagnostics, sharing or sign-in-return patches into `throw`s (see "Fail policy" under Technical design), and do not make a Knox or login stub tolerate a miss.
9. **Injected bytecode must verify** — a scratch register keeps one category on every path into a join (ints in one register, references in the others); a block that reuses a method's registers ends on its own trailing instruction when the stock paths hold other types there. Read back the patched dex (`dump` the method) and recompute every branch target before calling an injection done.

---

## Related context

- **User-facing docs:** [README.md](./README.md)
- **Contributor workflow:** [CONTRIBUTING.md](./CONTRIBUTING.md)
- **Prior conversation transcript** (full debug arc): Cursor agent transcript `c67d5233-6c77-4c87-8892-b6748d201a42` in SamsungAppsPatcher workspace (if available to the agent).

---

## Quick commands

```bash
# Clone
git clone https://github.com/bigyank/morphe-patches-samsung.git
cd morphe-patches-samsung

# Build (no token needed since the patcher moved to Maven Central)
./gradlew :patches:buildAndroid generatePatchesList clean

# Check latest release
gh release view --repo bigyank/morphe-patches-samsung

# Single-loop version bump (download + pre-flight + report)
scripts/version-loop.sh 7.00.6.011

# Drift-focused dex diff vs a cached baseline
scripts/version-loop.sh 7.00.6.011 --diff 7.00.0.107

# REA-assisted decompilation (drift evidence or one-off inspection)
scripts/version-loop.sh 7.00.6.011 --rea        # markdown drift report after pre-flight
scripts/rea.sh inspect-android-method \
  .cache/apks/com.sec.android.app.shealth@7.00.6.011.apk \
  com.samsung.android.sdk.healthdata.privileged.samsungaccount.SamsungAccountUtils isAccountProviderSupported

# Patch verification on CI (released bundle vs a stock APK, ~5 min)
gh workflow run patch-verify.yml --field version=7.00.6.011

# Watch CI
gh run list --repo bigyank/morphe-patches-samsung --limit 3
```

---

## Current status (as of v2.0.x)

- **Toolchain:** Morphe patcher 2.9 / Gradle plugin 2.3.1 / Gradle 9.9.4, no build token. `generatePatchesList` depends on `buildAndroid`: the release pipeline publishes what that task leaves in `build/libs`, and only `buildAndroid` adds `classes.dex` (plugin 1.x put it in `jar`)
- **CI:** `./gradlew :patches:buildAndroid generatePatchesList clean` and the release's `./gradlew generatePatchesList` pass locally; the Release workflow run for v1.5.0 (run 50625168547) is the GitHub-runner record. `.releaserc` releaseRules now lead with `{breaking: true, release: "major"}` (a breaking feat released as v1.5.0 instead of v2.0.0 because custom rules shadowed the default breaking rule)
- **Device:** launch, account sync, Galaxy Fit3 wearable sync confirmed on SM-S911B, Knox 0x1; 7.00.6.011 device-verified via v1.3.0-dev.1; v1.4.0-dev.2 device-verified (promotion panel gone, Knox bypass + account + sync intact) — all on 1.x-patcher bundles. **The v2.0.0 bundle is desktop-verified only**: Morphe Desktop 2.7.0 patches stock 6.31.3.013, `scripts/verify_patched.py` passes, and the per-method dex comparison with the v1.4.0 output shows the same changed methods with the original bodies kept behind the stubs (plus `getSamsungAccountId`, now a null stub, and one stub in front of a method that already returned false). Launch, Samsung Account login and sync need a device re-test before it counts as device-verified
- **Stable targets:** Samsung Health 7.1.4.003 (desktop-verified: pre-flight PASS + Morphe Desktop 2.7.0 patch + `verify_patched.py`; device-verified with v1.8.0-dev.1 for launch and browser sign-in with all six patches — sync not re-checked) / 7.00.6.011 / 7.00.0.107 / 6.32.0.001 / 6.31.3.013 with all default-on patches
- **Login on re-signed builds (README troubleshooting):** Samsung's sign-in SDK only mints a valid web-login token when a whitelisted browser app (stable Chrome, Samsung Internet) is installed — otherwise the fallback page rejects any browser with "browser is not supported" (Mozilla Bugzilla 1904118). Patched Health needs stock Chrome + updated Android System WebView installed for sign-in to work. (An earlier note here blamed the post-login redirect on the `com.osp.app.signin` rename — wrong: the redirect URI is a literal and does arrive; what stayed open was the browser tab, see the next bullet.)
- **Browser sign-in return (v1.8.0; device-verified):** `returnToAppAfterWebSignInPatch` on 7.1.4.003 with the locally built bundle (Morphe Desktop 2.7.0; `verify_patched.py` 7/7 — `Sign-in return: OK — re-front block in place (Lp54;->getBoundReceiver()Ljava/lang/Object;)`; 59 classes changed, the receiver being the new one). Read back from the patched dex: block as designed, both skips on the block's own `finish()`, the stock no-callback skip on the stock `finish()`. Device-verified with the v1.8.0-dev.1 bundle on a Knox 0x1 phone running 7.1.4.003 (maintainer report, 2026-12-26): the tab closes after browser sign-in, which is what promoted it to the stable v1.8.0. The released `v1.8.0-dev.1` bundle was then run by `patch-verify.yml` on the four older targets: the patch takes effect on 7.1.4.003 only. On 7.00.6.011 and 7.00.0.107 it skips itself (`nothing in AuthenticatorActivity registers the callback built from …`), on 6.32.0.001 and 6.31.3.013 too (`the callback dispatch is no longer followed directly by finish()`), so the tab stays open there as before; every other check passed (runs 51950434899, 51950438271, 51950441910, 51950445385). `verify_patched.py` reports those skips as `signin_return_refront`. Covering them means widening discovery steps A and B, never hardcoding names. An independent write-up (LibreWrist's Samsung Health survey) saw the same hand-off stall on the *stock* app, so the mechanism is not re-sign specific
- **Version loop:** `scripts/version-loop.sh` validated end-to-end on desktop — pre-flight PASS on 7.00.0.107 (baseline), 7.00.6.011, and 6.32.0.001; stage 4 (`--patch`) proven with both the released and locally built bundles (18/18 stubs, account fetch stub, signin replace). Stage 4 used to abort on versions missing from `Constants.kt` AppTargets; since v1.7.0 the bundle carries an experimental catch-all `AppTarget(version = null, isExperimental = true)`, so the script now reports that the catch-all applies and continues — a concrete target is still what marks a build verified
- **v1.7.0 patches (desktop-verified only):** `disableSamsungDiagnosticsPatch` and `enableHealthDataSharingPatch` on 7.1.4.003 with the locally built bundle (Morphe Desktop 2.7.0; `verify_patched.py` 6/6 — SA host null-routed in 2 methods, 3 DiagMon writers stubbed, 5 maker results forced in 3 sharing screens; 58 classes changed). Not device-tested. `patch-verify.yml` with the released bundles on the four older targets (2026-12-26): diagnostics land on all four; sharing is forced on 7.00.6.011 and 7.00.0.107 (5 maker results each) and skips itself on 6.32.0.001 and 6.31.3.013 (`no sharing check takes the DeepLinkIntent — the gate set changed on this build`), which `verify_patched.py` reports as `health_sharing_forced`
- **REA integration:** `rea-agents` CLI 6.5.0 + jadx-headless-mcp 0.7.1 engine (auto-downloaded to `.cache/tools/` by `scripts/rea.sh`). `version-loop.sh --rea` decompiles every drifted fingerprint into `.cache/apks/rea-drift-<version>.md`; validated on 6.32.0.001 (version-expected fingerprint drift explained with decompiled Java, `AccountCountryLookup` correctly reported absent). REA adb commands (`install-adb-package --replace`, `collect-adb-bugreport`) documented in the skill for device sessions — untested, no device attached yet
- **Dex diff:** `version-loop.sh <ver> --diff <baseline>` (stage 1a, `scripts/dex_diff.py`) — target-set delta between two APKs with per-method body hashes + REA follow-up commands; validated on 7.00.0.107→7.00.6.011 (257 focused rows: `c6r` add, promotion/Knox churn, obfuscation renames)
- **Version watch:** `.github/workflows/version-watch.yml` — daily APKPure poll via `apkeep -l`; auto-opens an `app-update` issue for untracked releases, auto-closes once the version ships in `Constants.kt`. APKMirror RSS is Cloudflare-blocked (403 probe) — APKPure list is the machine path
- **Patch verification (CI):** `.github/workflows/patch-verify.yml` — manual dispatch; ubuntu-latest downloads the stock APK, patches with a released bundle (morphe-desktop CLI), and runs `verify_patched.py` (~5 min); uploads the patched APK as artifact. Validated green on 7.00.6.011 with the v1.4.0 bundle. An emulator launch-gate revision was attempted and **dropped** — hosted runners cannot reliably emulate arm-only apps (macOS runners block nested HVF on macos-14/15; Linux ubuntu runners needed KVM udev workarounds, and ARM-translation emulation destabilized the emulator mid-launch); runtime validation stays device-only
- **Workflow activation note:** `schedule:`/`workflow_dispatch` workflows register only from the **default branch** — version-watch and patch-verify activated on the v1.4.0 promotion merge. Treat CI workflow failures as workflow bugs (`ci:` commits — no release), not patch regressions
- **Known variant note:** APKPure universal 6.32.0.001 lacks the OOBE gate shapes the APKMirror build has (pre-flight reports them as drift intel: `HomeAppCloseActivity->onCreate`, `gdc->k`); SDK fingerprint stubs still cover Knox
- **Build auth:** none needed since the patcher 2.x migration — dependencies come from the Gradle Plugin Portal and Maven Central (the old GitHub Packages `read:packages` requirement is gone)
- **Open issues triaged:** #7 Watch4 sync = gate lives in Galaxy Wearable + watch-side signature trust (outside Health dex, documented gap in AUDIT.md); #6 ad panel = **shipped in v1.4.0** (`hideHomePromotionPanelPatch`) — close when confirmed on more devices; #2/#10 = new-app scope (Health Monitor / Gallery), framework is reusable
- **Open work:** separate Wearable Morphe repo if expanding scope — see [AUDIT.md](./AUDIT.md)
