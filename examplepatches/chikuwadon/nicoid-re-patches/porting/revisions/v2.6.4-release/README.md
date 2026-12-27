# v2.6.4 stable preparation

Use the user-device-verified 2.6.4-dev.21 MPP only. A stable promotion changes
only the manifest version and PatchVersion237 version string. Do not use an
ordinary Gradle-produced APK/MPP in place of the pinned output. The cumulative
source route reconstructs the approved dev.21 from the previous integrated
sources; existing cached compression and independent compressor are verified
against the fixed stable digest.

- Parent: b7c7514c408e79ccd9916838dcf347ec03eb3afc76dc08930e0bbbafd8e3f461
- Stable: d4d7e799cda55788c8fd52a1340c7db7e59939d7911f6ef9951ef3eec555e1c9 (11,362,677 B)
- Pure stock nicoid6.49 and Morphe Patcher2.9.1: test-applied APK ca88d89a2d0d1c2ee2036fa9c8bfb57ca151d8b6184dd46f50c6d04ee8adc09f, 15,559,721 B
- No other executable definition, registry, resource, or third-party dependency changes. Four application DEX, 21,251 types, 2,866 non-DEX assets. Prior independent Watch / Cache register gates and APK ABI checks remain valid and rechecked in the stable candidate for the impacted version path.
- Only explicitly authorized publication on the exact reviewed main SHA via version-specific manual workflow; generic release route must reject this version. Before release, check actual latest source, exact notes/date and all three required CI runs. No private MPP or stock APK in public artifacts or cache.
- Remaining device-specific validation is unchanged from dev.21; stable-version promotion is verified by host apply, not an additional physical-device run.

For a private reproduction from source:
```sh
r=porting/revisions/v2.6.4-release
python3 -B "$r/reproduce.py" --cache "$cache" --output "$out"
python3 -B "$r/verify.py" "$cache/verified-2.6.4-dev.21.mpp" "$out" --cache "$cache" --repo .
python3 .github/scripts/verify_android_mpp.py "$out" 2.6.4
```
