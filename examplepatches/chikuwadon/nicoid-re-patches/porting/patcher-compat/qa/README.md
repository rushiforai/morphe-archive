# Private compatibility QA, no APK redistribution

Use the MPP SHA lock and the original nicoid 6.49 APK. For each host, independently apply the public baseline and the same candidate under one Patcher/JVM configuration. These checks operate on already-produced APKs; they do not run ART or a physical receiver.

```sh
python3 -B porting/patcher-compat/qa/verify_semantics.py \
  /private/baseline.apk /private/candidate.apk --repo . --cache /private/tools \
  --base-sha <independently-verified-baseline-apk-sha256> \
  --work /private/qa-work --version-change 2.6.4 2.6.5-dev.1 --json /private/result.json
python3 -B porting/patcher-compat/qa/closure_probe.py /private/fresh-probe \
  /private/patches-2.6.5-dev.1.mpp /private/official-desktop-all.jar /private/tools
```

The canonical DEX comparison covers all method bodies, declarations, field values, exception handling, annotations and debug information, independent of the DEX partition. Check the reviewed single literal explicitly, rather than permitting the whole version class to change. All non-DEX archive members including AndroidManifest.xml and resources.arsc must have identical uncompressed content; class definitions must be unique and complete. Inputs, staging directories and any compiled/signed outputs remain private. An APK ZIP hash or a structural DEX check alone is not evidence of these stronger assertions.

The JVM closure probe exercises known-good inherited references and rejects unsupported owners, fields, overloads, access modes, annotations, handles, call sites, catch/debug/array references and unguarded type names. The production guarded-optional-reflection check has separate regression cases in the revision's cast/tests directory.
