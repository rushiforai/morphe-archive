# Details

Why each patch is needed, how it works, and its limits. For installing and using the patches, see the
[README](../README.md).

## Navigation voice engine (Google Maps Automotive)

**Why it's needed.** Maps' device voice only works with Google's TTS app. Right after the voice engine starts, Maps
checks which app answered; any other engine counts as failed and is never asked to speak. On a head unit without
Google's TTS app (most BYD units), the device voice stays silent.

**How it works**

- Every place Maps names Google's TTS app (`com.google.android.tts`) now gets the chosen engine's package, so Maps
  binds that engine and its start-up check accepts it.
- If the engine doesn't have Maps' exact language, Maps is given the closest one it has (or the engine's default
  voice).
- Maps chooses from its server settings whether directions come from Google's online voice, the device voice, or both.
  While another engine is chosen, the patch makes that choice "device voice only", so the chosen engine speaks every
  prompt. This part is based on fangkampanat's Navigation speech patch (GPLv3).

**Limits**

- The voice choice is recognized by what the code does (the setting's default, its "local only" and "online only"
  branches, and that "local only" creates the device voice alone), not by its exact layout, so small compiler changes
  between Maps versions don't break it. Checked against 26.10.120003.E, 26.11.300002.E and 26.11.300005.E. If Google really changes
  that code, patching stops with "Unrecognized navigation TTS layout" rather than change the wrong code.

## Saved Home and Work (Google Maps Automotive)

**Why it's needed.** Apps ask for your saved place with `google.navigation:place=home` (or `work`). Maps looks it up
in a list it fills a moment after it starts. A request that arrives before then finds no Home, and Maps searches for
places called "Home" instead.

**How it works.** At the start of Maps' navigation-intent handler, a home / work request waits until the saved place
is loaded, handed to Maps again every 0.4 s, for up to 8 seconds. After that, Maps handles it as before.

**Limits.** Home and Work must be set in Maps (signed in). Checked against Maps 26.10.120003.E; if Google changes that
code, patching stops with a "Saved Home and Work" message.

## Assistant button (Google Maps Automotive)

- Maps has its own assistant button (the mic, with Gemini's look on newer Maps). It opens Google's car assistant
  (`com.google.android.carassistant`: Gemini's `RobinActivity`, or the older `VoicePlateActivity`), and Maps shows it
  only when it finds one of those screens, so on a head unit without Google services it is hidden.
- The patch makes Maps' lookup of that screen (the method that names `VoicePlateActivity`) return the BYD Destroyer
  Assistant's assistant screen (its `ACTION_ASSIST` activity) while `com.gil.byd.destroyer.assistant` is
  installed. Maps then shows its button, and a tap opens that screen with `ACTION_ASSIST`. Without the app, Maps
  looks for Google's assistant as before. Maps' manifest declares the package so Android 11+ lets Maps see it.
- Its place: Maps shows its round buttons in the order of one column's children, with the assistant's place
  (`one_bar_mic_view`) first (26.10's column: assistant, mute, compass, report incident, charging filters). The patch
  moves it to the end of that column, below the compass (`map_buttons_view_compass_container`) and the report
  incident button, when Maps builds the column (hook: the constructor that looks up both ids), and back to the end
  whenever Maps adds or moves a button later. If a Maps version has no such column, the button stays where Maps puts
  it, and the patch log says so.
- If patching stops with an "Assistant button" message, Maps' assistant code has changed.
- Its look: Maps draws the button as Gemini's (its own `product_logo_gemini_2025` logo and Gemini listening
  animation) when its Gemini check finds Gemini's car screen (26.10: `gzi.e()`, which looks for `RobinActivity` or
  `Robin2025Activity` in `com.google.android.carassistant`). The patch makes that check say yes while the BYD
  Destroyer Assistant is installed (hook: its start, found by the `Robin2025Activity` name). Otherwise Maps checks
  for Google's Gemini as before and shows the old mic. If patching stops with "unexpected Gemini check", Maps' code
  has changed.

## Live card: Now playing (Google Maps Automotive)

**How it works**

- Maps connects to the music apps' players the way Android Auto does (their media browser service) while Maps is on
  screen, and lets them go 10 seconds after Maps leaves the screen. With several apps in the "Music apps" option it
  connects to each and shows the one that started playing last (paused, the one shown stays).
- The music apps need **Live card: Now playing support** from [ytmusic-spotify-for-byd-destroyer](https://github.com/darkfakinaway69/ytmusic-spotify-for-byd-destroyer) (until 1.2.9 it
  was here): it lets Maps into their players and puts their lyrics in their media session's extras.
- Lyrics, first choice: YouTube Music copies the lyrics Morphe's Third-party lyrics found (every line and its time,
  with your provider choice) and which line is being sung (with your lyrics offset) into its media session's extras,
  about five times a second while a song plays.
