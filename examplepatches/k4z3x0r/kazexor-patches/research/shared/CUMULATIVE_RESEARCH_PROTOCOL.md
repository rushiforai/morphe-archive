# KazeXor Cumulative Cross-Version Research Protocol

> **Research is cumulative. APKs are replaceable. Knowledge is permanent.**

## Mandatory Workflow When a New APK Version Arrives

1. **Read Accumulated Knowledge First:** Review `research/apps/<slug>/README.md`, `architecture/`, `fingerprints/`, and the previous `versions/<prev>/` record.
2. **Verify New Stock APK:** Run `python scripts/rea_verify_apks.py` to capture exact `packageName`, `versionName`, `versionCode`, `SHA-256`, splits, and signer certs.
3. **Run Incremental REA:** Run `python scripts/rea_pipeline.py --app <slug>` (SHA-256 keyed; does not disturb the other 18 apps).
4. **Diff Against Previous Baseline:** Compare class/method/resource/native counts, obfuscation ratio, and static compatibility reports against the prior version record.
5. **Reuse Valid Knowledge & Research Deltas Only:** Keep cross-version reusable hooks/patterns; investigate only changed or missing symbols.
6. **Append New Version Record (Never Overwrite History):** Store the new snapshot under `research/apps/<slug>/versions/<new-version>/` while preserving all prior `versions/<old-version>/` folders intact.
7. **Update SSOT & Sync Git:** Run `python scripts/sync_ssot.py`, validate all CI gates, and commit public-safe research metadata to `dev`.

## Knowledge Classification Tags

- **Active Baseline:** Current target APK version verified in `docs/compatibility/app-baseline.json`.
- **Historical Research:** Preserved research, compatibility records, and fingerprints from earlier APK versions.
- **Reusable Knowledge:** Cross-version architectural patterns, lifecycle hooks, and clean-room design principles.
- **Experimental Research:** Work-in-progress hypotheses, unverified hooks, and exploratory notes.
- **Deprecated Implementation:** Superseded hook implementations retained strictly as historical reference.
