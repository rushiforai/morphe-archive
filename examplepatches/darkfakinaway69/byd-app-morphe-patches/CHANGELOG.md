# Changelog

## 1.5.5

### Changed

- **Live card: Now playing** opens only when music or the radio plays. Until then you see **Car info**. Paused music keeps its card; the radio's card closes a few seconds after the radio stops.
- **Car info:** the car's driving light is drawn as it really is, on or off. Needs BYD Destroyer Services 1.0.3 or newer.
- **Patch log** is easier to read: larger, light text on black, and only what the patches wrote since Maps last started. Its button shows earlier starts and all lines. Lines older than 2 days are deleted by themselves; the last crash stays.

### Fixed

- **Spoken directions** use the voice app you chose in **BYD Settings → Voice**, also when it needs a moment to speak. Maps waits up to 6 seconds for it before it plays Google's recorded phrases.
- **Radio:** the card stays still and keeps the station's name.
- **Live card: Now playing** keeps the title, the artist and the cover when you pause the music.
- **Live card: Now playing** is light or dark like the map when it is closed too.
- **Lyrics** also come when Spotify or YouTube Music was still starting as Maps opened.

## 1.5.5-dev.1

Test version.

### Fixed

- **Spoken directions** use the voice app you chose in **BYD Settings → Voice**, also when it needs a moment to speak. Maps waits up to 6 seconds for it before it plays Google's recorded phrases.

### Changed

- **Patch log** is easier to read: larger, light text on black, and only what the patches wrote. **All lines** shows the rest.

## 1.5.4

### New

- **BYD Settings, the live cards and their messages follow the car's language:** English, Español, Русский, 简体中文, Português (Brasil), ไทย and Bahasa Indonesia.

## 1.5.3

### New

- **Faster Maps:** less work for the processor, and Maps opens faster. The first starts after an install are slow. Map flashes black? Turn off **BYD Settings → Performance → Lighter map drawing**.
- **Live card: Now playing** works with any music app and the car's radio. **Allow ADB access** on its settings page for the radio and for unpatched apps, such as YouTube Music and Spotify.
- **Voice volume** in **BYD Settings → Voice**: **Navigation volume** (default) or **Media volume**. **Test voice** uses it too.

### Changed

- **Patch log** is now in **BYD Settings**, without an icon in the app list, and shares its log as a text file. The patch is selected by default and records nothing until you turn it on.
- **Live cards** close in **BYD Destroyer Launcher's** split screen and open again when Maps has the whole screen.
- **Saved Home and Work** handle requests more reliably while Maps starts.
- Clearer texts in **BYD Settings**.

### Removed

- **BYD vehicle icon.** Maps shows its own arrow while navigating.

## 1.5.3-dev.9

Test version.

### Fixed

- Maps' voice and **Test voice** now play on the car's navigation volume the same way as BYD Destroyer Assistant.

### Changed

- **Speak from** is now **Voice volume**, with **Navigation volume** (default) and **Media volume**.

## 1.5.3-dev.8

Test version.

### New

- **Speak from:** choose the **driver's side** (default, the car's navigation volume) or **all speakers** (the media volume) in **BYD Settings → Voice**.

### Changed

- **Test voice** comes from the same speakers as the directions.
- **Faster Maps** says that the first starts after an install are slow.

## 1.5.3-dev.7

Test version.

### Changed

- **Saved Home and Work** handle requests more reliably while Maps starts.
- Clearer texts in **Display size**, **GPS** and the restart question.

## 1.5.3-dev.3

Test version.

### Fixed

- **Live cards** close in **BYD Destroyer Launcher's** split screen and open again when Maps has the whole screen.

## 1.5.3-dev.2

Test version.

### Removed

- **BYD vehicle icon.** Maps shows its own arrow while navigating.

## 1.5.3-dev.1

Test version.

### New

- **Faster Maps:** draws the map with less work for the processor, and has Android prepare Maps once after each install, so it opens faster. Map flashes black? Turn off **BYD Settings → Performance → Lighter map drawing**.

### Changed

- **Live card: Now playing** redraws its progress bar only when it moves.

## 1.5.2

Small update. No need to patch again unless you want these.

### Changed

- **Patch log** is no longer selected by default. It is for the developer only.
- **GPS counter** runs only while Patch log is recording, so Maps does less in the background.

## 1.5.1

For the battery planner: **BYD Destroyer Services `1.8.2` or newer**.

### New

- **Hybrid: warnings follow the fuel.** Maps warns, in writing and by voice, only when the fuel won't last, and its button searches gas stations. No charging stops are added.
- **Hybrid: a trip you can't make shows 0% battery and 0% fuel.** Far trips show battery and fuel too.
- **Full EV:** Google's battery warnings and charging stops, as they are.
- **Clearer EV/Hybrid settings:** choose **Off**, **Google Maps original** or **BYD Destroyer Services**. The last one follows your car, Full EV or Hybrid, and shows only what matters for it. **Low range warnings** can be **By fuel** or **Like an EV**.
- **GPS counter in the log:** once a minute, how many GPS positions the car gives and how many reach Maps. Needs the **Patch log** patch with recording on. It never logs where you are.

### Changed

- **Live card: Car info** follows the car model, colour and sunroof set in BYD Destroyer Services, with a finer drawing of the Destroyer 05.
- **Live card: Car info** shows the driving style (**Eco**, **Normal** or **Sport**) beside EV / HEV. Needs the newest BYD Destroyer Services `1.8.8`.
- **Live card: Now playing** comes in 1/3 and 2/3, and its settings are shorter.
- **Live cards in portrait:** Now playing fits narrow screens better.

