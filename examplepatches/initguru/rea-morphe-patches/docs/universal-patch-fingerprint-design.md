# Universal Patch Locator — Design (Rev 2, approved)

## Scope

The initial releasable feature is a **transactional planner for portable DEX sites inside exactly identified methods**. Each portable site is one of a closed allowlist of typed return-value transformations. Existing pinned byte patches remain supported through the same planner after its safety fixes.

- Native ELF writes, packer parameters, and certificate workflows remain pinned.
- There is no structural method search, obfuscation recovery, native relocation, IR/CFG reconstruction, or whole-file pattern search.
- Discovery remains separate from authorization: supported-form matching identifies a location; exact method identity, complete structural decoding, type rules, and expected occurrence count establish its validity.
- **Deferred:** structural method relocation until held-out versions demonstrate that an otherwise portable workflow needs it and the evidence has an independently justified threshold. Native relocation and stripped-ELF matching until a portable workflow needs them and reviewed ISA transformations prove replacement safety plus complete instruction boundaries. ARM32 portability until a real Thumb workflow supplies trustworthy boundary and relocation rules. Performance acceptance numbers until representative benchmarking precedes targets.
- **Not deferred:** signer trust, specification selection, host capability, memory admission, and one complete portable workflow. These are prerequisites for enabling portable execution.

## Architecture & Contracts

`DexPatcher` retains DEX parsing/finalization and delegates resolution to the planner; its private `PlannedSite` and application loop are removed. `ElfPatcher` retains CRC finalization but moves validated layout parsing into `ElfImage`. The planner owns typed writes, reservations, conflicts, snapshots, and materialization. The host owns verification inputs, selection inputs, staging, and publication. `JsonSpec` remains the parser; one common decoder supplies both application loaders.

```kotlin
enum class SpecMode { PINNED, PORTABLE }
data class DexMethodKey(val owner: String, val name: String)
data class DexKey(val method: DexMethodKey, val prototype: String)

sealed interface DexSiteSpec { val id: String }
data class PinnedDexSite(val id: String, val relativeOffset: Int,
    val originalHex: String, val replacementHex: String,
    val certificateSha1ByteOffset: Int? = null) : DexSiteSpec
data class ReturnLiteralSite(val id: String, val original: Int,
    val replacement: Int, val encoding: ConstEncoding) : DexSiteSpec
data class ReturnStringSite(val id: String, val original: String,
    val replacement: String, val encoding: ConstEncoding) : DexSiteSpec
enum class ConstEncoding { FOUR_BIT, SIXTEEN_BIT; /* strings use SHORT or JUMBO */ }

data class PinnedDexTarget(val key: DexKey, val codeUnits: Int,
    val registers: Int, val sites: List<PinnedDexSite>)
data class PortableDexTarget(val key: DexKey, val codeUnits: IntRange,
    val registers: IntRange, val site: DexSiteSpec) // exactly one supported form

data class AdmissionBudget(val maxInputBytes: Long, val maxWorkBytes: Long,
    val maxStagedBytes: Long)
```

### Legal Combinations

| Target | Identity | Headers | Sites |
|---|---|---|---|
| Pinned | Required exact key; unique defined method whose `method_id` belongs to that class | Singleton `codeUnits` and `registers` | Every site is `PinnedDexSite`; offsets are never inferred |
| Portable | Required exact key; no fallback when absent or ambiguous | Explicitly bounded ranges; current headers must fit | Exactly one allowlisted form; raw bytes, offsets, fingerprints, and mixed sites are rejected |

A supplied key is mandatory in both modes. A portable form locates only its complete typed template inside that resolved method. It has no independent offset or generic opcode anchor, so it cannot retain an offset after identity disappears. Native targets accept only pinned offsets. Structural fingerprints are removed from v2.

### Portable DEX Forms

Only the **complete terminal template** is accepted. The method must end with the listed pair, contain no exception handlers or try items covering it, have valid terminals, and decode entirely into bounded instructions and payloads. Other shapes remain pinned. Register equality and return type are constraints owned by the form; there is no user-supplied opcode/reference schema whose omitted operands can silently vary.

