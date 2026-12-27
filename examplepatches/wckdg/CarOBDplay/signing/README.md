# Signing key

`turboready.jks` signs every TurboReady and Probe build (local and CI), so a new version installs over
the old one. Without one fixed key each CI run used a new debug key and every update needed an
uninstall, which also removes YouTube Music's TurboReady permission (then YouTube Music must be
installed again).

It is in this public repo on purpose: TurboReady is a personal app, not distributed. Anyone can sign
an APK with it, so install TurboReady only from this repo's releases.