### Fixed

- **Now playing finds YouTube Music's lyrics much more often.** It could pick a live show, a cover or another song by the same artist. Now the title and artist must match, live and fan videos get the song's lyrics too, and it tries more than one result.
- **BYD vehicle icon:** a newly picked vehicle was ignored until Maps was reopened. Maps now asks to restart after you pick one.
- **Restart now** opens Maps again. On Android 10 it closed Maps and left it closed (EV/Hybrid, Display size and Navigation voice engine too).

## 1.5.1-dev.5

**Test version.**

### Fixed

- **Hybrid with "Don't add" charging stops:** Maps no longer says the battery isn't enough, and no longer offers "Add charging stop". That warning came with the route and was never covered by this setting.
- **"Don't add" works again from the start** (broken since `1.5.1-dev.1`): Maps reads it while starting, before BYD Destroyer Services had said the car is a hybrid.

## 1.5.1-dev.4

**Test version.**

### Fixed

- **Maps crashed in portrait** when the 2/3 Now playing card showed alone (`1.5.1-dev.3` only): working out the card's width and height went round in circles.
- **Now playing, 2/3 in portrait, shows its lyrics again:** the line being sung and the next one, both whole.
- **The improvements of `1.5.0` are back.** The `1.5.1` test versions were built without them: two portrait cards at full width, whole lyric lines, and "Fuel use" and "Tyres" on Car info.

## 1.5.1-dev.3

**Test version.**

### Fixed

- **Portrait Now playing overlap:** on narrow solo portrait cards, uses the compact cover size and respects the card's minimum expanded height so the cover art no longer overlaps the app icon or progress bar, and the title/artist stay readable.
- **Car info settings subtitle:** changed `"Car colour and sunroof"` under Appearance to `"Car model"`.

## 1.5.1-dev.2

**Test version.**

### Changed

- **Car model, colour & sunroof moved to BYD Destroyer Services:** the Maps Car info live card now follows `car_model`, `car_colour` and `has_sunroof` from Services (API 18; falls back to Cosmos Black on older Services). Removed the duplicate colour and sunroof pickers from Maps' Car info settings page.
- **Soft Ridges hood shading:** updated the Destroyer 05 drawing to match Services (subtle sculpted shading along the real hood creases instead of thick flat stripes).

## 1.5.1-dev.1

**Test version.**

### Changed

- **BYD Settings → EV/Hybrid mode choices reworked:** now **Off** (no battery or range calculations in Maps), **Google Maps original** (Google's built-in range calculator as it is), or **BYD Destroyer Services** (automatically follows Full EV or Hybrid from Services, no separate EV/Hybrid toggle to get out of sync).
- Existing installs that used `EV` or `Hybrid` migrate automatically to **BYD Destroyer Services**.
- In **BYD Destroyer Services** mode, Full EV cars (like BYD Seagull) hide fuel-only options and keep Google's charging stops active, while Hybrid cars keep the battery/fuel arrival and charging-stop options.

## 1.5.0

**This is the first real stable version.** The versions before it were really beta versions, so please update to this one.

It needs **Morphe MicroG `8.0` or newer** and, for the battery planner, **BYD Destroyer Services `1.8.2` or newer**.

### Changed

- **Live cards in portrait: two cards now use the whole width too.** Maps' zoom buttons and the Google logo move up above them, as they already did for one card, and go back when the cards close.
- **Live card: Car info in portrait** now says "Fuel use" and "Tyres", the words of BYD Destroyer Services, instead of "Fuel economy" and "Tires".

### Fixed

- **Live card: Now playing, 2/3 in portrait.** The next line of the lyrics was cut in half and faded away. Both lines now show in full.

## 1.4.8

### Changed

- **Live card: Car info, 1/3 in portrait.** Fuel economy (last 50 km and average) and the pressure of the four tires now have cards of their own beside the battery and the fuel, where the card is wide enough.
- **Live card: Now playing, 1/3 in portrait.** The lyrics are beside the title, larger and with the next line, instead of squeezed in above the buttons.
- **Live card: Now playing.** A song without lyrics now keeps the card at 1/3, as the larger sizes would be mostly empty. The card goes back to your size when a song has lyrics. With two cards in landscape, Car info gets the larger part meanwhile. If you turned lyrics off, nothing changes.

### Fixed

- **Live cards in portrait: one card alone really uses the whole width now.** In `1.4.7` Maps' search box kept the zoom buttons and the Google logo from moving up, so the card stayed narrow and the Fuel economy card didn't show.

## 1.4.7

### Changed

- **Live card: Car info in portrait.** Fuel economy (last 50 km and average) now has a card of its own beside the car, and the car's panel is shorter. On a narrower screen or with large text it stays in the bottom row.

### Fixed

- **Live cards in portrait: one card alone now uses the whole width.** It was squeezed in between Maps' zoom buttons and the Google logo. They now move up above the card and go back when it closes. Two cards stay side by side as before.
- **Live cards in portrait: the page dots no longer cover the card.** They showed for a moment on top of the tyre pressure or the song title. They are now smaller and sit in the empty strip along the card's top.

## 1.4.6

**Before you update:** this version needs **Morphe MicroG `8.0` or newer** and, for the battery planner, **BYD Destroyer Services `1.8.2` or newer**.

### Added

- **Live cards: a layout of their own in portrait.** With the screen upright, the cards lie at the bottom of the map and are only as tall as what they show, instead of a narrow strip stretched over the whole height. The music card and Car info show **side by side**; one card alone uses the width of the screen: **Car info** with the car on its side, larger, and the fuel use in the row of the gears, and the music card with its lyrics beside the cover. The map moves up, so your position stays in view. While navigating, Maps' trip card (your arrival time) and its buttons move up, above the cards. The cards never lie on anything of Maps'; without enough room they turn small, or close to their tab until there is room again. Pull the bar above the cards **down** to close them. Portrait has the sizes `1/3` and `2/3` and remembers its own. Landscape is unchanged.
- **BYD Settings → EV/Hybrid → "Return with" on a place:** choose Hide to have only "Arrive with" on a place's card.
- **BYD Settings → Live cards → Cards at the bottom in portrait:** turn it off to have the cards at the side in portrait too, as before.

### Changed

- **MicroG-RE support: now for Morphe MicroG `8.0` or newer.** MicroG 8.0 has a new name (`app.morphe.android.gms`), so Maps has to be patched again for it. Install MicroG 8.0 next to the one you have and open it once; it copies your accounts and settings from MicroG 7. Then patch and install Maps. This Maps doesn't work with MicroG 7 or older, and says so when it opens. Keep MicroG 7 as long as other apps need it.
- **BYD battery planner (Hybrid): the battery and fuel on arrival now come from BYD Destroyer Services**, with the same calculation as its Trip estimate, what it learned of your driving and the mode the car is in (Auto, or Save with its percentage). Maps only shows them. With an older Services, Maps shows no battery, and BYD Settings → EV/Hybrid asks for the update.
- **BYD battery planner: closer to your real driving.** Stopping and speeding up again now counts by the speed of the road (much in town, little on a highway), and what braking gives back is what your car was learned to give back. BYD Destroyer Services also compares Google's estimate for a route with what your car then really uses, and corrects the battery and fuel on arrival.
- **BYD battery planner (Hybrid): the battery always comes before the fuel**, each with its icon right before its number ("🔋 23% · ⛽ 46%"), in the trip card, the search list and the place card.

### Fixed

- **BYD battery planner (Hybrid): the place card's battery icon** stood at the start of the row, before the words. It is now beside the percentage: "Arrive with 🔋 20% · ⛽ 44%".

## 1.4.5

### Changed

- **Live card: Car info.** The BYD Destroyer 05's drawing now has a file of its own, the same one BYD Destroyer Services uses, so the car always looks the same in both. The card looks as before.

## 1.4.4

### Fixed

- **Live cards: split screen.** With Maps beside another app, the open cards pushed Maps' search box and navigation card off the screen. The cards now stay closed (the tab at the screen's edge) in split screen and open again, as they were, when Maps is back in full screen.
- **Live card: Car info follows Dusty Nebula.** Maps didn't know **Dusty Nebula**, the default theme of BYD Destroyer Services since `1.7.1`, and showed the bluer **Nebula** instead. Its settings page and the card's background while it changes shape now follow the chosen theme too.

