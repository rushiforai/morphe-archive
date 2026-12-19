# RC2 acceptance checklist — public subset only

Do not replace the working full development installation with this eight-patch bundle. Start from the original 1.9.28.10a XAPK and use the clone patch for an isolated test. Record device, Android version, launcher, Morphe version, selected patches, and PASS/FAIL; do not include private source data.

## Blocking checks
- [ ] Build the source with APK Builder, import the MPP; exactly 8 patches under 01 General / 02 Appearance, no other patches.
- [ ] Patch with Android 16+ compatibility + Clone package only. Install, add a new widget, check Fit/Fill/Scroll, resize, manual refresh, widget actions, background refresh after screen off and after restart.
- [ ] Repeat with the four default-on patches and Clone package; verify startup, Manual & FAQ through Global Settings and Configure Help, Widget Manager, light/dark and Share/Developer dialogs.
- [ ] Verify Enhanced widget appearance and Modern UI together and appearance without Modern UI; subtitle, border, reset to default.
- [ ] Test optional target SDK 35 migration separately; background updates, notifications and permissions. Test Secure WebView separately with a normal HTTPS site and an invalid-certificate test site; no real account credentials.
- [ ] Verify full combination on disposable clone if practical; backup/restore using only synthetic configuration, never a full development export.
- [ ] Test Android 16 (API 36) and Android 17 (API 37) on available devices. Document untested platforms; do not imply all versions tested. If only API 37 available, report that explicitly. 
- [ ] No stuck Updating, crashes or incorrect widget content on public scope. Any such bug blocks public release.

- [ ] With Modern UI on, confirm Share and Widget Manager labels have no Experimental suffix in widget/global menus and Sharing panel. With Modern UI off, confirm stock labels remain. Verify actions still open the same screens.

## Evidence
Capture sanitized screenshots: home screen with sample widgets, widget manager, start screen, representative settings and dialog, light/dark. Save patching/build logs with sensitive paths and account data removed. The public subset does not contain Enhanced diagnostics or Native Data Widgets; do not expect private diagnostics features.
