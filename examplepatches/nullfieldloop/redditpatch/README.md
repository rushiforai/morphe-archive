# redditpatch

Companion Morphe patch bundle for the official Reddit Android app (`com.reddit.frontpage` `2026.49.0`,
`versionCode 2649050`, `minSdk 32`) that makes it look and work as close to **RIF is fun** as possible.

It's **built to stack cleanly alongside [`MorpheApp/morphe-patches`](https://github.com/MorpheApp/morphe-patches)**
in **Morphe Manager v2.10.2+** and the **`morphe-desktop` CLI**, and also works on its own.

## Patches

| Patch | Default | What it does |
|---|---|---|
| Restore r/all feed | On | A real r/all, opened from the Popular tab (see below). |
| Persistent anonymous browsing | On | Incognito stays on until you turn it off, including when opening posts. |
| Quick anonymous toggle | On | One-tap Incognito without Reddit's confirmation screens. |
| Hide navigation clutter | On | Hides Games and Reddit Answers in the bottom bar and adds RIF-style Refresh and Incognito tabs. |
| Hide UI clutter | On | Removes Games and Recently Visited from the drawer. |
| Compact feed density | On | Classic (compact) feed by default; Reddit's view switcher still works. |
| Disable video autoplay | On | Videos and GIFs don't autoplay. |
| Morphe settings | On | A **redditpatch** page with every toggle and a crash log viewer. |
| Log exceptions | On | Records crashes/exceptions for the log viewer. |
| Change app name | Off | Rename and change the package to install side by side (`app-name`, `package-name`). |
| Hide ads | Off | Hides promoted posts and comment ads (use when not stacking with `MorpheApp/morphe-patches`). |
| Disable ad telemetry | Off | Disables ad analytics and tracking pixels. |
| Disable auto-refresh and back-to-exit refresh | Off | Stops automatic feed refreshes (Morphe has its own version). |
| Sanitize share links | Off | Strips tracking from shared links (Morphe has its own version). |

### r/all

- RIF-style feed with sort/time, card or compact view, infinite scroll and refresh.
- Sign-in per Reddit account using the same installed-app OAuth flow as rifpatch (RedReader defaults,
  overridable with the `rall-client-id`, `rall-redirect-uri` and `rall-user-agent` options). Incognito and
  logged-out browsing load r/all anonymously.
- Inside r/all: posts with threaded comments, **voting**, **commenting and replies**, subreddits and **user
  profiles**, a swipeable gallery and zoomable image viewer, a Reddit-style video player, and images/GIFs
  (i.redd.it, preview.redd.it, imgur, giphy) shown inline instead of as links.
- "Back to where you were" after refreshing, and a "Forward to r/all" bar after leaving it; both hide after
  you scroll a set distance.
- Optional: keep the Popular tab and add r/all as its own tab (experimental).

### Settings

Everything can be switched at runtime under **Reddit Settings → Morphe → redditpatch** (when
`MorpheApp/morphe-patches` is applied), or from r/all's **⋮ → All redditpatch settings…**. Without the
Morphe bundle the same options open as a standalone screen.

## Usage

### Morphe Manager

1. Keep the official **`MorpheApp/morphe-patches`** source enabled (`Clone app`, `Spoof signature`,
   `Hide ads`, `Sanitize sharing links`, `Disable home feed auto-refresh`, …).
2. Add **`https://github.com/nullfieldloop/redditpatch`** as an additional patch source in
   **Morphe Manager → Patch sources**.
3. Patch `com.reddit.frontpage` `2026.49.0` **build 2649050** (`.apkm`). redditpatch's patches are enabled by default
   and don't overlap with `MorpheApp/morphe-patches`.

> **Use build 2649050.** Reddit published 2026.49.0 as more than one build, and they aren't interchangeable. Get the
> APKMirror variant labelled **"3arch, 6dpi"** (version code 2649050), and pick it with **No, I already have it**.
> Morphe's **Help me find it** currently leads to build 2649001 (arm64 only), which Morphe Manager will reject for
> redditpatch. Morphe Patches lists 2026.49.0 as experimental, so turn on experimental versions for that source.

### `morphe-desktop` CLI

Use `patches-<version>.mpp` from the [latest release](https://github.com/nullfieldloop/redditpatch/releases/latest),
or your own build in `patches/build/libs/`. Stacked with the official Morphe patches:

```bash
java -jar morphe-desktop.jar patch \
  --patches=https://github.com/MorpheApp/morphe-patches \
  --patches=patches-<version>.mpp \
  -o reddit-patched.apk \
  com.reddit.frontpage_2026.49.0.apkm
```

On its own:

```bash
java -jar morphe-desktop.jar patch \
  --patches=patches-<version>.mpp \
  -o reddit-patched.apk \
  com.reddit.frontpage_2026.49.0.apkm
```

`scripts/build_rif_stacked.sh` builds the full RIF-style stack used for testing, using the bundle for the version in
`gradle.properties`.

## Building & verifying

```bash
./gradlew :patches:buildAndroid :patches:checkStringResources :patches:generatePatchesList :patches:test --no-daemon
./gradlew :extensions:reddit:test --no-daemon
```

CI runs the same checks on every pull request and fails if `patches-list.json` is out of date.

## Releases

Pushing a `v*` tag that matches `version` in `gradle.properties`, `patches-list.json` and
`patches-bundle.json` builds the bundle and publishes a GitHub release with the `.mpp`
(tags containing `-` are marked as pre-releases).

## Repository

- `main` is protected: changes land through pull requests with passing CI.
- Mirrored to GitLab: `gitlab.com/nullfieldloop/redditpatch`.
- Security reports: see [SECURITY.md](SECURITY.md).

## License

GNU General Public License v3.0 — see [LICENSE](LICENSE).