- Lyrics, second choice (Third-party lyrics has none, isn't selected, or Settings → Lyrics → YouTube Music): Maps asks
  YouTube Music's web service, as YouTube Music's website does: the song's video id (the media id YouTube Music gives
  its player, else the first song a YouTube Music search for the title and artist finds), its "next" page's lyrics
  tab, then that lyrics page: timed lines when it has them, else plain text. Only the title, artist and video id are
  sent, to music.youtube.com. A failed lookup is tried again after 30 seconds.
- The font: Maps asks Google Play services for Google Sans and uses a system font when it can't get it (as on a head
  unit without Google services). The card copies the font of a text Maps shows, so it matches either way.
- The card stays above Maps' Google logo (found by its id); if that logo is removed or renamed, the card keeps its
  usual space from the edge.
- Map centre: Maps centres the map (and the car while navigating) in its "safe area", the part of the screen no
  panel covers. Its map viewport follows the safe area's route view bounds; the patch passes their left and right
  edges through the card (hook: the start of Maps' `SafeArea` constructor, found by its `toString`). While the card
  is open, they become the widest strip of the map nothing covers: the card, and while navigating Maps' navigation
  card, trip card and other panels, found on the screen (the outermost raised or solid views, 120 x 48 dp or more,
  smaller than 60% of the screen across), and its Re-center button (`recenter_button_container`). If that strip would
  be under a fifth of the map, Maps keeps its own centre (never a strip that leaves Maps' panels out: that put the car
  under them). When anything moves, the card asks Maps to work out its safe area again. Maps' own buttons follow the
  other (primary) bounds, and Maps' panels have fixed margins, so neither moves. Settings → BYD Settings → Live cards →
  Move the map aside turns it off.
- In 3D (tilted) view the road can lean a little when the centre moves sideways: Maps keeps the horizon's vanishing
  point in the middle of the screen.
- The card's side isn't a setting: it keeps to the side away from Maps' own controls, measured where they are on the
  screen: the navigation card and the search box count most, then the round map buttons (settings, mute, zoom,
  compass). Anything as wide as half the screen (an open search) is skipped. When none is shown, the card keeps the
  side it found last. It springs over when Maps' controls change sides (say, navigation starts).
- It keeps off Maps' panels and lists (search results, recent places, categories: found by their ids, however wide
  they are). If the large card has no room for 0.3 seconds, it turns small; if the small one has none, it closes to
  its bar. It goes back after 0.7 seconds with room. This isn't saved: the chosen size and closed state
  stay. The Patch log says "card: closed for now", "card: small for now" or "card: as chosen again".
- Portrait is tested on GitHub with the whole card and a stand-in for Maps' screen (branch `check-1.4.6`, its Pictures workflow: `WholeCardShotsTest`,
  `ArrivalWholeCardShotsTest`; nothing covered, nothing keeps moving, lifted buttons take taps, landscape the same as 1.4.5 to the pixel). Never merge that
  branch: it switches the cards on by itself. Pages of Maps' over the whole map count too (`MapCentre.page`), only when drawn after the map.
- Portrait (owner, 2026-12-26): Maps' screen upright, at least 640 x 800 dp, not split, with "Move the map aside" and "Cards at
  the bottom in portrait" on (`NowPlayingCard.portrait()`; everything of it is only asked then, so landscape is as it was).
  The cards lie at the bottom (`BottomDock`: the lowest place clear of everything in `MapCentre.taken`: Maps' panels, wide ones
  too, lists, and whatever on the map can be tapped or shows the speed, Re-center or the logo), 16 dp from all of it, never above 30% of
  the height. Heights: small = the rows of the music card or Car info, 2/3 = 220 dp, the largest there, with all of Car info: the fuel use is in a tile beside the car from 680 dp of card on (`EconomyTile`), else in the bottom row
  (owner, 2026-12-27; portrait keeps its own size, `portrait_size`, so landscape's stays) (45% of the screen at most;
  lower since 2026-12-27, owner: `applyLowLook` for the music card, `LowLayout` for Car info).
  Two cards: side by side, both small; one above the other where that is too narrow (290 dp each). With a panel of Maps' at the bottom
  (navigating: the trip card) that panel and the buttons go up, above our cards (`MapsLift`, `findLift`; owner, 2026-12-27), which
  then have the whole width; with no room for that, or a list open, our cards go above it. The cards have the whole width
  without a trip card too, one or two: the zoom buttons and the Google logo go above them (owner, 2026-12-27; two cards since 1.5.0; `liftFits`). Maps' search
  box is in its `scene_card`, which counts as a list: one that stays in the top 40% doesn't stop the lift.
  The 2/3 music card's lyrics are whole lines (`wideLyrics`: two at the usual text size), so the next one is never cut in half. The page dots are smaller there, in the 12 dp free along the card's top (`PageDots.setSlim`); the map's bottom edge moves up to the cards (`MapCentre.mapBottom`). The Patch log lists "Maps' buttons:" and
  "map centre: above the cards". NOT tried in the car yet: whether Maps' arrow follows that bottom edge.
