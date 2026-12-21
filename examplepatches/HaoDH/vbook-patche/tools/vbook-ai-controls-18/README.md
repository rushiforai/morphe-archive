# vBook1.4.0 AI18 — ARM64

Base: official vBook1.4.0/versionCode44, SHA256 `adecfec4c6eab003f3ac4a17b53ce58929a550a5f6bcf3311587165cccfc0ec3`. Build input is also pinned by official SHA512.

Ports AI17 reader AI queue/menu, saved translations, chapter-title protection, approximate position mapping, local Premium and bounded TTS prefetch. No server entitlements, provider quotas, extension settings or API keys are changed.

Native ABI changes for1.4.0: reader fields/methods are renamed (for example provider state X, model T, style U, chapter y1, source S0 and title refresh e2); the coroutine title guard uses v1. Saved-title protection is restored on the new title-fetch path and foreground stage now uses continuation v2 with result v6. Startup anchor hooks use new reader/layout registers and restore the new viewport register. The edit-event anchor mapping is applied at the new equal-length, clamp and fallback sites with v69-v74 scratch registers. TTS provider metadata moved to field a of the new provider class; local Premium tuple construction uses the new pair type. The translated-result constructor `(String, ArrayList)` and getter c() remain; TextTranslateContent keeps its `(content, content, List, List)` constructor. The raw content type, repo constructors, parser mappings and TTS helper signatures are adapted to the new stock classes. Typed fixtures and36 reflection contracts guard these paths.

The stock libscript.so remains primary. A separately named pinned decoder from official1.3.2 is used only when the primary returns null. Native format/integrity failures remain failures. No experimental crypto logging is included. This is not a Community-server fix.

## Reproduce

Use fresh output directories on E. Run `build.py STOCK_DECODED OUTPUT JAVA_BIN ANDROID_BUILD APKTOOL STOCK_APK`, then sign with your existing certificate. `verify.py STOCK SIGNED EXPECTED_DECODED SIGNED_DECODED REPORT` compares all classes and resources. `check.py JAVA_BIN ANDROID_JAR OUTPUT` runs host groups; `source-check.py DECODED REPORT_DIR` validates native/reflection ABI. Run the tests Python integration scripts; crypto-regression.py additionally takes JAVA_BIN and OUTPUT.

`morphe/build.ps1` prepares guarded payloads and actually applies/validates Morphe. Its base is pinned published1.15.0; all existing targets/resources are retained. Identical D8 LambdaMethod annotations may be deduplicated; different annotations or ordinary class collisions are rejected.

## Verified

All host groups and native integration checks passed.12,975 references/36 reflection contracts resolved. Morphe verified27 replacements,2 native declarations,27,230 original classes/123,070 original methods and56 helpers. Signed APK comparison covered27,286 classes. All original resources/libraries remain, with only the pinned compatibility library added. Signatures v2/v3 and zipalign passed with the existing certificate.

No phone was connected during validation. Runtime reading, automatic sync, source decoding and TTS on1.4.0 still need device confirmation. See verification.json.
