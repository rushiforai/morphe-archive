# vBook1.3.8 AI17 — ARM64

Base: official vBook1.3.8/versionCode42, SHA256 `454a70df8d554216b9c2f993f9f54036d413785c1de3795a32c216b87ab14ce3`. Build input is also pinned by official SHA512.

Ports AI16 reader AI queue/menu, saved translations, chapter-title protection, approximate position mapping, local Premium and bounded TTS prefetch. Upstream changes for Japanese/Korean/Western names, Community user blocking, clearer errors, E-ink refresh and stability remain in stock code. No server entitlements, provider quotas, extension settings or API keys are changed.

Native ABI changes for1.3.8: TextTranslateContent now has raw/translated text plus segments/comments lists and a four-argument constructor replacing the old annotation type. The helper builds offscreen raw-only results with two empty lists. Translated results again expose getter c() and retain public field a; the raw content type and removed getters are unchanged. Reader method/field names, the title guard result register, foreground stage/commit continuation and result registers, parser/tree builder mappings, TTS metadata provider fields and reordered helper signatures are adapted to the new stock classes. Typed fixtures and36 reflection contracts guard these paths.

The stock libscript.so remains primary. A separately named pinned decoder from official1.3.2 is used only when the primary returns null. Native format/integrity failures remain failures. No experimental crypto logging is included. This is not a Community-server fix.

## Reproduce

Use fresh output directories on E. Run `build.py STOCK_DECODED OUTPUT JAVA_BIN ANDROID_BUILD APKTOOL STOCK_APK`, then sign with your existing certificate. `verify.py STOCK SIGNED EXPECTED_DECODED SIGNED_DECODED REPORT` compares all classes and resources. `check.py JAVA_BIN ANDROID_JAR OUTPUT` runs host groups; `source-check.py DECODED REPORT_DIR` validates native/reflection ABI. Run the tests Python integration scripts; crypto-regression.py additionally takes JAVA_BIN and OUTPUT.

`morphe/build.ps1` prepares guarded payloads and actually applies/validates Morphe. Its base is pinned published1.14.0; all existing targets/resources are retained. Identical D8 LambdaMethod annotations may be deduplicated; different annotations or ordinary class collisions are rejected.

## Verified

All host groups and native integration checks passed.12,666 references/36 reflection contracts resolved. Morphe verified27 replacements,2 native declarations,25,884 original classes/117,438 original methods and56 helpers. Signed APK comparison covered25,940 classes. All original resources/libraries remain, with only the pinned compatibility library added. Signatures v2/v3 and zipalign passed with the existing certificate.

No phone was connected during validation. Runtime reading, automatic sync, source decoding and TTS on1.3.8 still need device confirmation. See verification.json.
