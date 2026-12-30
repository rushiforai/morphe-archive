# Viaplay

`com.viaplay.android`, `COMPATIBILITY_VIAPLAY_EXPERIMENTAL`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Same app, used only by "Skip ads", so Morphe Manager flags it as experimental (2026-10-29,
26.42.1 / versionCode 2642010). VOD ads are server-side inserted DASH periods: the only
implementation of Media3's ServerSideAdInsertionMediaSource$AdPlaybackStateUpdater builds
an AdPlaybackState for EVERY period: "ad-id-signaling" periods get one server-side ad
group, content periods and every live period get an empty state with no ad groups. Its
tail marks the ad skipped (withSkippedAd(0, 0)) only when the period is in the set of ad
breaks before the resume position. The patch keeps that if-eqz but feeds it the state's
adGroupCount instead of Set.contains (an iget inserted right before it), so every state
with an ad group is marked skipped and Media3 plays past it, while empty states are left
alone (withSkippedAd(0, 0) on them would index adGroups[0] and throw). The ad-period
detector is untouched. (The first draft removed the branch outright; the pre-commit review
caught that it would have thrown on every content period.)
Smoke-verified, and an apktool disassembly of the CLI-patched APK shows the adGroupCount iget
before the if-eqz guarding withSkippedAd (2026-10-29). The patched build starts cleanly, but
no real ad break has been watched (needs a subscription), and whether the app's ad UI or the
CSE ad beacons react badly to never-played ads is unknown, so it stays experimental.

## Until 25 December 2026, from inside the entry

2026-11-11: updated to version 26.44.0 (versionCode 2644000), re-anchored. From 26.43 R8
renames Media3's common classes (AdPlaybackState, Timeline, the updater interface) and
inlines the app's only AdPlaybackStateUpdater and AdPlaybackState.withSkippedAd into
ServerSideAdInsertionMediaSource's onChildSourceInfoRefreshed(MediaSource, Timeline)V, so
the old interface/builder-call fingerprint matched nothing (also on 26.43.1). The method
is now found by shape: a (X, Timeline)V that calls the kept-package exo/tools period check
(Timeline, int)Z and holds the Set.contains + move-result + if-eqz guard. The guard is kept
and now tests adGroups.length (an iget-object of the state's only AdGroup[] field plus
array-length into the guard register, inserted before the if-eqz), so states with an ad
group are skipped and empty ones (content, live) are left alone as before. Smoke-verified
and disassembled from the CLI-patched APK; no ad break has been watched at runtime, so it
stays experimental. 2026-11-13: updated to version 26.45.0 (versionCode 2645000), anchors
unchanged; smoke-verified. 26.44.0 dropped (latest verified version only).

2026-11-25: updated to version 26.46.0 (versionCode 2646000), no patch code changed (no separate anchor diff; see the main entry);
smoke-verified. 26.45.0 dropped.

2026-11-27: updated to version 26.47.0 (versionCode 2647000), no patch code changed; smoke-verified and CLI without -f applied "Skip ads". 26.46.0 dropped.

2026-12-11: updated to 26.49.0 (2649000, Play arm64-v8a, same signer). ViaplaySmokeTest 1/0 and
CLI 2/2 (output 1140872105D85B69CC983EE282B9D8F40299939BDDB6F2F5A7DEAB4B7C9B8699); independent
verification PASS (byte-identical output); rc=0 without -f. The main telemetry object's NPAW
re-anchor is recorded there. Runtime NOT_RUN.

2026-12-19: updated to version 26.50.0 together with the main entry (see there).

## Newer notes
