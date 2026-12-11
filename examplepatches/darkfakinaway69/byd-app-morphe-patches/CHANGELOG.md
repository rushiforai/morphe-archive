# Changelog

## 1.15.4

- **Now playing card**: closed, the round button has fixed colours: Google's dark grey (#303134) at night, so it
  stands apart from Maps' fixed buttons, and white by day. It no longer tries to read Maps' button colour, which is
  what made it turn dark by day at times. Its shadow still follows Maps' buttons.

## 1.15.3

- **Now playing card**: closed, the round button takes its colour from the fill Maps gives its settings button (the
  button's background or tint, for day or night), not from the pixels it draws. Reading pixels is only the fallback
  if Maps ever uses a drawable it can't read. The Patch log says which one was used ("round button colour from …").

## 1.15.2

- **Now playing card**: closed, the round button no longer turns dark in day mode after closing it a second time
  (its colour was sometimes read from Maps' gear icon instead of the circle). The small card is a little shorter
  (tighter top and bottom, slightly smaller play button row).

## 1.15.1

- **Assistant button**: the "Extra floating button" option is gone, with the round button it added above the zoom
  buttons. Maps' own Gemini button is the only assistant button.
- **Now playing card**: closed, the round button now reads Maps' button colour reliably, so in night mode it is the
  same dark grey as Maps' settings and speaker buttons (it fell back to a lighter grey before). YouTube Music's logo
  is bigger: as big against the button as it is against its own app icon.

## 1.15.0

- **Files by Google: Disable Recents** (new, off unless selected): removes the Recents row from the Browse screen.
- **Files by Google: Disable Safe folder** (new, off unless selected): removes Safe folder's card from Browse's
  Collections, its row in Settings, and the "Move to Safe folder", "Move out of Safe folder" and "Show/Hide Safe
  folder" menu entries. Files already in Safe folder are left as they are.

## 1.14.5

- **Now playing card**: closed, the round button looks like Maps' settings and speaker buttons in day and night:
  the whole circle has Maps' button colour (no dark ring of the song's colour round its edge), and its shadow has
  Maps' height and shadow colours. YouTube Music's icon shows without its white tile, at the size of Maps' icons:
  just the red circle and play mark.

## 1.14.4

- **Now playing card**: going between small and large (and opening / closing), the song's picture follows the card's
  shape smoothly instead of jumping at the end.
- **Now playing card**: on the side of Maps' controls, the large card turns small when there isn't room for it there
  (say navigation starts), instead of jumping to the other side, and turns large again when there is room. Your
  chosen style doesn't change.
- **Now playing card**: the large card is never shorter than what it shows (title, artist, progress line, controls
  and two lines of lyrics, at the screen's text size), so nothing on it is cut off, also on low-density screens;
  where there isn't that much room, the small card shows. Its height is measured only from Maps' navigation card
  down to the card under it, so an open Maps panel (Settings) no longer changes it.

## 1.14.3

- **Assistant button**: Maps shows its real Gemini button (Maps' own Gemini logo and listening animation) instead of
  the old mic: Maps' check for Google's Gemini says yes while the BYD Destroyer Assistant is installed. The Gemini
  star painted over the mic in 1.14.2 is gone. The button still opens the BYD Destroyer Assistant.

## 1.14.2

- **Now playing card**: a little narrower (400 dp at most). The large card is as tall as the space between Maps'
  navigation card and trip card, less 24 dp above and below (measured while navigating, then kept).
- **Now playing card**: drag it sideways to put it on the side of Maps' controls; there it stays between Maps'
  navigation card and trip card without covering them, 24 dp from each. Drag it back the same way.
- **Now playing card**: the map centre counts all of Maps' panels on the screen, the trip card too, and no longer
  falls back to "beside the card only", which put the car under Maps' navigation cards.
- **Assistant button**: Maps' assistant button shows Gemini's star in place of the mic.

## 1.14.1

- **Now playing card**: the **Driving side** setting is gone. The card now finds its side by itself: away from
  Maps' own controls (the navigation card, the search box and the round map buttons), measured where they are on the
  screen, so it never sits on top of them. When none is shown, it keeps the side it found last.

## 1.14.0

- **Now playing card**: the **Map centre** setting is back (Settings → Now playing card → Map centre). While the card
  is open, Maps centres the map in the widest part nothing covers: navigating, between the card and Maps' navigation
  card; otherwise, between the card and the other edge of the screen. It measures where the cards really are, so a
  wrong driving side setting can't put the centre under them.
- **Now playing card**: while navigating, the card keeps to the side away from Maps' navigation card, even when the
  driving side is set wrong, so the two never overlap.

## 1.13.3

- **Now playing card**: removed the Map centre setting. Moving the map centre beside the card made the road lean
  sideways in Maps' 3D (tilted) view. Maps centres the map in the middle of the screen again, as before 1.13.0.

## 1.13.2

- **Now playing card**: Map centre also keeps clear of Maps' navigation card and Re-center button on the other side
  of the map. With the centre moved away from the card, they could cover the car's position instead; now, while the
  card is open, Maps centres the map between the card and those panels.

## 1.13.1

- **Now playing card**: the Patch log (tag MapsNowPlaying) now also shows each time Maps works out the map's free
  area ("map centre: safe area ..."), and whether the open card's side was left out ("narrowed"), to find why the
  map centre doesn't move beside the card.

## 1.13.0

- **Assistant button**: Maps' own assistant (Gemini) button now opens the BYD Destroyer Assistant, instead of a
  separate button. Maps shows it while that app is installed. The round button from earlier versions is now the
  **Extra floating button** option (off by default).
- **Now playing card**: Maps' **Settings → Now playing card → Map centre**. Beside the card (the default): while the
  card is open, Maps centres the map, and the car when navigating, in the part of the map the card doesn't cover.
  Maps' own: the middle of the screen, as before.
- **USB drives** (Files by Google): fixed: a mounted USB drive still didn't show. Files also wanted the drive in
  Android's USB device list, with a product name, which head units often don't give it (the drive sits behind the
  car's USB hub). While a USB drive is mounted, Files now shows it under its own name.

## 1.12.3

- **Now playing card**: Maps' **Settings → Now playing card → Driving side**. Left-hand drive (the default) keeps
  the card at the right of the map; right-hand drive puts it at the left.

## 1.12.2

- **Now playing card**: new open / close and small / large animation, a Material 3 Expressive container transform.
  The card's shape (outline, corners and shadow) springs smoothly from one shape to the other without the card
  being laid out again on every frame, and the old contents fade out before the new ones fade in.
- **Now playing card**: closed, it is the same circle as Maps' settings and speaker buttons (size, colour by day and
  by night, shadow), with YouTube Music's icon inside.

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
