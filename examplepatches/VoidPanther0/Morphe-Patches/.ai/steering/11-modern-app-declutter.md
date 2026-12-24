# Modern App Declutter

Practical guide for removing the modern noise from an Android app: AI entry
points, forced gates, and live ad breaks. The reference project is
[semicoloncolonel/mobile-enhancement-patches](https://github.com/semicoloncolonel/mobile-enhancement-patches),
a Morphe patch source that covers many streaming and news apps. Its
conventions are worth copying; its code is GPL-3.0 and is not copied here.

Read `docs/2_2_patch_anatomy.md`, `docs/2_2_1_fingerprinting.md` and
`docs/4_apis.md` before writing any of these patches. Then read
`.ai/steering/03-common-bypass-patterns.md` for the shared bypass rules and
`.ai/steering/08-advanced-patch-patterns.md` for options and warning-vs-throw.

## The rule that orders everything

Find the smallest gate that controls the behavior, prove it in smali, then
change it once. A patch that hides ten buttons is ten future breakages; a patch
that turns off one feature-flag reader is one. The reference repo does this:
most "Disable AI" work is a single gate at the top of each app's flag reader,
not a deletion of every chat bubble.

Keep the app's own state machine intact. Hiding a button is safe; removing the
screen or the callback that the rest of the app expects can crash it. Prefer
`returnEarly(value)`/`returnLate(value)` over hand-written smali when a method
only needs to return a constant, and prefer `returnLate` when the method still
has side effects (registering a listener, writing a cache) that other code
depends on.

## Hiding AI buttons, summaries and chat entry points

Goal: the AI affordance disappears, the rest of the app keeps working.

1. Locate the decision, not the drawing. Look for a feature-flag reader, a
   capability check such as `isAiEnabled()`/`canSummarize()`, or a remote
   config field. The reference repo calls this the app's feature-flag reader
   and gates it at method entry.
2. If the flag is read in many places, gate the reader once. If each feature
   has its own check, one patch per feature is still correct: "Hide AI
   summaries" and "Hide AI chat" are different behaviors.
3. Match with stable anchors: a library class name such as
   `Lkotlin/Unit;`, a resource id via `resourceLiteral(...)`, a unique log or
   analytics string, a method signature, or an `instance-of` against a named
   track/event type. Never pin an obfuscated class or method name.
4. Inject at the top of the method with `addInstructionsWithLabels` and an
   `ExternalLabel` that jumps back to the original first instruction, so the
   normal path still runs. If the method has no local register free, throw a
   `PatchException` with the class and method rather than clobbering an argument
   register.

Watch out:

- Summary and chat often share a backend client. Hiding the button may be all
  you need; killing the client can break unrelated search or recommendations.
- A summary may be embedded in an article renderer, not a standalone button.
  Hide the host view (`resourceXml` on the layout, or the Compose component's
  content method) instead of the API call.
- If the AI feature is server-gated, a local hide only removes the entry point.
  Say so in the description. Do not claim the feature is disabled.

## Skipping forced login, onboarding and consent prompts

Only patch gates that are decided locally. Typical local gates are a
`hasSeenOnboarding` boolean, a first-run preference, a "skip" path that exists
but is hidden, or a consent dialog whose result is stored on device.

- Find the single writer of the flag where possible, and the reader that routes
  the screen. Patch the reader to take the already-signed-in path.
- Prefer returning the value the app would have after the user completes the
  flow, so downstream code sees a consistent state. `returnEarly(true)` on
  `isOnboarded()` is usually better than deleting the onboarding Activity from
  the manifest, which can leave a dangling launcher intent.
- Consent is a privacy boundary, not an annoyance. Keep the consent flow, or at
  most pre-select the privacy-preserving choice. Never silently opt the user in
  to tracking. The reference project treats a patch that claims to block
  analytics but lets it through as a security problem, not a bug.

Never fake server-side entitlement. A login response, subscription receipt,
license check or account flag that the server validates cannot be made true
locally for long. Patching it may work until the next refresh and then fail
confusingly. PairIP license checks are the exception because they are an
on-device check of whether the install came from Play: the reference repo
neutralizes `LicenseClient.processResponse` and the response validator, and
makes the patch `availability`-aware, since a root-mount install keeps Play's
signature and does not need it. Treat that as a licensing bypass with a
documented limit, not as a way to fake a paid subscription.

Do not break login, restore purchases, or receipt validation that unlocks other
content. Test one adjacent flow after every gate change.

## Masking live ad breaks without breaking playback

Sports and live streaming stitch ads into the stream on the server. You cannot
remove them from the client, and you should not try to: cutting the stream
usually desynchronizes playback or stalls it.

The reference approach masks the break instead:

- Find a client-side event that marks the break. Analytics trackers are often
  the most reliable signal: an "ad started" and "ad ended" event, each guarded
  by `instance-of` against its own event type. The `MaskVideoAdsPatch.kt` in the
  reference repo hooks `AdobeAnalyticsMediaAdStartedTracker` and
  `...AdEndedTracker` and shows a "We'll be right back" cover plus mute inside
  those guards.
- Anchor the cover to the real player view. Hook the overlay's `setState`
  method so the cover follows the clip whether it is inline or full screen.
- Keep the player running underneath. Masking must never pause, seek or tear
  down the media session; the ad still plays, the user just does not have to
  watch it.
- Make the mask an option, defaulted on, with a clear description that the ads
  are server-inserted and cannot be removed. The reference repo uses a
  `booleanOption` and a dependent patch that returns early when the option is
  off.

For display ads and pre-roll in on-demand clips, gate the ad loader or the
show decision first (`returnEarly(false)`), and only then hide ad views. Never
break a rewarded callback silently: if a reward unlocks content, either leave
that path alive or document that the reward is lost.

## Documenting `.apk` vs `.apkm` split-bundle requirements

Modern apps ship as split bundles. Record, per app, what the patch needs:

- `.apk`: a single universal APK. Simplest to patch and test.
- `.apkm` / `.apks` / `.xapk`: a base APK plus split APKs (config, feature
  modules), sometimes OBB files. The patcher merges the splits before patching.

In recon notes, write the distribution format, where the user gets it, and
which splits matter. In the patch:

- Declare the expected file type with the `ApkFileType` API (for example a
  bundle type, or `XAPK` when OBB files are involved). The exact enum names are
  in `docs/4_apis.md`; confirm them there before writing.
- If a patch needs an OBB, read `packageMetadata.obbFiles` and throw a clear
  `PatchException` when it is empty, saying which bundle to patch from.
- If a patch only works on the base APK, say so in the description and in the
  compatibility notes.

A patch that applies to a universal APK but silently no-ops on a split bundle
is a bug. Test the format you declare.

## Patch design rules

**One patch per behavior.** "Hide AI summaries" and "Hide AI chat" are two
patches even if they share a fingerprint file. Group shared fingerprints in the
app's `Fingerprints.kt`, keep each patch in a behavior-named file, and update
`Patch-List/<App>.md` when a patch is added, renamed or removed.

**Stable fingerprint anchors.** In order of preference: resource ids
(`resourceLiteral`), library/API class and method names that the app does not
obfuscate, method signatures, unique strings or log tags, `instance-of` against
a named type, and finally opcode shape. Use `MatchAfterWithin`/`MatchBeforeWithin`
to keep filters close instead of matching unrelated instructions. Avoid
`custom` and `OpcodesFilter` unless the built-in filters truly cannot express
the target.

**Warn vs throw.** Use a warning and a no-op when the target is optional or the
app can run without the change: an SDK that this version does not ship, an
optional theme, a manifest entry that may not exist. Use `PatchException`
(or `error(...)`) when continuing would produce a broken or misleading APK: a
required fingerprint matched zero or several methods, a byte assertion at a
pinned native offset failed, a required split or OBB is missing, or the output
would be unsigned. Never swallow an exception that means the patch did not
apply. Include the observed value and the recovery step.

**Idempotency.** A patch must recognize its own output and report "already
patched" rather than injecting twice. This matters most for native edits,
manifest surgery, overlays and bridges. For bytecode, check for a marker
instruction or a method you added before adding it again. For manifest edits,
check whether the node exists before removing or adding it. The reference
`FeatureGates.kt` helpers centralize these checks so each app patch stays
small.

**Compatibility.** Every app-specific patch declares
`compatibleWith(COMPATIBILITY_<APP>)` with the exact package and target
versions. A universal patch with no package is not indexed under the app.

## Verification

Label every result as **static**, **packaging** or **runtime**, and never say
"verified" alone.

| Level | What you prove | How |
|---|---|---|
| Static | Fingerprints resolve, expected instructions/strings exist, code compiles | `./gradlew buildAndroid`, `./gradlew test`, `./gradlew check`, `--validate` on a fingerprint |
| Packaging | The real patcher applied it and the output reads back changed | Patch the real APK, then inspect the output: smali, manifest, resources or native bytes read back changed |
| Runtime | The behavior actually changed and nothing else broke | Install on device, check logcat for new crashes, exercise the target and one adjacent flow |

Device A/B where practical: install the unpatched and patched builds, and use a
marker that is easy to observe, such as a log line you added, a preferences
value, a screenshot, or the presence/absence of a UI element. For masking
patches, record the cover appearing at a break and playback resuming after it.
For gate patches, record the screen skipped and the next screen reached.

For a patch that applies but does not change the symptom, prove it applied
(read the output binary back) before re-aiming the fingerprint.

## Checklist

- [ ] Required skill loaded (`apk-reverse-engineer`, `morphe-patch-builder`).
- [ ] Target gate confirmed in smali with evidence, not guessed from Java names.
- [ ] One behavior per patch; compatibility and app version declared.
- [ ] Fingerprint uses stable anchors only.
- [ ] Zero-match path warns or throws as designed, with context.
- [ ] Patch is idempotent.
- [ ] Local gates only; no faked server-side entitlement.
- [ ] Live ad masking leaves playback running.
- [ ] APK vs split-bundle requirement documented for the app.
- [ ] Static, packaging and runtime results labelled separately.
- [ ] `./gradlew buildAndroid`, `./gradlew test` and `./gradlew check` pass.

## Further reading

- [mobile-enhancement-patches CONTRIBUTING.md](https://github.com/semicoloncolonel/mobile-enhancement-patches/blob/main/CONTRIBUTING.md)
- [mobile-enhancement-patches SECURITY.md](https://github.com/semicoloncolonel/mobile-enhancement-patches/blob/main/SECURITY.md)
- `docs/2_2_patch_anatomy.md`, `docs/2_2_1_fingerprinting.md`, `docs/4_apis.md`
- `.ai/steering/03-common-bypass-patterns.md`, `.ai/steering/07-multi-runtime-patching.md`, `.ai/steering/08-advanced-patch-patterns.md`
