# BimiBoo Mysteries 2.92: world-access patch

## Supported input and provenance

- Package `com.bimiboo.mysteries`, version **2.92**, code **1347**, **arm64-v8a**.
- Complete base + ARM64 split APKS/XAPK, not the base alone.
- Fetched from Google Play on 2026-12-23 with no requested version override.
- Base SHA-256: `d8cfe63869fe3cf3dee80a8ef9ff539f33dc2f6c2971484fb2306ccda35061da`.
- ARM64 split SHA-256: `fb9bad4d8462e6f4540362019836e5da9c6137a6763c0bcd1939cf1621b612bc`.
- Both APKs have publisher certificate SHA-256 `fe53f8c2b5fc0053c3382b2e4a156f1de999010c7d0e7a9c19841002127d1e1e`.
- Original `lib/arm64-v8a/libil2cpp.so`: **48,701,064 bytes**, SHA-256 `a0d1d312dd17b222bc407500e3dc893c94fb0ecc0dab1dd64c5b550fcb382fc2`.

## Minimal app-specific seam

Opt-in patch: **Play all BimiBoo Mysteries worlds** (`default=false`).

Unlike a Boolean-owned gate, `MysteriesHelpers.IAPHelper.GetPurchaseState(Pack)`
returns an enum: **Opened=0, Closed=1**. Returning Boolean true would lock the world.

The metadata-v39 typed map and executable instructions establish this edit:

- Method VA `0x1397240`; instruction VA `0x1397278`.
- Instruction file offset `0x1393278`, calculated using the executable ELF PT_LOAD segment, not a guessed image-base subtraction.
- `60 00 00 36` (`tbz w0,#0,0x1397284`) becomes `1f 20 03 d5` (`nop`).
- Execution reaches the existing `mov w0,wzr` open-state return and original epilogue.
- Metadata/class initialization and the existing overall `AppOwnership.IsAppPurchased` call remain; its answer is not modified. The local closed/per-product fallback is skipped.

The production validator accepts only this complete audited native image, or its
exact already-patched form. It validates size, instruction and full normalized
image hash **before mutation**. Unknown images, out-of-site changes and truncated
libraries fail closed. No general store/receipt/Pass/subscription implementation,
cryptographic code, or saved ownership data is changed.

## Actual consumers, not just an isolated predicate

Typed mapping was cross-checked against raw ARM64. Craft Anything studied the
world-state gate and menu/gallery consumers (evidence
`ev_cb822da34eebe0067392898eac5690dcfdeaca1b8164fe83b8d383b8e784595f`,
`ev_d7535bcb00e60e7a20a755839a56c858507ea97383892f411c132d13742c2d4a`,
`ev_20060e7c3ee4155c928e4013b5f0479139cb7137c02299499945771b9e0ae22c`).
An independent typed-map/Capstone review confirmed the seam and scanned executable
segments for both immediate `B` and `BL`; nine direct callers were found.
These are static derivations, not observations on Android.

- **Main menu locker:** `MainMenuPack.CheckPurchaseStatus` calls at `0x1397214`, then `cmp w8,0; cset w1,ne` supplies `GameObject.SetActive`. Opened hides the actual locker.
- **Gallery construction:** `GetOpenedPacks` calls at `0x139eccc`; nonzero skips inclusion. The resulting list feeds `InitScrollView` / `CreatePage` to omit world locks initially.
- **Gallery refresh:** `UpdateLocks` obtains that same list and disables opened pages' lock children.
- **Scene launch:** `GalleryScroll.OnInnerItemClicked` calls at `0x13b0f64`; zero branches at `0x13b0f68` to the play path at `0x13b0fac`. Closed goes to `ShowPackOffer`. The play path sets level/pack, validates scene availability and calls `LoadSceneAsyncWithTransition` at `0x13b1100`.
- **Other consumers:** alternate menu lock/price widgets and `EntitlementsRevokedHandler.IsCurrentPackLocked` share the seam. The current-pack guard therefore also sees an open world without changing account state.

The ten enumerated worlds are Jungle (4), Arctic (0), Asia (1), City (2), Desert
(3), Island (11), Space (6), Africa (8), WildWest (7), and Sea (5).
**FullVersion=9 and None=10 are sentinels, not worlds.**

## Verification performed

1. RED against the unmodified native input: **18/80** controlled world-access
   cases remained Closed. The previous official v1.12.0 MPP also failed the
   production test because the Mysteries patch class was absent.
2. The actual compiled production validator passed **8 checks**: exact edit,
   idempotency, unknown site, unrelated mutation, corrupted prior output,
   truncation, missing payload, and a different app's Puzzles native image.
   Rejections leave their input unchanged.
