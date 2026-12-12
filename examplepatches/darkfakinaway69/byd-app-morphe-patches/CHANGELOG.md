# Changelog

## 1.16.23

- **Live card: Now playing**: the lyrics no longer make Android lay the card out twice when the lyrics box changes
  size, and a song without a picture no longer makes Android warn about an empty picture.

## 1.16.22

- **Live card: Now playing**: the card is as tall in every layout (changing layout no longer changes its height), and
  its top buttons are ordered lyrics, layout, close.
- **Live card: Now playing**: a music app that refuses Maps (not patched with **Live card: Now playing support**) is
  asked again less and less often (15 s, doubling, up to 10 min) instead of every 15 s, which kept waking it; patching
  (reinstalling) it asks again straight away.
- Fixed Maps logging "Invalid resource ID" several times a second while keeping the map centre clear of the card.

## 1.16.21

- **Live card: Now playing**: the layout button is one simple icon (three rounded tiles), like the lyrics and close
  buttons. The backdrop picture is drawn a little larger than the card, so a picture's own thin edge no longer shows
  as a line along the card's top or bottom.

## 1.16.20

- **Live card: Now playing support** (Spotify) now patches Spotify as modified for BYD head units by
  [BYD Multi Patcher](https://github.com/AR-D-R/BYD-Multi-Patcher) (`com.spotify.musia`, **9.1.82.2161** and
  **8.9.76.538**, its `.apkm`), the only Spotify it supports for now. One patch covers both versions (8.9.76 checks
  callers differently; the patch finds either check).
- **Assistant autoplay** (Spotify) moves to the same Spotify (both versions). **Rename Spotify** and **Patch log**
  (Spotify) move to it too, **9.1.82.2161** only: BYD Multi Patcher renamed 8.9.76 in its manifest only (its resources
  still say com.spotify.music), and Morphe can't rebuild an app like that. Rename Spotify now also renames Spotify's
  dynamic-receiver permission, so two copies can be installed. The phone Spotify 9.2.8 is no longer supported.

## 1.16.19

- **Live card: Now playing**: a **layout button** next to the lyrics button switches the large card's layout. It
  shows the layout now (not on/off) and only appears when the app has two or more layouts on.
- **Live card: Now playing**: the pill at the top now shows which app's card this is (YouTube Music, Spotify), and a
  sideways swipe switches between them. It only appears when there are two or more cards. The up/down swipe and the
  dots on the card's side are gone.
- **Morphe BYD Settings → Live cards** (was "Live card: Now playing"): **Cards shown** picks which apps' cards may
  appear; Card size, Tap to change size and Move the map aside apply to every card; then a page per app.
  **YouTube Music** and **Spotify** each have **Layouts** (which layouts are on, and the **Default layout** the card
  opens in); YouTube Music also has Lyrics. The layouts are renamed **Backdrop** (was Background) and **Cover**.

## 1.16.18

- Removed **MicroG-RE support** for Spotify (added in 1.16.16).
- Fixed: **Live card: Now playing** showed the whole song's lyrics over the title and buttons again (back since
  1.16.11). The lyrics box now cuts the lyrics to its own size itself.
- **Patch log** works for Spotify too (**Spotify log**), to find out why the BYD Destroyer Assistant can't play in the
  background or the Live card can't connect.
- **Assistant autoplay** and **Live card: Now playing support** (Spotify) let Spotify see the BYD Destroyer Assistant and
  the patched Maps (Android 11+ hides other apps unless they are listed), and log when Spotify turns one away.

## 1.16.17

- Fixed: Maps crashed again and again on **Android 10 and 11** (Android 10 support). It removes a network capability
  that only Android 12 and up know (NOT_VCN_MANAGED), which throws on older Android; that is now skipped there. Its
  newer text drawing (glyph shaping, Android 12 and up) crashed too and now finds no glyphs on older Android instead.
- **Rename Spotify** has an **App name** option: the name under the icon, Spotify's own name by default, or
  **Spotify Morphe** (or your own) to tell it apart from the original Spotify.

## 1.16.16

