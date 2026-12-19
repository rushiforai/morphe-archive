# Reverse Engineering Workflow

How to find stable code to patch in a target app, keep local notes structured, and re-verify anchors across app updates.

## Where things live

| What | Path | In git? |
|---|---|---|
| Original APKs / APKM bundles | `analysis/<package>/<version>/original.<ext>` | Never |
| jadx / apktool output | `analysis/<package>/<version>/jadx/`, `.../apktool/` | Never |
| Local topic notes, smali excerpts, anchor tables, obfuscated names | `analysis/<package>/<version>/notes/<topic>.md` | Never |
| Sanitized session deltas, dead ends, evidence | `docs/journal/YYYY-MM-DD-<slug>.md` | Yes |
| Current app truth (hub + optional `<topic>.md` child parts) | `docs/apps/<app>/README.md` | Yes |
| Patched APKs, `--validate` results, logcat captures | `artifacts/` (written by `scripts/patch-apk.sh`) | Never |
| Feature spec (with Kotlin-synced `code-ref` block) | `docs/specs/<app>-<feature>.md` (or `<app>-<feature>/README.md`) | Yes |

Decompiled code is the app vendor's copyright. Keep it local and commit only your own sanitized conclusions ([ADR 0002](../decisions/0002-sanitized-research-in-git.md)): method roles, anchor strings and literals, resource names, kept class names, protocol facts, `@v<version>` freshness markers, and `[note:<topic>]` pointers. Never commit code, smali, smali member refs or obfuscated names (`npm run check` → `vendor-code`). Run `npm run brief` or `npm run docs:find` first so you do not repeat research.

## Tools

`scripts/decompile.sh <apk|apkm|xapk>` reads the package and version with `aapt2`, creates `analysis/<package>/<version>/notes/`, and runs jadx and apktool into `analysis/<package>/<version>/`. With `TWEAKBOX_ANALYSIS` set, the data is stored on that disk and `analysis/<package>` is a symlink.

- **Surgical method slice:** `npm run apk:slice -- <package> <version> <Class#method> [--smali]` extracts a single method plus its callers and callees from `jadx/` (or `apktool/`), prepending matching `anchors.mjs` entries and `local-note.mjs` findings (including `DEAD_END:` warnings) inline.
- **Scaffold a local topic note:** `npm run analysis:note -- <package> <version> <topic>` creates `analysis/<package>/<version>/notes/<topic>.md` with an `## Anchors` table (`Role | Anchor | Kind | Count | Notes`) and a `## Dead ends` section (`- DEAD_END: <class/method> — <reason>`).
- **Search committed docs + local notes:** `npm run docs:find -- <query> --local` (or `--notes` to resolve `[note:<topic>]` pointers to files on this machine).
- **Verify & diff anchors across versions:** `npm run anchors:check -- <package> <version> [--compare <old-version>]` scans `apktool/smali*` and `public.xml` (falling back to `jadx`) for every Kotlin fingerprint anchor and local note anchor, reporting hit counts (`0` broken, `1` unique candidate, `>1` ambiguous).
- [jadx](https://github.com/skylot/jadx) (`jadx-gui` or `jadx -d`) for Java-like reading and string search.
- [apktool](https://apktool.org) (`apktool d`) for smali, `res/values/public.xml` resource ids and the manifest.
- `aapt2 dump badging <apk>` or `apkanalyzer manifest version-name <apk>` for package name, version name and version code.
- `adb logcat` while using the original app to find log tags and strings near the behaviour you want to change.
- For APKM/XAPK split bundles, patch the bundle itself with Morphe Desktop. Decompile only `base.apk` (plus language/density splits if resources matter).

## Finding a good anchor

1. Start from what the user sees: a visible string, a resource id from `public.xml`, a log tag, a server field or experiment-flag name.
2. Search for it in jadx and land in the method that decides the behaviour. Note its *role* and obfuscated details in `analysis/<package>/<version>/notes/<topic>.md` (never in git).
3. Record stable features in the note's `## Anchors` table: `string`, `resource`, and `literal` anchors, plus framework calls (full types) and return/parameter shapes (`"L"` for obfuscated types).
4. Run `npm run anchors:check -- <package> <version> --compare <old-version>` when two versions are unpacked to compare occurrences. A shared string can match several methods. Only `--validate` on an enabled patch tests whether the combined fingerprint matches exactly one method.
5. Write the fingerprint in `Fingerprints.kt` (`docs/guides/patch-conventions.md`), then run `npm run docs:index` to sync the spec's `<!-- code-ref:start -->` table automatically.

## Version bumps & re-checks

- Keep per-version decompiles side by side (`analysis/<package>/<version>/`).
- After unpacking a new version, run `npm run anchors:check -- <package> <new-ver> --compare <old-ver>` to flag broken or newly ambiguous anchors immediately, then run `npm run docs:find -- --stale --pin <new-ver>` to get a checklist of `@v<old>` dossier/spec claims to re-verify.
- When an update breaks a fingerprint, record what changed in the spec's *Known limits* (or add a `Legacy` fingerprint) instead of loosening filters until it matches.