3. Official Desktop 1.19.1 / embedded Patcher 2.0.1 successfully processed the
   complete original APKS with the opt-in patch, validation, unsigned output and
   FULL bytecode mode requested. Since the patch edits native resources only,
   the actual execution correctly reported bytecode compilation mode NONE.
4. On that **rebuilt APK**, 80 real ARM64 method executions (10 worlds × app-owned
   × product-owned × cold/warm initialization) all returned Opened=0 while
   preserving SP/LR/x19/x20. Runtime initialization and ownership helper calls
   are explicitly controlled stubs, not real account/server observations.
5. Six real consumer-snippet cases checked zero/nonzero menu-lock visibility,
   opened-list inclusion and gallery play-versus-offer branching. Unity's actual
   SetActive/scene loader is not run by these isolated tests.
6. Compared with an independently merged, untouched baseline, **all 374 other
   payloads** were byte-identical, including DEX, assets, manifest/resources and
   other native libraries. Only the single four-byte native instruction changed.
   Signature/stamp artifacts are excluded from this content comparison.
7. SDK `zipalign -c -P 16 4` passed. SDK badging confirms package/version/code/ABI.
8. The real CLI rejected a base-only APK with the expected missing ARM64 split
   error and created no output APK.

The full development MPP compiled twice from the same captured sources to
byte-identical output. All bundle/extension DEX instruction audits and the ten
existing JUnit tests passed. The initial wrapper stopped at a stale tracked
patch inventory (20 instead of 21); running the official PatchListGenerator
regenerated it, leaving the previous 20 entries unchanged. Subsequent metadata
validation matched all 21 entries, and all compilation inputs still matched the
captured snapshot. This is a standalone/non-Gradle build using Desktop 1.19.1 /
Patcher 2.0.1, not a claim that the initial wrapper invocation exited cleanly.
It is a development artifact, not the existing stable v1.12.0 release bundle;
compatibility with older Manager/Patcher versions is untested.

Patched native SHA-256:
`c06573c6f233e34784fcd49a9b8049a8b1f73a3665a20960e0cf56820d1bb768`.

No new runtime extension, tracker SDK, permission or network endpoint is injected.
Existing upstream SDKs and network behavior are not removed or proven inactive.
The verification APK is unsigned; no new delivery signing identity was generated.

## Reproduce

Use an MPP containing this patch and the complete original input:

```sh
java -jar "$DESKTOP" patch --exclusive \
  -e 'Play all BimiBoo Mysteries worlds' \
  --unsigned --validate --bytecode-mode=FULL \
  -p "$MPP" -o Mysteries-worlds-unsigned.apk \
  -r patch-result.json -t "$SCRATCH/patch-work" Mysteries-2.92.apks

# Generate a stock baseline through the same independent split merger.
java -cp "$DESKTOP" scripts/BimiBooMergeBaseline.java \
  Mysteries-2.92.apks Mysteries-stock-merged.apk

# Requires Python with unicorn==2.1.4.
PYTHONDONTWRITEBYTECODE=1 python scripts/verify_mysteries.py \
  Mysteries-2.92.apks Mysteries-worlds-unsigned.apk \
  --baseline Mysteries-stock-merged.apk --report verification.json

# Extract the original native library from its ARM64 split first.
java -cp "$DESKTOP:$MPP" scripts/MysteriesNativeTest.java original-libil2cpp.so
# Optionally pass the Puzzles 3.45 native library as the second argument
# to include the eighth, different-app rejection check.
```

## Limits

- **No Android installation or actual gameplay test has been performed.** Native
  instruction execution and static call flow are not a Unity/device test.
- `GalleryGameIconHolder.IsImplemented`, known-level checks, scene names and
  streamed-level availability remain intact. Unimplemented world/game
  combinations or missing assets do not become playable by changing ownership.
- The gate is not input-range guarded: direct sentinel/invalid enum calls also
  report Opened. `GetPrice` and `ShoudShowFullVersion` consume the same gate, so
  price/full-version presentation can change too. Sentinels are not scenes.
- Explicit purchase/restore and Pass-launch flows remain otherwise unchanged and
  can still be manually invoked. This patch does not establish a subscription or
  remove every unrelated onboarding/upsell screen.
- Only the exact ARM64 2.92/1347 image is supported. A later update needs fresh
  native mapping and verification, not reuse of these offsets.
- Signing compatibility with an existing installation requires its legitimate
  matching signing key. An unsigned verification artifact is not an installable
  compatible update, and a publisher certificate cannot supply the private key.
