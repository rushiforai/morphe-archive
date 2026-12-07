# Patched-app update suppression

Every public patch depends on the internal updater patch. For each supported stable version:

- Match the update view model, manual check, background scheduling and About controls exactly once.
- Confirm the manifest omits both APK-install permissions and the updater job service and result receiver.
- Verify other jobs, broadcast receivers and permissions survive.
- Open About on TV. Confirm the update controls are absent and Privacy Policy remains focusable.
- Check on startup that no update job is scheduled for the patched package.

The [0.9.0-beta report](../../VALIDATION_0.9.0-beta.md) records historical results.