| Form | Required facts and replacement precondition |
|---|---|
| `returnLiteral` | Final pair is `const/4 vA, original; return vA`, or the declared `const/16` variant, with identical register operands. Descriptor must be `Z`, `B`, `S`, `C`, or `I`; `Z` accepts only 0/1, others their declared signed range. The replacement must fit the original encoding and range. No widening, register change, or object-return case. |
| `returnString` | Final pair is declared short or jumbo `const-string* vA, original` followed by `return-object vA`. Descriptor is exactly `Ljava/lang/String;`. Strictly decoded original content must equal `original`. `replacement` must already exist in the pool and fit the original encoding; choose its lowest qualifying string index deterministically. No pool growth or encoding change. |

The terminal template has one candidate location; a second claimed portable write to the same method is rejected. A missing template or a mismatched original literal/string is a precondition failure, not permission to search for another shape.

### Selection, Trust & Ownership

- **Signer trust:** the host verifier authenticates the exact immutable APK snapshot being planned and returns its verified signer set. Policy explicitly binds package identity and signer policy ID to an expected normalized certificate/public-key set. Missing verification, conflicting signing-scheme evidence, an unlisted or multiple unexpected signers, or uncertainty rejects. Multi-signer policies are explicit; rotation is never inferred. The planner accepts only evidence bound to that snapshot. Replacement-certificate selection and `SigningCertificate` helpers remain separate and cannot authorize input.
- **Spec selection:** registrations are keyed by package and signer-policy identity. Duplicate portable ownership or duplicate pinned coverage for a version is a bundle error. For a known version, select its unique pinned registration if one exists, otherwise its unique portable registration. For an unknown version, select the unique portable registration. Selection completes before resolution; failure never falls through. Portable selection may report a known or unverified version, while pinned selection verifies exact version.
- **Artifact graph:** source APK, extracted DEX entries, rebuilt child artifacts, and finalized outer APK are distinct node IDs with content digests and producer edges. A child job names its source node; a parent finalizer names the produced child digest. Build normalization first: at most one merged job and one finalizer may target a node. Two jobs for the same DEX entry are rejected before resolving sites. A finalizer cannot consume bytes other than its declared input node.
- **Canonical reporting:** targets use their unique target ID; v2 sites use explicit unique site IDs, while legacy sites derive a canonical resolved-range identity. Reports sort by canonical node path, target ID, then site ID/range. Validation uses a fixed phase order (**admission, trust, selection, graph ownership, structural decoding, resolution, conflicts, allocation, output validation**); within the first failing phase, select the lexically smallest canonical ID and stable error code. Declaration order is never observable.

## Planner, Admission & Host Gate

There is no public `plan.apply()` that writes an installed artifact. Materialization returns staged artifacts through a host-owned transaction; the host validates final bytes and performs one publication. The same path includes pinned operations and finalizers.

Before allocation, admission checks declared uncompressed sizes and graph output sizes against named host-profile limits. Reading is capped and streamed into one owned snapshot; actual ZIP expansion is counted, and one snapshot is shared by all jobs. Search scratch is bounded per method and released before outputs are allocated. The planner reserves the worst-case live sum of snapshots, work memory, and staged outputs before creating any of them. Exceeding a budget rejects; it does not catch OOM and claim success.

The host capability gate is mandatory before enabling a workflow: read-only access to an exclusive snapshot before mutation; private staging outside the published location; no implicit repackaging or rewriting of validated bytes; ability to validate stage outputs and publish once; and rollback/discard leaving the destination unchanged. Capability is demonstrated end to end, not asserted by a boolean. A host that installs by regenerating DEX cannot host portable mode. Where publication atomicity is unavailable, the global guarantee is explicitly limited to in-memory materialization and input immutability. With the gate satisfied, no mutation or publication occurs until every phase succeeds, including pinned operations.

Diagnostics contain canonical identifiers, offsets, counts, and codes only. Fixed-size hex values that failed parsing may not be echoed. Certificate strings, packer parameters, unfiltered crypto exceptions, and underlying exception messages never enter report text; messages are replaced at their source.

## Pinned ELF & DEX Safety

Portable DEX evidence requires strict table-local bounds, checked index arithmetic, valid method ownership, supported header/version fields, complete ULEB data, and strict MUTF-8 decoding that consumes the declared UTF-16 length and validates continuation/termination. Portable matching also requires complete instruction boundaries, valid branch targets and payload alignment. Checksum mismatch alone remains acceptable; structural corruption does not become evidence.

