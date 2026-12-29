# v2.6.7-dev.1 source-only candidate

Source of truth: exact public v2.6.6 MPP (11,512,850 bytes,
SHA-256 e16c11e0c0f24728af828e295d265ae5c584ddf6afe7d4ab9606f0035b9d2063).
No private intermediate MPP is required. Each feature's ownership.json is a
complete declared addition/replacement list, with no cross-feature owner
collision. Existing supplemental ABI classes are not packaged.

The common current-build entry point applies the reviewed feature changes,
compiles the actual Java implementation and overlays the disjoint owners
once per affected DEX. Both host class registries are updated by exactly the
new reviewed classes; all unrelated payloads are held unchanged. The raw and
packed output hashes in candidate.json are mandatory.

The pinned public parent and tools may be reused; private candidates,
extracted application code, APKs, generated ABI projections and DEX are not
published or stored in shared CI caches. The same candidate is used by the
source, actual-code regression and full Patcher compatibility checks.

## Reproduce and verify

```
python3 -B porting/patcher-compat/ci/current_build.py --build /absolute/verified-public-inputs
```

This is a verification-only revision, not a release. For behavior on Android,
see the per-feature evidence and pending device acceptance items.