- In split screen (Android's multi-window mode, or a Maps window under 75% of the screen's width or height) the cards
  stay closed: a tap or a pull on the tab doesn't open them. Back in full screen they open again as they were (a card
  closed by hand stays closed). The Patch log says "card: closed for now (split screen)".
- The small cards across the screen (owner, 2026-12-27): Car info has the fuel use from 600 dp of card on and the tyres' pressure from 760 dp (`SmallEconomyTile`,
  `SmallTyresTile`); the music card has the line being sung and the next one beside the title from 520 dp (`applySideLyric`), else below it. Their height is the same either way.
- A song without lyrics for 4 seconds: the music card is at most a third (owner, 2026-12-27; `bare`, `setBare`), the chosen size is kept.
- The large card is 480 dp tall (less on a shorter screen), never shorter than all it shows plus two lines of lyrics.
  The lyrics are 20 sp where three lines fit, else 18 or 16 sp; the fade above and below them only takes the room past
  two lines, so two whole lines always show. The card is 400 dp wide at most (55% of a wide screen, not under 320 dp).
- The card is always in the middle of its room up and down (between Maps' panels on its side). Dragged up or down,
  it gives a little and springs back.
- Closed: a 6 x 72 dp bar 20 dp from the screen's edge, in the middle of its height (near black by day, light grey at
  night), in a 72 x 160 dp touch area kept out of Android's back gesture (system gesture exclusion, Android 10+).
  A short pull toward the map (20 dp, or a tap) opens the card at once, the bar growing into the card (Material 3
  Expressive springs); the bar only comes half the finger's way. The open card has a 6 x 64 dp bar 3 dp beside it on
  its map side (36 x 112 dp touch area): a 28 dp pull toward the edge, or a fling, closes the card at once; less, and
  it springs back.
  Closing uses a spring without bounce (damping 1), so the card slides into its bar and stops at the edge; opening
  and size changes keep the expressive bounce.
- Layouts of the large card (per app: BYD Settings → Live cards → the app, and the layout button for this Maps
  session): Backdrop (the picture behind the whole
  card) or Cover (a square cover in the middle with rounded corners, the music app's icon at the top left as in the
  other layout; the lyrics under it, then the title; the card in the picture's colour). The cover is never under
  112 dp and has 16 dp under it; the large card grows a little for it if needed.
- Lyrics: a box of three lines at 20 sp (two with the cover; the same size, so switching layouts never rewraps
  them or moves the line being sung), the line being sung in bold at its top and the
  next ones dimmer under it, fading at the bottom. A line that wraps takes two of the box's lines.
- Motion (Material 3 Expressive springs): lyrics on, the room opens (the cover shrinks to make it, the title and the
  rest spring to their places) and the lyrics rise and fade in; off, they fade out fast, then the room closes. A
  layout change is a container transform: going to Background, the cover grows from its place until it covers the
  card with the same crop as the picture behind it, its corners becoming the card's, then fades into that picture;
  going to Cover, the picture shrinks into the cover the same way. Everything else springs to its new place.
- Page indicator (Material 3 Expressive): a pill of dots at the top middle, in the card's padding, showing which
  app's card shows; a sideways swipe goes to the next or last one, round and round. It only appears with two or more cards (apps with
  a song, playing or paused, whose card is shown), when the card opens, is touched or switches, and fades
  away 2.5 seconds later.

**Limits**

- YouTube Music's own lyrics need an internet connection, and the search can pick another version of the song when
  YouTube Music doesn't give its player the video id.
- If Third-party lyrics' "lyrics in media session" setting is on, the card still shows the real title and artist.
- Other music apps only work if their player lets Maps connect, and show no lyrics: only YouTube Music has them.
- If the card never shows, turn on [Patch log](../README.md#patch-log) and look for `MapsNowPlaying` (for
  example "refused the connection": YouTube Music was not patched with Live card: Now playing support).

**Which apps count as YouTube Music and Spotify** (the same way as BYD Destroyer Assistant finds Spotify):

- Spotify: `com.spotify.music`, `app.morphe.spotify.music`, `com.spotify.music.morphe`, `com.spotify.musia`, any
  other `com.spotify.*`, `app.morphe.spotify.*` or `*.spotify.music`, or any app whose player is Spotify's (fully renamed copies).
- YouTube Music: `com.google.android.apps.youtube.music`, `app.morphe.android.apps.youtube.music`,
  `app.revanced.android.apps.youtube.music`, any other name with `youtube.music`, or any app whose player is YouTube
  Music's.

**Using the card**

- **Tap** it to switch between large and small (Card size picks the sizes; Tap to change size turns tapping off).
- **Drag** the small card up or down to put it at the top, middle or bottom of the screen; it remembers where.
- **Swipe** the large card sideways to switch between apps' cards (for example a paused YouTube Music and a playing
  Spotify). After the last card comes the first. The pill at the top shows how many there are.
- The **layout button** switches the large card between **Backdrop** (album art fills the card) and **Cover** (a
  square cover, lyrics under it). The **lyrics button** hides or shows the lyrics; the **X** closes the card.
