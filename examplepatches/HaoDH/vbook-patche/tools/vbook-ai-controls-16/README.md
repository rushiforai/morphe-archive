# vBook1.3.7 AI16 — ARM64

Base: official vBook1.3.7/versionCode41, SHA256 `69143c35cd3cde7dcf77a35a6feeff21cc708346e89229bae046f24720efd8bd`. Build input is also pinned by official SHA512.

Ports reader AI queue/menu, saved translations, chapter-title protection, approximate position mapping, local Premium and bounded TTS prefetch. Original ebook/download fixes, KOReader/device sync and TTS error reporting remain in stock code. No server entitlements, provider quotas, extension settings or API keys are changed.

Native ABI changes: raw results now require the specific annotation-list type; translated results use a String/ArrayList constructor and a public content field instead of getter c(). The helpers follow those exact native types. Current-chapter reconstruction uses the new static reader formatter; cache-key generation obtains the actual HTML body element. Typed constructor/getter fixtures and36 reflection contracts guard these paths.

Startup/context hooks use the new continuation/result registers. Explicit native navigation stays authoritative over pending layout anchors; ReaderCold is consumed once. TTS provider warmup now has parameter order (int,long,String,Continuation). Stock generation, cache-key, unsupported-provider and next-chapter guards remain.

The stock libscript.so remains primary. A separately named pinned decoder from official1.3.2 is used only when the primary returns null. Native format/integrity failures remain failures. No experimental crypto logging is included. This is not a Community-server fix.

## Reproduce

Use fresh output directories on E. Run `build.py STOCK_DECODED OUTPUT JAVA_BIN ANDROID_BUILD APKTOOL STOCK_APK`, then sign with your existing certificate. `verify.py STOCK SIGNED EXPECTED_DECODED SIGNED_DECODED REPORT` compares all classes and resources. `check.py JAVA_BIN ANDROID_JAR OUTPUT` runs host groups; `source-check.py DECODED REPORT_DIR` validates native/reflection ABI. Run the tests Python integration scripts; crypto-regression.py additionally takes JAVA_BIN and OUTPUT.

`morphe/build.ps1` prepares guarded payloads and actually applies/validates Morphe. Its base is pinned published1.13.0; all existing targets/resources are retained. Identical D8 LambdaMethod annotations may be deduplicated; different annotations or ordinary class collisions are rejected.

## Verified

All host groups and native integration checks passed.11,036 references/36 reflection contracts resolved. Morphe verified27 replacements,2 native declarations,25,932 original classes/117,231 original methods and56 helpers. Signed APK comparison covered25,988 classes. All original resources/libraries remain, with only the pinned compatibility library added. Signatures v2/v3 and zipalign passed with the existing certificate.

No phone was connected during validation. Runtime reading, automatic sync, source decoding and TTS on1.3.7 still need device confirmation. See verification.json.
