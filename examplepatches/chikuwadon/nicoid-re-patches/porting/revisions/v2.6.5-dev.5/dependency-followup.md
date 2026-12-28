# Dependency follow-up (2026-12-27)

Use the dev.4 verified graph and Maven registry CSV (run 51987586492),
186 selected GAVs/161 GA, 50 direct and 136 indirect, 515 edges.
Independently reran audit_maven_versions.py for every coordinate in that
graph against registry metadata: 186 coordinates, 181 with metadata,
97 matching, 84 differing, 5 gaps; every candidate is unchanged from the
verified dev.4 audit. No Gradle dependency declaration, Android payload
library, or Patcher runtime dependency changed in this candidate. Retain previous owner/ABI
holds, no global version force. The following npm work is independent of
the Android DEX path.

- Checked registry latest dist-tags for all 211 distinct registry-backed
  names in the then-current 259 lock paths (256 registry paths, 3 local or
  Git paths). All 7 direct registry packages match latest; Git is immutable
  and the fail-closed local stub remains unchanged.
- With checksum-verified Node 26.15.1 and project-pinned npm 12.2.3,
  strict install succeeded (258 installed packages). Initial
  `npm outdated --all --long --json` reported 149 edges: 143 current
  equals wanted, 5 current differs from wanted, 1 absent optional.
- Run an isolated targeted lock-only update of http-proxy-agent,
  https-proxy-agent and lru-cache under the same strict source/peer
  permissions. Exactly five existing locations changed:
  agent-base 9.0.0 -> 9.0.1; http-proxy-agent and https-proxy-agent 9.1.0
  -> 9.1.1; lru-cache 11.6.6 -> 11.6.8; proxy-agent-negotiate 1.1.0 ->
  1.1.1. No paths added or removed, no publishing stub or security
  override changes.
- Reinstall under strict policy (258 locations), verify-release-npm.cjs,
  test-release-toolchain.cjs, and local-only dry-run-release.mjs all pass.
  The dry-run verifies local refs unchanged and no publish hooks or network
  remotes. No npm publishing occurred.
- Re-run outdated: 141 edges, 139 current equals wanted, one absent
  optional kerberos, one marked peer edge (18.4.4 vs 15.0.12) constrained
  by semantic-release. Do not install the absent optional or force marked
  18 when semantic-release requires the 15.x line.

The exact current lockfile is the source of truth. Registry candidate
metadata is not an ABI guarantee, and neither npm release-tool updates nor
Gradle host versions constitute Android runtime library upgrades.