## 1.4.3

### Added

- **Live card: Car info (`3/3`):** Added the **Fuel use** card directly below **Vehicle status** — all three cards (**Battery & Fuel**, **Vehicle status**, **Fuel use**) fit on `3/3` without scrolling. **Last 50 km** appears first, followed by **Average**, with larger `bodyMedium` labels and `titleLarge` bold numbers (plus measured real fuel use on the title row when available).
- **Live card: Car info (all sizes):** Added a compact **`EV` / `HEV` drive mode pill** centered between `P R N D` and `Range`, reading the existing `drive_mode` field from BYD Destroyer Services with zero extra polling or overhead.

### Changed

- **Live card: Car info (`3/3`):** Renamed `"Tyre pressure and temperature"` to **`Vehicle status`**.
- **BYD Settings → Live cards → Car info:** Removed the obsolete "Shown on the card" / ordering toggles. Settings now show only the live car preview, **Car colour**, and **Sunroof** in a balanced two-column layout.
- **README screenshots:** Updated the Car info `1/3`, `3/3`, and settings screenshots to show the new **Vehicle status**, **Fuel use**, **`EV` / `HEV` pill**, and simplified settings dialog.

## 1.4.2

### Changed

- **Live card: Car info (`2/3`):** Replaced the 2×2 tyre tiles on BYD Destroyer 05 with the **horizontal car drawing** and all live animations (doors, hood, trunk, headlights, tail lights, turn signals, rear fog lamp), fixed light indicator slots at top center, and corner tyre readouts matching `3/3` typography (`bodyMedium` labels and `titleMedium` bold values).
- **Live card: Car info (`2/3` & `3/3`):** Restored the cool slate-blue/dark gradient background (`destroyer05Ground` / `destroyer05GroundHorizontal`, matching BYD Settings) so the headlight glow is clearly visible on light cards.
- **README screenshots:** Updated the Car info `2/3` and `3/3` screenshots to show the horizontal car view, restored gradient, real launcher icon, and Google Sans font.

### Fixed

- **Live cards: Google Sans font missing in release builds.** Added `keep.xml` so R8 keeps `google_sans_400`, `google_sans_500`, and `google_sans_700` inside `livecards.bin`; all live cards now render with Google Sans as intended.

## 1.4.1

### Changed

- **Live card: Car info:** Always displays BYD Destroyer Services' actual launcher icon (matching YouTube Music and Spotify) instead of a hardcoded steering wheel vector; hides the top icon row on `2/3` as well as `1/3` (shown on `3/3` only) for extra vertical room.
- **README screenshots:** Replaced outdated Now playing and Car info screenshots with fresh live captures (`1/3`, `2/3`, `3/3`, and **Split view**).

### Fixed