- Closed, the card is a slim **bar** at the edge of the screen: pull it toward the map (or tap it) to open the card,
  and pull the open card's bar toward the edge to close it.
- Lyrics: Morphe's **Third-party lyrics** in YouTube Music when it has them, else YouTube Music's own. Spotify sends no
  lyrics: the card shows the song's picture instead.

**Settings → BYD Settings** (in Maps) lists Voice, Live cards, GPS and Display (only those of the patches in this
Maps), each on a page of its own with its settings in rounded groups and choices as buttons side by side, like BYD
Destroyer Assistant's settings (owner, 2026-12-18). Live cards: the cards in their swipe order (arrows), each opening its
page with "Show this card", its layout and lyrics.

**BYD Settings → Live cards**

| Setting | Default | |
|---|---|---|
| Cards → the card → Show this card | Off | Which cards may appear. Maps only looks for, and connects to, the apps turned on. |
| Cards → the card → App | Automatic | With several copies of YouTube Music or Spotify installed: which one the card uses, each listed with its package name. Automatic: a renamed (patched) copy before the original, the newest version first. With one copy it is only shown. |
| Cards (arrows) | YouTube Music, Spotify, Car info | Which card comes after which when you swipe. |
| Card size | Small and large | Small and large, small only or large only. |
| Tap to change size | On | Off: a tap on the card never changes its size. |
| Move the map aside | On | The map moves so the car stays in view beside the open card. |
| Layouts (on the app's page) | Backdrop and Cover, opens in Backdrop | Which layouts the layout button switches between, and the one the card opens in. |
| Lyrics (YouTube Music) | Best available | Third-party lyrics, else YouTube Music's; or only one of them. |

**Patch options:** **Lyrics** (on; off removes lyrics and the lyrics button) and **Music apps** (empty: YouTube Music
and Spotify; otherwise package names separated by commas, such as `com.google.android.apps.youtube.music,
com.spotify.music.morphe`).

## Live card: Car info (Google Maps Automotive)

A page of the Live card, after the music apps' pages until you change the order; the card around it (its place, sizes, closing, the map moving
aside) is Now playing's, so selecting this patch applies that one too. Without a song the card shows Car info alone.

- On or off: BYD Settings → Live cards → Car info → Show this card. Off at first, like the music cards. With it on,
  the small card can be swiped sideways too. The page you left stays in front the next time.
- The data comes from the BYD Destroyer Services app (its content provider `com.gil.byd.destroyer.services.car`,
  method `get_car_info`, API 4). It is only read, off the main thread, every 2 seconds and only while the page is open on
  the screen. The first time, press Allow on the card and allow Maps in that app. Measuring the real fuel use and
  entering litres stay in that app; the card's open button opens it.
- No section is ever cut off: scrolling stops where a section starts, and one that doesn't fit whole stays hidden until
  you scroll to it. The car's drawing grows or shrinks a little to fill the card.
- Fuel use is in km/L, worked out from the L/100 km that BYD Destroyer Services gives.
- Combined range is the electric and fuel range added up. It shows only when the car reports both.
- **Gear** (BYD Destroyer Services 1.4.10 or newer, API 11): a tile beside Combined range, like Battery and Fuel, with
  P R N D and the current gear in a filled circle. With an older Services, Combined range is across the card as before.
- **Instant changes:** while the page reads the car, BYD Destroyer Services listens to the car's own change events for
  the gear, lights (turn signals, hazards, beams) and doors and windows, and says so on
  `content://com.gil.byd.destroyer.services.car/car_info`; the page then reads at once instead of on the next 2-second
  reading (which stays as a backup). Services stops listening about 15 s after the page stops reading.
- Settings (BYD Settings → Live cards → Car info → What it shows): a switch for each kind of information and their order
  (Change order; the small card keeps its own), the fuel in litres (on at first) or percent, and the colour and sunroof of the car's drawing (Cosmos Black without a sunroof at first). They are
  for the BYD Destroyer 05 only: the page and the card use them when the BYD Destroyer Services app says the car is one
  (`info`, `car_model`). Another car gets every part, the fuel in percent and the tyres without a drawing. What belongs to
  the Destroyer 05 is in `Destroyer05` (one in the extension, one in the module), and its preferences start with
  `car_info_destroyer05_`, so another car added later gets its own.
- The litres are worked out: the car reports the fuel in whole percents, of a 48 L tank, so they are right to about half
  a litre.
- Tyre pressure is in psi with two decimals; the car sends whole kPa. Tyre temperature (°C) shows under it when the car
  reports it. This needs BYD Destroyer Services 1.1.0 or newer (`tyre_temps`, API 6); 1.1.1 or newer puts them on the right tyres.
- Doors, tyre pressure and the driver window are confirmed on a BYD Destroyer 05, which doesn't report its other windows.
  Doors and windows are named by seat, for a left-hand drive car. Only what the car reports is named, and "All windows
  closed" needs all four. A tile is left out when the car reports nothing for it.
