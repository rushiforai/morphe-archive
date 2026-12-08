# morphe-music

Music app patches for [Morphe](https://morphe.software) — starting with Amazon Music, with more apps planned.

**Source:** [gitlab.com/Lalaggi/morphe-music](https://gitlab.com/Lalaggi/morphe-music)

This repo started from the Amazon Music patches in [De-Vanced](https://github.com/RookieEnough/De-Vanced) (a migration of [ReVanced patches](https://gitlab.com/ReVanced/revanced-patches)), with a fix for the "Skip ads" patch that produced an unverifiable dex file (a corrupted `GetNextEntityInput.currentEntityReferenceId` field with `public`/`private`/`final` all set). See [FieldAccessFlags.kt](patches/src/main/kotlin/app/morphe/util/FieldAccessFlags.kt).

More apps (Apple Music, Spotify, SoundCloud, …) will be added over time — see [docs/ADDING_APPS.md](docs/ADDING_APPS.md).

## Supported Apps

| App | Package | Patches |
|-----|---------|---------|
| Amazon Music | `com.amazon.mp3` | Skip ads · Unlock Unlimited · Unlimited track skipping · Prevent log upload · Rename shared permissions |

## Building

Requires access to the Morphe GitHub Packages registry (`morphe-patcher` + Gradle plugin). See the [Morphe setup docs](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_1_setup.md) — a PAT with `read:packages` in `~/.gradle/gradle.properties` as `gpr.user`/`gpr.key`.

```bash
./gradlew :patches:buildAndroid
```

Bundle output: `patches/build/libs/patches-*.mpp`.

## Usage

Add this repo as a patch source in Morphe:

- One-click: https://morphe.software/add-source?github=Lalaggi/morphe-music
- Manual: add `https://gitlab.com/Lalaggi/morphe-music` as a source

## Reporting Issues

https://gitlab.com/Lalaggi/morphe-music/-/issues

## License

GPL-3.0 with additional Section 7 terms — see [LICENSE](LICENSE) and [NOTICE](NOTICE).
