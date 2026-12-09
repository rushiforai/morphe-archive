# The row moved into the list, under Privacy

Date: 2026-12-07
Branch: `feat/in-app-audio-apps` (0.30.75 dev)

## What changed

The entry is no longer a bar pinned over the screen. It is a real row inside Waze's settings list,
directly beneath **Privacy**, and it scrolls with the list.

## What the list actually is

`uiautomator dump` of the settings screen, not a guess from the code:

```
com.waze:id/scroll          android.widget.ScrollView
  com.waze:id/settingsLinearLayout   LinearLayout
    LinearLayout (one per section, 3 children)
      ViewGroup (clickable row, height 166px)
        ImageView   com.waze:id/settingsViewIcon        [28..138]
        TextView    com.waze:id/settingsViewKey         [182..992]
        FrameLayout com.waze:id/settingsViewRightDecor  [1036..1080]
      View          com.waze:id/settingsViewSeparator   (3px hairline)
```

No RecyclerView adapter to bump and no Compose list to fight: plain rows in a LinearLayout, which
means a genuine insert is possible instead of an overlay trick.

## How the insert works

`SettingsBar` finds the `Privacy` text wherever it is nested (rows sit inside per-section groups, so a
direct-child search finds nothing), walks up to that row and to its group, and adds a hairline plus a
row immediately after it. Everything about the row is measured from the live anchor row: height, side
padding, icon slot, title typeface, text size and colour, and the background drawable. So a Waze
redesign drags our row along with it instead of leaving a foreign-looking entry behind.

The list is rebuilt every time the screen opens, so the insert is driven by a `ViewTreeObserver`
layout listener that re-checks itself and is a no-op once the row is there. On detach the row and its
hairline are removed, so a second visit cannot leave twins.

The panel the row opens is titled **Forsigh Waze Patches** now, matching the entry.

## Verified on Waze 5.29.0.0 (emulator)

- Order in the list: `Account and login` -> `Privacy` -> `Forsigh Waze Patches` -> `About` -> `Invite a friend`.
- One row only, across a fresh navigation and a leave-and-return.
- Text left edge 182px and row height 166px, identical to the neighbouring rows; the gap between
  Privacy and our title (109px) matches the gap between other rows (107px).
- Scrolling moves the row with the list; it never sticks to the viewport.
- Tapping it opens the panel; crash buffer empty.
- 5.28.4.900 not re-tested with this change.
