# Changelog

## 1.12.1

- **Assistant button**: twice as far above the zoom buttons (twice the space between Maps' settings and speaker
  buttons).
- **Now playing card**: the medium style is gone: large and small only.
- **Now playing card**: a tap anywhere on the card (but its buttons and seek bar) changes its style, also on its
  edges and over the lyrics. A tap on a lyrics line no longer jumps to it.
- **Now playing card**: going between small and large, the play/pause, previous and next buttons stay in place (the
  same size in both) while the card changes size around them and the rest cross-fades.
- **Now playing card** gives a little sideways when dragged and springs back to the right of the map.
- **Now playing card** stays above Maps' Google logo, with the space Maps leaves between its round buttons. If the
  logo is removed or renamed, the card just keeps its usual space from the edge.

## 1.12.0

- New: **Assistant button** (Google Maps Automotive): a round Gemini button above the zoom buttons that opens the
  [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant). It matches Maps' settings, speaker and compass buttons (size, shadow, spacing, day and
  night colour), shows the app's spark image, and only shows while that app is installed.

## 1.11.4

- **Now playing card** now stays at the right of the map and only moves up and down: drag it up or down from
  anywhere on it (not the seek bar or the lyrics, which scroll). It is 24 dp from the edges. The Card position
  option is now top or bottom.
- **Now playing card**: the same 24 dp space inside the card on all four sides, big and small (the X, play/pause
  and next line up with it).
- Fixed: **Now playing card**: going from big to small cut off play/pause for a moment.
- **Now playing card** has three styles: large (the tallest, more lyrics), medium (a little shorter, a line or two
  of lyrics) and small. A tap on the card goes to the next one. Maps' **Settings → Now playing card** chooses which
  styles a tap goes through.
- **Now playing card**: a lyrics button (next to the X on medium and large) hides or shows the lyrics; Maps
  remembers it. When on, lyrics always show, in smaller text where there is little room.
- **Now playing card** fits other screen sizes: all the width on a narrow screen (under 600 dp), and the small
  style on a very short screen.

## 1.11.3

- **Now playing card**: after you scroll the lyrics by hand, they go back to the line being sung 1.5 seconds after
  you let go, or when the next line starts if that is sooner (it could take much longer).
- **Now playing card**: opening, closing and big/small now morph the card's shape from one size to the other, with
  the new contents fading in.
- **Now playing card**: drag it from anywhere on it (not the seek bar; up and down on the lyrics still scrolls
  them). It lifts a little while held, stretches a little past its area and springs into place when let go.
- **Now playing card** stays in about the right half of the map (from 40% across).
- **Now playing card**: the closed card's round button now shows YouTube Music's own icon.
- **Now playing card**: the small card is now as wide as the big one (both a little wider, 440 dp), a little taller,
  and has previous and next; its X is at the top right.
- **Now playing card**: long song titles and artists scroll sideways instead of ending in "…".

## 1.11.2

- **Now playing card** can now be closed and opened: its X closes it to a round music button on the map, and a tap
  on that button opens it again (Maps remembers which).
- **Now playing card**: the lyrics are now the whole song, like Morphe's lyrics screen in YouTube Music: they scroll
  with the song, the line being sung is lit, and a tap on a line goes to it. Long lines wrap instead of being cut
  off with "…". Lyrics that aren't timed now show in full (scroll them by hand).
- **Now playing card**: no more "Lyrics need Morphe's…" and other messages on the card; when there are no lyrics,
  the song's picture shows there instead.
- Fixed: **Now playing card**: the small card was as tall as the song's picture, not just its row.

## 1.11.1

- **Now playing card**: its description and the README now say that in YouTube Music it is only for use with
  Google Maps Automotive patched with these patches.
