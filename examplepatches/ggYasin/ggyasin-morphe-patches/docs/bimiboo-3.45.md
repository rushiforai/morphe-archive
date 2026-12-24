# BimiBoo Puzzles 3.45 ARM64 — v1 character/pack patch

## Scope and input

- Package `com.bimiboo.puzzles`, Google Play version `3.45`, build `1353`.
- ARM64 only; supply the complete base + ARM64 split, not the base alone.
- Original minimum Android API 32, unchanged.
- Base SHA-256: `76a03aece83d53d7e4b776dd91f734cf65fd6b173361c780ed641165fb395f20`.
- Split SHA-256: `39c8d1b0ad761586ed44fa79a569be1bb5e08553e229de0e0dd50121d4561d8c`.
- Publisher certificate verified on both originals:
  `4ffd5fb0b29e017a1550f6513bf10b958cbf4cdf85af9747318be4743ff004e4`.

The opt-in patch is **Play all BimiBoo Puzzles characters**. It changes two
app-specific rules: menu pack availability and the in-scene character blocker.
No purchase is performed, account entitlement changed, or receipt/subscription/
restore-handler implementation edited.

## Why two rules, not one

The independent caller audit found a concrete counterexample to the initial
single-rule idea. The character gate reaches `CheckBlocker.isInteractable` and
its blocker object, but menu lock visuals depend on a separate pack gate:

```text
Scroll.Awake -> PackBank.bbv -> PurchaseController.bcs
    -> OwnershipRules.IsPackOpen -> PurchaseData +0x20
    -> PackBlock.bcc -> GameObject.SetActive(_block, !open)

CheckBlocker.Start / DelayedSceneLoader.cm.MoveNext -> CheckBlocker.kv
    -> fy.brl (tail B, not BL) -> OwnershipRules.IsCharacterOpen
    -> CheckBlocker.isInteractable and GameObject.SetActive(blocker, !open)
```

A BL-only search missed the real tail-call at VA `0x149cee0`; absence of a BL was
not proof of unreachable code. The eventual runtime-selected scene/prefab wiring
is not completely established. This evidence does not substitute for a device
playtest. No claim is made that every unrelated paywall route is suppressed.

## Audited native edits

Metadata version 39 was parsed with `c01ns/Il2CppDumper`, commit `a5a1d1e`, built
with .NET 8. The fork resolves Android packed relocations. Names/signatures were
cross-checked with raw AArch64 instructions and ELF load segments, rather than
inferred from strings. The relevant static methods are:

```csharp
Puzzles.PassHost.Core.OwnershipRules.IsPackOpen(
    Nullable<bool> pass, StoreSnapshot store, string sku) -> bool;
Puzzles.PassHost.Core.OwnershipRules.IsCharacterOpen(
    Nullable<bool> pass, StoreSnapshot store, string character, string buyingSku) -> bool;
```

- `IsPackOpen`: entry VA `0x20054e0`, file `0x20014e0`.
  At VA `0x2005618`, `bl IsSpecialSku`; at VA `0x200561c`,
  `tbz w0,#0,0x2005640`. Replace the latter instruction at **file `0x200161c`**
  with NOP, reaching the existing `mov w0,#1` at `0x2005620` and normal epilogue.
- `IsCharacterOpen`: entry VA `0x2005908`, file `0x2001908`.
  At VA `0x2005a44`, `bl IsFreeCharacter`; at VA `0x2005a48`,
  `tbz w0,#0,0x2005a6c`. Replace the latter at **file `0x2001a48`** with NOP,
  reaching the existing `mov w0,#1` at `0x2005a4c` and normal epilogue.

At each site, bytes **`20 01 00 36` -> `1f 20 03 d5`** (TBZ -> NOP). Total:
**two instructions / eight bytes**. Both original initialization paths, free/
special helpers and normal register/stack restoration remain. Do not copy these
file offsets to another version/ABI or assume a universal ELF VA/file delta.

