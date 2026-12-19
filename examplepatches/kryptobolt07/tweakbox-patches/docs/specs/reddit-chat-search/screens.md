# Reddit — Chat Search screen sketches

- **Parent:** [Chat Search](README.md)
- **Updated:** `2026-12-14`
- **Verified:** `2026.49.0`
- **Summary:** Proposed mobile layouts, how they adapt the Discord references, and one manual walkthrough for the next build.

These sketches show reading order and the selected tab in brackets. Sample names and counts are fictional. The [product spec](README.md#behaviour) defines the interactions. None of these sketches is device evidence.

## From Chats home

```text
Chats                         [existing actions]
  ( 🔍  Search chats and messages              )
  [existing list controls]
  ○  Weekend plans                         9:24
  ○  Alex                                Monday

                  ↓ tap the field

‹  ( 🔍  Search chats and messages          )  ☷
[Recent]      Chats       Media       Links
Recent searches                           Clear
  ↶  itinerary
Recent chats
  ○  Weekend plans                       Group
  ○  Alex                              u/alex

                  ↓ type “alex”

‹  ( 🔍  alex                            × )  ☷
  [All]    Chats (1)    Messages (8)    Media   Li…
Chats
  ○  Alex                              u/alex
Messages                           Cached chats
  Weekend plans
  ○  Sam                                  9:24
     I'll check with Alex this afternoon.
  Book club
  ○  Jo                                 Monday
     Did Alex bring the book?
```

“Chats” means existing conversations. It includes groups. Reddit's new-chat picker retains responsibility for finding other accounts. Do not open a room or load its view model to start global search.

## Inside one conversation

```text
GROUP · browsing
‹  ( 🔍  Search in Weekend plans           )  ☷
  [Members]       Media       Pins       Links
Hosts · 1
  ○  Jo                       u/jo       Host
Members · 5
  ○  Sam                      u/sam

DIRECT · browsing
‹  ( 🔍  Search in u/alex                  )  ☷
  [Media]              Pins              Links
  ┌──────────┐    ┌──────────┐    ┌──────────┐
  │          │    │      GIF │    │          │
  └──────────┘    └──────────┘    └──────────┘
  From 240 available messages

GROUP · after typing
‹  ( 🔍  train                         × )  ☷
   Members (0)   [Messages (2)]   Media   Pins  Li…
  Weekend plans · Available messages
Today
  ○  Jo                                  10:13
     The train leaves at noon.
Yesterday
  ○  Sam                                  8:30
     Want to take the train?
  Searched 240 available messages

DIRECT · after typing
‹  ( 🔍  train                         × )  ☷
  [Messages (1)]     Media      Pins      Links
  u/alex · Available messages
Today
  ○  Alex                                 9:24
     I'll meet you at the train station.
```

Each circle marks one avatar footprint. The empty field names the room. Once typing starts, the coverage line and TalkBack field name preserve that context. Scroll the editor and pills together while keeping clear and sliders fixed. Both In chat and From use 20 dp stacked portraits, latest on top. Expand a stack to edit individual selections.

## Filters

The Chats tab shows the total and puts account pins first under a separate count. Draw Reddit’s small pin beside those names. Keep message pins in the room. Use the same clock, pause and retry row in both scopes for older messages. Keep current rows readable while fetching. The global handoff recedes over the attached destination. Back brings the saved list in over an opaque background.

The sliders button stays fixed beside the field while the categories below scroll independently. Tapping it opens this **global** example over the existing screen. Icons sit at the trailing edge. Dim the background and leave the anchor visible.

```text
‹  ( 🔍  train                       × )    ☷
                ┌───────────────────────────┐
  All    Chats  │ Filter results            │
                ├───────────────────────────┤
  Weekend pl…   │ In chat                 ◫ │
  ○ Jo          │ From                    ○ │
                │ Mentions                @ │
                │ Message type            ⌕ │
                │ On a date               □ │
                │ Before a date           ‹ │
                │ After a date            › │
                └───────────────────────────┘

            ↓ From → Jo

‹  ( 🔍  [From Jo ×]  train          × )    ☷¹
  [Messages (2)]     Media       Links
  Cached chats · 2 matches
```

- **Global** puts In chat first. The picker lists existing direct and group chats with distinct icons, names and a local search field. From then offers senders in that subset. In chat remains removable. The home screen's list filters have no effect on it.
- **Group** starts at From. Include You and search members by name. Only expose Mentions if structured targets are available in this scope. **Direct** skips In chat and Mentions. Choosing From opens a two-choice menu with You and the other person.
- **Has** offers supported message types. On Links omit redundant Has. On Media only offer compatible subtypes. On Pins intersect with pinned events. Check data support before showing shortcuts. Keep unavailable capabilities out of the menu.
- **Dates** use three direct menu rows. On opens a day picker with a range option. Selecting On replaces existing bounds. A new Before or After replaces On and can pair with the opposite bound. Explain an empty interval before committing. Cancel returns to the menu with the old value intact.
- **Active choices** show the current value and a separate remove control on their menu row. Tap the label to replace it. Show Clear filters only with selections. When space runs out, scroll just enough to preserve the typing area. Keep at least 48 dp per touch target.

### What changes after a tap

1. **Scrolling the strip** reveals more categories without changing results. Tapping a label selects it and scrolls it fully into view. The underline and accessible selection move together. Keep the search bar and strip pinned when scrolling vertically. Save horizontal position independently for browse and results.
2. **Selecting a message filter** from Recent, All, Chats or Members moves to Messages. Hide non-message categories while that filter is active. From, dates and Mentions keep Media, Pins and Links reachable. A specific Has value removes unrelated content tabs. If only one category remains, use a count heading. Never widen the scope or discard a criterion to fill an empty list.
3. **Typing from a content tab** refines that tab if the user deliberately selected it. The default Media view in a direct chat still leads to Messages on first typing. Retain zero-result categories. Offer “Search messages” on a content tab with no hits, keeping all filters. Restore the prior compatible selection when filters clear.
4. **Back and layout** — Dismiss the innermost picker, then the menu. Restore focus, caret and prior keyboard visibility. Constrain the popup to the safe area, scroll its rows on short screens, and mirror the anchor in RTL. If the keyboard crowds it, hide the keyboard first. Use a full-height searchable picker only for long person or chat lists.

**Example** — In a group, scroll to Links, select From → Jo, then After a date. The list now shows links Jo shared since that cutoff. Tap Messages to include Jo's other messages within the same dates. Clear the sender to see everyone. No navigation or text re-entry is needed.

## Adaptation from the references

| Reference cue | Reddit treatment |
|---|---|
| Discord browse and menu screenshots | Keep the scoped field, anchored filter action and scrollable tabs. Omit channels, invite actions, presence dots, custom roles and Files. The [pinned app](../../apps/reddit/README.md#chat) exposes hosts and shared content. |
| Discord query screenshot, counted result tabs | Keep member and message counts in groups. Skip a redundant member list in direct chats. Put the conversation name on global hits only. |
| [Chat Details](../reddit-chat-details.md) (retired) | Reddit's own settings page owns identity and management actions. Search owns query state and jumping to a match. |
| Reddit Tweaks | Preserve local query semantics, coverage, result jumps and bounded rendering. Replace the browser sidebar and filter rail with Reddit screens and one anchored menu. See [optional older history](history.md) for reuse across searches. |

## One manual pass

After automated checks, install one x86_64 build. The user performs this read-only pass in already-read conversations. No posting, account changes or sharing message text is needed.

1. **Home** — Start without opening a conversation. Check that the search field has its own space and existing actions still work. Search a familiar word, open a hit in another chat and go Back twice. Check results, then the original list position.
2. **Direct** — Open the magnifier. Browse Media, Pins where available and Links. Type the same word. Confirm one conversation, no Members tab and no global switch. Select a hit, step, reopen and clear. Check that the draft survives.
3. **Group** — Check hosts, member names and profile return. Type a member name, switch between counted tabs, then clear. The earlier browse position should return.
4. **Filters** — Scroll to Links. Pick From, cancel a date, then pick After. Verify the tab stays selected. Remove one choice, clear text and reset. Check Has alone, keyboard fit and scope.
5. **Avatars and layout** — Scroll rapidly between real avatars and missing ones, then reverse. Look for double Snoos, stale photos, overlapping back or action buttons and clipped labels. Check narrow width and large type.

Report the starting screen, action and unexpected outcome. Use anonymized examples if needed. Record the installed run ID separately from the earlier prototype.
