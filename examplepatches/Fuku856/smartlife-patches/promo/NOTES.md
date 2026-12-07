# Promo video: working notes

## Status (paused)
- `glass/`: WebGL2 port of the Liquid Glass bar (shaders, springs, touch), preview at
  `node promo/glass/server.mjs` (launch config `glass-lab`, port 5178). Clips: `demo`, `labels`, `tabs` (Mall removed: 5 → 4 tabs), `tabs2` (Mall, then Explore: 5 → 3), `cleanup` (home before/after: each piece is ringed, swells and pops into sparks; the stock bar sinks as the glass bar and its tabs spring up), `smartTab` (Smart tab before/after, Automation selected: Smart App tab pops, Tap-to-Run and Automation slide over; then the list scrolls down, "Recommend" pops and the page settles back; AI bar and stock bar already gone, glass bar from the start), `drag`.
- Me and Explore tabs: whenever the bar's selection is on one of them (any clip, or
  interactive), the page is the user's screenshot (`glass/assets/before/me-light.jpg`,
  `explore-light.jpg`, already English; Me shows the name "Fuku"), status bar replaced, stock bar
  painted out, Explore's "Room" redrawn as "My Home", no scroll (`TAB_PAGES`/`drawTabPage` in
  scene.js). Checked: both match their screenshots between the status bar and the bottom bar.
  Smart likewise shows the patched Tap-to-Run page (redrawn, English, Smart App tab gone,
  Tap-to-Run / Automation slid left as at the end of `smartTab`). A clip's own starting tab keeps
  the clip's page (so `smartTab`, which starts on Smart, keeps its Automation page).
- Interactive mode: clicking "Tap-to-Run" / "Automation" on the Smart page switches between the
  Tap-to-Run page and the Automation page (automation-light.jpg, patched: no Recommend, scrolls
  85dp). The wheel scrolls the page on screen; each page keeps its own scroll.
- Tabs: Home / Smart / Explore / Me (Mall hidden; tab weights animate its removal), APK webp icons in `glass/assets/tabs/`, active `#1F7EFF`.
- Bar geometry matches the user's device (screen 423x930dp, side 21dp, bottom 8+7dp, bar 64dp).
- Background: the user's light-mode home tab redrawn in English with more cards (`drawHome` in
  `glass/scene.js`, content 1400dp). Checked by overlay against `glass/assets/home-light-ja.jpg`
  (1256x2760, 2.97 px/dp): header, tabs, card edges and text baselines line up.
- Video is light mode. Storyboard and asset checklist are in the conversation.

## Measured from the light screenshot (dp unless noted)
- Background gradient (scrolls with content): 0 #dbeaf9, 40 #dbeaf9, 81 #ddeaf8, 121 #e1ecf9,
  162 #e1ecf7, 202 #e5effa, 242 #e9f1fb, 283 #ebf1f9, 323 #eef3fa, 364 #f1f3f9, 444 #f4f5f9, 485+ #f5f6f8.
