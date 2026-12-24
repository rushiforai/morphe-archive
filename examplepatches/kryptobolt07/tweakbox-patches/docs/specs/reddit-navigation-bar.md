# Reddit — Customize Navigation Bar

- **Status:** `in-progress`
- **Updated:** `2026-12-23`
- **Verified:** `2026.50.0`
- **App:** `com.reddit.frontpage`
- **Summary:** Choose, order and add tabs in Reddit's bottom navigation bar, including the Chat tab older Reddit versions had.
- **Reference:** none
- **Patch(es):** `Customize navigation bar` (`patches/src/main/kotlin/app/tweakbox/patches/reddit/dock/DockPatch.kt`)
- **Extension:** `extensions/reddit/src/main/java/app/tweakbox/extension/reddit/Dock.java`
- **Compatibility:** `COMPATIBILITY_REDDIT`
- **Decisions:** [ADR 0018](../decisions/0018-reddit-settings-home.md)

---

# Part A — Product

## Summary

Reddit's bar holds Home, one of Communities, Answers or Games, Create, Inbox and You. Chat moved into Inbox in recent versions. This patch lets the viewer turn each of Reddit's tabs on or off, add Chat (Reddit's own Chats screen and icon), and drag the tabs into any order. Every tab is one Reddit already knows how to open.

## Philosophy

- Off means Reddit's own bar. On, the bar starts as Reddit built it, so turning the option on changes nothing until a tab is changed.
- Only Reddit's own tab types, labels, icons and screens. No new screens.
- Home always stays: it is the tab Reddit opens on.

## Behaviour

- **Must:** the bar keeps Reddit's look: icon above a one-line label, filled icon when selected.
- **Must:** changes apply the next time Reddit starts; the page says so.
- **Must:** at most 6 tabs, so Reddit keeps its labelled bar. Reddit shows labels only when every label fits its share of the width: 6 fit on a 411 dp phone, Communities included. With 8 Reddit drops every label and the bar reads as a row of unlabelled icons (reported as too messy, 2026-12-16). On a narrower phone or a larger font Reddit may still drop labels at 6; that is Reddit's own fallback.
- **Must:** keep You or Settings reachable. When an old layout lacks both, restore You at its saved position. If six tabs are already on, drop the last optional one. If neither route can be built, use Reddit’s original bar.
- **Must:** a tab turned off disappears from the bar; one turned on appears in its place in the order.
- **Must not:** change the side navigation or any tab's screen.

## Interaction contract

| ID | Action | Expected result | Resets | Keeps | Budget | Check |
|---|---|---|---|---|---|---|
| I01 | Leave *Customize navigation bar* off | Reddit's bar, untouched | — | — | No extra work | Emulator |
| I02 | Open Extra features › Navigation bar | The switch, then one row per tab in bar order: drag handle, Reddit's tab icon, one-line name, switch. Tabs not in the bar follow, switched off. Home has no switch: it always stays. A note says up to 6 tabs, and that changes apply when Reddit restarts | — | Saved choices | First frame | Emulator |
| I03 | Turn a tab's switch on or off | Saved at once. The bar shows it after Reddit restarts | — | Order | — | Emulator |
| I04 | Press a row's drag handle and move | The row follows the finger above the others; rows it passes slide out of the way. Release drops it there and saves the order | — | Switches | Follows every frame | Emulator |
| I05 | Tap *Reset to Reddit's bar* | Rows return to Reddit's order and tabs | Order, switches | The customize switch | — | Emulator |
| I06 | Tap Chat in the bar | Reddit's Chats screen opens; Chat's icon fills like Reddit's selected tabs | — | Other tabs' state | Reddit's own | Emulator |
| I07 | Turn on a seventh tab | The switch stays off and Reddit's toast says up to 6 tabs fit. The bar never holds more than 6 (an older layout with more is trimmed in order) | — | The six tabs | — | Emulator |
| I08 | Tap Communities, Answers or Games in the bar | Reddit's own screen for that tab | — | — | Reddit's own | Emulator |
| I09 | Open Extra features › Navigation bar with expanded options | Lists Reddit's native tabs plus Settings, Search, Popular, Latest, News, Explore, Saved, History, Hidden, Upvoted, Downvoted, Custom feeds and Drafts (all new options off by default, respecting the 6-tab cap) | — | Saved choices and order | First frame | Emulator |
| I10 | Enable Settings, Search or another shortcut tab and tap it in the bar | Opens Reddit's own native screen (UserSettingsScreen, global Search, Popular, Latest, News, Explore, Saved content with Posts/Comments, History, Hidden, Upvoted, Downvoted, Custom feeds or Drafts) with native icon and label, leaving the underlying active bottom tab selected. Hidden, Upvoted and Downvoted keep their native sort header; Saved uses Reddit's Posts/Comments list | — | Current tab selection & scroll | Reddit's own | Emulator |
| I11 | Press Back from a shortcut screen opened via the bar | Returns directly to the active bottom tab in its prior state | Pushed screen | Active tab & scroll | Reddit's own | Emulator |
| I12 | Enable multiple shortcut tabs together (e.g. Settings + Search + History) and tap each | Each renders its own icon and label with no Compose key collision and opens its own distinct native screen | — | Other tabs' selection | Reddit's own | Emulator |
| I13 | Hide the last of Profile and Settings | Keep the switch on and explain why. Repair old layouts with Profile, displacing the last optional tab only at capacity. Retain Reddit’s bar if no usable route resolves. | Reset restores default | Home, order and six-tab cap | immediate | DockSettingsTest. API 35 on `20261220-185332-sG1yaM` opened Settings via You, rejected hiding the last route and kept the switch on. |
| I14 | Open Hidden, Upvoted or Downvoted from the dock with either History flag | Native Back and matching title, correct fixed list, no Clear history. Embedded lists keep their profile header only. | Back pops one screen | Profile sort and dock selection | First frame | OwnProfileListsTest covers both flags. API 35 verified Hidden and Upvoted titles, list surfaces and Back. Downvoted pending. |
| I15 | Open Saved from the dock | Own profile opens at Saved with Posts and Comments. If the tab is hidden or the session unavailable, open the dedicated Saved feed without changing preferences. | Back pops one screen | Tab order | First frame | API 35 selected Saved, mounted SavedPostsFeedScreen and returned with Back. Comments and fallback pending. |
| I16 | Tap Chat, then Notifications, in any order, also after Android restored the app | Each opens its own screen and its own icon fills. Without a Chat tab in the bar Reddit keeps its chat screens under Notifications. | — | Both screens' state | Reddit's own | DockSettingsTest. API 35 `20261223-194550-dOB6Sc`: Chat and Inbox in turn, then again after killing and restoring the process. Same on 2026.49.0 `20261223-195055-6B02YI` |

Invariant sweep: settings (off means untouched; on starts as Reddit's bar), lists (drag reorder keeps the scroll position), gestures (drag only from the handle, so the page still scrolls), lifecycle (applies on restart, stated on the page).

## Native integration

| Concern | Decision |
|---|---|
| Entry point(s) | Extra features › Navigation bar |
| Native components reused | Reddit's tab models, labels, Chat icon and Chats screen; Reddit's toggle rows, `icon_drag` |
| Settings | *Customize navigation bar*, off by default; tab order and switches |

## Data, protocol & privacy

Stores tab order and visibility. Saved uses the active signed-in username from Reddit’s session to open the native SAVED destination. Reddit loads each list itself. The dock makes no extra requests.

## Acceptance

- X1: with Chat added after Create, the bar shows Home, Create, Chat, Inbox, You and Chat opens Reddit's Chats.

## Out of scope / later

- A horizontally scrolling bar for more tabs: Reddit's bar has no scrolling, so it would need hooks into obfuscated Compose scroll internals, Reddit's shared bar measure lambda and its tab-change methods. Judged too fragile across Reddit updates (2026-12-17).

---

# Part B — Implementation

## Target

| App | Package | APK type (APKMirror / Uptodown) | Pinned versions (validated) | Experimental | Minimum known |
|---|---|---|---|---|---|
| Reddit | `com.reddit.frontpage` | APKM | `2026.50.0`, `2026.49.0` | none | `2026.49.0` |

## Fingerprints & hooks

Reddit builds the bar's tab list in one method: it picks tab models, drops nulls into an `ArrayList`, and turns that into its immutable list. The loop's exit branches to that last call, so the hook replaces it and puts Reddit's call back after. `Dock.begin` takes the builder at the start, so tabs Reddit left out (Communities, Answers, Games) come from its own models. Chat has no model any more: `DockTabs` makes one with the models' own constructor, Reddit's labels style and `IconEnum.Chat`, drawn through Reddit's Icon composable.

<!-- code-ref:start (generated by `npm run docs:index`; do not edit) -->
### Fingerprints (from Kotlin)

| Fingerprint | Source | Anchors |
|---|---|---|
| `profile` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/dock/DockPatch.kt:59` | `class(Lcom/reddit/profile/ui/screens/detail/ProfileDetailsScreen;)`, `name(<init>)` |
| `getter` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/dock/DockPatch.kt:261` | `class(Lcom/reddit/ui/compose/icons/IconEnum;)`, `name(<clinit>)` |
| `icon` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/dock/DockPatch.kt:267` | returns `V` |
| `BottomTabListFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/dock/Fingerprints.kt:12` | `call(java.util.Arrays.asList)`, `call(java.util.ArrayList.add)`, `field(Lcom/reddit/session/mode/common/SessionMode;)` |
| `BottomNavClickFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/dock/Fingerprints.kt:22` | `name(invoke)`, `call(com.reddit.screens.loggedoutbottomsheet.LoggedOutBottomSheetScreen.<init>)`, `field(Lcom/reddit/launch/bottomnav/BottomNavTab;:Post)`, `field(Lcom/reddit/common/editusername/presentation/CreatePostType;:BOTTOM_BAR)`; returns `Ljava/lang/Object;` |
| `BottomNavAppShortcutFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/dock/Fingerprints.kt:34` | `class(Lcom/reddit/launch/bottomnav/BottomNavScreen$applyAppShortcut$1;)`, `name(invokeSuspend)`, `string("typeaheadNavigator")`, `call(com.reddit.domain.model.search.SearchCorrelation.<init>)`, `field(Lcom/reddit/domain/model/search/OriginElement;:SEARCH_BAR)`; returns `Ljava/lang/Object;` |
| `ChatListTabFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/dock/Fingerprints.kt:47` | `class(Lcom/reddit/matrix/screen/matrix/MatrixScreen;)`, `field(Lcom/reddit/launch/bottomnav/BottomNavTab;:UnifiedInbox)`; returns `Lcom/reddit/launch/bottomnav/BottomNavTab;` |
| `ChatDiscoverTabFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/dock/Fingerprints.kt:55` | `class(Lcom/reddit/matrix/feature/discovery/allchatscreen/DiscoverAllChatsScreen;)`, `field(Lcom/reddit/launch/bottomnav/BottomNavTab;:UnifiedInbox)`; returns `Lcom/reddit/launch/bottomnav/BottomNavTab;` |
<!-- code-ref:end -->

## Expectations

| ID | Must be true | Level | Evidence | Result |
|---|---|---|---|---|
| X1 | Chat tab opens Reddit's Chats | L3 | Emulator `20261217-011856-rlkOAx`: bar Home, Create, Chat, Inbox, You; Chat opened Reddit's Chats with a filled icon | pass |
| X2 | Communities, Answers and Games open their screens | L3 | Same build, all eight tabs on | pass |
| X3 | Extra tab refused; older 8-tab layout trimmed to the cap | L3 | Emulator `20261217-012304-aRt55W` (cap 5 then) | pass |
| X5 | Six tabs keep their labels | L3 | Emulator `20261217-013225-Lh84cp`: Home, Communities, Create, Chat, Inbox, You, all labelled | pass |
| X4 | Drag reorders and saves; Reset returns to Reddit's bar | L3 | Same builds: saved `Home:1,Post:1,Chat:1,…`; Reset removed the saved layout | pass |

## Standing checks

| ID | Check | Evidence | Result |
|---|---|---|---|
| S1 | `--validate` passes; fingerprints match one method | `artifacts/patched/original/20261217-012304-aRt55W/result.json` | pass |
| S2 | No obfuscated names | review | pass |
| S3 | Off does nothing | code review: off returns before any change, I01 | pass |
| S4 | No fail-silent matching | `npm run check` | pass |
| S5 | API 26 floor | `./gradlew buildAndroid` | pass |
| S6 | Hooks catch and log exceptions | `Dock`, `DockTabs` | pass |
| S7 | Works with the other Reddit patches | emulator run with all six patches | pass |
| S8 | English strings, naming conventions | `npm run check` | pass |

## Verification record

- [2026.50.0 port](../journal/2026-12-18-reddit-2026-50-port.md) · 2026-12-18. Navigation hook validated. Default Home, Inbox and You navigation worked. Drag and reset remain phone checks.

- **2026-12-23:** Notifications could open Chat. Reddit files `MatrixScreen` (Chats) and `DiscoverAllChatsScreen` under the Notifications tab, and a restored bar links every tab to the screen on its stack that names it. The two screens now answer Chat, or no tab, while the bar holds one (I16).
- **Previous run (`2026-12-16`):** `2026.49.0` emulator (API 35, x86_64, `-gpu guest`). Setting off: Reddit's bar. On: Chat added, reordered by drag, all eight tabs tried, tab cap, six labelled tabs, Reset. Emulator left with the setting off.
- **Not verified:** the phone.

## Known limits

- Applies on restart: Reddit builds the bar's list once per screen.
