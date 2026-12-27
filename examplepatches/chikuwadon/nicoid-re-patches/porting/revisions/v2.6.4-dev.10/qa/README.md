# dev.10 independent QA

Use the same stock Nicoid 6.49 and Morphe Patcher on both sides. Keep the input, the unsigned APK and the MPP separate; do not substitute any signed/repacked APK for exact-byte comparison.

```sh
python qa/verify.py dev9.mpp dev10.mpp --cache "$PINNED_TOOL_CACHE" --applied dev9-unsigned.apk dev10-unsigned.apk
python qa/model_cases.py dev10-unsigned.apk "$ENJARIFY_DIR" "$ECJ_JAR" "$ANDROID_JSON_JAR"
```

The offline gate rejects changed archive entries, reviewed class scope/digests, Manager registry changes outside the single new type, and any change to any non-DEX APK entry. Without `--cache` it runs only the pinned MPP/ZIP/DEX boundary and negative checks. The seven classes in the logical tab test come from the applied APK; Android JSON runs on the host JVM. Unrelated playlist/profile hooks are stubs. The test covers video ID, kind, saved position, deletion, restoration, 12 vs 13, the pre-existing 64-descriptor limit, and a non-destructive 65th attempt. These are not Android UI tests or network/performance measurements.