- Fixed: since 1.16.15 Morphe treated Files by Google 1.13298.1030499603.1 as unsupported (the app's version is
  **1.13298.1030499603.1-release**), so its patches were skipped. The stable version is now the right one.
- New **MicroG-RE support** for Spotify: Google sign-in, Cast and push messages go through MicroG-RE instead of Google
  Play services. It shares Files by Google's MicroG-RE code.
- New **Rename Spotify** (on by default): the patched Spotify becomes `app.morphe.spotify.music`, the way Morphe
  renames YouTube Music, so it installs next to the original Spotify. Its **Package name** option offers the renamed
  name (default) or the original `com.spotify.music`.
- **MicroG-RE support** (Maps) has a **Package name** option too: `app.morphe.android.apps.maps` (renamed, default)
  or the original `com.google.android.apps.maps`.
- **Live card: Now playing** finds a renamed Spotify (the renamed one first when both are installed), and Spotify lets
  Maps in under either Maps name.

## 1.16.15

- Morphe Manager now shows the tested app versions as the stable ones: Google Maps Automotive **26.11.300002.E** and
  Files by Google **1.13298.1030499603.1** (YouTube Music 9.35.54 and Spotify 9.2.8.2987 already were).

## 1.16.14

- New **Display size** (Maps): choose Maps' own display density (System, 200, 180 or 160 dpi) in Morphe BYD
  Settings, for Maps only. Based on fangkampanat's UI density; thanks to him.
- **Patch log** is only for Maps and Files by Google now: it no longer patches YouTube Music.

## 1.16.13

- **Assistant autoplay** can now patch **Spotify** (com.spotify.music, tested with 9.2.8.2987): the BYD Destroyer
  Assistant connects to Spotify's player as Google Assistant and plays songs in the background, with no Spotify
  screen. No other app is let in.

## 1.16.12

- **Live card: Now playing** works with **Spotify**: **Live card: Now playing support** can now patch Spotify
  (com.spotify.music, tested with 9.2.8.2987). Spotify only lets apps on its list connect to its player (by name and
  signature); a patched Maps is let in as Google Maps, and no other app. With the Music apps option empty, Maps now
  follows YouTube Music and Spotify, and shows the one playing. Spotify sends no lyrics: its card shows the picture.
- **Live card: Now playing**: swipe the large card up or down to switch between the music apps that have a song
  (playing or paused). Dots on its inner side show how many there are; when another app starts playing, the card
  goes to it.
- **Live card: Now playing**: the play / previous / next icons and the wave could go missing after Maps came back
  from the background or the card changed size. The card is now drawn again then.

## 1.16.11

- **Live card**, Cover layout, turning lyrics on: the cover no longer shows as a wide strip cut off at the bottom while
  it shrinks (the rows around it cropped it to its new, smaller box), and the lyrics open at the line being sung instead
  of fading in at earlier lines and then scrolling to it.

## 1.16.10

- **Navigation voice engine**: patches Maps 26.11 again ("Unrecognized navigation TTS layout ... provider selection").
  Maps' voice choice is now recognized by what its code does rather than by its exact instruction layout, so 26.11
  (and 26.10) work and small changes in later versions shouldn't break it.
- **Navigation voice engine**: no longer needs fangkampanat's source; the README now explains it with this source's
  own Maps patches.
- **New: Morphe BYD Settings**: one row in Maps' Settings instead of a row per patch. It opens a panel in the middle
  of the screen, light or dark as the system is set, with Voice engine, Live card: Now playing, BYD GPS stability and
  BYD navigation voice volume, for the patches selected. The voice engine's dialogs follow the system's mode too.
- Morphe BYD Settings' switches are Material 3 Expressive switches (a small handle off, a bigger one with a check on,
  growing while pressed).
- **Live card**: the card uses Google Sans again. It copied the font from Maps' first text on screen, which could
  still be in Android's font; it now takes it only from a text actually in Google Sans (the one Maps gets through
  MicroG-RE), and bold titles are bold.
