## Summary
<!-- Briefly describe what changed and why. -->

## Checklist
- [ ] Re-stitched `patches/src/main/resources/bettercord/bootstrap.js` via `python3 scripts/bc_tool.py stitch` (if JS changed)
- [ ] Experimental patches kept at `default = false` (`PhoenixRuntimePatch.kt`, `StayOnClassicDiscord.kt`)
- [ ] `i18n` parity checked across all 29 locales (no missing English fallback keys)
- [ ] Preserved `Co-authored-by:` trailers where applicable
- [ ] Local checks passed (`bc_tool.py check-sync`, `ui_lint.cjs`, `smoke.cjs`)

## Testing
- [ ] Tested on device (include Android version, device, DPI/font scale):
- [ ] Lint/CI only (explicitly note what is unconfirmed on device)
