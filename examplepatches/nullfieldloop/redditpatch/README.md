# redditpatch

Companion Morphe patch bundle for the official Reddit Android app (`com.reddit.frontpage` `2026.49.0`,
`2026.50.0` and `2026.51.0`, `minSdk 32`) that makes it look and work as close to **RIF is fun** as possible.

It's **built to stack cleanly alongside [`MorpheApp/morphe-patches`](https://github.com/MorpheApp/morphe-patches)**
in **Morphe Manager v2.11.0+** and the **`morphe-desktop` CLI** (v2.7.0+), and also works on its own.

## Patches

| Patch | Default | What it does |
|---|---|---|
| Add/restore r/all feed | On | A real r/all, opened from the Popular tab (see below). |
| Add/restore r/all in sidebar | On | Adds an r/all row to the top of Reddit's sidebar, for when Home has no feed tabs, and r/random and r/randnsfw rows under it. |
| Persistent anonymous browsing | On | Incognito stays on until you turn it off, including when opening posts. |
| Quick anonymous toggle | On | One-tap Incognito without Reddit's intro, confirmation or "You're incognito" screens. |
| Hide navigation clutter | On | Hides Games and Reddit Answers in the bottom bar and adds RIF-style Refresh and Incognito tabs. Refresh scrolls the current Home feed to the top and reloads it. |
| Hide UI clutter | On | Removes Games and Recently Visited from the drawer. |
| Compact feed density | On | Classic (compact) feed by default; Reddit's view switcher still works. |
| Disable video autoplay | On | Videos and GIFs don't autoplay. |
| Filter subreddits in Home and Popular | On | Hides the subreddits on your r/all filter list in Reddit's own feeds too. |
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
  (i.redd.it, preview.redd.it, imgur, giphy) shown inline instead of as links. Text written with an image,
  gallery, video or link post shows under its media, and "more replies" / "Continue this thread" load inside
  r/all (long-press to open them in Reddit).
- Media in comments and text posts: choose which sources show inline (images, GIFs, YouTube previews, Instagram
  cards) under **Show media in comments and text posts**.
- "Back to where you were" after refreshing, and a "Forward to r/all" bar after leaving it; both hide after
  you scroll a set distance.
