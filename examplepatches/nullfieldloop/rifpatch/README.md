<img src="assets/icon.svg" width="64" height="64" alt="rifpatch icon">

# rifpatch

Morphe patch bundle dedicated to **RIF is fun 5.6.22** (`com.andrewshu.android.reddit`). The paid Golden Platinum app (`com.andrewshu.android.redditdonation`) isn't supported.

[![CI](https://github.com/nullfieldloop/rifpatch/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/nullfieldloop/rifpatch/actions/workflows/ci.yml)
[![Latest release](https://img.shields.io/github/v/release/nullfieldloop/rifpatch?sort=semver)](https://github.com/nullfieldloop/rifpatch/releases/latest)
[![License: GPL v3](https://img.shields.io/badge/license-GPLv3-blue.svg)](LICENSE)

**Latest release:** [`v1.0.1`](https://github.com/nullfieldloop/rifpatch/releases/tag/v1.0.1) (`patches-1.0.1.mpp`, 22 patches)

## Supported Target

| Component | Version |
| --- | --- |
| **RIF is fun (free)** | `5.6.22` (`versionCode 4622`) |
| **Morphe Manager** | `v2.10.2`+ |
| **Morphe CLI (`morphe-desktop`)** | `v2.6.4-dev.1`+ (JDK 21) |

## Included Patches

### Core & Login
- **Reddit API fixes** *(default: on)* — Restores Reddit API access, OAuth login (defaults to RedReader 1.27 credentials; overridable at patch time or in Morphe Settings), WebView login fix, guest listings, gallery image recovery, "load more comments", `/s/` share links, and `r/all` JSON feeds.
- **RIF Morphe settings** *(default: on)* — Adds a searchable Morphe settings menu inside RIF for configurable patches, OAuth overrides, and crash/exception log viewers. Non-toggleable patches run silently in the background without cluttering Settings.
- **Log exceptions** *(default: on)* — Captures reported errors and fatal crashes, viewable in Morphe Settings.
- **Explain Reddit blocks** *(default: on, silent)* — Explains recognized signed-in feed blocks without altering requests or other API errors.

### Ads, Media & Links
- **Block ads** *(default: on)* — Prevents native ad slots and feed, banner, and image-album ad loading.
- **Fake reddit premium** *(default: on)* — Unlocks pro features without ads.
- **Inline media** *(default: on)* — Renders images, albums, animated GIFs, and videos inline in comments and text posts (`preview.redd.it`, `i.redd.it`, `v.redd.it`, Giphy, Imgur, Redgifs, Tenor) with tap-to-toggle auto-hiding video controls. Defaults to **autoplay off** and **bare media URLs hidden** (both toggleable in Morphe Settings → Media).
- **Fix Redgifs API** *(default: on)* — Restores native Redgifs playback and handles unavailable videos cleanly.
- **Use public imgur API** *(default: on)* — Fixes Imgur album/gallery loading, thumbnails, and titled links.
- **Fix comment video links** *(default: on)* — Restores native playback of `v.redd.it` videos embedded in comments.
- **Fix embedded YouTube playback** *(default: on)* — Updates the in-app YouTube player (`android-youtube-player`) without changing external link settings.
- **Fix escaped URLs** *(default: on)* — Repairs URLs broken by backslash-escaped punctuation in posts and comments.
- **Fix broken markdown links** *(default: on)* — Repairs malformed `r/` and `u/` links while preserving code blocks and ordinary links.

### Navigation, Posting & UX
- **Anonymous browsing** *(default: on, toggle off by default)* — Adds an **Anonymous browsing** toggle in the 3-dots menu and Morphe Settings that browses using a userless Reddit OAuth session (no account, cookies, write actions, or local visited-subreddit/history saves), plus a **Search subreddits** option directly under **Search posts** with a persisted **include NSFW results** toggle and a full-screen RIF-styled results page (**RELEVANCE** / **SUBSCRIBERS**).
- **Fix random subreddit** *(default: on)* — Restores `r/random` and `r/randnsfw` via RedditRand (`nsfw=1` / `nsfw=0`) or Reddit search.
- **Post to profile** *(default: on, silent)* — Adds account-aware profile destinations to Submit and the own-profile menu.
- **Prefer high refresh rate** *(default: on)* — Requests a high display refresh rate on adaptive-refresh devices.
- **Fix history import** *(default: on, silent)* — Merges missing visits from backups without overwriting existing browsing history.
- **Universal content filtering** *(default: on, filters off by default)* — Configurable local filters for posts and comment branches (keywords, regex, flair, domain, community, karma, comment count, post types, collapse vs hide).

### Optional / Expert Mode Patches (Off by Default)
- **Change app name** *(default: off)* — Customizes the launcher and Android settings app label (`RIF Patched`, `Keep original (rif is fun)`, or custom) and optionally renames the package (`com.andrewshu.android.reddit.patched`) for side-by-side installation alongside stock RIF.
- **Permanently disable NSFW** *(default: off)* — Adds an irreversible NSFW lock checkbox in Morphe Settings (never activates automatically).
- **Spoof client** *(default: off)* — Restores legacy pre-2.3.0 OAuth options so they can be saved into API settings on first launch before deselecting this patch.

## How to Patch

### With Morphe Manager (Android)
1. Install **Morphe Manager `v2.10.2`** on your Android device.
2. Download the stock **RIF is fun `5.6.22`** APK (`com.andrewshu.android.reddit`).
3. Download `patches-<version>.mpp` from [GitHub Releases](https://github.com/nullfieldloop/rifpatch/releases) (or use a local build) and load it in Morphe Manager.
4. Select the patches you want (enable **Change app name** if you want `"RIF Patched"`), patch, and install.

### With Morphe CLI (`morphe-desktop`)
```bash
# Default patches
java21 -jar morphe-desktop-*-all.jar patch \
  --patches=patches/build/libs/patches-*.mpp \
  -o rif-patched.apk \
  rif-free-5.6.22.apk

# Include optional Change app name preset
java21 -jar morphe-desktop-*-all.jar patch \
  --patches=patches/build/libs/patches-*.mpp \
  -e "Change app name" -Oapp-name="RIF Patched" \
  -o rif-patched-custom-name.apk \
  rif-free-5.6.22.apk
```

## Building & Testing Locally

### Prerequisites
- **JDK 17** (`JAVA_HOME`) for Gradle / Android builds
- **JDK 21** for running `morphe-desktop` CLI
- **Android SDK** (`ANDROID_HOME`) with `platforms;android-36`, `build-tools;36.1.0`, `platform-tools`
- GitHub Packages credentials (`GITHUB_ACTOR` and `GITHUB_TOKEN` with `read:packages`) to resolve `app.morphe` artifacts

### Commands
```bash
export GITHUB_ACTOR="<your-github-username>"
export GITHUB_TOKEN="$(gh auth token)"

# Build .mpp patch bundle, validate string XML resources, and regenerate patches-list.json
./gradlew :patches:buildAndroid :patches:checkStringResources :patches:generatePatchesList --no-daemon

# Run bytecode verification tests against stock RIF 5.6.22 APK
RIF_FREE_APK=test/apks/rif-free-5.6.22.apk ./gradlew :patches:test --no-daemon
```

## Releases & Updates

- Releases are published on [GitHub Releases](https://github.com/nullfieldloop/rifpatch/releases) by `.github/workflows/release.yml` when a `v*` tag is pushed, and the same workflow uploads the files to GitLab's package registry and triggers a GitLab pipeline that creates a matching [GitLab Release](https://gitlab.com/nullfieldloop/rifpatch/-/releases). GitLab access uses project-scoped credentials only (an SSH deploy key for the mirror, a package-registry deploy token and a pipeline trigger token). The tag must match `version` in `gradle.properties`.
- **Morphe settings → About** checks GitHub Releases for a newer bundle. Pre-release builds also see newer pre-releases; stable builds see only stable releases.
- `patches-list.json` is regenerated by `:patches:generatePatchesList` and its `version` must match the release tag.

## Changelog

- **v1.0.1:** Targets only the free RIF is fun app; Golden Platinum support was dropped. The About screen's update check now reads GitHub Releases (it always failed before). The Credits contributors list loads from GitHub. Bundle and About links point to the primary GitHub repository. The release workflow checks that the tag matches the project version.
- **v1.0.0:** First stable release for RIF is fun 5.6.22.

## Contributing & Security

- `main` is protected. Changes go through a pull request, and `check-components` and `build-and-verify` must pass with the branch up to date. Force-pushes and deleting `main` are blocked, and `v*` release tags can't be moved or deleted.
- Run the verification command from [AGENTS.md](AGENTS.md) before opening a pull request.
- Report vulnerabilities privately as described in [SECURITY.md](SECURITY.md), not in a public issue.

## Repositories & Issues

- **Primary Repository (GitHub):** https://github.com/nullfieldloop/rifpatch
- **Mirror (GitLab):** https://gitlab.com/nullfieldloop/rifpatch *(read-only; `main` and tags are mirrored from GitHub by `.github/workflows/mirror-to-gitlab.yml`)*

Please raise all bug reports, feature requests, and pull requests on **GitHub only**: https://github.com/nullfieldloop/rifpatch/issues

## License & Attribution

Licensed under the **GNU General Public License v3.0** (see [LICENSE](LICENSE) and [NOTICE](NOTICE)).

This project uses code from Patcheddit. To learn more, visit https://reddit.com/r/patcheddit
