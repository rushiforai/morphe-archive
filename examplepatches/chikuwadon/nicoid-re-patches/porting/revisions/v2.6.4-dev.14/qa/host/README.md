# v2.6.4-dev.14 host QA
The scripts project **the actual reviewed DEX definitions**, not recompiled implementation source. Framework-only contracts, synthetic preferences, cookie stores, local transport responses and view lifecycles are doubles. They do not emulate Android rendering/Surface/media, TLS, real NicoNico credentials or real network. They contain no user data. Do not package these fixtures into MPP/APK payloads.

Use the checked-in dev.14 independent digest lock and the same supported stock/Morphe inputs. Paths below are caller-defined, not hard-coded workstation paths.

```sh
r=porting/revisions
q="$r/v2.6.4-dev.14/qa"
h="$q/host"
python -B "$q/verify.py" "$BASE13_MPP" "$DEV14_MPP"
python -B "$q/verify.py" "$BASE13_MPP" "$DEV14_MPP" --cache "$cache" --applied "$BASE13_APK" "$DEV14_APK"

python -B "$h/auth-probe.py" "$BASE13_APK" "$enjarify" "$cache/deps/ecj.jar" old
python -B "$h/admission-probe.py" "$BASE13_APK" "$DEV14_MPP" "$cache" "$enjarify"
python -B "$h/session-probe.py" "$DEV14_APK" "$enjarify" "$cache/deps/ecj.jar" strict-url
python -B "$h/transport-probe.py" "$DEV14_APK" "$PWD" "$cache" "$enjarify" "$android_json_jar"
python -B "$h/loading-probe.py" "$DEV14_APK" "$enjarify" "$cache/deps/ecj.jar" check-power
python -B "$h/pending-probe.py" "$DEV14_APK" "$enjarify" "$cache/deps/ecj.jar"
python -B "$h/pending-route.py" "$DEV14_APK" "$cache" "$enjarify"
python -B "$h/refresh-probe.py" "$DEV14_MPP" "$enjarify" "$cache/deps/ecj.jar" "$r/v2.6.4-dev.9/controls/tests"
python -B "$h/linkage_gate.py" "$BASE13_APK" "$DEV14_APK" "$enjarify" "$q/reviewed.json" "$tmp/external-abi.tsv"
python -B "$h/auth-inventory.py" "$DEV14_APK" "$enjarify" "$tmp/auth-edges.tsv"
```

View fixtures reuse v2.6.4-dev.13/qa/host unchanged sources and override only updated framework doubles/new tests. Prior dev.9–13 test scripts cover the existing 12-cell LRU, route and swipe logic, loop/playlist, disk, player/seek and Glass. The common renderer reuses the exact dev.9/11 pull fixture and executes the added actual glyph with the updated visual contract. The independent lock and ABI review do not implicitly authorize new findings or use actual account data. No network, build publication, or tag/feed changes are performed.
