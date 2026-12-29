# Bino Morphe Patch

Custom Morphe patches by [binolus](https://github.com/binolus). One repo for all supported apps.

## Add source

In Morphe Manager, add this repo as source:

https://github.com/binolus/bino-morphe-patch

<a href="https://morphe.software/add-source?github=binolus/bino-morphe-patch">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Or download the latest `.mpp` from [Releases](https://github.com/binolus/bino-morphe-patch/releases) and import it.

## Patches

| App | Package | Version | Patch |
| --- | --- | --- | --- |
| Badminton 27 | `com.projecthibiya.badminton` | 1.2.1 (XAPK) | Remove paywall and ads; Google login via MicroG-RE |
| Yoga for Weight Loss | `yogaworkout.dailyyoga.go.weightloss.loseweight` | 1.10.8 (APK) | Unlock Premium; Google login via MicroG-RE |
| Lose Weight App for Men | `menloseweight.loseweightappformen.weightlossformen` | 2.4.45 (XAPK) | Unlock Premium; Google login via MicroG-RE |
| Warung Life Simulator | `com.neopawstudio.warunglife` | 2.0 (APK) | Clone; Instant ad rewards; Legendary fish chance; Google login via MicroG-RE; Disable analytics; Skip intro; Warga Peduli status (local) |

More apps will be added over time.

## Build

```
./gradlew buildAndroid
```

Output: `patches/build/libs/patches-*.mpp` (contains `classes.dex`; required by Morphe Manager).

Refresh patch list:

```
./gradlew generatePatchesList
```

## Notes

- Base APKs are not included.
- Manual install outside Morphe Manager: re-sign all splits with the same keystore.

## License

GPLv3
