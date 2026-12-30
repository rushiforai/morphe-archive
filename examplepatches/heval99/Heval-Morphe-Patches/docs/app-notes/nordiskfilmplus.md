# Nordisk Film+

`com.nordiskfilmplus.android`, `COMPATIBILITY_NORDISKFILMPLUS`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-08 against com.nordiskfilmplus.android 1.5.4 (versionCode 1050401, Google
Play arm64-v8a split set merged with APKEditor; Play app-signing key cc9acc7c...8c0e).
Native Kotlin app on the Red Bee Enigma player.
  - Disable telemetry: Sentry is bundled with R8-minified internals, but the auto-init
    provider keeps its library name and both start paths (SentryInitProvider.onCreate and
    MobileNFApplication.onCreate) call the same static init. The patch locates that method
    through the provider and makes it return at once, and sets io.sentry.auto-init=false plus
    the Firebase switches. Firebase Messaging (push) is untouched.
  - No ads and no billing client: the subscription is an account state, so there is nothing
    for Disable ads or Enable Premium to hook.
Smoke-tested; not run on a device.

## Newer notes
