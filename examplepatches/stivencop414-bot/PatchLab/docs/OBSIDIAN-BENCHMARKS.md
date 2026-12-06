# Obsidian 1.15.1 Benchmarks — Baseline vs PatchLab Obsidian Advanced

Measured on Limrun Android 15 (`sdk=35`, `abi=x86_64`, instance `android_usea_01m94q7q5dezf8xmmq48zbvkam`, deleted immediately after run):

| Metric | Original XAPK (4 splits) | Patched APK (45 patches) | Delta |
|---|---:|---:|---:|
| Total Package Size | 17,714,777 B | 13,404,880 B | -4,309,897 B (-24.3%) |
| Cold Start (3 runs) | `748, 705, 719 ms` | `734, 717, 734 ms` | — |
| **Cold Start Median** | **719 ms** | **734 ms** | **+15 ms (+2.1%)** |
| **Warm Start Median** | N/A | **32 ms** (`34, 32, 27 ms`) | — |
| Memory (TOTAL PSS) | 113,019 KB | 124,853 KB | +11,834 KB (+10.5%) |
| Uncaught JS Errors | 0 | **0** | 0 |
| Fatal Crashes / ANR | 0 | **0** | 0 |

## Synthetic Vault RAG Indexing & Search Benchmarks (Reproducible Seeds)
- **VAULT-MEDIUM** (1,000 notes, 3,000 chunks, seed `1337`): Index **75 ms**, Hybrid Search **11 ms**
- **VAULT-LARGE** (10,000 notes, 30,000 chunks, seed `2026`): Index **490 ms**, Hybrid Search **47 ms**
