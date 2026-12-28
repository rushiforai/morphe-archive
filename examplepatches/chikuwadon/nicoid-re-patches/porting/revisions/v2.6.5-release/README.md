# v2.6.5 stable preparation

The release candidate is promoted exclusively from the approved exact
v2.6.5-dev.19. Only the manifest version and one literal in the existing
PatchVersion237 definition change. No root loader/registry, resource, material,
Cast SDK, dependency, authentication, or other runtime definition is modified.

| Input/output | SHA-256 |
| --- | --- |
| Verified dev.19 | `84f8406224983a7f5dd8315e3488b4047229f8d184e799ed730f7b15f6d58607` |
| Raw promotion | `4838f29fe338f55f14d0a9602427f008254cfe95c9b99658ad5d3932960b2a6c` |
| Stable MPP (11,512,798 bytes) | `bf34b496fe0f1ec6c98193ee6c1981686404df3b32a404c0b1c19502d7263233` |

The independent reference compressor and verified parent-stream compression
produced identical stable bytes. The exact helper DEX census (3,920
definitions) changes only PatchVersion237; its disassembly differs only in
the version literal. All 154 ZIP members, ZIP metadata, Manager root DEX 038
(43 root classes), and 11 audited delivery DEX are preserved except the two
authorized changed members. The otherwise identical Manager DEX 039
negative fixture must be rejected. Host Patcher compatibility, applied stock
regression and physical-device confirmation remain distinct checks. The
approved dev.19 physical-device result is not a new physical test of the
stable version string.

## Source reproduction

Use JDK 21 and the existing audited canonical source recipe. For a cold
reproduction (no private bundle downloaded or published), on a clean checkout:

```sh
export JAVA_HOME_21_X64=/path/to/jdk-21
export RUNNER_TEMP=/path/to/private-empty-work-directory
bash porting/patcher-compat/ci/build-candidate.sh 2.6.5-dev.19
r=porting/revisions/v2.6.5-release
cache="$RUNNER_TEMP/patcher-candidate-inputs"
parent=patches/build/libs/patches-2.6.5-dev.19.mpp
python3 -B "$r/reproduce.py" --cache "$cache" --base-dev19 "$parent" --output /path/to/patches-2.6.5.mpp
python3 -B "$r/verify.py" --cache "$cache" --repo . "$parent" /path/to/patches-2.6.5.mpp
python3 -B "$r/test_manager_dex.py" /path/to/patches-2.6.5.mpp
```

A local reviewed parent and exact pinned tools can be reused with
`--base-dev19`; the SHA is mandatory. The optional verifier `--applied`
accepts two actual unsigned stock-application APKs from the same confirmed
Patcher runtime and checks their independent canonical 21,363 definitions
and 2,866 non-DEX records. It does not run or upload them. Neither the private
dev MPP nor patched stock APK may enter a public cache, artifact, or release.

The release preparation shell script is explicitly restricted to approved
main verification/publication workflow invocations. Only the stable file may
be published. The Morphe metadata helper generates files locally, binds the
exact approved notes/date, checks the previous feed and target, and never
performs a publication operation.
