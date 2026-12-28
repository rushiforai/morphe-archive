# Contributing

Open one pull request per fix against `main` in [this fork](https://github.com/lazargugleta/stremio-skip-intro). Check for an open pull request that covers the same problem first. Use generated fixtures in tests. Keep real stream URLs, pairing codes, server credentials and personal media out of commits and logs.

## Run the checks

Use Node.js 24, Python 3.10 or later and Bash. From the repository root run

```sh
node --test test/*.test.js
python3 -m unittest discover -s test -p 'test_*.py'
for script in docs/*.sh linux/*.sh macos/*.sh; do bash -n "$script" || exit 1; done
```

The [contribution workflow](.github/workflows/contributions.yml) runs these checks for every pull request. It tests the proposed merge with the base branch. A change to the Android patch starts the Gradle build and Android API check. A change to the desktop skip plugin, Linux helper or Linux installers starts the native builds and the Stremio Flatpak tests. Changes to the selection logic run both.

Wait for **verify**, resolve open review conversations and keep your branch up to date. A maintainer can then use **Rebase and merge**. GitHub removes the merged branch in this repository. Branches in other contributors' forks remain under their control.

## Test the install page

Run `python3 -m http.server 8000 --bind 127.0.0.1 --directory docs` and open [the local site](http://127.0.0.1:8000/). Test the demo, device tabs, copy buttons and Android link on a narrow screen. The site uses plain HTML, CSS and JavaScript.

Vercel serves the install page and the installer scripts from `docs/`. Each merge to `main` deploys `docs/` automatically. The Vercel project uses `docs` as its root directory. Use https://stremio-skip-intro.vercel.app in every installer link.

## Publish an Android release

1. Change `version` in `android/gradle.properties` in the patch pull request. Use three numbers separated by dots. Run the [local Android build](README.md#development) and check the resulting bundle in Morphe.
2. After merging, tag the tested revision `android-vX.Y.Z` and push the tag to this fork. The [release workflow](.github/workflows/android-release.yml) checks the version, builds the bundle and attaches the `.mpp`, `patches-bundle.json` and `patches-list.json` files to the release.
3. Download both JSON assets. Open a separate pull request to update those files at the repository root. Verify the URL, version and release asset before merging. Morphe reads `patches-bundle.json` on `main`, so the previous bundle stays available during review.
