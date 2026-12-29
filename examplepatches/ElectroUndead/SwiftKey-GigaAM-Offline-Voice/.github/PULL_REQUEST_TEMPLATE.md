## Summary

- What changed and why:

## Verification

- [ ] `./gradlew buildAndroid :extensions:swiftkey:test --console=plain` passes
- [ ] `git diff --exit-code -- patches-list.json` is clean (or updated intentionally)
- [ ] Verified on a real ARM64 Android device (no crashes in `logcat -b crash`)
- [ ] No copyrighted `.apk` binaries or secrets added to the commit
