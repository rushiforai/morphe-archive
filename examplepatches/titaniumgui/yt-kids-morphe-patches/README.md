# titaniumgui patches: YouTube Kids channel allow-list

Morphe patches for **YouTube Kids** (phone and tablet) that turn it into a channel allow-list:
only channels a parent has approved are shown and playable. Everything else is hidden.

These are independent community patches for use with [Morphe](https://morphe.software).
They are not made or endorsed by the Morphe project or by Google.

### How to use these patches

Click the button below, or manually add this repo URL to Morphe Manager:
https://github.com/titaniumgui/yt-kids-morphe-patches

<a href="https://morphe.software/add-source?github=titaniumgui/yt-kids-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## What it does

- **Allow-list filtering:** home, search and the "up next" row only show videos and channels you allowed.
  With an empty list, nothing is shown.
- **Recommendations from your channels:** Home and the "up next" row are filled with videos from the
  allowed channels, taking turns between them, not only with what YouTube happens to suggest.
- **Autoplay:** turn it on in the player's three-dot menu. It continues with allowed videos: when
  YouTube suggests a next video from another channel, an allowed one is played instead.
- **Playback blocking:** every video's channel is checked before it plays, including videos opened
  from a link. Videos from channels that aren't allowed won't play.
- **"Allow this channel" / "Remove channel" button** on the watch screen (next to Subscribe) and on
  channel pages. It is protected by the app's own parental gate (math question or your custom passcode).
- **"Allowed channels" in parent Settings:** review and remove channels, and turn on **parent mode**,
  which pauses filtering for 15 minutes so you can browse and find channels to allow.
- **Empty screens explain themselves:** a list with nothing allowed shows "Ask a parent to add
  channels", and the app stops loading further pages.
- **Backup and sync:** under Allowed channels, **Backup** exports the list to a file and imports it
  on another device (add to the list, or replace it).
- **No Sign in tab:** sign-in doesn't work in a patched app, so its button is hidden.
- **Installs next to the official app:** it uses its own package ID (`app.titaniumgui.android.apps.youtube.kids`, changeable in the patch options), so it doesn't
  conflict with YouTube Kids from the Play Store and is never replaced by its updates.

Each device keeps its own allow-list; copy it between devices with Backup.

### Tips

- Set a custom passcode in YouTube Kids' parent settings. Older children can solve the math question.
- Use the app signed out. Google sign-in is not supported in the patched app.

### Known limitations

- Only the "All" tab on Home gets videos added; it shows up to 60 of them.
- A newly allowed channel shows up on Home the next time Home reloads.
- Playlists are hidden, even from allowed channels, because they carry no channel ID.
- The patches target one specific YouTube Kids version, listed below.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/titaniumgui/yt-kids-morphe-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**YT Kids**](PATCHES.md#yt-kids-comgoogleandroidappsyoutubekids) | 2 | `11.46.543` | [`com.google.android.apps.youtube.kids`](https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.kids) |
<!-- PATCHES_END -->

## 🛠️ Building locally

- Add a GitHub token with `read:packages` to `~/.gradle/gradle.properties` as `gpr.user` / `gpr.key`
  (see the [Morphe patcher setup](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_1_setup.md)).
- Run `./gradlew buildAndroid`.
- The built patches file is `patches/build/libs/patches-*.mpp`. Apply it with
  [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

titaniumgui patches are licensed under the [GNU General Public License v3.0](LICENSE).
Built from the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).
