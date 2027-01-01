# Send screen: one Edit button beside Save

## Why

Crop and Date sticker crowd the Send screen. Over the photo they cover it. Under the photo they squeeze the page dots and compete with Send. The user wants them somewhere better, and not on the photo.

## Goals

- One pencil icon to the left of Save, level with it, in the same light grey and at a similar visual size. No pill or border.
- Tapping it opens a small menu under the icon with Crop and Date sticker. Each opens the editor it opens today.
- If only one of the two tools is switched on, the icon opens that tool directly.
- If both are switched off, or a video is under review, there is no icon.

## Non-goals

- New settings. "Crop & rotate photos" and "Countdown / Milestone Sticker" keep controlling the two tools.
- Changes to Draft, Save, the captions menu or the two editors.

## Must not happen

- Anything over the photo or in the strip below it.
- The icon overlapping the title or Save.

## Constraints

- 48dp tap target. The free space between the title and Save is about 80dp on a 360dp wide screen.
- Locket draws the header itself, so the icon is placed from the measured top edge of the photo. The header sits closer to the photo on short screens.
- The icon is announced as "Edit" by screen readers, using the existing English and Vietnamese text.
- The menu closes on an outside tap, on Back, and when the photo is sent or discarded.

## Approaches

- **A. One Edit icon beside Save (picked by the user).** Clears the area around the photo and groups the photo tools with Save. Costs one extra tap when both tools are on.
- **B. Two icons between Send and the friends list.** One tap each, but the gap is about 36dp, so mis-taps on Send or a friend are likely.
- **C. Inside the captions menu.** No extra buttons, but harder to find, and it depends on changing Locket's own menu.

## Left to the builder

- How the menu is built. It uses the app's existing dark surface, font and ripple.
- `LocketReviewButtons` already holds both tools; the row below the photo is removed, not kept as an option.

## Checks

On the emulator, offline: a normal and a short screen, English and Vietnamese, both tools on, each one alone, both off, a video, and closing the menu each way. A flip-phone cover size is checked for overlap.
