# x-swipe-patch

Morphe patch bundle with patches for two apps: X (`com.twitter.android`) and
Google Maps (`com.google.android.apps.maps`).

## Commit scopes are load-bearing

Every release commit MUST be a `fix:` (even for a new feature) and MUST carry
the app it changes as its conventional-commit scope, exactly as Morphe Manager
knows the app:

- `fix(Twitter): ...` for X changes (NOT `fix(X):`, see below)
- `fix(Google Maps): ...` for Google Maps changes

Why: Morphe Manager decides whether a patched app has a patch update waiting
by reading this repo's changelog. Because the bundle lists two apps, it
narrows each release to the apps its changelog bullets name, matching the
bold scope (`**Twitter:**`). An unscoped bullet only counts if its text mentions
the app name (3+ characters, so a bare "X" never counts) or quotes a patch
name in backticks. Unscoped X releases therefore never flag X for re-patch
in Morphe Manager and look like silent updates. This already happened with
v1.6.0 and v1.6.1.

If a change touches both apps, make one commit per app, each with its scope.

Scope must be `Twitter`, not `X`: Piko declares `com.twitter.android` with
display name "Twitter", Morphe keeps the first display name it sees for the
package and matches changelog scopes against it (plus distinctive package
segments, here `twitter`). `**X:**` bullets matched neither, so v1.6.2-v1.6.5
never flagged X for re-patch despite being scoped. The Compatibility name in
XPatches.kt is "Twitter" for the same reason.

Use `fix:`, not `feat:`: v1.7.0 (`feat(Twitter):`, the PiP patch) did not flag
X in Morphe Manager, while the `fix(Twitter):` releases around it (v1.6.7 and
v1.7.1) flagged it immediately, confirmed on the user's phone 2026-12-17.
