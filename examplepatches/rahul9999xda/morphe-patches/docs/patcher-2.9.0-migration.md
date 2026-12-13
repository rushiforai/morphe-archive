# Morphe Patcher 2.9.0 migration audit

## Baseline and pinned toolchain

The migration branch is based on `test` commit `d1a04fe5d28d1e403b433f7f3f82e42f8b7849d6`.

| Component | Version | Role in this repository |
|---|---:|---|
| Morphe Patcher | 2.9.0 | Compile-time and patch-bundle runtime API |
| Morphe Patches Library | 2.4.1 | Official library release; not directly consumed by this repository's source |
| Morphe Manager | 2.11.0 | External manager used to load and test the generated MPP |
| Morphe Patches Gradle Plugin | 2.3.0 | Gradle build integration; plugin ID `software.morphe.patches` |
| Gradle wrapper | 9.9.4 | Build runtime; official 9.9.4 wrapper JAR and distribution checksum are pinned |

The manager is an application, not a Gradle dependency. Its v2.11.0 version catalog pins Morphe Patcher 2.9.0. The patches-library v2.4.1 version catalog also pins Morphe Patcher 2.9.0. This repository does not currently import or call patches-library APIs, so the library artifact is not added as an unused dependency. Patcher 2.9.0 is the dependency actually compiled against.

## Patcher 2.9.0 API and behavior audit

The official 2.9.0 changelog adds APIs and fixes bytecode/resource handling. It does not require a wholesale rewrite of Telegram fingerprints or patch entry points.

- **Fingerprint parameters:** 2.9.0 accepts any `CharSequence` in fingerprint parameters. Existing descriptor lists are ordinary strings and remain valid.
- **Fingerprint.matchAllClasses():** new convenience API for retrieving all classes matched by a fingerprint. No current patch depends on this API; existing exact and custom fingerprint matching remains intentional.
- **removeClasses():** new class-removal API. The repository has no source call to it and does not manually delete DEX classes, so no class-removal rewrite is needed.
- **addInstructions() register support:** 2.9.0 allows any register name in added smali. The timed-media retention helper uses parameter registers and explicit local registers. Its labeled insertion now uses the supported `addInstructions(index, smali, ExternalLabel...)` overload rather than deprecated `addInstructionsWithLabels()`.
- **Temporary-register correctness:** upstream fixes protect payload offsets, explicit-register boundaries, and method state when register allocation fails. Existing manual register/liveness checks are retained; they are safety guards around Telegram's exact control-flow sites, not replacements for patcher allocation.
- **addPatchInterface() validation:** 2.9.0 validates that all interface methods are implemented. No current source call uses `addPatchInterface()`.
- **Patch class indexing:** the generated MPP contains `META-INF/morphe/patch-classes`; the first successful 2.9.0 CI artifact includes the indexed patch entry points. This is important because the new patcher loads only classes named by the bundle index.
- **DEX repacking:** 2.9.0 repacks original DEX files when classes are removed. This repository does not remove classes; ordinary Telegram hooks remain in place.
- **Raw resource safety:** the current certificate extraction patch reads APK metadata and entries; it does not make a raw-resource manifest rewrite. Manifest changes remain in resource patches.

Legacy `bytecodePatch`, `resourcePatch`, and context-based helpers are deprecated by the generic `patch()` API introduced earlier, but remain source-compatible. This migration does not mechanically rewrite every patch type or helper context: doing so would add unrelated patch-definition and resource-lifecycle churn without being required for Patcher 2.9.0. Any future generic-API cleanup should be a separate, behavior-preserving change with its own regression review.

## Build verification

The initial dedicated migration workflow successfully ran:

```sh
./gradlew :patches:buildAndroid :patches:test :extensions:extension:test --no-daemon --stacktrace
```

The produced MPP manifest declares `Patcher-Version: 2.9.0`. Its `META-INF/morphe/patch-classes` index was inspected and contains the patch entry-point classes. The follow-up CI now also runs `:patches:generatePatchesList` to exercise patch discovery/list generation under the new API.

The first green run was on the initial version-upgrade commit. A fresh run is still required after the later instruction-insertion and CI refinements.

## APK validation boundary

The current Telegram and Telegram Web compatibility targets remain 13.4.6 (builds 74211 and 74219). This migration changes the patcher toolchain, not the Telegram target version or DEX fingerprints. No fingerprint was changed merely to accommodate a patcher release.

The corresponding stock APKs are available in the Library. The MPP has not yet been applied to those APKs by Manager 2.11.0 in this workflow, and no patched-APK installation or device regression test is claimed. Those remain necessary before the draft PR can be considered complete.
