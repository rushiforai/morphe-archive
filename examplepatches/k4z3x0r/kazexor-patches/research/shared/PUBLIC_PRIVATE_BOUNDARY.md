# Public Git vs Private Local Storage Boundary

| Artifact Category | Location | Tracked in Public Git? | Reason |
|---|---|---|---|
| Clean-room architecture maps & module summaries | `research/apps/<slug>/architecture/` | YES | Independent technical documentation |
| Verified APK hashes, version metadata, signer digests | `research/inventory.json`, `docs/compatibility/app-baseline.json` | YES | Reproducible build & verification metadata |
| Patch compatibility & upgrade risk reports | `research/apps/<slug>/compatibility/`, `research/reports/` | YES | Engineering maintenance & QA transparency |
| Historical version records & changelogs | `research/apps/<slug>/versions/` | YES | Cumulative cross-version research |
| Automated REA & SSOT scripts | `scripts/rea_*.py`, `scripts/sync_ssot.py`, `tools/rea-engine/` | YES | Reusable open-source engineering tooling |
| Stock APKs & split bundles | `apks/` (gitignored) | **NO** | Third-party copyrighted binaries |
| Decompiled Java/Smali & decoded host resources | `rea/apps/<slug>/{decompiled,smali,resources}/` (gitignored) | **NO** | Proprietary host application code/assets |
| Full host DEX symbol SQLite databases | `rea/apps/<slug>/indexes/rea_index.sqlite` (gitignored) | **NO** | Large host-derived index (regenerable locally) |
| Signing keys, keystores, tokens, credentials | Local outside Git / gitignored | **NO** | Security & cryptographic integrity |