- **Live card**: swiping the large card sideways (Background ↔ Cover) moves it only a little now, with a firm limit,
  and it settles back without wobbling.
- **BYD GPS stability** and **BYD navigation voice volume**: on/off switches in Morphe BYD Settings; BYD GPS
  stability's page shows the car's GPS rate.
- **MicroG-RE support**: the app is named "Maps" again, with an **App name** option;
  stock Google Maps Automotive says "Google Maps".
- README: without YouTube Music's support patch the Live card doesn't "stay empty": the card and its bar don't show
  at all (only while a connected music app has a song).

## 1.16.9

- **New: MicroG-RE support** (Google Maps Automotive): Maps runs without Google Play services, using MicroG-RE, as
  `app.morphe.android.apps.maps` next to the car's own Maps. Works without Android Automotive's car service and on
  BYD's user 0.
- **New: Android 10 support** (Google Maps Automotive): Maps 26.11 runs on Android 10 and 11 (DiLink 3). Every
  Android 11/12 feature Maps uses unchecked gets an Android 10 replacement; newer Android is unchanged.
- **New: BYD GPS stability** (Google Maps Automotive), based on fangkampanat's BYD GPS interval and BYD location
  flicker fix: Maps asks for GPS at the car's real rate (500 ms on DiLink 3, measured on other BYDs) for every GPS
  request, and BYD's brief location off/on flips no longer flash Maps' "Turn on location" screen. Works with the BYD
  Destroyer 05, Dolphin and Seal.
- **New: BYD navigation voice volume** (Google Maps Automotive), based on fangkampanat's BYD navigation volume: Maps
  speaks on the car's navigation volume instead of the media volume. Hooks every MediaPlayer stream and attributes call
  in Maps, so it does not depend on today's Maps layout.
- **Live card: Now playing**: previous and next are the plain icons of 1.16.4 again, wholly inside the card (next is
  no longer pushed to the right edge, so neither it nor its animation is cut off). Pressed, the icon shrinks a little
  and springs back; tapped, it nudges the way it skips. No shape behind it.
- **Live card: Now playing**: turning lyrics back on opens them at the line being sung, instead of scrolling there from
  the earlier lines as if it had just started.
- **Live card: Now playing**: while the cover shrinks to make room for the lyrics, it is no longer cut off and covered
  for a moment.

## 1.16.8

- **Live card: Now playing**: the card appears as soon as Maps opens again (the 2 s wait from 1.16.6 is gone). The
  crash it was meant to avoid came from the Android emulator (Maps' map engine crashed there even before the card
  was added), not from the card.

## 1.16.7

- **Live card: Now playing**: previous and next are back where they were, just their icons (next's icon lined up
  with the edge of the content; play/pause 128 dp wide again). No circle behind them at rest: only while a button is
  pressed, a shape fades in behind its icon and morphs from round to a rounded square as the button shrinks a
  little; tapped, the icon nudges the way it skips.

## 1.16.6

- **Live card: Now playing**: the card appears 2 s after Maps opens (and only then moves the map aside), once Maps'
  map has started. Opening at once, while the map was still starting, made Maps crash in its map engine 2-4 s after
  start on the Android emulator.

## 1.16.5

- **Live card: Now playing**: previous and next are Material 3 Expressive tonal buttons, round and as tall as
  play/pause (72 dp; 64 dp on the small card), side by side at the end of the row. Pressed, a button morphs to a
  rounded square, darkens and shrinks a little; let go, it springs back round. Tapped, its icon nudges the way it
  skips. Play/pause is a little narrower (120 dp) so the row fits the narrowest card.
- **Live card: Now playing**: the same 24 dp padding on every side of the card; the side away from the screen's edge
  no longer has 6 dp extra, and next's button lines up with the edge of the content, as play/pause does.

## 1.16.4

- **Live card: Now playing**: fixed Maps crashing a few seconds after it opened (and again on every restart) since
  1.16.3, and the lyrics box showing the whole song instead of three lines (two with the cover). The card no longer
  turns off clipping inside itself; the cover's grow into the picture behind the card is now drawn by its own layer
  in the card.