For ELF, strict original-layout validation precedes planning. Writes intersecting the ELF header, program/section headers, section-name data, or content defining mappings, symbols, relocations, or correction eligibility are rejected. The correction reservation is calculated from this immutable layout plus all planned and metadata ranges; loaded `.text` writes cannot change slot eligibility. Prefer `.comment + 8`; permit the trailing slot only when the validated layout proves it unoccupied and disjoint from writes. No eligible slot rejects before mutation. Native search contracts are absent initially; promotion requires unique section index identity, executable file-backed mapping, conjunctive function/section constraints, and mandatory position-independent replacement proofs.

## Schema v2

```json
{
  "schemaVersion": 2,
  "packageName": "dev.example.reader",
  "signerPolicyId": "release-a",
  "mode": "PORTABLE",
  "knownVersions": ["2.0"],
  "dex": [{
    "entry": "classes.dex",
    "targets": [{
      "id": "enable-export",
      "key": {"owner": "Lui/Export;", "name": "isEnabled"},
      "prototype": "()Z",
      "codeUnits": [3, 20], "registers": [1, 4],
      "site": {
        "id": "allow-literal", "form": "returnLiteral",
        "original": 0, "replacement": 1, "encoding": "FOUR_BIT"
      }
    }]
  }]
}
```

The v2 decoder rejects unknown fields and forms, mixed or repeated sites, pin-only fields under portable mode, invalid ranges/encodings, and unsupported forms. Legacy input is normalized by one repository decoder into `PinnedDexTarget`; its scope remains exact. Missing schema version grants no portable features.

## Verification & Rollout

1. **Planner and pinned parity:** capture current exact outputs first. Retain golden parity for valid inputs, adding documented safety rejections where old behavior permitted metadata changes or malformed ELF layout. Replace the malformed fallback expectation with a valid trailing-slot fixture and explicit malformed-table rejection.
2. **Trust and selection:** test missing/conflicting/untrusted signers, wrong-APK evidence, duplicate ownership, pinned preference, unknown-version selection, and failure without fallback. Verify replacement certificate selection cannot affect trust.
3. **Portable forms:** exercise shifted method offsets, insertions before the tail, renamed pools with stable values, duplicate templates, missing templates, wrong original values, type mismatches, width overflow, and absent replacement strings. The object-return example and widened literal must fail. Mutation-check each type/register/range/strict-decoder guard by disabling it and confirming rejection.
4. **Safety and transaction:** test DEX job duplication, node-digest mismatch, reserved overlap, ELF metadata mutation, CRC-slot collision, admission overflow before allocation, canonical ordering after declaration reordering, and cert redaction. Inject output-finalization and host-publication failures and verify unchanged destinations.
5. **Actual workflow:** before enabling portable mode for an application, run one complete authorized workflow through selection, private staging, final validation, and publication on a held-out version. Benchmark cold planning/materialization on representative input sizes and devices before setting limits. Mutation-check that admission, signer, and host-gate bypasses fail.

## Finding Resolution

| Finding | Resolution |
|---|---|
| B1 replacement safety | Closed terminal-form allowlist with descriptor, register, encoding, range, pool, and terminal preconditions; arbitrary replacement bytes stay pinned. |
| B2 native replacement safety | Native relocation removed; promotion requires proven position-independent replacements and reviewed ISA rules. |
| B3 signer trust | Exact-snapshot verified signer sets bound to explicit package policy; ambiguity, absence, and disagreement reject; selection remains separate. |
| P1-4 combinations | Legal-combination table; key always mandatory, pinned headers singleton, portable headers bounded, sites uniform and mode-specific. |
| P1-5 spec selection | Unique registration, pinned-over-portable precedence for known versions, portable-only unknown selection, no fallback after selection. |
| P1-6 DEX parsing | Table-local validation, checked arithmetic, method ownership, strict length-aware string decoding and version checks before evidence. |
| P1-7 operand semantics | Form-owned significant operands and type rules replace a generic opcode/reference model. |
| P1-8 ELF reservations | Immutable layout-defining metadata; slot computed from validated metadata plus planned writes; malformed fallback removed. |
| P1-9 native scope | Native search absent initially; promotion requires unique identity and conjunctive constraints. |
| P1-10 ownership | Typed artifact graph, digest-bound producers, one job and finalizer per node, distinct child/parent identities. |
| P1-11 host atomicity | Explicit capability gate, private staging, unchanged-byte publication, final validation, and guarantee scoped when absent. |
| P1-12 determinism | Explicit/canonical site identities, canonical ordering, fixed failure phases, and deterministic error selection. |
| P1-13 memory | Declared and actual admission, streamed ZIP caps, shared snapshots, bounded scratch, worst-case live allocation reservation. |
| P2-14 redaction | Replace messages at source; reports contain only sanitized fields; underlying exceptions are never exposed. |
| P2-15 parity exception | Malformed ELF-table acceptance becomes a documented rejection; fixture uses valid trailing padding. |

