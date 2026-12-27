# v2.6.4 cumulative MPP consolidation

This is a source-only checkpoint for dev.19. The official v2.6.3 MPP is the sole
binary base; no private input is fetched from a public cache, artifact or release.
The reviewed per-revision sources remain authoritative and unchanged.

- Consolidate dev.3–19 into seven changed DEX payloads (including the three
  nested Cast payloads), one edit/assembly/merge per payload. Three bounded
  workers process independent DEX payloads with isolated temporary directories;
  archive assembly stays in original order. Use `--workers 1` to compare serial
  execution against the same input and output pins. The mandatory JVM
  registry is extended once in historical append order, preserving its exact
  fingerprint and Material digest guards. Resources are rebuilt using the
  existing pinned recipe.
- Check every input, definition, donor, and result SHA-256, exact reviewed scope,
  outer DEX 038 and reference reserve. Require the original uncompressed archive
  SHA-256, then the locked dev.19 SHA-256. Compression is parallel, with the
  existing reference ZIP writer and identical deterministic settings.
- The dev.20 recipe obtains its verified immediate parent from this checkpoint;
  dev.20's own build, SHA-256 and independent QA remain mandatory. The next
  revision can reuse the same chain. Regenerate/qualify a new checkpoint before
  the remaining overlay chain becomes a bottleneck.
- Existing historical commands remain available; set
  `NICOID_REFERENCE_CUMULATIVE=1` on the dev.20 reproduction command, with a
  fresh candidate cache, to use the independent sequential reconstruction.
- The plan contains source line splices only, generated from the exact official
  and independently verified dev.19 MPP on a private local workspace. It stores
  no compressed streams, DEX/class binaries or copied stock APK. Each class is
  within the existing revision-owned scope (unchanged definitions are omitted).
  `generate_plan.py --base ... --reference ... --cache ... --output ...` writes
  a new directory for comparison; never place its inputs in Git.
- A normal build runner creates the parent and candidate in its own temporary
  workspace. Only pinned public build dependencies may be externally cached.
  No workflow publishes an MPP as part of this path.

The checkpoint is immutable for this version. An update must retain the old
reference recipe, regenerate only from a SHA-pinned validated version, verify
raw and final hashes, compare against independent sequential reconstruction, run
all normal security/QA checks and retain the immediate parent for revision QA.
