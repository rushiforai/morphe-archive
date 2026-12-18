# SpotAdX

Fork of [Spicetify Android patches](https://github.com/spicetify/morphe-patches) (GPL-3.0) for Morphe,
with one extra patch: **Block audio ads**.

Block audio ads turns off Spotify's `preroll` and `stream` audio-ad slots and clears queued audio ads.
It does not change the account type, shuffle, skips or other Free-tier limits. Experimental and untested.

Target: Spotify **9.2.4.2644**, ARM64 (APKMirror universal build), same as upstream 1.4.0.

## Install
Download `spotadx-patches.mpp` from the latest release and add it in Morphe Manager under
Sources > Add > Local, or add this Remote source:

    https://raw.githubusercontent.com/TomasNv07/SpotAdX/main/patches-bundle.json

Remove the original Spicetify source first so the two don't clash.
