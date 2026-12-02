# v2.3.1 release preparation (not published)

Device-tested baseline: v2.3.1-dev.2; MPP SHA-256 e2054bdff1427d635ec1a1cc06f0ec78653e1aa399638e2a8f41203b77e51307 (10,078,205 bytes). Independent CI run 46853071183 produced the same hash.

The read-only private-build job builds the stable-version candidate using the same host classes and pinned inputs, checks the exact baseline hash, then compares every archive member. Only manifest version and the two version-display helper classes may differ; all other members, including Cast and method-delta DEX, must match byte for byte. The helper DEX is disassembled and all 8,908 classes compared. A verification report and SHA256SUMS are emitted with the candidate.

This is not approval to publish. Pin the verified stable candidate hash and integrate the official release preflight only after this gate passes. Do not change main, published tags, Morphe metadata or releases during this stage.

## Approved stable candidate

CI run 46856434765 passed all comparison gates: 85 identical MPP members, 8908 helper classes, only two version-display classes changed. Stable MPP: 10,078,144 bytes, SHA-256 003c3694a9862c60bf214d91fdd952691185f8f90abf8f8b29f7fc8bc137cad8. Release preflight rebuilds from pinned sources and rejects any differing bytes. Publication requires the existing manually approved main-branch Release workflow. The semantic-release prepare/publish steps check the frozen archive without rebuilding it.