- **Google Maps Automotive** now has a description in Morphe Manager ("darkfakinaway69 Automotive: for Google Maps
  Automotive, the car head unit version of Maps"), so it's clear these patches are for the car version.
- **Patch log** is now marked as for the developer only (in its description and the README): don't select it
  unless the developer asks for a log.
- Fixed: **Now playing card**: YouTube Music refused patched Maps Automotive
  (`app.morphe.android.apps.maps.automotive`), so the card never showed. Its name is now accepted.
- Fixed: **USB drives**: Files still didn't see a USB drive on some head units. Files only counts a drive as
  USB when Android marks its disk as USB; when its lookup finds nothing, it now also looks at the system's mounts, like
  other file managers: a mounted drive on a USB disk (`public:8,N`) is shown under USB storage.

## 1.11.0

- **Now playing card**: new Material 3 Expressive look, and a taller big card. The song's picture fills the card,
  with colours taken from it; the music app's icon; a wavy progress line that moves while the song plays; a big
  play/pause button that changes shape (rounded square while playing, pill while paused), previous and next.
- Spring motion, as in Material 3 Expressive: the play button's shape change and press, the wave starting and
  stopping, the lyric line rising in, the colour change between songs and the card appearing all move on physics
  springs (Material's spring values), and keep their speed when interrupted.

## 1.10.0

- New: **Now playing card** for Google Maps Automotive and YouTube Music. Maps shows a card with the song YouTube
  Music is playing: its picture, title and artist, previous / play-pause / next, a seek bar, and a small lyrics bar
  with the line being sung, from Morphe's **Third-party lyrics** patch in YouTube Music. Drag it to move it, tap it
  to make it small. Select it for both apps.
- Removed: **Rounded window corners** for Maps (it was made for the Drive launcher, which is no longer developed).

## 1.9.1

- Fixed: **Rounded window corners**: with Maps over the whole display, the zoom buttons at the bottom were hidden
  behind the bottom bar. Maps' buttons and cards now stay inside the visible part of the screen.
- Fixed: **Rounded window corners**: going from Drive's one screen to two screens left Maps with square corners
  until Maps was opened again.

## 1.9.0

- **Rounded window corners**: when a launcher such as Drive shows Maps over the whole display with its app rail on
  top (Drive's one-screen mode), the corners are square, Android's grey bar with maximize/close is hidden, and Maps'
  buttons and cards move next to the rail (left, or right for right-hand drive) instead of under it.

## 1.8.0

- New: **Rounded window corners** for Google Maps Automotive. When a launcher such as Drive shows Maps inside one
  of its screens (a floating window), Maps' window gets rounded corners. Full screen, nothing changes.

## 1.7.1

- Fixed: **USB drives** still hid the drive: four more places in Files only handled USB drives on Android 12 and
  newer. With **Patch log** on, Files now also logs what its USB lookup found and which drives Android reports.
- Fixed: **Patch log** stopped recording after a short while on the car ("read: unexpected EOF!"). It now starts
  again by itself and picks up where it stopped.

## 1.7.0

- New: **Patch log** for Google Maps Automotive, YouTube Music and Files by Google. Adds a "log" icon that turns
  recording of the app's log on or off, shows it, and saves it to the Download folder, to check problems. In Maps,
  the Voice engine Status screen opens it too.

## 1.6.1

- Fixed: **MicroG-RE support** failed to patch Files by Google 1.13298 ("Failed to match the fingerprint").

## 1.6.0

- New: **MicroG-RE support** for Files by Google. Runs without Google Play services, using MicroG-RE
  (`app.revanced.android.gms`).
- New: **USB drives** for Files by Google. Shows USB drives on Android 10 and 11 (BYD head units), not only on
  Android 12 and newer.

## 1.5.0

- New: **Saved Home and Work** for Google Maps Automotive. "Navigate home" / "Navigate to work" from other apps
  (such as the BYD Destroyer Assistant) goes to your saved Home or Work, instead of searching for places called
  "Home" or "Work" when Maps hasn't loaded your saved places yet.

## 1.4.0

- **Assistant autoplay**: YouTube Music's player now accepts BYD Destroyer Assistant, like Google Assistant. Songs
  play in the background with no YouTube Music screen at all.

## 1.3.0

- **Assistant autoplay** now works with the renamed app, **BYD Destroyer Assistant** (its new `AUTOPLAY` extra name).
- New: when the assistant asks for `BACKGROUND`, YouTube Music steps aside as soon as the song plays, so the music
  keeps going behind whatever was open.
- Waits for the new song to start, instead of stopping at a song that was already playing.

## 1.2.0

- New: **Assistant autoplay** for YouTube Music. Plays the top result when the BYD Destroyer Assistant asks for a song,
  instead of only showing the search results.

## 1.1.1

- The repository is now **byd-app-morphe-patches**, a collection of patches for apps on BYD head units. No patch
  changes.

## 1.1.0

- Makes Maps use the device voice only while another engine is chosen, so the chosen engine speaks every prompt
  (ported from fangkampanat's Navigation speech; turn that patch off).
- The engine settings are now a **Voice engine** row in Maps' Settings, instead of a separate tile. Maps restarts by
  itself after a new choice.

## 1.0.0

- First release: **Navigation voice engine** for Google Maps Automotive.