- On a BYD Destroyer 05 the open doors, hood and trunk are shown on the drawing (they swing open, with an orange edge),
  and in text too. The drawing's shape follows the car's own top view in its instrument cluster. With the doors closed the
  middle and rear pillars are black (the front ones are in the paint); they take the paint colour around a side's open
  doors. An open door shows the seats, goes under the car at its hinge, and the mirror turns with the front one.
  The sunroof is drawn when BYD Destroyer Services (1.3.0 or newer) says the trim has one (the Premium), unless the
  switch on the settings page was used.
  The wheels are blue, as in the instrument cluster. The drawing keeps room for its open doors and is made smaller rather
  than reach the tyres' texts. Its tile is a shade darker than the others, so that the car and its light stand out.
- The drawing's headlights follow the car (parking lights: the strip of the driving light; low beam: the light in front too, and the green
  low beam sign beside the title; high beam: more light, and the blue sign). This
  needs BYD Destroyer Services 1.1.0 or newer (`lights`, API 5); without a reading they are drawn off. Not
  confirmed on a car yet. The drawing can flash the turn signals too, with a moving arrow beside the nose (`lights`, 4th and 5th value), from BYD
  Destroyer Services 1.3.0 (API 7). Not confirmed on a car yet either.
- The font is the one Maps' own text uses, as on the music card.
- It is drawn with Jetpack Compose (Material 3 1.5.0). Compose can't be merged into Maps like the other code: Maps has
  its own, renamed copy, and Compose needs its own resources. So `prebuilt/livecards/` is a small package of its own.
  The patch puts it in Maps' assets, and `CardModule` copies it to Maps' private storage and loads it with its own class
  loader and resources. Only Android's own types cross between the two (`Entry` in the module). If it can't load, the
  card works as without it.
- After changing the module, run `prebuilt/livecards/build.sh` (needs the Android SDK, platform 37): it writes
  `patches/src/main/resources/livecards/livecards.bin`, which is committed. The release build also rebuilds it and
  commits the new one.
  The headlights' light in the drawing is a picture, made by `prebuilt/livecards/headlights.py`.
- Logcat tag: `MapsCarInfo`.

## BYD battery planner (Google Maps Automotive)

Maps' own electric-car planner (battery on arrival, "Arrive with", charging) with the car's battery, for BYD plug-in
hybrids (DM-i, such as the BYD Destroyer 05). Only Maps' own screens and elements: nothing is drawn by the patch.

- **The battery feed** (`EnergyFeed`): the Automotive build reads a car's energy model from the car maker's provider
  (`content://google_maps_energy/model`, with `android.car.permission.CAR_ENERGY`); a head unit without one has no
  electric car in Maps. The patch makes Maps see an electric car with a Type 2 plug (its demo vehicle's
  `demo_ev_connector_types` setting), create its energy-model listener for this app's own authority
  (Maps' package + `.mapsvoice.byd.energy`, served by `EnergyModelProvider`) without the car permission, accept that provider (every
  provider lookup in Maps goes through `EnergyFeed.resolveProvider`, which changes only this one; Maps looks among system
  apps only) and read the model from `EnergyFeed` (Maps' resolver refuses its own package). Every read of the demo
  setting is changed, wherever Maps reads it.
- **The model** comes from BYD Destroyer Services alone (owner, 2026-12-27: Maps should only read the values Services gives): `get_arrivals`
  (API 17, from 1.8.2.dev-8), read every 10 s; a reading is fresh for 30 s, then the model is withdrawn. It has the battery and its size, the car's
  weight, motor and charging power, the learned road load and drains, the A/C and the temperatures, always all of them (`EnergyFeed.NEEDED`).
  Maps has no figure of the car's and no fallback: with an incomplete answer there is no battery in Maps, and BYD Settings → EV/Hybrid says why.
  Maps must be allowed in BYD Destroyer Services. The choice is made once, when Maps' Application starts, so every hook agrees for the whole run.
- **Hybrid, battery and fuel on arrival** (owner, 2026-12-27: nothing about the hybrid is worked out or set in Maps). Maps' figure assumes the
  battery is the car's only power, so on a hybrid it counts down far below 0%. It is only used for how much energy the trip takes: the
  battery now minus it. What that leaves comes from BYD Destroyer Services (`get_arrivals`, API 17, read every 10 s): two lists, battery and
  fuel left by the percent of the battery's size a trip takes, from its Trip estimate and what it learned of this car
  (`EnergyFeed.arrival` looks it up). The level the car keeps (20%, or the driver's in Save), the engine's help, the fuel per kWh and
  the starting guess are all in Services. Every battery-on-arrival percentage Maps shows (guidance card, stops, search and place rows) comes
  from one value (BatteryOnArrivalInfo); at the end of its constructor the text passes through `HybridBattery.arrivalText`. The
  place card's "Arrive with" and "Return with" sentences are written by one helper (getString with the sentence and the percentage,
  found by those two string ids), whose result passes through `HybridBattery.arrivalSentence`. The mode the car is in (Auto, or
  Save with its level) is read by Services, so the lists change with it. Maps is said to show no figure below -99% (fangkampanat's notes; not checked): from there the trip may take more, so the
  fuel is shown as "≤".
- **Hybrid, charging stops**: Maps adds charging stops by itself on a route longer than the battery, when one Google flag
  is on. The flag's getter passes its value through `HybridBattery.daisyChain`: with **Don't add** (the default) it is
  off, Google's own state without automatic stops; chargers can still be searched and added.
- **How it is shown**: in the same battery-on-arrival text, after the battery: "🔋 25% · ⛽ 62%" (owner, 2026-12-27: the
  battery always first). Maps draws its own battery icon right after the text, where it would stand beside the fuel, so the
  battery has an icon of ours (`BatteryGlyph`, filled to its level) and Maps' is left out (`HybridBattery.arrivalIcon`; the value's
  hashCode is made null-safe for it). The pump is Maps' own local_gas_station icon in the text's colour (`FuelIcon`, a
  ReplacementSpan over "⛽︎", which shows where spans are lost). In the place card's sentences Maps shows its battery icon in a view at
  the row's start, before the words (owner's photo): `ArrivalRows` hides it once the row is on the screen and draws the icon
  beside the percentage; where it can't find it, the row stays as before.
  Hidden with BYD Settings → EV/Hybrid → Fuel on arrival.
