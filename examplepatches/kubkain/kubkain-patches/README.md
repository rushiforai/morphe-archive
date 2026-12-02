# kubkain-patches

A Morphe patch source for the RuTube Android app. It is a bundle of independent
patches; add the source in Morphe and RuTube shows up with each patch as a toggle you
can turn on or off before patching.

These patches were developed and tested against `ru.rutube.app` 31.14.2-rustore.
Later builds may keep working, but are not guaranteed.

## Patches

| Patch | What it does | On by default |
| --- | --- | --- |
| Disable ads | Stops the bundled ad SDK from starting, so banner and pre-roll video ads never load. | yes |
| Lift download restrictions | Downloads clips the app would refuse, whether the uploader disabled downloads or the clip is over six hours. | no |
| Enable background playback | Keeps playback going once the app is backgrounded, normally a subscriber-only perk. | no |
| Unlock subscription features | Makes the app treat the account as subscribed, unlocking client-gated features. Server-enforced features are unaffected. | no |
| Custom branding icon | Badges the launcher icon so a patched install is easy to tell apart from a stock one. | no |

Everything here changes only client-side behaviour. Where RuTube enforces something on
its servers, no patch in this bundle can change it.

## Build

You need JDK 21 and an Android SDK (`ANDROID_HOME` set). Then:

```
./gradlew :patches:buildAndroid
```

The bundle is written to `patches/build/libs/patches-*.mpp`. Load that file in Morphe
(Sources, then add a local file) or apply it with Morphe-Desktop.

## License

GPLv3. See `LICENSE`.
