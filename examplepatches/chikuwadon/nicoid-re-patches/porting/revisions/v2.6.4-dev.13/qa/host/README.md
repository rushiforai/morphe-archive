# Independent host projection for the dev.13 pending-view regression

These tests execute selected *effective* DEX controller methods and the actual helper on deliberately small JVM doubles. The doubles provide the Android view hierarchy, inflater/layout contract, owner models for the real guards, observer callbacks, policies, and animator boundaries. They do not emulate GPU, Android framework rendering/lifecycle, network, input dispatch, media playback or Morphe loading. They expose the exact old sticky legacy-pill path and the new local ViewGroup path and check pending ownership, geometry, A11y, cancellation, cleanup and one owner-checked decorative fade. Compile against the exact reviewed baseline and candidate using the pinned tool cache. No user-specific recording or proprietary APK is included.

Use the repository root and the same cache/Enjarify/ECJ as previous revision gates:

```sh
q=porting/revisions/v2.6.4-dev.13/qa/host
python -B "$q/probe_controller.py" "$BASE12_APK" "$cache" "$enjarify" old
python -B "$q/probe_controller.py" "$CANDIDATE13_APK" "$cache" "$enjarify" fixed
python -B "$q/probe_helper.py" "$CANDIDATE13_APK" "$enjarify" "$cache/deps/ecj.jar" layout
python -B "$q/probe_helper.py" "$CANDIDATE13_APK" "$enjarify" "$cache/deps/ecj.jar" fade
python -B "$q/integration_check.py" "$CANDIDATE13_MPP" "$cache" "$enjarify"
```

Each helper/controller probe supports the DEX members from the actual applied APK or MPP. The baseline run deliberately asserts that the old fallback is reproduced, rather than skipping the failure. Existing API/device requirements are handled by the standard gates and unchanged fixtures from dev.10–12. Run those in addition to these checks. These stubs must not be included in any produced payload.