- **Google's full model from the learned formula** (Services API 15, `EnergyFeed.Car.model`). Google's
  `VehicleEnergyModel` (the proto BYD's DiCarServer carries, `com.google.maps.automotive.proto`), as Maps 26.11 parses
  it (`afhe`) and sends it to Google with the route request (`dlp`): 1 vehicle {2 mass, 3 battery Wh, 4 capacity Wh,
  5 HVAC 1 off / 2 on (only when Services reports `ac_on`), 6 reference air density, 7 outside °C, 9 motor W, 10
  charging W}; 2 road load {1 constant N, 2 per m/s (0), 3 per (m/s)²}; 3 drivetrain losses, 7 per speed 0-50 m/s
  {1 m/s, 2 per power {1 W, sint32 zigzag, −100…150 kW; 2 loss W}}; 7 drain by outside temperature, −10…45 °C every 5
  {1 °C, 2 HVAC W, 4 total W}. Speeds are **m/s**: MG4Link's model (Cd 0.287 → ~0.4 N per (m/s)²) predicted within a
  few % with Maps, and BYD's own 128 and 420 files agree (their 81, 215 and 251 have ~13× too small a drag).
  From Services: `road_only_n` = 3.6 × ROAD, `road_quadratic_n` = 46.656 × SPEED, `aux_base_w`
  = BASE, `aux_ac_w_per_c` = AC; HVAC row = AC × max(1, T − set) when the A/C cools (as Services says),
  total = BASE + HVAC. The learned figures are at the battery, so driving loses 0; braking loses `loss_braking` (learned, goes with the car's
  regenerative braking setting). Stopping and speeding up again goes by the road's average speed: `loss_watts` at each of `loss_speeds` (0-50 m/s, 12 of
  them), added to the loss at every power. Until 1.4.6-dev.1 it was in the constant force, the same on every road: highways too thirsty, towns too light. Air density
  101325 / (287.05 · (T + 273.15)) at the sent outside temperature, so Google's drag stays as
  learned. Force × km / 3.6 + watts × hours equals Services' formula exactly (Services' LearningTest checks it).
  **Google's figure is checked** (`EnergyFeed.seen`): what Maps says a route takes (battery now minus its figure, from the guidance card, stops and
  search; not the place card's sentences or the server's alert) goes to Services with the next `get_arrivals` (`route_takes`). Services compares it with what the car then
  uses and corrects its lists. Maps itself corrects nothing. Whether Google adds stops of its own isn't known; the check covers either.
  `get_arrivals` always has these parts (a starting guess before 30 km are learned) and the car's weight, motor and charging power.
