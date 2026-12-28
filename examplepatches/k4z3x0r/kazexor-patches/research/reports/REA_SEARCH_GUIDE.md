# KazeXor REA Search & Query Guide (For AI Coding Agents)

All 19 baseline apps have a fast, pre-indexed SQLite database at:
`rea/apps/<slug>/indexes/rea_index.sqlite`

## Quick CLI Queries (`scripts/rea_query.py`)

```powershell
# Overview stats across all 19 apps
python scripts/rea_query.py --all --stats

# Search classes by name or package substring
python scripts/rea_query.py --app locket --classes "Camera"
python scripts/rea_query.py --app instagram --classes "Settings" --limit 50

# Search methods by name or Smali descriptor shortId
python scripts/rea_query.py --app messenger --methods "onCreate"
python scripts/rea_query.py --app photos --methods "DeviceProfile"

# Search fields
python scripts/rea_query.py --app spotify --fields "isPremium"

# Search DEX string constants (URLs, intent actions, feature flags, config keys)
python scripts/rea_query.py --app zalo --strings "settings"

# Search Android resource IDs & names (from public.xml)
python scripts/rea_query.py --app reddit --resources "sponsored"

# Search class cross-references (caller counts & sample callers)
python scripts/rea_query.py --app netflix --xrefs "Splash"

# Inspect native .so libraries & JNI exports
python scripts/rea_query.py --app netflix --native

# Inspect AndroidManifest entry points (Application, Activities, Services, Receivers, Providers)
python scripts/rea_query.py --app waze --entry-points
```

## SQLite Schema (`rea_index.sqlite`)

| Table | Columns |
|---|---|
| `classes` | `full_name, raw_name, pkg, short_name, super_class, interfaces, access, obfuscated, is_app_pkg, methods, fields` |
| `methods` | `cls, name, short_id, ret, access` |
| `fields` | `cls, name, type, access` |
| `strings` | `value, category` |
| `resources` | `res_id, res_type, res_name` |
| `xrefs` | `target, use_in_count, sample_callers` |
| `native_libs` | `abi, lib_name, size_bytes, elf_arch, jni_exports` |
| `entry_points` | `component_type, name, exported, intent_actions` |
| `dependencies` | `src_pkg, dst_pkg, weight` |

## Updating a Single App Without Re-Analyzing the Other 18

```powershell
python scripts/rea_verify_apks.py --out rea/APK_INVENTORY.json
python scripts/rea_pipeline.py --app <slug> --force
python scripts/rea_generate_reports.py
python scripts/build_research_kb.py
python scripts/sync_ssot.py
```
