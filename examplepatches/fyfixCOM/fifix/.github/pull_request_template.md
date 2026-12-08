## Summary

<!-- Describe the problem, root cause, and fix concisely. Reference related issues with `Addresses #N` or `Fixes #N`. -->

## Checklist

- [ ] No new synchronous cross-store `require()` / `inspectedExport()` calls inside Metro module activation
- [ ] Any new Flux listener or interceptor goes through `fifixFlux()`; Store listeners use `safeStoreListen()` or internal `try/catch`
- [ ] Any Reanimated worklet `__initData.code` is parenthesized (`(function ...){...}`) and tested with `eval(...).bind(...)`
- [ ] No unguarded `decodeURIComponent()` (use `safeDecodeUri()`) and no regex lookbehinds (Hermes compatibility)
- [ ] New UI strings go through `tr()` / `pl()` and include all 29 locales with valid CLDR plural forms
- [ ] Regression tests added in `tests/issue_regressions.cjs` (or dedicated suite) for bug fixes / module ID changes

## Verification

- [ ] `node tests/issue_regressions.cjs` & `node tests/badge_engine.cjs` pass
- [ ] `node scripts/hbc/runtime_audit.cjs` passes (0 AST / Rules-of-Hooks errors)
- [ ] `python3 scripts/verify_runtime_ids.py`, `audit_hooks.py`, `audit_coverage.py`, `audit_contracts.py` pass
- [ ] `python3 scripts/build.py` + `scripts/verify_methods.py` (CI green)
- [ ] Device smoke test (when patching/releasing): cold boot, open chat, test changed feature, confirm debug log shows 0 errors