`libil2cpp.so` identity: 49,760,104 bytes, original SHA-256
`265da23bfc6882af7cee69a6146d53ffb40c9be9f6a941c1c61377d1d91954d7`.
Two-rule output SHA-256:
`ec8cd7cb3785b20bace354d60ab5c1550cdd8596b4bfe597965d293fef71dae7`.

The production validator accepts only stock instructions or these known NOPs,
normalizes both sites and verifies the whole original image before writing.
Unknown native mutations, site bytes and sizes fail closed. Repatching is
idempotent; known one-site candidates upgrade to the two-rule patch. Original
APKs and native inputs remain untouched.

## Build and verification

A standalone one-patch `PatchLab-BimiBoo-Puzzles-v1.0.0.mpp` was compiled twice
from independently captured source; byte-identical MPP SHA-256:
`65317d43a3ee3f9ece9952b13d6f1d3dcf6767098e45fbd9d6b77134933de2e4`.
This standalone artifact is distinct from the versioned full GitHub release
bundle. Its manifest records actual Patcher **2.0.1** API from Desktop **1.19.1**;
JDK 21, Kotlin 2.4.0, D8 9.4.26. The repository's declared Gradle environment is
verified separately by GitHub CI. DEX instruction audit passed without bundled
host/runtime classes; official Desktop resolves the opt-in patch.

The complete original APKS patched/rebuilt without force or continue-on-error,
using `--exclusive --validate --bytecode-mode=FULL`. Actual output DEX mode NONE:
this is a raw resource/native patch and does not inject a DEX loader or SDK.

Executed verification:

- **RED:** the earlier character-only candidate fails the new two-rule production
  assertion. Unmodified merged original fails output verification as well.
- **GREEN:** ten compiled production-validator checks passed: exact stock->both
  edits, idempotency, invalid instructions at each site, each one-site upgrade,
  unrelated mutation, corrupted prior output, truncated image and empty input.
- Actual rebuilt APK contains precisely the eight-byte edit in the native ELF.
- Independent no-patch merge of original splits: all **320 other payload entries**
  are byte-identical, including DEX, manifest, resources, assets and other native
  libraries (apart from publisher signatures/stamps on re-signing).
- Unicorn executes each gate's edited branch and its actual success epilogue for
  both helper-result values. Both return true with stack/callee registers restored.
- An additional independent 64-case character-gate test uses explicitly modeled
  runtime metadata/helper stubs. It is not a real Unity or Android execution.

Reproduce static/native checks:

```sh
python scripts/verify_bimiboo.py ORIGINAL.apks PATCHED.apk --baseline MERGED_STOCK.apk
java --class-path DESKTOP.jar:PATCH.mpp scripts/BimiBooNativeTest.java ORIGINAL.so
java --class-path DESKTOP.jar scripts/BimiBooMergeBaseline.java ORIGINAL.apks MERGED_STOCK.apk
```

Python requires Unicorn 2.1.4 in a separate virtualenv. Final private delivery
must additionally pass SDK `apksigner verify` and `zipalign -c -P 16 4` after
signing with the chosen existing user key. Never generate a fresh delivery key
as an assumed update-compatible identity.

## Device and delivery limits

**No Android phone/emulator is connected. Actual princess/other-character
selection, Android linker behavior and full gameplay remain untested.** The
instruction checks do not prove whole-game behavior; other scene/prefab routes
may require follow-up based on device results. The patch is opt-in for this
reason and should not be advertised as an end-to-end gameplay guarantee.

The output is a single APK merged from the full split input. A user signing key
cannot update the original publisher-signed Play installation. Preserve existing
app data and verify installed signing identity before choosing an install path;
uninstalling the app can delete its data. Signing identity is separate from the
MPP, and private keys/passwords are never distributed in this repository.

For Telegram, split an oversized APK into conservative sub-50-MB volumes, test
archive integrity, and compare the extracted APK hash with the verified signed
original. Download all volumes into one folder and open `.7z.001` with ZArchiver
or 7-Zip. Do not publish APKs publicly merely to work around private upload limits.