- **Live card: Car info (`240 dpi` / split view):** Prevented the `2/3` tyre tiles and `1/3` gear circle (`D`) from clipping by adding bottom padding to `GearAndRangeRow`, adjusting `TyreTiles` spacing, and raising `CAR_THIRD_DP` from `180` to `204`.

## 1.4.0

### Changed

- **Breaking — updated for the new BYD Destroyer package names:** Updated all references from `com.overlay.byd.destroyer.*` to **`com.gil.byd.destroyer.services`** and **`com.gil.byd.destroyer.assistant`**.
- **Action required:** Update **BYD Destroyer Services** to **`1.6.0+`** and **BYD Destroyer Assistant** to **`1.1.0+`**, and **re-patch Google Maps** (as well as YouTube Music and Spotify) — older versions will stop working.

## 1.3.6

### Fixed

- **Live cards: opening and closing split cards from the edge tab.** Fixed the animation so the music card and Car info card each animate directly in their actual top/bottom slots with separate rounded backgrounds, instead of sliding the music card at the bottom over one solid dark box.

### Changed

- **Live cards: cleaned up legacy internal size naming.** Renamed leftover `small`/`big`/`compact`/`medium` identifiers to `third`/`two_thirds`/`full` (`expanded`) across `NowPlayingCard`, `NowPlayingSettings`, `CarInfoCard`, and `CarCard`, and removed unused legacy preference and bundle fallbacks.

## 1.3.5

### Fixed

- **Live card: restored mini-card separation across all 22 colorways.** Separated the outer card surface (`surfaceContainer`) from the Battery, Fuel, and Tyre mini-cards (`surfaceContainerHigh`) in both light and dark modes.

## 1.3.4

### Added

- **Live card: all 22 BYD Destroyer Assistant colorways.** Supports every theme from BYD Destroyer Services `1.5.3+` (`Nebula`, `Aurora`, `Prism`, `Sapphire`, `Scarlet`, `Tangerine`, `Gold`, `Lime`, `Emerald`, `Cyan`, `Blue`, `Violet`, `Magenta`, `Purple`, `Pink`, `Red`, `Orange`, `Yellow`, `Green`, `Teal`, `Sky`, and `Mono`).
- **Live card: dynamic steering wheel icon.** The top-left steering wheel badge on the **Car info** card now updates its gradient to match the active theme (the app's launcher icon remains unchanged).

## 1.3.3

### Changed

- **Live card: Car info matches the active theme throughout.** Removed the blue-grey gradient behind the Destroyer 05 drawing so the tyre card matches the other flat tiles, and tinted the car's tyres with the active theme's primary colour (**Nebula**, **Aurora**, or **Prism** from BYD Destroyer Services).

## 1.3.2

### Changed

- **Live card: Car info colorway syncs with BYD Destroyer Services.** Reads the `theme` choice (`nebula`, `aurora`, or `prism`) from BYD Destroyer Services `1.5.1+` and applies the matching light/dark Material 3 palette from **BYD Destroyer Assistant** (falls back to **Nebula** when unset).

## 1.3.1

### Added

- **Live cards: three sizes for every card, a third, two thirds and the full height.** The music card and Car info have the same three heights (and every card to come will): a third, the gap between two cards and two thirds make the full height, so one card and two cards line up. **A tap on a card** goes to the next size (a third → two thirds → full → a third). With **two cards**, one has the third and the other the two thirds; **a tap on the one with the third** gives it the two thirds (dragging the line between them does the same; holding it still swaps them). The **music card at two thirds** has cover, title, progress and controls (no like, shuffle and repeat row, no lyrics). **Car info at a third** has the same top row as its other sizes and fills the card with battery and fuel tiles and, beside them, two small tiles one above the other: the gear and the combined range. **At two thirds** its tyres are on a small card with the car lying across it (the light signs above the car, each in its own place, so one coming on never moves the other), and nothing else peeks in below.
- **Live cards: the same top row on every card**: the app's icon in the same place and the buttons and X at the same spots on the music card and Car info.
- **Live cards: Google Sans everywhere.** The cards bring their own Google Sans (Flex, Open Font License) instead of borrowing Maps' font, which on the car wasn't always Google Sans.

- **New patch: BYD vehicle icon.** Your vehicle instead of the arrow while navigating, as phone Maps offers it: Google's 3D **car**, **truck** or **SUV**, chosen in **BYD Settings → Vehicle icon** (the arrow until you choose). The car version of Maps has Google's models and their drawing inside but no screen to choose one, and Google's switch for it is off there; the patch turns it on when a model is chosen. Maps downloads the model from Google once (needs the internet) and shows it the next time navigation starts.
- **Live card: Car info:** its title row is like the music card's: **BYD Destroyer Services' icon**, no "Car info" title.
- **BYD battery planner (Hybrid): the low-battery alert** ("Arriving with 6% battery", with Add charging stop) follows the level the car keeps and shows the fuel, like every other battery figure (it came as ready text from Google, so it was missed).
- **Live cards: two cards at a time.** The music card and Car info can show together, one above the other on the card's side. The new **split button** (two boxes, in the music card's top row or Car info's title row) adds the other card. Drag the **line between them** to share the height (it snaps to a third, a half or two thirds; double-tap it for half), and **hold** it to swap which card is on top. A card's **X** takes just that card away; the other gets all the room. Each card turns small by itself when its part is too short. With too little room for both, the music card shows alone until there is room again.
- **Live card: Car info:** the car's drawing shows the **tail lights**, a glowing red line along the back right at the car's outline, when the position lamps or the beams are on. The front driving lights are always lit, as on the Destroyer 05. Needs BYD Destroyer Services 1.5.0.dev-5 or newer (dev-2 to dev-4 reported the position lamps as always on).
- **Live card: Car info:** the car's drawing shows the **rear fog lamp** (rear left: a short, wide red glow on the ground, starting right at the car's end) when it is on, with room below the car for its glow. Needs BYD Destroyer Services 1.5.0.dev-4 or newer. The front position lamps show as always on with that version, as they are on the Destroyer 05.
- **BYD battery planner learns from your driving:** BYD Destroyer Services 1.5.0 (test version 1.5.0.dev-1) learns the car's real battery use per km on electricity and fuel use in hybrid mode. Maps then plans with them: its battery model is scaled to the learned Wh/km, and the fuel on arrival uses the learned figures instead of the car's ranges. Until Services has 20 km on electricity (30 km in hybrid), everything works as before.
- **BYD battery planner: fuel on arrival** (Hybrid): before Maps' battery on arrival, the fuel left, as "⛽ 62% · 25%" (fuel first, so Maps' battery icon sits next to the battery; a plain pump in the text's colour), wherever Maps shows the battery on arrival. The fuel also drops for the engine's help on km the car counts as electric, once BYD Destroyer Services 1.5.0.dev-2 has learned it. What the trip needs below the level the car keeps is made by the engine; it is turned into fuel with the car's own electric range and fuel range from BYD Destroyer Services, so it follows how the car has been driving. BYD Settings → Battery → Fuel on arrival (Show at first). Not yet tried while driving.
- **BYD battery planner: Station shortcut** in BYD Settings → Battery: the search card's shortcut finds **Fuel** stations or **Charging** stations, as you choose. **Automatic** (the default) keeps Maps' own choice: charging stations while Battery is on (Maps then sees an electric car), fuel stations when it is off. The planner itself is unchanged. Applies the next time the search card opens or Maps starts. Patch Maps again.

