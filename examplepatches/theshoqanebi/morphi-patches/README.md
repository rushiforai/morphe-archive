# morphi-patches

Patches for use with Morphe. Use them only on apps you own or may modify.

| Patch | Apps | Default |
| --- | --- | --- |
| **Data Explorer agent** | Any app | Off; select it yourself |

## Data Explorer agent

Lets Data Explorer on the same phone show, edit, back up and restore the private
files of the patched app, also while that app is closed. Data
Explorer can also show them in ZArchiver. The patch adds components to
the manifest and one small package of classes. The app's own code is not changed,
so it does not matter what the app was built with.

| Option | Default | Meaning |
| --- | --- | --- |
| `allowChanges` | `true` | Supports changing files and stopping the app. Data Explorer and ZArchiver still start read-only for each app. |
| `explorerCertificate` | The author's build | SHA-256 of the certificate that signed your Data Explorer. Only that build can open files while the app is closed, and show them in ZArchiver. Empty: connect only while the app is open, without ZArchiver. |

To find the certificate, copy the SHA-256 digest that this prints:

```powershell
apksigner verify --print-certs app-release.apk
```

### Limits

- Needs Android 10 or later to connect.
- A patched app has a new signature. The original must be removed first, **which
  deletes its data**, and sign-in, maps or push services can stop working.
- Signature, integrity, licence and anti-cheat checks are not bypassed.
- Apps patched before the patch supported ZArchiver must be patched again for it.
- Patch the original APK. An APK that already contains the agent is refused.
- APKs without any resources cannot be patched, because Morphe cannot rebuild them.

## Build locally

```powershell
./gradlew :patches:buildAndroid
```

The generated patch bundle is written to `patches/build/libs/`. The agent is in
`extensions/extension`, the patch in `patches/src/main/kotlin`.

Try it with Morphe's desktop tool:

```powershell
java -jar morphe-desktop.jar patch -p patches/build/libs/patches-<version>.mpp -e "Data Explorer agent" app.apk
```

If signing fails with `JCE cannot authenticate the provider BC`, use an OpenJDK
build such as the one in Android Studio instead of Oracle Java.

## Versions and releases

Do not change the version by hand. Every push to `main` is built on GitHub, which
then picks the next version from the commit messages since the last release:

| Commits | Next version |
| --- | --- |
| `fix`, `perf`, `refactor`, `build`, `revert` | 1.0.0 → 1.0.1 |
| `feat` | 1.0.0 → 1.1.0 |
| any type with `!` or `BREAKING CHANGE` | 1.0.0 → 2.0.0 |
| only `docs`, `test`, `ci`, `style`, `chore` | No release, the patches are the same |

The first release is 1.0.0. A release creates the tag and the GitHub release with
`patches-<version>.mpp`, and commits the new version, `CHANGELOG.md`,
`patches-list.json` and `patches-bundle.json` to `main`. Morphe reads the last one
to find updates.

Because of those commits, get them before you push again:

```powershell
git pull --rebase
git push
```

Never force-push `main`, and never delete or move a release tag. Pushes to other
branches and pull requests are only built.
