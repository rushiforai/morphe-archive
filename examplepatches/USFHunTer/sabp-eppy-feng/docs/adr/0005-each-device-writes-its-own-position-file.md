---
status: accepted (eppy 0.21.0; PC read-along helper 0.7.0)
---

# Each device writes its own position file; SABP's position file stops syncing

The phone and tablet both let SABP rewrite the book folder's `position.sabp.dat` (ADR 0002). When both saved a book
before Syncthing caught up, Syncthing kept one file and renamed the other as a conflict copy. Only the device that
saved last could be seen, and Syncthing picked the winner by file time. Now each device writes its own small file
whenever SABP saves, the way the PC already does (ADR 0004), and nothing writes another device's file.
`position.sabp.dat` goes into every device's Syncthing ignore patterns and stays SABP's own backup on each device.

A device names itself once, at its first save, and keeps the name: its kind from the screen (`tablet` when the
narrow side is at least 600 dp, else `phone`) and Android's device name (the model number if there's none). A phone
called Pixel 8 writes `position.phone-pixel-8.json`, with the PC file's keys plus `name`. Offers name the kind
(*The tablet is at …*); lists give the full name (*Tablet (Galaxy Tab A9)*).

## Considered Options

- **Keep sharing `position.sabp.dat` and clear the conflict copies** (PC helper 0.6.0). No position was lost, but
  the copies kept coming and only the last device to save could be seen.
- **The kind alone (`position.phone.json`).** A second phone, such as an old one still running eppy after an
  upgrade, would share the file and the collisions would come back.
- **A name typed on each device.** One more setup step, when the screen and Android already give a readable,
  unique name.
- **A name that follows renames.** The old file would stay in every book folder and show up as an extra device.
- **Syncthing's `#include` for the ignore line.** It's an error while the included file hasn't arrived, and each
  device needs a hand edit to add the `#include` anyway.
- **Telling newer from older without clocks** (offer whenever another device's file changed). A phone played away
  from home Wi-Fi would be offered the tablet's older position when they meet again.

## Consequences

- Which position is newer now compares the phone's and tablet's clocks too, as ADR 0004 accepted for the PC. A wrong
  clock can only cause a wrong offer: no position is overwritten.
- A book new to a device starts at 0 there, since SABP no longer gets the other device's `position.sabp.dat`. eppy
  offers the other device's position when the book opens, and still never jumps by itself.
- Moving over: `position.sabp.dat` still counts, without a device name (*Another device* in eppy, *the phone or
  tablet* on the PC), while it's newer than every phone or tablet file in the folder. Books played before the change
  keep their offer until a device saves them again.
- Rollout order: eppy on both devices, then the ignore line on all three, then the PC's helper and userscript. An
  ignore line added before a device runs the new eppy would cut that device off.
- Rebuild library now restores each device's own positions, since its `position.sabp.dat` is its own.
- A replaced device's file stays in the book folders it played. It's older than anything new, so it's never
  offered, but lists show it until it's deleted.
- Bookmarks (`bookmarks.sabp.xml`) still collide the same way; that's a separate problem.