- **"Return with" turned off** (owner, 2026-12-27; BYD Settings → EV/Hybrid, on by default): Maps' sentence is recognized by the words of its own text
  (`CAR_EV_RETURN_WITH_BATTERY_TEXT`, in Maps' language) and gets an invisible mark; `ArrivalRows` hides the row that shows it, before it is drawn: the largest
  part of the card around it without other text, and its icon. Another text in the same row brings it back. A row that isn't found keeps the sentence. Not tried in a car.
- **Station shortcut**: the search card's shortcut row comes from one of three lists in Maps' server settings, the
  electric car's (charging stations), the plug-in hybrid's or everyone else's (fuel stations), picked by two questions to
  the vehicle: electric only? plug-in hybrid? With the planner on, Maps sees its demo electric car and shows charging
  stations. In the places that pick the row and its number of shortcuts (three in 26.11, found as the methods asking the
  hybrid question right where the electric-only question, answered no, branches to, all reading the same settings),
  both answers pass through `HybridBattery.shortcutElectric` / `shortcutHybrid`: **Fuel** answers no to both (the
  regular row), **Charging** yes to the first, **Automatic** (the default) keeps Maps' answers. Nothing else Maps asks
  the vehicle changes. Applies the next time the search card opens or Maps starts.
- **BYD Settings → EV/Hybrid**: **Off** (stock Maps), **EV** (Maps' planner as it is) or **Hybrid**; Off until you choose, the
  charging stops, and the **Station shortcut** (Automatic, Fuel or Charging, in every mode). On/off and the charging stops apply after Maps restarts (Maps reads the vehicle
  when it starts).
- Don't apply it together with another patch that feeds Maps the battery. Logcat tags `MapsEnergyFeed` and
  `MapsHybridBattery`.

## BYD GPS stability (Google Maps Automotive)

Based on fangkampanat's BYD GPS interval and BYD location flicker fix (GPLv3). Differences from his:

- **Where it hooks**: his patch changes the one 100 ms "gps" request in Maps' guidance code (found by its literal
  values). This one hooks Maps' location request wrapper itself, so every GPS request goes through `BydGps.interval`,
  whatever part of Maps makes it and however a Maps update writes it.
- **Which cars**: his asks every 500 ms on Android 10 BYDs only. This one uses 500 ms on DiLink 3 and, on other BYD
  head units, measures the rate the car delivers (a passive listener reads the fixes Maps already gets for 40 gaps,
  while Maps asks at its own rate) and uses it from then on; measured again every 30 days. Never slower than 1 s.
- **Flicker**: the same 3 s hold on a location-off broadcast, but a broadcast held back is cancelled as soon as
  location comes back, and it only runs on BYD head units.
- Logs to the patch log under `BydGps`.

## BYD navigation voice volume (Google Maps Automotive)

Based on fangkampanat's BYD navigation volume (GPLv3). Maps plays its voice and alert sounds with MediaPlayer, as
navigation guidance on the music stream, which DiLink routes by the media volume. Every `MediaPlayer.setAudioStreamType`
and `setAudioAttributes` call in Maps' code goes to `BydNavigationVoice` (his finds three calls by their log
messages), which gives the player BYD's navigation stream 14 when it has a volume range, checked once per process.
If the player refuses it, Maps' own call runs, and later calls skip stream 14. Logs under `BydVoice`.

With fangkampanat's own versions of these patches selected too, this one fails (his already changed the calls): select
one or the other.

## Display size (Google Maps Automotive)

