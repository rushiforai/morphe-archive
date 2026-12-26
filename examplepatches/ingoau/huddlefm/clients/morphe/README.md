# HuddleFM for Slack on Android

Add HuddleFM controls to Slack on Android with [Morphe](https://morphe.software). Like [Taut](../taut/) and [Slick](../slick/), the patch uses the huddle’s [Chime data channel](../../docs/data-channel.md). No extra server setup required.

The patch targets Slack **26.11.30.0** and works with or without [Slick Android](https://github.com/3kh0/slick-morphe).

## What it does

The now playing card above the huddle buttons shows the song, artwork, progress and queue count. Play, pause or skip from the card.

Tap the rest of the card or open **⋮ → HuddleFM** to see all controls.

- Seek, adjust volume, go back, play, pause or skip. When idle, choose **Play something** or **Load a saved session**.
- Search or paste a link. Tap the sparkle for recommendations and recent songs. Pick a Jellyfin item when prompted.
- In **Up next**, shuffle or clear the queue. Each song’s menu lets you play it now, keep an autoplay pick, move it up, down, first or last, or remove it.
- In music mode, **Lyrics** follows the current line. Tap a line to jump to it.
- Choose **Take over** if there’s no host.
- **Settings** covers most **Session**, **Host** and **You** options. Link accounts or transfer host in Slack. **End session** lets you save before leaving.

Android’s quick settings and lock screen show the song, artwork and progress with playback and seek controls. Turn this off per device under **Settings → On this phone → Show in media controls**.

**Headphone buttons control the call.** Pressing play/pause hangs up the huddle, just as it does in unpatched Slack.

Use **Invite people** the first time. After that, **Start HuddleFM** invites the last bot heard in this workspace.

Tap a disabled control to see who can use it. If the bot declines a request, a message explains why.

The bot applies your HuddleFM session permissions and logs actions under your name as data channel events. It encrypts personal replies for you.

## Install

Install [Morphe Manager](https://morphe.software), then tap **Add to Morphe** under [Android](https://ingoau.github.io/huddlefm/#plugins). Approve HuddleFM as a Slack patch source. Morphe keeps it updated from this repository’s releases. Add [Slick Android](https://github.com/3kh0/slick-morphe) the same way if you want it. Patch Slack 26.11.30.0 with **HuddleFM** selected.

## Build

You need JDK 21 or newer. The build fetches Morphe, Kotlin, R8 and the Android platform at the same pinned, checksummed versions as Slick Android's, into `work/`:

```sh
export JAVA_HOME=/path/to/jdk
bash build.sh   # writes dist/huddlefm-android-0.0.0-dev.mpp and dist/patches-list.json
```

The **Client plugins** workflow also builds it for every branch and pull request that changes it, as the `huddlefm-morphe-patch` artifact. In Morphe Manager, a built `.mpp` can be added as a local patch source. With Morphe's desktop CLI, from the split APKs of Slack 26.11.30.0 (as an `.apkm`, a zip of `base.apk` and its config splits), give it both bundles, or only HuddleFM's, with absolute paths:

```sh
java -jar morphe.jar patch \
  -p /path/to/slick-android.mpp \
  -p /path/to/huddlefm-android.mpp \
  -o /path/to/slack-patched.apk /path/to/slack-26.11.30.0.apkm
```

## Release

Pushing a `morphe-v1.2.3` tag runs the **Morphe release** workflow: it builds that version, attaches `huddlefm-android-1.2.3.mpp` to a GitHub release, and commits `patches-bundle.json` and `patches-list.json` to the root of `main`, which is where Morphe Manager looks for updates. A pre-release tag, like `morphe-v1.3.0-beta.1`, is released without them, so Morphe Manager doesn't offer it.

The patch targets the Slack release Slick Android does, so the two can be applied together. The **Morphe target** workflow checks Slick Android's target every day, and opens an issue when it has moved to another Slack release.

## Debugging

Join a huddle with HuddleFM. It logs to logcat with the tag `HuddleFM` (`adb logcat -s HuddleFM`).

## How it's put together

`patches/HuddleFM.kt` is the patch: a handful of small hooks into Slack, each calling a static method of the extension. `extension/` is the extension, in Java, compiled to `huddlefm-extension.dex`, which the patch adds to the app. `stubs/` are the few Slack classes the extension compiles against; the app has the real ones, so they aren't in the dex.

- `Client.java` and `Seal.java` port `../core/protocol.ts` and `../core/seal.ts`: the session's state, chunks, requests and their results, pings, and opening what the bot seals with ECDH on P-256 and AES-GCM.
- `Channel.java` reaches the data channel. Slack's huddle session, `ChimeMeetingSessionImpl`, listens on its own topic once the huddle's audio has started; the patch hooks that observer's constructor, and the extension adds its own observer on the `huddlefm` topic to the same Chime facade, and sends with its `realtimeSendDataMessage`. The user is the one in the session's Chime external user id.
- `Card.java` is the now playing card, put in the huddle with Compose's `AndroidView`.
- `Media.java` is the media session behind Android's media controls.
- `Menu.java` is the More Options row, and `Panel.java` the controls, drawn with Android's views, Slack's Lato and its icons.
- `Invite.java` invites HuddleFM through Slack's own invitees manager.

### Slack's pieces it relies on

These are Slack's internals, so any Slack release can change them, and the patch checks each before it changes anything:

- `SlackApp.onCreate`, to start
- `ChimeMeetingSessionImpl$addMonitoringForDataMessages$observer$1`'s constructor, and the session's `chimeAudioVideo` and `chimeHostExternalUserId`; `ChimeMeetingSessionImpl.leaveCall`, for leaving
- `HuddleGalleryUiKt.HeaderBannerGrid`, the huddle's column, where the card goes between the tiles' box and `HuddleBottomBarScreen`
- `HuddleSettingsDataUseCaseImpl.getMoreOptionsSection`, where the row is added after the `id_jukebox_options` row it's made like, and `HuddleSettingsPresenter`'s click handler, which the row's clicks stop at
- `HuddleState$Active`, for the huddle's channel and workspace, and `HuddleInviteesManagerImpl.inviteUserToHuddle`, for **Start HuddleFM**

### What it doesn't do

- Settings that pick a person, like **Transfer host**, show who's set but are changed in Slack, as the patch can't name people.
- **Accounts and more** (scrobbling, Jellyfin linking) stay in HuddleFM's Settings in Slack.