### Changed

- **Live cards: sizing and motion.** Individual toggles for `1/3`, `2/3`, and `3/3` in BYD Settings; smoother continuous transitions between sizes and split view; dragging a split card all the way past `1/3` closes it and gives the other card the full height; fixed lyric area space on the `1/3` music card so text never shifts when lines wrap.
- **Live cards: the new look** (the mockup chosen on 2026-12-21). **One layout at every size** for both cards, only the middle changes:
  - **Top:** the app's icon, a **pill** in the middle and the page dots at the right. **No buttons** there any more (no X, split, layout or lyrics button).
  - **Music:** the **cover beside the title and artist**, the **lyrics** filling the middle (at two thirds too; at a third the line being sung, wrapping onto a second line), and at the bottom the seek bar and **play/pause, previous, next**. No like, shuffle and repeat row.
  - **Car info:** **battery and fuel** side by side; the middle shows nothing at a third, the **four tyres as tiles** at two thirds and the **tyres around the car** at the full height; at the bottom always the **gear (P R N D) and the range**.
  - **Tap** a card to change its size (a third → two thirds → full), **swipe it sideways** to switch between music and Car info, **pull the bar beside it** to close it.
  - **Closed**, a card is a **tab at the screen's edge** showing what is inside: the song's **cover and play/pause**, or Car info's **battery and fuel**. Tap it to open the card again.