Based on fangkampanat's **UI density**. Maps gets its own display density, for Maps only: other apps and the system
keep theirs. A lower density makes Maps' text and buttons smaller and gives the map more room. **BYD Settings →
Display size**: **System**, **200 dpi**, **180 dpi** or **160 dpi** (Maps restarts). With nothing chosen: 200 dpi on a
1920x1080 screen at 240 dpi (the BYD Dolphin's), the system's size elsewhere.

## MicroG-RE support (Google Maps Automotive)

What it does to Maps (`maps/microg/MapsMicroGPatch.kt`, runtime side `maps/MapsSupport`):

- **Name**: the app becomes `app.morphe.android.apps.maps` (the way Morphe renames YouTube Music) with everything
  Android keeps per app: its processes and task affinities, its own permissions, and every content provider name
  (also the three that don't start with the package, `google_maps_settings` and co., which would clash with stock
  Maps). Maps' shared user ID with phone Maps is removed. The names Maps' code uses (its `:horizon` process, those
  providers) are renamed in the code too.
- **Play services names**: every Play services package, permission, intent action, provider and the `com.google`
  account type in the manifest and in Maps' code points at Morphe MicroG 8.0 (`app.morphe`; MicroG 7 and
  older had `app.revanced`, and don't work with this patch). The location service is the
  exception: MicroG versions answer to Google's action or to their own, so `MapsSupport.locationAction` asks which
  one the installed MicroG has, each time.
- **Checks**: Play services' version and availability checks pass. The manifest tells MicroG the original package
  and Google's Maps certificate, which Google's servers accept for Maps' key.
- **Car service**: Android Automotive's car library (`android.car`) isn't on a BYD's plain Android. Each
  `Car.createCar` call in Maps goes through a bridge in `MapsSupport` that answers "no car service" without it.
- **System user**: on a device that says it is a car, Maps quits at start as user 0 (which Android Automotive keeps for
  itself). A BYD runs everything as user 0, so that exit is skipped.
- **Which MicroG**: MicroG 8.0 has another package name than 7, so both can be installed. The manifest says which one Maps
  uses, under a name that stays the same for every MicroG (`app.revanced.MICROG_PACKAGE_NAME`): MicroG 8.0 reads it to
  list the apps that still need the old one. Opened once, it copies the accounts and settings of MicroG 7.
- **Start-up check**: opening Maps says what to do if only MicroG 7 is there, if MicroG is missing or turned off (once per start), and logs
  under `MapsMicroG` when MicroG may not run in the background.

Tested with Maps 26.11 on the Android 17 emulator (map, tiles, onboarding) and Android 10 emulator (start-up,
onboarding, settings). On the x86_64 Android 10 emulator the map stays empty: MicroG's network library (Cronet)
exists only for ARM, so Maps there has no connection. ARM head units have it; Android 14 and up use Android's own.

Can't be combined with fangkampanat's Maps patches: nearly all of them depend on his MicroG patch, and the second
rename fails ("Expected com.google.android.apps.maps, found ...").

## Android 10 support (Google Maps Automotive)

Maps 26.11 has `minSdkVersion` 32. Its compiler (R8) therefore dropped every `SDK_INT` check for Android 12L and
below, so Maps calls Android 11 and 12 members directly and uses classes Android 10 doesn't have. The patch
(`maps/android10/Android10SupportPatch.kt`) lowers `minSdkVersion` to 29 and adds the **mapscompat** extension:

- `app.mapsvoice.mapscompat.Api`: a static shim for each Android 11/12 member Maps uses on a class Android 10 has,
  named `Owner_member` (the object as first parameter), `Owner_get_FIELD` or `Owner_new`. Each uses the real member
  where Android has it and an Android 10 fallback below its level (`Fallbacks`: insets from the system UI flags, the
  window size from the display, NetworkRequest capabilities read one by one, percent formatting, ...).
- Stand-ins for the classes Android 10 lacks, under their `android.*` names (`android.view.WindowMetrics`,
  `android.util.CloseGuard`, ...), with the members Maps uses. Android's own classes win where they exist, so newer
  Android never sees them.
- The patch rewrites every matching call, field read and `new` in Maps' code to the shim, whatever the call site.
  Members still without a shim are listed in the patch log, so a newer Maps shows what is missing.
- Cronet's telemetry (`android.net.http.EnableTelemetry`) is turned off in the manifest.

mapscompat is generated from what Maps 26.11 uses and built outside Gradle (Gradle can't compile `android.*` class
names): see `prebuilt/mapscompat/HANDOVER.md`; `build.sh` writes `patches/src/main/resources/extensions/mapscompat.mpe`.

## Files by Google

Moved to [files-by-google-for-byd-destroyer](https://github.com/darkfakinaway69/files-by-google-for-byd-destroyer).

## YouTube Music and Spotify

Their patches, **Live card: Now playing support** and **Assistant autoplay** included, are in
[ytmusic-spotify-for-byd-destroyer](https://github.com/darkfakinaway69/ytmusic-spotify-for-byd-destroyer) (until 1.2.9 those two were here). The Live card in Maps works with them under any
package name.

## Patch log

While on, it records everything the app writes to Android's log (including the patches' own messages and crashes)
into the app's storage, up to about 4 MB (the oldest part is dropped). Nothing is recorded while it is off.

"Last crash" on its screen shows only the newest crash (`LastCrash`), short enough for one photo.

## Releasing (developer)

Raise `version` in `gradle.properties` and push: GitHub builds and publishes the release, and Morphe Manager offers
the update.


## Code layout (developer)

Patches: `patches/src/main/kotlin/app/mapsvoice/patches/`. The code they add to the apps:
`extensions/extension/src/main/java/app/mapsvoice/extension/`. Folders, in both:

- `assistant/`: Assistant button (Maps).
- `settings/`: BYD Settings: `BydSettings` (the one row in Maps' Settings and its list) and `SettingsPage` (the
  panels, light or dark as the system is set). The patch side: `settings/BydSettingsRow.kt` (adds the row once, from
  whichever selected patch has settings).
- `livecard/`: the Live cards (Maps). Shared by every card: `MapCentre` (Maps' panels, moving the map aside) and
  `Spring` (motion), `PageDots` (the page indicators), `Order` (the orders chosen in the settings), `PullBar` (the bar beside an open card) and `SkipMotion` (the previous / next buttons' press animation). The patches: `livecard/LiveCardNowPlayingPatch.kt`.
  - `livecard/carinfo/`: Live card: Car info (the page's readings, its settings and the loader of its Compose module).
  - `livecard/nowplaying/`: Live card: Now playing (the card, its settings, the connection to the music apps).
  - `livecard/nowplaying/youtubemusic/`: `YouTubeLyrics` (YouTube Music's own lyrics, looked up by Maps).
- `maps/display/`: Display size (Maps): `DisplaySize`, based on fangkampanat's UI density.
- `maps/byd/`: BYD GPS stability and BYD navigation voice volume (Maps). `BydCar` says whether the head unit is a
  BYD and which DiLink.
- `maps/microg/` and `maps/android10/` (patches only): MicroG-RE support (with `GmsCoreNames.kt`, Play services' names) and Android 10 support (Maps); `maps/MapsCode.kt`
  holds what Maps' patches share. In the extension, `maps/MapsSupport` is MicroG-RE support's runtime side. Android 10
  support's code is the separate mapscompat extension in `prebuilt/mapscompat/`.
- `patchlog/`: Patch log.

Not in folders yet: Maps' voice and Home/Work
patches at the top; in the extension, `VoiceEngine*` and `SavedPlaces`
at the top.
