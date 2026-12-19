# analysis/

Local-only workspace for original APKs, jadx/apktool output and research notes. Everything here except this README is git-ignored. Decompiled code is the app vendor's copyright and must never be committed.

Layout created by `scripts/decompile.sh`:

- `analysis/<package>/<version>/original.<ext>` (plus `base.apk` for split bundles)
- `analysis/<package>/<version>/jadx/` and `.../apktool/`
- `analysis/<package>/<version>/notes/<topic>.md` — structured per-version topic notes (scaffold with `npm run analysis:note -- <package> <version> <topic>`)

Per-app folders may be symlinks to a roomier disk (`TWEAKBOX_ANALYSIS`). Committed docs link back to local notes using sanitized `[note:<topic>]` pointers without leaking vendor code. See `docs/guides/reverse-engineering.md`.
