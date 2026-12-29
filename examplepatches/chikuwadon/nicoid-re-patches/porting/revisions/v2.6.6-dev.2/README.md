# 2.6.6-dev.2 — cached playback

Build from the hash-locked public 2.6.5 MPP using the published-parent contract.
The tested private dev.1 used v1/v2 for mediaBytes, leaving p1 available for
File.delete on the catch path. This revision reproduces that change from smali
and synchronizes PatchVersion237 with the manifest. No new runtime APIs,
dependencies, cache schema or WebView permissions.

Run from the repository root with JDK 21 and an empty output location:

    python3 -B porting/patcher-compat/ci/published_base.py --candidate 2.6.6-dev.2 --cache /tmp/nicoid266-inputs

The cumulative route verifies all helper definitions against a separately
reconstructed dev.1 helper plus the version literal. It checks the nullable
Content-Range join on actual assembled instructions. WideGuard requires the
known v7 finding on the old parent and zero findings on the candidate.
It tracks wide register writes into object uses across normal and exceptional
edges. It is not a complete Android verifier. For local stock tests run
WideGuard with parent or candidate and the corresponding applied APK, using
the same dexlib2 classpath. The parent APK control uses Patcher 2.9.1.

The source workflow traces inherited Java through dev.19 and the new verifier
and overlay compiler in this stage. No private runtime binary belongs in Git.