- Font: Roboto (local install). Card name Roboto Bold 15 #181818; room line 11.5 #7e7e7e.
- Status bar: time baseline 32, x 23.6, ~13px bold.
- Header: house icon x 20.9-42.4, y 59.3-78.1; home name Roboto Bold 17, x 53.2, baseline 75.4;
  plus icon x 385.9-403.4, y 60.3-77.8 (ink #141517).
- Tabs row: "Favorites" bold ~22, x 17.8, glyph box y 104.7-123.6; second tab x 137.4, #6e7479;
  chevron x 387.9-401.3, y 109.4-116.8 (#6f757a).
- Grid: margin 16, columns 190dp wide, gap ~11.2; first card top 141.4; small cell 58.4,
  medium (device) 128 = 2 cells; row step 69.6. Masonry: a device card in one column can sit
  beside two scene cards in the other.
- Device card: white, radius 16, padding 12, icon box 40 at (12, 12), name baseline +87,
  room baseline +108.5, optional " | status".
- Scene card: height 58, radius 16, text Roboto Bold 15 at x +18.5 centered; 24dp circle at
  24 from the right with three ~3dp dots, 13dp wide in total. Colors (card / circle / dots):
  peach #fae7d3 / #f9ddc3 / #eca461, gray #d9dbe1 / #cacfd6 / #77818a,
  blue #d3e6f2 / #c3def0 / #6fa3c4, green #d0ecdf / #bfe6d3 / #52bb88.
- Crops in `glass/assets/home/`: dev_door, dev_ac, dev_bulb, dev_ir, dev_gateway (40dp boxes,
  white background), house, plus, chevron (alpha masks).

## English content (user: English, nicer names, more cards)
- Home "My Home"; tabs "Favorites" / "Living Room".
- Devices: Front Door, Living Room AC, Ceiling Light, IR Remote, Zigbee Gateway, Bedside Lamp,
  Bedroom AC, Window Sensor, TV Remote, Desk Lamp, Hallway Light.
- Scenes: Lights On (peach), Lights Off (gray), Cool Down (blue), AC Off (gray),
  Quick Cool 15 min (green), Good Night (gray), Movie Night (peach), Away (green).

## Before (every patch setting off), light mode
- Screenshots in `glass/assets/before/` (home, smart, explore, settings; dark copies too).
- Home extras, screenshot px (2.97 px/dp): Plus badge 946-1082 x 170-240 (46x24dp, black);
  "Recommended for You" from y 2130, its card top at 2247 (#679bf0, lightening downward);
  AI bar pill 48-1208 x 2408-2574 (391x56dp, white, shadow); stock bar = page background
  #f5f6f8 with black selected icon/label, from y 2612.
- `cleanup` uses the short home (the screenshot's first ten cards) so these sit where they do.
- Smart tab (smart-light.jpg): same background and header as Home plus the notes icon; tab
  texts 50-330 / 383-683 / 737-1044 x 305-359 px (cropped, keyed to black); room chip pill
  59,405 h74 #dbe6f1; cards 562x363 px at x 48/646, y 520/919/1318, cropped with the
  Japanese names painted out and English names drawn (Roboto Bold 15, x+17.5, baseline +103.5dp).
- Automation (automation-light.jpg, long screenshot 1256x4282): cards 1160x417 px at x 48,
  y 520 + 447n (radius 16dp); names Roboto Bold 15 at x+16.5, baseline +95dp, on #181818 / off
  #7e7e7e (three Japanese names painted out and drawn in English). "Recommend" heading y 2769-2802,
  cards 47-1209 x 2845-3359 and 3387-3901. Recommend is drawn under the glass bar (drawUnder),
  into the bar's backdrop too. Overlay-checked against the screenshot at scroll 0 and 480dp.

## Exported footage (`out/clips/`, 60fps H.264 CRF 12, density 2.625)
- Full screen 1110x2440: `glass_demo` 8s, `glass_drag` 6s, `tour` 8.6s (Smart, Explore, Me pages,
  drag back to Home), `labels` 6s, `tabs` 6.5s, `tabs2` 7.5s, `cleanup` 10.2s, `smartTab` 7.4s.
- Bar close-up 1110x624 (16:9): `glass_demo_closeup`, `glass_drag_closeup`, `labels_closeup`,
  `tabs_closeup`.
- Cards 1920x1080 (`glass/cards.html`, canvas, `exportCard({ name, card })`): `card_title` 4s
  (eyebrow "PATCHES FOR MORPHE", title, "A cleaner Smart Life on Android.", three chips) and
  `card_end` 8s (title, "Modular patches. Choose only what you need.", "Add to Morphe" + repo URL,
  credits line, five phones from `glass/assets/cards/`: Explore, Tap-to-Run, Home, Automation, Me,
  cut from the clips). Manrope, accent #1F7EFF, white with the app's light-blue wash.
- Feature scenes 1920x1080 (same page, `SCENES`): text left (eyebrow, headline, body, note),
  clip in a phone right, bar close-up panel where there is one. `scene_glass` 7s (glass_demo),
  `scene_ai` 7s dark (cleanup), `scene_ads` 6.6s (smartTab), `scene_telemetry` 6s dark (the
  subsystems the Disable telemetry patch stops, switched off in turn), `scene_tabs` 6.5s,
  `scene_labels` 6s, `scene_settings` 7s (Me tab, long-press on the settings button, the
  SmartLife Patches screen slides in and scrolls; from the screenshots). Wording follows the patch
  names/descriptions and the settings screen.
- `stills/`: before/after PNGs for cleanup (after = 7.5s, before the swipe), smartTab, tabs (2.9s),
  tabs2 (3.9s).
- Re-export: in the lab page, `exportClip({ name, clipName, viewName, dens: 2.625, fps: 60 })`,
  Interactive off and hands off the preview, then ffmpeg (crop to even height).

## Main video
- `python promo/compose.py` → `out/smartlife-patches-promo.mp4`: 1920x1080, 60fps, 48.1s, silent
  (no BGM yet). Title 3.5 → glass 7 → ai 7 → ads 6.6 → telemetry 5 → tabs 4.2 → labels 4 →
  settings 7 → end 7, 0.4s crossfades. Lengths are set in compose.py and cards.html; tabs/labels
  hold their clip on the frame before its swipe (`hold`), the others are cut at the tail.
- `python promo/compose.py reddit` → `out/smartlife-patches-reddit.mp4`: 19.75s, glass (from 0.35s,
  no title, cut before the last drag) → ai 6.5 → ads 5.4 → end 4.5, same crossfades.