## Implementation Notes

- Portable terminal forms require `triesSize == 0`; the locator does not decode try items or handlers. The matched const and return must be the last two reachable executable instructions in decoded order and physically adjacent. A trailing unreachable suffix may contain validated payloads and only the odd-code-unit zero `nop` immediately before a payload for alignment; other unreachable executable instructions still disqualify the template. Switch and fill-array payload references are data references, not execution edges.
- The synthetic v2 PORTABLE workflow test loads `patches/src/test/resources/portable/demo.v2.json` from the test classpath.
- A `fill-array-data` payload with count zero occupies four code units and allows any `element_width`; nonempty payloads require an element width of 1, 2, 4, or 8 bytes.
- `invoke-custom` and `invoke-custom/range` indices are bounded by the call-site pool, and `const-method-handle` indices by the method-handle pool. Both counts come from the validated `map_list`; an absent entry means an empty pool.
- Fixed phase order is global across targets: any structural-decoding failure precedes resolution/conflict failures regardless of declaration order; within a phase the lexicographically smallest canonical identifier wins.
- Strict MUTF-8 validation of the entire string pool runs only when the spec needs string evidence (a certificate reference or `ReturnStringSite`), not for unrelated strings in pinned-only or `ReturnLiteralSite` targets.

- Slice 1 implements the shared plan/apply core and ELF safety fixes. Pinned golden parity applies to inputs satisfying the new safety constraints: writes intersecting the ELF header, program/section tables, section-name data, or protected metadata are rejected; the chosen `.comment` or trailing correction slot must be unoccupied and disjoint from all planned writes and from other file-backed sections and segments; and malformed structural tables (out-of-bounds header/program/section tables, wrong entry sizes, invalid or non-`SHT_STRTAB` name-table targets, and out-of-bounds file ranges) are rejected. Stubbed section-name tables remain supported as unnamed sections, and unterminated or out-of-range section names are treated as unnamed. Later slices (strict v2 decode, DEX portable terminal forms, selection/trust/host gates) are tracked in the rollout section.
- ELF structural validation clarification: real shared libraries may ship a valid ELF table layout with a stubbed 1-byte section-name table (all name offsets out of range). Out-of-range section-name offsets are treated as unnamed sections (skip name lookup) rather than a structural error; malformed structural tables (out-of-bounds header/section/program tables, wrong entry sizes, invalid `e_shstrndx`, etc.) are rejected. This replaces the earlier P2-15 wording "malformed-table acceptance" with "malformed structural tables rejected; stubbed section-name tables supported as unnamed".
- Guarantee scope for the current host remains in-memory materialization plus input immutability until host capability is demonstrated.
- Slice 6: SSM/Store shells verify bundled v1 spec identity, select through `SpecRegistry` (default PINNED; unknown pinned version is `SELECTION_NONE` regardless of opt-in), execute DEX+ELF jobs in one `PatchTransaction` with the `MorpheHost` admission budget and `IN_MEMORY_MATERIALIZATION` guarantee, and write staged outputs only after planning succeeds. Shell inputs are read through bounded streaming paths (`MorpheHost.readBounded` and bounded ZIP expansion), and `MorpheHost.checkShellTotals` checks shell input/output totals before reads; bounded-read and expanded-payload rejections render the fixed `bounded read` and `expanded payload` details.
- Admission reservation: `requireAdmissionTotals` enforces the worst-case transaction peak `inputBytes + 2*claimedBytes + 2*stagedBytes` (caller-retained inputs, transaction and planner snapshots, materialized output, and staged defensive copy) with overflow-safe arithmetic; `MorpheHost.checkShellTotals` separately enforces shell input and output caps plus `input + output <= maxWorkBytes`, while `PatchTransaction.plan` reserves the full transaction peak before materializing anything. Before planning, the shells call `MorpheHost.checkCombinedWorkBudget`, which caps the combined shell+transaction live peak `shellResidentBytes + 3*transactionInputBytes + 2*transactionOutputBytes` (shell-resident local arrays such as other inner DEXs, addon, and db.dat/packer plus the transaction input map, transaction snapshot, planner snapshot, materialized output, and staged defensive copy) with overflow-safe arithmetic.
- Portable eligibility: `compatibilityTargets` advertises a version-less `AppTarget` for PORTABLE registrations (with numerically version-sorted tested versions in the description) and exact targets for PINNED; shell selection accepts mode-dependent statuses (`KNOWN_PORTABLE` / `UNVERIFIED_PORTABLE` for PORTABLE, `KNOWN_PINNED` for PINNED), and the `allowUnverifiedVersion` opt-in drives `UNVERIFIED_PORTABLE` when a PORTABLE registration is bundled. The Store native-only portable subset is bundled as `portable/store_native_v2_1_26_0.json` but the Store shell does not register a portable spec yet, so real SSM/Store remain pinned; portable execution remains fail-closed at the `PatchTransaction` trust gate because the Morphe host supplies no verified signer authorization, and is verified by synthetic held-out workflow tests.
- Slice 9 promotes native symbol-anchored immediate-return relocation in common with a closed allowlist of reviewed position-independent original→replacement instruction pairs per ELF machine/class/execution state: AArch64 (`ff4305d1` or `fd7bbca9` → `c0035fd6`, 4-byte aligned), ARM Thumb (`f0b5` → `7047`, `st_value` low Thumb bit required and masked, 2-byte aligned), x86 (`55` → `c3`), and x86_64 (`55` → `c3`). Any other machine, class, original, or replacement rejects as `RESOLUTION/UNSUPPORTED_FORM` (`return immediate form`). When any symbol site is present, the single `SHT_DYNSYM` section and its linked `SHT_STRTAB` are fully parsed structurally before symbol resolution; resolution requires a unique defined section-backed `STT_FUNC` symbol with `GLOBAL`/`WEAK` binding and `DEFAULT`/`PROTECTED` visibility, an executable `SHF_ALLOC|SHF_EXECINSTR` non-`NOBITS` target section, a single consistent executable file-backed `PT_LOAD` mapping, positive `st_size` with the original width inside the function extent, no same-value alias or overlapping defined `STT_FUNC` symbol, and exact original bytes. Resolved symbol writes share the pinned `PatchWrite`/`PatchPlan` path and CRC correction-slot logic; failures are canonical by smallest site ID and conflicts are selected canonically across pinned and symbol writes.
- The authored native-only portable subset for Store is bundled as `portable/store_native_v2_1_26_0.json` (schema v2, `PORTABLE`, `com.skhy.store`, policy `store-stock`, known version `1.26.0`, `dex: []`). It contains only `Java_com_skhy_common_util_Y_cs` (void `Y.cs(Context)V` ABI-established) across the four ABIs (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`). `ZY_secure` (unknown return ABI), `JNI_OnLoad`, `security_check_body`, `libzwfeyyadt`, SSM native sites, packer parameters, and structural DEX relocation remain pinned/deferred; the Store shell remains pinned v1.
- The v2 locator schema now accepts native entries and permits `dex: []` only for a non-empty native-only spec, while still rejecting empty overall work. Native entries require exact `entry`/`sites` shapes, non-blank unique target and site IDs globally across dex and native IDs, non-blank symbols, non-empty equal-width even-length hex, and the `returnImmediate` form; native work is rejected under PINNED (`portable native under pinned mode`).
- `PatchTransaction.hasPortableWork` is exhaustive: portable DEX targets and any `ElfPatchJob` containing an `ElfSymbolSiteSpec` require the authorized `planSelected` path, so workspace `plan` rejects native portable work with `TRUST_REQUIRED` after admission. `LocatorSpecV2.toPatchJobs` maps native entries to `ElfPatchJob`s with `ElfSymbolSiteSpec` sites, and `planSelected` stages portable DEX and native symbol jobs in one transaction.

