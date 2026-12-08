# Wave M Cross-Repository Feature Gap Audit & Superset Matrix

> Generated: `2026-12-08T12:21:06+07:00` | Probed Repositories: **332** | Active External Providers: **107** | Active Portfolio Apps: **14** | Live KazeXor Patches: **1184** | Unique External Candidates Accounted: **1506** (100% Candidate Accountability)

## Global Status Summary

| Status | Count |
|---|---:|
| `ALREADY_IMPLEMENTED` | **913** |
| `DUPLICATE` | **33** |
| `EXCLUDED` | **82** |
| `INCOMPATIBLE` | **383** |
| `LICENSE_RESTRICTED` | **7** |
| `VERIFIED` | **88** |

## Per-Application Coverage & Accountability Matrix

| Application | Package | KazeXor Patches | Ext. Providers | Unique Ext. Candidates | Already Impl. | Wave M Integrated/Verified | Ready to Integrate | Duplicate | Excluded (Policy) | License Restricted | Incompatible |
|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| **Chess.com** | `com.chess` | **52** | 6 | 35 | 26 | 0 | 0 | 4 | 5 | 0 | 0 |
| **Discord** | `com.discord` | **74** | 10 | 247 | 62 | 27 | 0 | 10 | 47 | 0 | 101 |
| **Facebook** | `com.facebook.katana` | **53** | 9 | 176 | 43 | 33 | 0 | 4 | 0 | 0 | 96 |
| **Google Maps** | `com.google.android.apps.maps` | **102** | 16 | 88 | 80 | 0 | 0 | 0 | 0 | 0 | 8 |
| **Google Photos** | `com.google.android.apps.photos` | **30** | 13 | 22 | 17 | 0 | 0 | 1 | 4 | 0 | 0 |
| **Instagram** | `com.instagram.android` | **128** | 27 | 425 | 221 | 23 | 0 | 9 | 7 | 5 | 160 |
| **Locket Widget** | `com.locket.Locket` | **137** | 2 | 105 | 103 | 0 | 0 | 0 | 0 | 0 | 2 |
| **Messenger** | `com.facebook.orca` | **167** | 8 | 164 | 158 | 2 | 0 | 1 | 0 | 0 | 3 |
| **Netflix** | `com.netflix.mediaclient` | **68** | 1 | 12 | 12 | 0 | 0 | 0 | 0 | 0 | 0 |
| **SoundCloud** | `com.soundcloud.android` | **74** | 7 | 22 | 14 | 2 | 0 | 1 | 3 | 0 | 2 |
| **Spotify** | `com.spotify.music` | **59** | 16 | 36 | 11 | 1 | 0 | 0 | 16 | 1 | 7 |
| **Threads** | `com.instagram.barcelona` | **69** | 8 | 41 | 36 | 0 | 0 | 1 | 0 | 1 | 3 |
| **Tinder** | `com.tinder` | **40** | 2 | 28 | 28 | 0 | 0 | 0 | 0 | 0 | 0 |
| **Zalo** | `com.zing.zalo` | **131** | 6 | 105 | 102 | 0 | 0 | 2 | 0 | 0 | 1 |

## Ready-to-Integrate Backlog (Actionable Wave M Queue)

All actionable, compatible, policy-clean, legally reusable gaps across all 14 applications have been integrated and verified (`0` remaining in `READY_TO_INTEGRATE`).

## Machine-Readable Source of Truth

- Full candidate-by-candidate provenance JSON: [`docs/FEATURE_GAP_MATRIX.json`](./FEATURE_GAP_MATRIX.json)
- Executable completion gate: `python scripts/feature_gap_gate.py --strict`
