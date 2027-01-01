<div align="center">

<img src=".github/assets/logo.svg" width="96" alt="">

# TrueQueue

**A real personal queue for YouTube Music, and a swipe to fill it.**

Patches for use with [Morphe](https://morphe.software), along with the official Morphe patches.

<a href="https://morphe.software/add-source?github=JibrilFr/truequeue&name=TrueQueue">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

[How to install](#how-to-install) · [What it does](#what-it-does) · [Questions](#questions) · [Privacy](#privacy)

<img src=".github/assets/demo.svg" width="840" alt="A song of a playlist is swiped to the right and joins the end of the personal queue, before the rest of the playlist.">

</div>

In YouTube Music, *Add to queue* puts a song at the very end, after the whole playlist. TrueQueue plays the songs you add
**right after the current one, in the order you added them**, then goes back to your playlist.

## What it does

### Personal queue

- **Your songs come first**, and you see which ones they are: *In your queue* at the top, *Next from* your playlist below.
- **They stay** when you start another playlist, turn on shuffle, or close the app.
- **Drag songs** inside your queue, into it, or out of it.
- **Clear it** with one tap. *Undo* brings it back.
- **An old queue does not follow you.** After 2 hours without music, playing something else clears it. Going on with the
  same music keeps it, even days later.

### Swipe to queue

- **Swipe a song to the right** to add it: in playlists, albums, search, artist pages, liked songs, the home page and more.

### Playlist search

- **A search button** at the top of playlists, instead of searching for it in the menu. It takes the place of *Share* or of
  the comments, which go in the menu.
- **Going back closes the keyboard first**, and not the search you were typing. The keyboard also stays when you swipe a
  result to the queue, and closes when you scroll.

TrueQueue only changes the queue and the search in playlists. It does not remove ads and does not unlock anything: that is
not its purpose.

## How to install

You need an Android phone with [Morphe Manager](https://morphe.software) 2.13.0 or newer. It already has the official
patches, and TrueQueue is added next to them: **you keep both.**

### 1. Turn on Expert mode

In Morphe, open **Settings**, turn on **Expert mode** in the **Patching** section, and confirm with **Enable**.

Do not skip this step. Without Expert mode, Morphe uses only one source of patches per app.

### 2. Add TrueQueue

On your phone, tap this button. Morphe opens and asks to add this source: tap **Add**.

<a href="https://morphe.software/add-source?github=JibrilFr/truequeue&name=TrueQueue">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Or by hand: open **Sources**, tap **+**, paste `https://github.com/JibrilFr/truequeue`, and tap **Add**.

### 3. Choose the patches

1. On the home screen of Morphe, tap **YouTube Music**, and pick version **9.35.54**, marked *Recommended*.
2. Morphe needs the original app, not patched. Tap **Use saved copy** if it is offered, or **Yes, help me find it** to
   download it.
3. The list of patches has **one tab per source**. Leave the official patches as they are, then open the TrueQueue tab and
   check that its patches are on.

### 4. Patch and install

1. Tap **Patch**. Morphe warns you that **multiple patch sources are selected**. This is expected: TrueQueue is made to
   work with the official patches. Tap **Proceed anyway**.
2. Tap **Install**. If your YouTube Music was already patched by Morphe on this phone, it is updated and keeps its data.

> [!WARNING]
> If Morphe says **Uninstall required**, your current app was signed by something else. Uninstalling it erases its data,
> including your downloads.

### 5. Try it

Swipe a few songs to the right, then open the queue: they are under *In your queue*.

**To update later,** patch YouTube Music again when Morphe shows that new patches are available.

## Settings

In YouTube Music, open **your profile picture > Settings > Morphe > TrueQueue**.

| Setting | What it does | Default |
|---|---|---|
| Personal queue | Turns the personal queue on or off | On |
| Clear an old queue | How long without music before other music clears your queue: 30 minutes, 1, 2 or 12 hours, or never | 2 hours |
| Swipe to queue | Turns the gesture on or off | On |
| Search button in playlists | Turns the button on or off | On |
| Keep the keyboard while searching | Turns this on or off | On |

With a feature off, YouTube Music behaves as if its patch was not there.

## Patches

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/JibrilFr/truequeue/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**YouTube Music**](PATCHES.md#youtube-music-comgoogleandroidappsyoutubemusic) | 4 | `9.35.54` | [`com.google.android.apps.youtube.music`](https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.music) |
<!-- PATCHES_END -->

## Questions

<details>
<summary><b>Does it work with the official Morphe patches?</b></summary>

Yes. It is made for that, and tested with all the default patches of Morphe Patches 2.8.0. You can also turn some of them
off.
</details>

<details>
<summary><b>Why only version 9.35.54 of YouTube Music?</b></summary>

An update of the app can break the patches, so only the versions that were tried are declared.
</details>

<details>
<summary><b>What happens when I cast to a speaker or a television?</b></summary>

The queue works as without TrueQueue while the music plays there, since the other device has its own queue. The songs that
play there leave your queue.
</details>

<details>
<summary><b>Can I add the songs that autoplay suggests?</b></summary>

Yes. Hold the song and choose <i>Add to queue</i>. It cannot be dragged there.
</details>

<details>
<summary><b>I use several devices. Which queue opens?</b></summary>

If you have songs in your queue, the app reopens the queue of this device, and not a more recent one from another device.
</details>

<details>
<summary><b>What does not work?</b></summary>

- In a shelf of songs that scrolls sideways, the swipe works on the first page only. On the next ones, it goes back.
- The titles of the two parts of the queue are not read aloud by TalkBack.
- Casting, downloaded songs and files of the device are supported in the code, but were not tried yet. Reports are welcome.
</details>

Something is wrong? [Open an issue](https://github.com/JibrilFr/truequeue/issues/new/choose) with what you did just before,
your version of YouTube Music and your phone.

## Privacy

No telemetry, no server, no new permission, and no access to your account. Only the ids of the songs in your queue, the last
time music played and your settings are saved, on your device. See [what the patches change](docs/what-the-patches-change.md)
in detail.

## Contributing

You need JDK 21 or newer and the Android SDK. This command builds the patches in `patches/build/libs/`:

```sh
./gradlew :patches:buildAndroid
```

See [CONTRIBUTING.md](CONTRIBUTING.md) for the rules of the project, and [SECURITY.md](SECURITY.md) to report a security
problem in private.

## License

[GNU General Public License v3.0](LICENSE), with the additional terms in [NOTICE](NOTICE). This project started from the
[Morphe patches template](https://github.com/MorpheApp/morphe-patches-template), and some fingerprints are based on the
[Morphe patches](https://github.com/MorpheApp/morphe-patches), as noted in their files.

TrueQueue is an independent project. It is not made or endorsed by Morphe, Google, YouTube or Spotify. YouTube Music is a
trademark of Google LLC.
