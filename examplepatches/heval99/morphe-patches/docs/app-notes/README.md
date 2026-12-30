# App notes

What we know about each supported app: anchors, decisions and their reasons, what was not checked. One file per entry in
`patches/src/main/kotlin/app/template/patches/shared/Constants.kt`, named after its constant: `COMPATIBILITY_AQUAMAIL` is
`aquamail.md`.

- Add a note at the end of the file, as a new paragraph that starts with its date: `2026-12-25 (2.8.4): ...`. Keep lines under
  about 120 characters.
- Write what a later reader needs: facts about the app, the decision and why, what was not checked. Test runs have their own
  records.
- When an older note turns out wrong, say so in the new one and mark the old one.
- Notes until 25 December 2026 stood as comments in `Constants.kt` and are kept word for word, oldest first. "Above" and "below"
  in them mean a place in the same file, `targets` means the entry in `Constants.kt`.
- A note describes the version it names. The verified version of an app is the `AppTarget` in `Constants.kt`.

## Until 25 December 2026, from the top of Constants.kt

Shared hardening pass 2026-10-19 (smoke tests; no app changed behaviour on purpose):
  - GmsCore support (shared builder): clearMatch() also on each app's launch-activity
    onCreate and early-return fingerprints, so a second patch run in one process re-resolves
    them; early-return targets must have a body and return V or Z (else the patch fails).
    routeGoogleIdRequestsToBeginSignIn counts its isAvailableOnDevice rewrites and fails
    when onGetCredential has a body and the Identity Credentials client (action
    com.google.android.gms.identitycredentials.service.START) is present but nothing was
    rewritten. Rewrites: FotMob 3; Shazam, Sofascore and Truecaller 1; 365Scores 0 (no client).
  - OsmAnd, OneFootball, Pocket Color Wheel and SoundHound: lookups that were optional are
    now required (a missing class or getter fails the patch).
  - FotMob Enable FotMob+: the subscription getter is singleOrNull(), and on 238+ the
    app-icon step fails the patch instead of warning (see COMPATIBILITY_FOTMOB).
  - 365Scores Disable update prompts: the two update extras are compared as a set of keys,
    not a count.
  - Configuration rule (owner, 2026-10-19): every Compatibility lists only the latest
    verified target, the one its smoke test runs against.

Signatures (2026-10-25, patcher 2.0): each Compatibility lists the SHA-256 of the signing
certificate of its verified target APK (apksigner on the APK, or the original base split
recorded when a bundle was merged; Firefox from Mozilla's own 158.0 build). Morphe Manager
2.x warns, with an option to go on, when a picked APK is signed by none of them; on
Android 10 and older it skips the check. On an app update, check the signer and keep or
replace the hash.
