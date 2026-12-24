# Rumble

## Android TV boxes

The [Rumble 3.26.0 universal bundle](https://www.apkmirror.com/apk/rumble-inc/rumble/rumble-stream-watch-videos-3-26-0-release/)
includes `armeabi-v7a` libraries for 32-bit ARM devices running Android 8 or newer. The Google Play
bundle tested for 3.25.0 contained only `arm64-v8a`. Patching preserves the libraries in the input file.
Playback and remote navigation on Android TV boxes remain untested.

## Playback and Premium

**Block ads** blocks video and feed ads and filters boosted videos, including when signed out.
**Local Premium features** removes ads and Premium offers after the app refreshes your signed-in profile.
Rumble still checks your subscription for Premium-only videos, streams and downloads.

**Remote control** lets you pause with OK, Enter or Space, skip with the arrow keys and leave with Back.
While one of Rumble's menus is open over the video (the player's menu, a video's More), those keys work the
menu's focused switch or slider as in the unpatched app, and the media keys still control the video.
On a display that stays in landscape, such as a TV box, Back closes the video to the mini player: Rumble only
asks for portrait there, which never comes. The first Back waits a second and a half to see whether the display turns.
A keyboard's Escape is Back too, and a text field that the video covers (search, after opening a result) doesn't
keep the keys of a remote that calls itself a keyboard.
**Video info while paused** shows after a pause with the remote's keys or a mouse pointer, and after any pause on a
device without a touchscreen. It steps aside while such a menu or Rumble's own controls are up. Rumble's controls
stay up while a video is paused, so after a pause with a mouse the bar comes when a click hides them.

**Default playback speed** and **Remember playback speed** apply to the video page. Feed previews and Shorts, where no
speed can be picked, play at 1x.

**Hold for 2x speed** uses the player setting behind the hold in Rumble's own Shorts player. It isn't stored as your
picked speed. It covers recordings on the video page, not live streams (also when you have gone back in one) or ads.

**Force landscape** presses the player's full screen button when a video is tapped or the mini player opens, so Back and
turning the phone leave full screen as usual. After that the page keeps the orientation you gave it, also when autoplay
goes on to the next video.

**Black video bars** changes the color only where Rumble lays out a video. The same dark blue is part of its palette, so
buttons and badges keep it.

**Show video stats** shows a latency line only while a stream is live. A recorded stream keeps the times it was
sent at, so the player reports an offset for it too, which is not a latency. While Rumble's controls are up the
panel moves beside the Collapse arrow in the corner, and it goes when the video is too narrow for both. The mini
player doesn't show it.

While Rumble casts to a TV (Roku, Fire TV or Google Cast), it pauses the player on the phone and draws its cast controls in
its place. Show video stats, Video info while paused, Hold for 2x speed and Remote control belong to the phone's player: they
do nothing until casting ends, and nor does the default speed on the TV. The **Sleep timer** follows the TV: it counts
from when the TV starts or resumes and pauses the TV when the time is up. It keeps the phone's processor awake until
then, since nothing plays on the phone itself. This was tried with a pretend Roku; no real TV has been tested.

**Hide streams** takes a channel's name as Rumble shows it, not the one in its address, which the lists don't contain.
A channel's own page, playlists and purchases show everything. When every video of a loaded page is hidden, Rumble takes
that for the end of the list; a search that finds only hidden videos has no results.

**My Feed list view** draws My Feed's videos the way a channel's videos look with the list picked: a small thumbnail with
the title beside it. Rumble has list and grid buttons on channels, your videos, downloads and other video lists, but not
on My Feed, where one card can fill the screen of a TV box. The switch needs a restart. As in Rumble's own lists, no
previews play and the channel's picture is left out. My Feed needs an account, so the patched feed itself hasn't been seen; the
same call was looked at with Home's videos.

**Hide related videos** empties the list and leaves out the card Rumble shows for an empty one ("Our algorithms
probably still looking for related videos"), in the list under the video and in the side panel that wide screens
(an unfolded foldable in landscape, a tablet) show in its place. That panel then stays empty.

## App font

**App font** draws the whole app in the phone's own font or in a TTF or OTF file of yours, in place of Rumble's font. Bold and
italic text stays so: a variable font gets the weight set, any other font is thickened or slanted by Android.
**Emojis** does the same for emojis with a font file that has them. Live chat uses both.

Both files can be up to 64 MB, and Lurk copies them into the app. Android can't load WOFF files. Icons, pictures of text and
the app's web pages keep their look. The fonts need Android 10; an emoji font together with Rumble's own font needs Android 12.
Emojis that Rumble draws as pictures, such as emotes, don't change. Settings exports don't hold the files, and a root mount
install can't pick one.

## Foldables

**Tabletop mode** is for a foldable that is half open with the fold lying across the screen, like a laptop.
Rumble shows a smaller video with a panel beside it there, and the video's details lie across the fold. With the
switch on, the video fills the upright half and its details, comments or live chat start under the fold.
Flat, closed or held like a book, Rumble is unchanged. Full screen is unchanged too, and so are Home's feed
previews and the mini player: only the open video page is laid out around the fold.

The patch reads the fold from Android's window library on the device and has the video page choose its stacked
layout. It was checked on an emulated foldable with the Pixel 11 Pro Fold's screens (`bin/emu --fold`), not on a
real device.

## Privacy

- **Disable analytics** blocks search, click and playback reports to `e.rumble.com`. Allow watch progress if you use signed-in watch history.
- **Hide cookie notice** disables the Ketch consent prompt and consent-based tracking. Push notifications use Airship with its analytics off.
- **Guest chat** opens the live chat connection without your session cookie. Video details and emote requests still use your account.
- **Clean share links** strips the whole query string from shared Rumble links.

## Development

Rumble uses Android bytecode and Compose. Match methods by strings, signatures and instructions.
The playback patches share a speed store. The chat patches share message and filter hooks.
Panels that Lurk draws over the video follow Rumble's controls through `playerControlsPatch`: it reads the visible
flag of the three composables that draw them (`EmbeddedControlsView` and the two full screen ones), and
`RumbleControls` tells the panels when it changes.
`bin/fake-roku` runs a pretend Roku on the emulator that Rumble finds and casts to, and prints every command it gets.
Rumble's player hears of every kind of TV through one method, which the Sleep timer patch finds by the listeners on the
cast players.
The profile patch matches the field read for `isPremium`. The profile hook was inspired by the
[profile-entry approach](https://github.com/arandomhooman/hoomans-morphe-patches/blob/018277825a611ad61f3a16a70e562291c06f4081/patches/src/main/kotlin/hooman/morphe/patches/rumble/premium/UnlockPremiumPatch.kt).

The 3.26.0 checks covered all patches, extension hooks and the Rumble probes.

[Patch sources and fingerprints](../patches/src/main/kotlin/io/github/jordanwoodson/patches/rumble) · [Tests](../tests/rumble) · [Earlier implementation notes](https://github.com/jordanwoodson/lurk-morphe-patches/blob/88637d06c9e562c9a6f6659cae3396b5f22261a6/docs/rumble.md)