## 1.16.3

- **Live card: Now playing**: switching layouts, the cover grows into the picture behind the card (and back) instead of
  just fading, its corners turning into the card's.
- **Live card: Now playing**: lyrics no longer jump when switching layouts: same text size in both, the line being
  sung stays at the top.
- **Live card: Now playing**: a short pull on the bar opens or closes the card right away (20 dp to open, 28 dp to
  close); the bar no longer has to be pulled far toward the middle.
- **Live card: Now playing**: closing, the card slides smoothly into its bar at the screen's edge instead of
  bouncing against it.

## 1.16.2

- **Live card: Now playing**: the card and its closed bar are always in the middle of the screen's height (the "Start
  at" patch option is gone).
- **Live card: Now playing**: the closed bar is easier to open: further from the edge, a bigger touch area, a shorter
  pull, and Android's back gesture no longer starts over it. The bar beside the open card is closer to it.
- **Live card: Now playing**: lyrics show three lines (two with the cover), the line being sung in bold at the top and
  the next ones under it. Song titles are bold.
- **Live card: Now playing**: the Cover layout has the cover in the middle, the app's icon at the top left (where the
  other layout has it) and more room between the cover and the title.
- **Live card: Now playing**: lyrics on/off and layout changes animate with Material 3 Expressive springs: the cover
  resizes and the title and lyrics spring to their places instead of jumping.
- **Live card: Now playing**: the small size is off by default (Settings → Card size), and a new Settings → Tap to
  change size can turn the tap off.

## 1.16.1

- **Live card: Now playing**: new "Album art" layout **Cover**: a square cover at the top with the music app's icon on
  its corner, the lyrics under it and the title under them. Swipe the large card sideways to switch layouts, or pick
  one in Settings → Album art.
- **Live card: Now playing**: closed, the card is a slim bar at the screen's edge (with space from the edge) instead of
  the round button. Pull it toward the map, or tap it, to open the card. The open card has a bar on its map side:
  pull it toward the edge to close.
- **Live card: Now playing**: page indicators that fade away by themselves: dots at the top for the card's layouts,
  and (once there are more Live cards) dots on the card's map side for the cards. They sit in the card's padding, so
  they never cover the lyrics.
- **Assistant button**: Maps' Gemini button is now the last of Maps' round buttons, below the report incident
  (warning) button too, and stays last when Maps adds a button.

## 1.16.0

- **Renamed**: "Now playing card" is now two patches: **Live card: Now playing** for Google Maps Automotive and
  **Live card: Now playing support** for YouTube Music. Select them again in Morphe Manager (their old selection
  and options don't carry over).
- **Live card: Now playing**: lyrics without Third-party lyrics: when Morphe's Third-party lyrics has none (or isn't
  in YouTube Music), the card shows the lyrics YouTube Music itself shows. Settings → Lyrics picks Best available,
  YouTube Music only or Third-party lyrics only.
- **Live card: Now playing**: the card always stays on the side away from Maps' buttons and cards (dragging it over to
  their side is gone). The large card is taller (480 dp, less on a shorter screen).
- **Live card: Now playing**: at least two whole lines of lyrics always show. On a short card the fade above and
  below them no longer covers half a line, and the text gets smaller before it ever shows only one line.
- **Live card: Now playing**: uses Maps' own font (copied from Maps' text, so it matches whether Maps has Google Sans
  or a system font).
- **Live card: Now playing**: the "Music apps" option takes several package names, separated by commas; the card
  shows the app that is playing. Settings and patch options are shorter and plainer.
- **Now playing card**: keeps off Maps' search results and other lists. It moves to the free space beside or around
  them, or changes size as below.
- **Now playing card**: where Maps' panels leave no room for the open card (say the navigation cards grow while it is
  on their side), it turns small, and where not even the small card fits, it closes to the round button. It opens
  again by itself when there is room. A tap on the round button opens it on the other side meanwhile. A card closed
  with its X stays closed.
- **Assistant button**: Maps' Gemini button is now below the compass instead of at the top of the column.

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