- Subreddit filter: long-press a post to filter its subreddit, or edit the list in settings.
- Keyword filter: hides posts with chosen words in the title or text (whole words, ignoring case; `word*` for
  words starting with it, `/.../` for a regular expression). Long-press a post to add one, or edit the list in
  settings. With `MorpheApp/morphe-patches` applied, r/all also uses Morphe's Keyword, Subreddit and Flair
  filters (**Use Morphe's filters in r/all**).
- Video sound is off by default (**Video sound in r/all**). The speaker button in any video turns it on or off
  for every video, or only that video if **Speaker button applies to all videos** is off. Videos play with
  Reddit's separate audio track.
- NSFW and spoiler images and videos are covered until you tap them. **Show NSFW media uncovered** (off by
  default) shows NSFW media straight away. Spoilers stay covered, and Reddit still decides whether NSFW posts
  appear in r/all.
- Posts you've opened, including by tapping their image, GIF or video (**Mark read when opening media**), are
  dimmed (or hidden, if you choose), and a floating button jumps between top-level comments.
- Light, dark and pitch black themes (**r/all theme**). The default follows Reddit's theme. With
  `MorpheApp/morphe-patches` applied, r/all also uses the background, secondary and accent colors picked in Morphe's
  Theme settings (**Use Morphe's theme colors in r/all**).
- Optional: keep the Popular tab and add r/all as its own tab (experimental).
- An r/all row at the top of Reddit's left sidebar (**Add/restore r/all in sidebar**).
- **Go to**: long-press the r/all title, or pick **Go to subreddit…** in the ⋮ menu, to open a subreddit, several
  joined by `+` (`pics+aww`), a user (`u/name`) or a reddit.com link inside r/all. It remembers the last 10 places,
  except in Incognito. Each recent place has a × button, and **Clear all** empties the list.
- Subreddits you open in r/all join **Recently visited** in Reddit's sidebar, as they would in Reddit itself
  (**Add r/all visits to Recently visited**, on by default). Incognito records nothing.
- **Random**: Reddit removed r/random in 2024, so r/all picks a random public subreddit itself, from the Go to
  box, an **r/random** row under r/all in the sidebar (**r/random in the sidebar**), or r/random links. The
  source is **Random subreddit source**: RedditRand (a third-party list of all subreddits; the request carries
  only whether NSFW is wanted) or Reddit's own subreddit search. Random NSFW is off until **Allow Random NSFW**
  is on; then the Go to box shows it and the sidebar gets an **r/randnsfw** row. NSFW picks open in Reddit
  itself, and Back returns to r/all. Subreddits in your r/all
  filter are never picked.

### Settings

Everything can be switched at runtime under **Reddit Settings → Morphe → redditpatch** (when
`MorpheApp/morphe-patches` is applied), or from r/all's **⋮ → All redditpatch settings…**. Without the
Morphe bundle the same options open as a standalone screen.

With `MorpheApp/morphe-patches` applied, the page also has a **Home** section with Morphe's **Home feed tabs**
switch and the **Apply recommended Morphe settings** button (see below).

## Usage

### Morphe Manager

1. Keep the official **`MorpheApp/morphe-patches`** source enabled (`Clone app`, `Spoof signature`,
   `Hide ads`, `Sanitize sharing links`, `Disable home feed auto-refresh`, …).
2. Add **`https://github.com/nullfieldloop/redditpatch`** as an additional patch source in
   **Morphe Manager → Patch sources**.
3. Patch `com.reddit.frontpage` `2026.49.0`, `2026.50.0` or `2026.51.0` (`.apkm`). Manager recommends `2026.50.0`.
   redditpatch's patches are enabled by default.

#### Recommended setup with Morphe Patches

Both bundles change some of the same screens, so a few choices matter:

| Area | Recommendation |
| --- | --- |
| Side-by-side install | Turn on Morphe's **Clone app** to install next to the official Reddit app. Sign-in works with it. |
| App name | Use **one** of redditpatch's **Change app name** or Morphe's **Custom branding name for Reddit**. If both are on, redditpatch's name wins. |
| Home tabs | Reddit may show its newer Home without For You / Following tabs. On first launch, redditpatch turns on Morphe's **Home feed tabs** (Morphe settings → Feed → Home tabs) unless you have already set it. It is also a switch on the redditpatch page under **Home**. With **Disable modern home UI** on, Home has its tabs anyway and Home feed tabs has no effect. |
| Bottom bar | redditpatch's Refresh and Incognito buttons are Reddit's Answers and Games tabs, so Morphe's **Edit navigation bar** must keep them shown. If it hides them, or already shows five other tabs, they don't appear. |
| Sidebar | redditpatch's **Hide drawer clutter** hides Games on Reddit and Recently visited. Morphe's sidebar switches (Morphe settings → Navigation → Sidebar) can hide those and more, such as Reddit Pro. |

#### Apply recommended Morphe settings

The button on the redditpatch page (under **Home**) sets the following, even over your own changes, then offers to
restart Reddit:

- Morphe's **Home feed tabs**: on.
- redditpatch's **RIF bottom toolbar**: on.
- Morphe's **Edit navigation bar**: Home, Refresh, Incognito, Profile (Inbox, Communities, Create and Chat hidden).
- Morphe's **Keep bar visible while scrolling**, **Disable home feed auto-refresh** and **Disable refresh on back to
  exit**: on.
- Morphe's sidebar: **Reddit Pro**, **Games on Reddit** and **Resources** hidden, **Recently visited** shown.
  redditpatch's **Hide drawer clutter** is turned off, as it hides Recently visited along with Games.

Every one of these can be changed again afterwards in Morphe's or redditpatch's settings.

`scripts/check_stack.sh` patches Reddit with every default patch of both bundles and lists the Reddit methods both
change; see [Building & verifying](#building--verifying).

> Reddit published 2026.49.0 as two builds, 2649050 (APKMirror's "3arch, 6dpi" bundle) and 2649001 (arm64 only,
> the one **Help me find it** leads to). The patches work on both, but **2649050 is recommended**: on 2649001 the
> For You and Popular feeds don't load in Anonymous (Incognito) browsing, even with only Morphe's basic patches.
> Morphe Patches 2.6.0 lists 2026.49.0 and 2026.50.0 as experimental, so turn on experimental versions for that
> source.
>
> Morphe Patches 2.6.0 doesn't support 2026.51.0 yet, so redditpatch marks it experimental and Manager only offers it
> with experimental versions turned on for the redditpatch source. redditpatch's patches all apply there, but seven of Morphe's
> fail: Comment emoji reply, Copy text, Fix NSFW warnings and unintended reveals, Hide post buttons, Post quick
> buttons, Show flairs in home feed and Tablet grid feed. Turn those off to patch 2026.51.0, or use 2026.50.0 until
> Morphe Patches supports it.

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

`scripts/build_rif_stacked.sh` builds the stack used for on-device testing with the bundle for the version in
`gradle.properties`. By default (`PATCH_SET=manager`) it applies every default patch of both bundles plus Morphe's
Clone app, as Morphe Manager does; `PATCH_SET=curated` applies only the patches listed in the script.

## Building & verifying

```bash
./gradlew :patches:buildAndroid :patches:checkStringResources :patches:generatePatchesList :patches:test --no-daemon
./gradlew :extensions:reddit:test --no-daemon
```

CI runs the same checks on every pull request and fails if `patches-list.json` is out of date.

To check that redditpatch stacks on Morphe Patches (needs the `morphe-desktop` jar, the Morphe Patches `.mpp` and a
Reddit `.apkm`; see the variables at the top of the script):

```bash
scripts/check_stack.sh com.reddit.frontpage_2026.49.0-2649050.apkm [more .apkm ...]
```

It patches each `.apkm` with Morphe Patches' defaults, with redditpatch's defaults, and with both plus Clone app. It
fails if any patch fails, and lists the Reddit methods that both bundles change: those are where they can clash, so
check them on a device.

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

The random subreddit lookup is adapted from [rifpatch](https://github.com/nullfieldloop/rifpatch), which uses
code from Patcheddit. "This app uses code from Patcheddit. To learn more, visit https://reddit.com/r/patcheddit"
