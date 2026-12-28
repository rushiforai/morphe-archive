# Pruning: native removal and retained guards

The input APK guard, class-name inventories, owner declarations, reference/annotation/encoded-value closure and the required Cast/Commons ABI proofs still apply. Fingerprints certify the *input APK or DEX*, never a Patcher compiler implementation. No version allowlist is used to choose the route. The JVM and Manager entry points are both transformed; a DEX-only or JVM-only replacement is insufficient.

- The native route probes public call signatures at declaration. Enumerate ClassDefs read-only, audit replacements and deletions on private slots, then validate changed declarations and exact removal identity *before* acquiring live mutable owners. Prepare both grouped (direct/virtual, static/instance) and aggregate member collections: upstream exposes independently materialized sets. Write only modified owners, bulk-remove the exact audited descriptor set using `removeClasses`, and verify its returned count and the exact remaining inventory. A native commit failure is fatal; no second backend runs against a partially changed context.
- Only optional work may be omitted if closure is not proved. The required pre-Cast inventory is mandatory even if optional pruning is rejected. Commons independently proves 45 old definitions, 44 removals, the sole ABI/19 callers, 20 vendor classes and the member annotation; no destructive fallback if the public commit fails.
- On native hosts the original-input read still needs a narrow `BytecodePatchContext.config` / original APK File getter, because the public class-removal API has no original APK file property. A changed/inaccessible getter fails closed, not a reason to accept any similarly named APK. Public method discovery is reflective only for old-host binary linkage. Reflection performed by the existing class scanners on our own detached `Slot` is not introspection of Patcher.
- On hosts lacking the whole native contract the **original** audited mode/layout adapter is retained. It may inspect compiler layout/mappings/extension state, but it is not used by the native removal route. Certified-DEX fast paths certify immutable backing; unsupported wrappers fall back to the complete reference walk. No class definitions or lookup cache cross a mutation boundary.
- The original v2.6.4 class/DEX inputs are content pinned for reproducible transforms only. No Patcher JAR/class hash is an in-app compatibility criterion.

## Commons reference-walk experiment

`CommonsBench265.java` compares the previous JVM helper to the actual newly compiled helper on all 21,250 non-Commons definitions from the baseline applied APK. It checks exact identity, not just count, of all 19 external callers. It alternates old/new and new/old in one JVM: 6 paired iterations, discard first as warmup. Current-thread measurement (OpenJDK ThreadMXBean); medians over the remaining 5 pairs:

| Current-thread measure | v2.6.4 | New |
|---|---:|---:|
| Allocated bytes | 1,930,356,248 | 744,112,928 |
| CPU, µs | 2,482,365 | 993,637 |
| Elapsed, µs | 2,575,436 | 1,014,357 |

Avoid building failure-only diagnostics for successful checks and formatting every unrelated invoke signature: check owner/name/type/return/each parameter directly, materializing the full caller descriptor only for an actual candidate. Full def/annotation walks remain, with explicit dexlib formatting for otherwise unhandled references and encoded handles. No mutation-sensitive cache, new external dependency or stored raw APK in this repository. Shared-host wall times are descriptive **only for this scan**; they are not total patch time, Android device performance, or guarantees about a future Patcher.
