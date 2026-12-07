# miercolesv patches

Patches for [Morphe](https://morphe.software).

<a href="https://morphe.software/add-source?github=miercolesv/miercolesv-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Or add `https://github.com/miercolesv/miercolesv-patches` as a patches source in Morphe Manager.

## Patches

<!-- PATCHES_START -->
> **[v1.1.1](https://github.com/miercolesv/miercolesv-patches/releases/tag/v1.1.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Spotify**](PATCHES.md#spotify-comspotifymusic) | 1 | `9.2.4.2659`, `9.2.2.2593` | [`com.spotify.music`](https://play.google.com/store/apps/details?id=com.spotify.music) |
<!-- PATCHES_END -->

### Spotify: Vinyl speed and vocals

Song speed changes pitch like a turntable; per-song and all-songs speeds from every song's
menu and Settings > Playback; Vocals: remove or only vocals. Tested on Spotify 9.2.2.2593 and
9.2.4.2659, arm64; other versions are experimental: the patch finds what it needs in each build, and a
part it cannot find stays off (the patch log says which).

- Use the **Standard** install. A root mount install keeps the original native libraries
  and the patch stays inactive ("Song speed: inactive" in Settings).

## Building

```
./gradlew :patches:buildAndroid -Pgpr.user=<github user> -Pgpr.key=<token with read:packages>
```

Output: `patches/build/libs/patches-<version>.mpp`. Releases are made by
`.github/workflows/release.yml` (semantic-release, conventional commits: `feat:` minor,
`fix:` patch) and published in `patches-bundle.json`, signed with `MORPHE_SIGNING_KEY`.

Without GitHub Packages access, build Morphe's patcher and Gradle plugin from source:

```
git clone --depth 1 --branch v2.7.0 https://github.com/MorpheApp/morphe-patcher /tmp/mp
(cd /tmp/mp && ./gradlew jar generatePomFileForMorphe-patcher-publicationPublication &&
  mvn install:install-file -Dfile=build/libs/morphe-patcher-2.7.0.jar \
    -DpomFile=build/publications/morphe-patcher-publication/pom-default.xml)
git clone --depth 1 --branch v2.1.2 https://github.com/MorpheApp/morphe-patches-gradle-plugin /tmp/mgp
ANDROID_HOME=<sdk with platforms;android-36> ./gradlew -PmorphePluginSource=/tmp/mgp :patches:buildAndroid
```

`shim/` is the native library of the Spotify patch (`shim/build.sh`, Android NDK).
`tools/` has the Python prototypes of the native hook search (pyelftools).
`runner/` patches and signs an APK on a computer:

```
./gradlew :runner:installDist
runner/build/install/runner/bin/runner patches/build/libs/patches-<version>.mpp app.apk out.apk keystore.p12
```

## License

GPLv3, see [LICENSE](LICENSE).