- **Live card: music:** one album art look, the **cover** (no more backdrop look, layout button or Layout setting). The **seek bar** is a plain line (no wave) with a round **handle** to drag, on a taller strip that is easier to catch, and with more room between it and the play/pause button.
- **Live card: Car info:** a **solid, bigger fuel icon**, easier to spot at a glance (the battery's bolt is as big). The car's drawing shows the **rear fog lamp's** glow **longer** behind the car, so it is easy to notice.

- **Live cards: motion.** Showing the second card slides it in from the line between the cards while the first gives up its room (no more black box for a moment); changing size no longer shows the old and new contents doubled over each other, and two thirds ↔ full just resizes the music card.

- **BYD vehicle icon** no longer stops the whole patching when it can't find its place in this Maps (it failed on the car with "asks no yes/no question"): it is then left out, the arrow stays, and the patch log says why. It also looks for that place in more of the forms Maps' code can take.
- **BYD Settings:** the **Battery** page is now **EV/Hybrid**. Its mode (Off, EV, Hybrid), charging stops and station shortcut only apply after Maps restarts: changing one now asks **Restart Maps?** (Restart now / Later) instead of needing a force close. Checked every other BYD Settings choice: Voice engine and Display already asked; the rest apply by themselves (Live cards at once, GPS and Vehicle icon from the next navigation, the navigation voice from the next spoken direction).
- **Live card: Car info:** its title row no longer has the shortcut to BYD Destroyer Services (the split button is there instead).
- **Live cards at a higher dpi (240):** the large card, music or Car info, stayed small for good: the large music card needed room for 2-3 lines of lyrics and a 112 dp cover, more than Maps leaves at that density. On a short room it now shows one line of lyrics and a smaller cover instead of turning small.
- **Live cards: the Car info page at other screen densities:** it chose its size by the music card's least height (cover, lyrics, controls), so with Maps at a higher dpi (240) it stayed small for good and couldn't be made large. It now has its own, smaller least height; the music card's is measured again when the density or text size changes.
- **Car drawing:** the rear fog lamp is a soft red glow only (no red strip), and the tail light sits further in from the back edge.
- **BYD battery planner:** the battery level the car keeps is **20%** unless chosen otherwise (the Destroyer 05 keeps 20% in Auto).
- **Live card: Car info:** the fuel shows as a **percent** only, like the battery (no litres beside it, and no setting for them).
- **Live card: Car info, the car's drawing:** the **tail lights** follow the back of the car, just inside its outline; the **rear fog lamp** is a small lamp with a short red light behind it, over the tail lights, and its **sign** (amber) shows beside the headlights' sign. **Turn signals and hazards** light **in sequence**, from the inside out. The car no longer moves in the card when the headlights come on (the signs' row keeps its height).
- **BYD battery planner: Google's full energy model from your driving.** With BYD Destroyer Services 1.5.0.dev-9, Maps gets the learned figures in Google's own parts instead of one road load squeezed to fit: the **road load** (rolling and traffic, plus the air drag, per (m/s)², the unit Google uses), the car's **own load and the A/C as watts over the trip's time** (so a slow, jammed trip costs more per km, as it really does), a table of the A/C's draw **by outside temperature** (from how far it is above the set temperature), the **outside temperature** itself (it was never sent, so Google took 0 °C) with the air density for it, whether the A/C is on, and a drivetrain table (braking gets back 70%; driving loses nothing more, as the learned figures are measured at the battery). Before anything is learned, the car's published figures go with typical losses (12%) and loads (250 W, 100 W per °C of A/C). Older Services versions work as before.
- **BYD battery planner: fuel on arrival** uses the fuel Services learned per kWh with the battery at the kept level (1.5.0.dev-8 and newer) when it has it: what Maps' battery figure goes below that level, over the learned Wh per litre.
- **BYD battery planner:** with BYD Destroyer Services 1.5.0.dev-7, Maps plans with the **road load learned from your driving** (speed, traffic, the car's own load and the A/C as it is now) instead of a scaled estimate.
- **Live card: Car info:** its parts (battery and fuel, gear and range, fuel use, distance, doors and windows, the tyre card) are now shared with BYD Destroyer Services 1.5.0.dev-6, whose Car section shows exactly the same card from the same values. Nothing changes on the card itself.

### Changed

- **Live card: Car info's icon** is now BYD Destroyer Services' steering wheel on its own (no tile behind it), drawn from Services' own vector in the card's text colour: dark by day, white at night. Needs BYD Destroyer Services 1.5.0.dev-16 or newer (older ones show their app icon).

### Fixed

- **BYD vehicle icon:** found Google's `isEnabled` check in Maps `26.11.300005.E` when it is evaluated before the `"NavatarDisplayer:"` debug text, so the patch now applies cleanly instead of being skipped.
- **Live card: music (1/3 size):** aligned the playback buttons' bottom spacing with the 2/3 and 3/3 cards (`14 dp`).
- **Live cards: two cards at a time** could no longer be opened: the new look took away the buttons, the split button with them. Now **hold a card** (a long press) to show the other card too, music and Car info one above the other; with two cards, holding one leaves just that one.
- **Live cards: the closed Car info tab** showed music notes instead of its battery and fuel signs (the bolt and the pump weren't in the card's list of symbols).
- **Live card: Car info at a third** has no icon row any more, like the music card at a third: the cards are the same, only their contents differ.

- **BYD battery planner (Hybrid): fuel on arrival disappeared** near the kept level: the car's electric range reads 0 km there, and with nothing learned yet the fuel couldn't be worked out. It now uses BYD Destroyer Services' starting figure (2.9 kWh of driving per litre) until the car's own is learned.

- **BYD battery planner (Hybrid):** the place card's "Arrive with …%" and "Return with …%" now also stop at the level the car keeps, with the fuel after them ("Return with 25% · ⛽ 52%"). They counted down as for an electric car (your photo: "Return with 9%").
- **Live card: Car info:** the gear's circle (D) is round again: the letters share the tile's width, and the circles shrink to fit a narrow tile.
- **BYD battery planner** failed to apply in 1.3.1-dev.1 and dev.2 ("The shortcut-row choices … read no settings class in common"): its check for the station shortcut didn't see Maps' settings reads. Fixed.
- **Live card: Now playing:** tapping **like** on Spotify no longer starts the song again. The card took Spotify's "Start radio" action for like (its id, START_RADIO, has "star" in it), so a tap started a radio from the song. Actions are now matched by whole words, and Spotify's Liked Songs action (ADD_TO_COLLECTION / REMOVE_FROM_COLLECTION) is found by name. Patch Maps again.

## 1.3.0

### Added

- **Live card: Now playing:** with several copies of YouTube Music or Spotify installed, choose the one the card uses in BYD Settings → Live cards → the card → **App**. Each copy is listed with its version and package name; **Automatic** (the default) uses a renamed (patched) copy before the original, the newest first.

### Removed

- **YouTube Music and Spotify patches:** Live card: Now playing support and Assistant autoplay moved to [ytmusic-spotify-for-byd-destroyer](https://github.com/darkfakinaway69/ytmusic-spotify-for-byd-destroyer) (Spotify 1.1.0, YouTube Music 1.2.0; until 1.2.9 they were here), with the rest of Spotify's patches. Patch the music apps from that source; this one now patches only Google Maps Automotive.

### Changed

- **Live card: Now playing:** YouTube Music and Spotify are found the same way as BYD Destroyer Assistant finds Spotify: by their known names (`com.spotify.musia`, `app.morphe.spotify.music` and the others), any `com.spotify.*`, `app.morphe.spotify.*` or `*.spotify.music` name, any name with `youtube.music`, or by their player under any name.

## 1.2.9

### Fixed

- **Live card: Now playing** also finds a Spotify named `app.morphe.spotify.…` (such as `app.morphe.spotify.music`), like the BYD Destroyer Assistant, besides `com.spotify.…`. Patch Maps again.

## 1.2.8

### New

- **Live card: Car info:** the **gear** (P R N D) in a tile beside Combined range, like Battery and Fuel. Needs BYD Destroyer Services 1.4.10.
- **Instant updates:** the gear, turn signals and hazards, lights, and doors and windows change on the card the moment they change in the car, instead of up to 2 seconds later. Needs BYD Destroyer Services 1.4.10.
- **BYD battery planner** (from the 1.2.8 test versions): Maps' own electric-car planner, fed with the car's battery and battery size from BYD Destroyer Services (Dynamic 8.3 kWh, Premium 18.3 kWh, or your own). BYD Settings → Battery chooses **Off** (stock Maps, at first), **EV** (Maps' planner as it is) or **Hybrid** (battery on arrival stops at the level the car keeps instead of going far below 0%; Maps adds charging stops only if you choose). In Hybrid, when the car is in its **Save** energy mode, battery on arrival stops at the level set in the car (read from BYD Destroyer Services); in **Auto**, at the level you choose in BYD Settings → Battery (not yet tried while driving). Turning it on or off applies after Maps restarts. Don't use it together with another battery patch. Needs BYD Destroyer Services 1.4.9 or newer.

### Changed

- **Google Maps Automotive 26.11.300005.E** is now the recommended version (26.11.300002.E still works).

## 1.2.7

### Removed

- **Spotify from BYD Multi Patcher** (`com.spotify.musia`, 9.1.82 and 8.9.76) is no longer supported. Spotify is supported only as Spotify 9.2.14 with [ytmusic-spotify-for-byd-destroyer](https://github.com/darkfakinaway69/ytmusic-spotify-for-byd-destroyer).

## 1.2.6

### Changed

- **Live card: Now playing support:** the patched YouTube Music and Spotify do much less work for the lyrics: they look again just as the next line starts, instead of five times a second, so the line also changes right on time. Patch them again to get this.
- Tidier code inside the Live card.

## 1.2.5

### Fixed

- **Live card:** Maps no longer keeps its closed screen in memory.
- Unused code removed.

## 1.2.4

### New

- **Live card: Now playing** shows **Spotify's own lyrics** (Spotify 9.2.14), scrolling with the song when Spotify has them timed. Patch Spotify again with **Live card: Now playing support**: it asks Spotify's own lyrics service (no sign-in or token needed) and passes the lyrics to Maps. The card's lyrics button works as for YouTube Music.

## 1.2.3

### Changed

- The Spotify 9.2.14 patches (**Package name**, **Sign-in on head units**, **Song on the BYD instrument cluster**, **Player location**) moved to their own patch source: [ytmusic-spotify-for-byd-destroyer](https://github.com/darkfakinaway69/ytmusic-spotify-for-byd-destroyer). Add it in Morphe Manager. **Live card: Now playing support** and **Assistant autoplay** stay here.

## 1.2.2

### Changed

- **Spotify:** all settings are chosen in Morphe Manager again. **Spotify BYD Settings** (its own icon in the app list) is gone.
  - **Player location:** left (default) or right, in the patch's options.
  - **Song on the BYD instrument cluster:** select the patch to turn it on.

### Fixed

- **Live card: Now playing support** with Spotify 9.2.14: Spotify 9.2 doesn't serve Google Maps any more, so Maps now connects to it as Waze. Patch Spotify again with this patch.
- **Live card: Now playing:** with several patched Spotifys on the head unit (an older one left installed), Maps follows the newest.

## 1.2.1

### Changed

- The patch settings in Maps are now called **BYD Settings** (Settings → BYD Settings, just above About & help).

## 1.2.0

### New

- **Spotify 9.2.14** (`com.spotify.music`, APKM), patches based on [BYD Multi Patcher](https://github.com/AR-D-R/BYD-Multi-Patcher):
  - **Package name:** renames Spotify so it installs next to another one, as Morphe's Clone app does (`com.spotify.music.morphe` by default).
  - **Sign-in on head units** (experimental): turns off reCAPTCHA and Google sign-in services, which can't work on a head unit.
  - **Song on the BYD instrument cluster:** the song, play / pause and its progress on the cluster.
  - **Player location:** the player and its side panel on the left (default) or the right.
  - **Spotify BYD Settings:** a settings screen with its own icon in the app list, for player location and the instrument cluster.
- **Live card: Now playing support** and **Assistant autoplay** also work with Spotify 9.2.14.

## 1.1.13

### Improved

- **BYD Settings** is neatly organized like BYD Destroyer Assistant's: a short list of Voice, Live cards, GPS and Display, each on its own page with its settings in groups.
- **Live cards** lists the cards in their order. Tap one for its page: whether it's shown, its layout and its lyrics.
- Choices such as the card size, layout, lyrics and density are buttons side by side instead of a list on another page.

### Fixed

- The last row of a long settings page was cut off.

## 1.1.12

### Improved

- **BYD Settings** is one page in groups: Voice, Live cards, GPS and Display. Switches are right on it, and nothing is more than one page deeper.
- **Cards shown** has the cards' order on the same page, and each music app's page has its layouts and lyrics together.
- **Card size** is one choice: small and large, small only, or large only.

## 1.1.11

**For psi or kPa, also update BYD Destroyer Services to 1.3.2.**

### New

- **Tyre pressure in psi or kPa:** follows the choice in BYD Destroyer Services.

### Fixed

- With the hazards on, both sides of the car blink together.

### Improved

- Car info asks BYD Destroyer Services less often, so it does less work.

## 1.1.10

### Improved

- **Doors and windows** in Car info are named by seat, for left-hand drive cars, and open and closed are worded the same way: "Driver window closed", "Driver window 14% open".

## 1.1.9

**For Car info, also update BYD Destroyer Services to 1.3.0.**

### New

- **Turn signals and hazards** on the drawing: an arrow that moves and blinks with the car's lights.
- **Low and high beam symbols** beside the title. High beam also shines further on the drawing.
- **Doors** are listed together with the windows.
- **BYD Destroyer 05 Premium:** the sunroof shows by itself. You can still change it in the settings.
- **Last crash** in Maps log shows why Maps closed, short enough for one photo.

### Improved

- The tyre section is smaller, so more of Car info fits on the card.

## 1.1.8

Everything new since 1.0.0.

**For Car info, also update BYD Destroyer Services to 1.1.2.**

### New

- **Car info card:** battery, fuel, range, fuel use, distance, doors, windows and tyres, right on the map. Swipe the Live card sideways to switch between music and Car info. Turn it on in BYD Settings → Live cards → Cards shown.
- **Your car, drawn from above (BYD Destroyer 05):** doors, hood and trunk open on the drawing when they open on the car. Choose your colour (Cosmos Black, Arctic White, Harbour Grey or Quartz Blue) and sunroof.
- **Headlights** on the drawing follow the car's lights.
- **Tyre pressure** in psi with two decimals, and **tyre temperature** in °C.
- **Fuel** in litres or percent on a BYD Destroyer 05, and fuel use in km/L.
- Choose the order of the Live cards and, on a BYD Destroyer 05, what Car info shows and in which order.

### Improved

- New, more realistic car drawing, with visible wheels, seats behind the open doors, a deeper black and softer headlights.
- Car info updates every 2 seconds.
- The car stands out better in both light and dark mode.
- Every fuel use number shows its unit.

### Fixed

- Missing text on the map on Android 10: street names, travel times and road signs show again.
- Tyre temperatures showing on the wrong tyres (needs BYD Destroyer Services 1.1.1 or newer).
- Open doors on the drawing covering the tyre numbers.
- "psi" being cut off or moving to a second line.
- The Live card's pull bar covering search results and panels.
- A false Android 10 warning while patching.
- Minor UI issues and other small improvements.

## 1.1.7

- Car info on a BYD Destroyer 05: only the middle and rear pillars are black with the doors closed; the front pillars
  are in the car's colour again, as on the real car.

## 1.1.6

- Car info on a BYD Destroyer 05: with the doors closed, the car's pillars are black, as on the real car. A side's
  pillars take the paint colour again while a door on that side is open.
- Fixed: tyre temperatures showed on the wrong tyres. The fix is in BYD Destroyer Services 1.1.1: update it too.

## 1.1.5

- Car info on a BYD Destroyer 05: an open door, hood or trunk now opens on the car's drawing, instead of being listed in
  text. With the drawing (Tyre pressure) turned off, the text stays.
- The pillar between the front and rear windows in the drawing is thicker.
- Fixed: the "i" of "psi" could be cut off beside the car.

## 1.1.4

- Car info: tyre temperature under each tyre's pressure, when the car reports it. Needs BYD Destroyer Services
  1.1.0 or newer.
- Car info: "psi" no longer breaks onto a second line beside the car.
- Car info: "(others not reported)" is gone from the windows, and the names of doors and windows start with a capital.

## 1.1.3

- Fixed: text on the map was missing on Android 10 (street names, the travel times in route pills, road shields).
  It shows again. (The fix came in 1.1.2.)
- Car info: tyre pressure in psi with two decimals (the car reports kPa), so small changes show.
- Car info: no scroll bar on the card. Scrolling still stops at the start of each section.
- The pull bar beside an open Live card hides where it would lie on Maps' search results or panels.
- Headlights in the car's drawing need BYD Destroyer Services 1.1.0.dev-3 or newer: older versions don't send the lights.

## 1.1.2

- Android 10 support: street names, route-time pills and road shields on the map show their text again. On Android 10
  and 11 the map's text is now drawn with Paint instead of Android 12's text shaper.

## 1.1.1

- Car info: the headlights in the car's drawing follow the car instead of always being on. Needs BYD Destroyer Services
  1.1.0.dev-3 or newer.
- Car info updates every 2 seconds (was 5).
- When the car reports only some windows, Car info says so.

## 1.1.0

- New patch **Live card: Car info**: battery, fuel, combined range, fuel use, distance, doors, windows and tyre
  pressure on the Live card. Swipe the card sideways to go between music and Car info. It needs the BYD Destroyer
  Services app 1.1.0 or newer, where you allow Maps once. Turn it on in BYD Settings → Live cards → Cards shown.
- On a BYD Destroyer 05, and only there: tyre pressure on a drawing of the car (Cosmos Black, Arctic White, Harbour Grey
  or Quartz Blue, with or without a sunroof), the fuel in litres with the tank's total (or in percent), a switch for each
  kind of information, and their order. These are in BYD Settings → Live cards → Car info.
- The card only shows whole sections: scroll to see the ones that don't fit.
- Choose the order of the Live cards: BYD Settings → Live cards → Cards shown → Order. Swiping now goes round:
  after the last card comes the first.
- What the car doesn't report is left out.

## 1.0.0

A fresh start under the new name, **Google Maps Automotive for BYD Destroyer**. Versions 1.16.36 and earlier are in
this repository's history and its GitHub releases.

- **Rename Spotify** is removed. If you installed a renamed Spotify (`app.morphe.spotify.music`), patch Spotify again
  without it: the Live card now only looks for Spotify under its own name (`com.spotify.*`).
- **Patch log** is for Google Maps Automotive only (no longer Spotify). Its "Maps log" icon is a generic log icon
  instead of a second Maps icon.
- Shorter README.
