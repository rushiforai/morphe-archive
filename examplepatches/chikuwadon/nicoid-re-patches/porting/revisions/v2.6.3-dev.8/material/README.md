# v2.6.3-dev.8 Material donor reconstruction

Verified dev.7 base MPP SHA-256: 6c86b8dee0656030134743b9abd3438dca41f9ba844ba1d8182d087a3625743d. The original app APK is **not** a build input. Existing resource ZIP, Manifest, Cast SDK, stock classes, all app helpers/preferences and the older non-isolated Slider/ToggleGroup remain unchanged in this lane.

## Rebuild

Use OpenJDK 21; the tested compiler is OpenJDK 21.0.13.1+2, R8 9.6.3, ECJ and Google Smali pin verified by build.py. API 37.2 android.jar and API metadata are exact official platform-37.2_r02 package members (see tool SHA gate). Android minimum API of the regenerated controls remains 24, consistent with the existing app factory guard. Use a fresh output directory and one serial build (R8 is memory intensive).

    python material/fetch_locked.py material/inputs.lock.json "$AAR_CACHE"
    python material/build.py "$DEV7_MPP" "$TOOLS" "$SDK37_2_ANDROID_JAR" "$AAPT2" "$OUT" --cache "$AAR_CACHE"

Pass multiple hash-addressed cache directories after --cache if needed. The tool directory must contain the pinned deps/ecj.jar, deps/r8.jar and Google Smali dependency jars under new/. SDK's data/api-versions.xml is found beside its android.jar by default; override with --api-versions if the verified metadata was placed elsewhere.

The tool verifies all 58 official artifact hashes and generates nontransitive R from the actual app resource IDs (4,330 stable IDs). Unknown R fields are omitted, never fabricated; the strict actual executable linkage and linked array gates must pass. The original donor keep rules for switch/circular progress were recovered from saved dev.23/dev.22 source deltas. Linear progress and checkbox keep rules are reconstructed against actual untouched app factory/reflective callsites. Official dependency classes are shrunk with R8 per isolated namespace, preserving distinct class owners. The switch and checkbox optimizer inputs are conservatively pretrimmed using complete classfile constant-pool references (including exact class strings). No APK/Dex-to-Java reconstructed code is used for the rebuilt official controls. Compile inputs and actual class/mapping owners are tracked separately.

Two pure static utility classes in the older Slider-side namespace are additionally rebuilt from exact Core 1.20.0 and Collection 1.7.0 inputs with only their actual field/method ABI retained. The other older specialized Slider/MaterialButton/ToggleGroup, androidx and Kotlin code is deliberately retained. Actual prior private fields/types, method prototypes, merged classes and app wrappers are specialized by earlier R8 (e.g. checkedIds HashSet vs official Set; inherited BaseSlider fields fused into Slider; CamUtils and Trace merged with unrelated font/theme methods). Replacing entire AARs or pretending the old names imply compatible signatures fails the real ABI contract. Rebuilding this remaining combined component requires reconstructing its exact host-wrapper source/keep layout and extensive device behavioral verification, not a fabricated ABI shim. Previous attribution files remain present.

## Frozen output

- material-slider.mpe: ae923dc6b4ffb36d661c097e790d62ff943805f5225143da4070d544b1c452e6
- material-plan.json: 69fb67b8e34cf3d3fa417f1e24f60d79b0fc6d2f9b71f243ffe0bed9292700af
- 902,152 bytes, DEX039 unchanged format, 676 -> 659 classes; +31/-48 registry descriptors, 332 unrelated actual DEX classes disassembled exactly equal.
- Rebuilt family classes: Linear 44->44; Circular 70->70; Switch 110->103; Checkbox 118->108; two pure utility classes 2->2.
- Manifest/resources.arsc and resource files unchanged. All literal app resource IDs in new families resolve; 34 actual R8 styleable arrays/529 elements match the official linked arrays, ten existing Material-root arrays identical.
- Actual applied dev.7 APK all-type/reference gate: 21,289 -> 21,272 loaded class definitions; 944,801 -> 945,250 instruction edges; 629 -> 569 known residuals, new linkage/access/dispatch errors=0, 60 previous residuals removed.
- Reviewed generated Android framework guards: Linear/Circular no new framework members; Switch/Checkbox 21 distinct new API>24 callsite-families, official SDK26/29/30/31/36/36.1 guarded paths in final DEX.
- Pure Core/Collection two-class old vs new real DEX translated execution: 174,006 numeric and array assertions; tiny Android Color boundary fixture only, not Android rendering.
- New notices/ relative entries are added to MPP; old attribution, licensing and source input ledgers remain. material-input-status.csv (report_provenance.py) distinguishes verified compiler inputs and actual emitted class owners/mapping evidence. It does not claim all inputs survive R8 or all old copies are updated.

## Independent audit

MaterialAudit.java and ClosureAudit.java compare the applied dev.7 APK with the new Material DEX over the same official API 37.2 boot classpath. The independent QA lane additionally checks four actual app entry roots and reflection, final Morphe stock application and regressions. No real Android device rendering, swipe/touch, TalkBack, dynamic theme, font download, or Cast test is implied by these host checks. On-device user entry testing is still required.

For the pure-method host fixture, extract the two classes from both old and new actual DEX via baksmali, rename the new copies to their original official androidx class names (or adapt Probe imports), assemble a tiny four-class DEX, and convert that test-only DEX to JVM classfiles with Enjarify. Compile pure-tests/Probe.java with the supplied Android Color fixture and the translated JAR; execute Probe. Never include fixture classes or JARs in product DEX.
