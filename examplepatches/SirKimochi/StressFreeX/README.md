# Stress Free X Patches

![Stress Free X logo](patches-bundle.png)

A small independent Morphe patch bundle for NewX on Android. Stress Free X reduces exposure to personal social metrics without changing account data.

| Patch | Behavior |
|---|---|
| Hide own follower count | Hide the follower number in the account drawer and on your own full profile. |
| Hide own following count | Hide the following number in the account drawer and on your own full profile. |
| Hide Follows you indicator | Hide the Follows you badge in profile headers, user lists, user summary cards, XChat and Spaces. X Payments is unchanged. |

All three patches can be selected separately or together. The count labels and original click actions remain. Other profiles' follower and following numbers remain visible. Account ownership is determined from the app's own-profile state; there is no hard-coded username, no account setup, no additional permission, and no network code added by Stress Free X.

## Compatibility

- **NewX:** `12.53.0-prod.01` (`com.twitter.android`), Android API 32 or newer.
- **Morphe:** tested using Desktop 2.8.0 and Patcher 2.9.1.
- **Piko:** build tests use an APK already patched with Piko. Independent selection of patches in Morphe is supported; using multiple bundles is not guaranteed conflict-free. Full device testing and a fresh stock APK + Piko + Stress Free X combined build should be completed before public release.
- Other X versions have not been validated. Do not force compatibility.

## Install for testing

GitHub source URL: https://github.com/SirKimochi/StressFreeX

Once the matching release is published, add that URL as a remote source in Morphe Manager. This initial bundle is unsigned; use only the official repository.

1. Get the `.mpp` bundle from the maintainer.
2. In Morphe Manager, open Sources, tap +, choose Local, select the MPP.
3. In Expert mode select the matching **original unmodified** NewX APK/APKM. Enable the desired Piko patches and whichever Stress Free X patches you prefer.
4. Build using the same signing identity as your existing patched X installation. If an update fails, don't uninstall without making sure your data and login can be recovered.
5. Open X, test each enabled feature. To change your selections, repatch using the original APK/APKM.

Stress Free X does not change account data on X's servers. The counts remain publicly visible; modified clients are unofficial and no account-safety guarantee is made.

## Rebuilding locally

Use JDK 21, Python 3, Morphe Desktop 2.8.0 all-in-one JAR, extracted Gradle 9.9.4 lib directory, Android platform android.jar and Android build-tools lib/d8.jar. The tools are not redistributed here.

```bash
./build.sh /path/to/morphe-desktop-2.8.0-all.jar /path/to/gradle-9.9.4/lib /path/to/android.jar /path/to/d8.jar
```

Output: `build/StressFreeX-v1.0.2.mpp`. The build lists the three public patches for verification. See [development notes](docs/DEVELOPMENT.md) and [release checklist](docs/RELEASE.md).

## License

Proposed GPL-3.0 license (see LICENSE). Stress Free X is an independent project, not affiliated with or endorsed by X, Piko or Morphe. No modified X APK is distributed.
