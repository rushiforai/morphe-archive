# v2.6.3-dev.7 Cast AndroidX resource closure

Baseline: verified v2.6.3-dev.6 MPP. Applied stock 6.49 APK is optional and used only for extended verification. No original APK in this source lane.

## Rebuild

Set shell variables to the verified dev.6 MPP, repository checkout, AAPT2/platform directory, Google Smali jar directory, desktop.jar, and hash-addressed cache of verified official old/new AARs (from the Cast dependency locks). Use a fresh output directory.

    python resource/build.py "$DEV6_MPP" - resource/resource-lock.json "$RESOURCE_TOOLS" "$SMALI_JARS" "$DESKTOP_JAR" "$REPO" "$OUT" --cache "$AAR_CACHE" --extra resource/extra-lock.json --drift resource/drift.json
    python resource/gen_r.py "$DEV6_MPP" "$REPO" "$SMALI_JARS" "$OUT"

Multiple hash-addressed cache dirs may follow --cache. AAPT2/platform/desktop SHA-256 are checked; fetch_tools.py uses tools-lock.json. Candidate resources are generated from official AARs at locked hashes. All old MPP configured resource values/file bytes (except ARSC table and precise new provider Manifest subtree) are preserved. drift.json records unaliased semantic differences between actual dev.6 and first linked official donor, classified by examine_drift.py (auxiliary; Pillow compares pixels/nine-patch metadata). Build/R generation do not require Pillow. Alias closure isolates concrete AndroidX class tags, transitive layout/style references, prior dev.6 vendor layouts, and genuine new definitions including AAPT2-generated inline drawable entries. Shared original id/attr identities preserve host theme and View lookups. Compile-only dependency stubs are never merged.

New Theme.MediaRouter and Theme.MediaRouter.Light aliases add one corresponding new official AlertDialog.AppCompat style reference so vendor controller's superclass AlertDialog.onCreate cannot inflate a stock class before installing its own layout. This is deliberate integration-only divergence limited to new aliases; host theme table is preserved.

Manifest: append exact AAPT2-compiled provider subtree to existing binary XML. Original serialized XML nodes and indices retained. Single non-exported relocated InitializationProvider, unique package-specific authority, official relocated Emoji and ProcessLifecycle initializer metadata. Compatibility guard default false, values-v26 true. Link with original minimum SDK 14; linking with minSdk 26 flattens guard and is forbidden. Preserve all prior permissions, attributes and components. Runtime API26 boundary separately verified by dependency lane; Android startup is not inferred from resource compilation.

## Gate and replay

    python resource/verify_xml.py "$OUT/resource-plan.json" "$APPLIED_CANDIDATE_APK" "$CANDIDATE_MPP" "$REPO" "$RESOURCE_TOOLS/aapt2"

Final source-only replay: 3,942 original IDs with all configured values and prior files unchanged; 388 new IDs (347 isolated aliases, 4 official generated inline entries, 36 new official entries, 1 SDK guard), 164 new files incl. 138 XML; 39 regenerated R classes, all linked with Google Smali, each styleable class has exactly one class initializer. All 681 actual binary XML local references and 24 relocated view class targets resolved; new table value references resolve. Independently checked startup provider/discovery and exact R scalar/array mapping on host, not real startup/device Cast, notification, rotation, locale, or rendering.

Resource plan SHA: ea5b82caae154dbfb8f6913e65622d9282b763136d81165fc21088fe925873b6
Resources ZIP SHA: 71f57a3a77d5c8f449931f9109c79e0dbf37e59952654b49781b22712f5b0c83
Linked R DEX SHA: 1d54af7b4c5081a9e1810e23b5db8d10548222b9871b01c0f6f499870b6ddfa4
Symbol input SHA: b39b2f8d71f6ae9742f7bd0020b6bd188a923e3141df8e4d5415e43b9c35b4f5
Compiled Manifest SHA: 7ab4de0a0fd61f4b675ada39cacc67d8046272827e49922a7cf19d9f9eed5848
