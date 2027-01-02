# Forsigh + Lufop + Blitzer.de: every speed camera inside Waze

**[Français](README.fr.md)** · [Changelog](CHANGELOG.md) · [Report a problem](../../issues/new/choose)

[Forsigh's patches for Waze](https://github.com/Forsigh/waze-patches), with two more camera sources, all on Waze's
own map and with the same alerts:

| Source | What it brings | Live? |
|---|---|---|
| **Waze** | its drivers' reports, untouched | yes |
| **Blitzer.de** | mobile cameras reported now, refreshed every 4 minutes on the road | yes |
| **Radarbot** (through Forsigh) | fixed cameras and usual mobile spots, lists updated almost daily | no |
| **Lufop** | danger zones, from a file you import | no |

One camera per place: Radarbot's are never changed, a live camera goes before a Lufop zone.

**Alerts, the same for every source and every kind of camera**, made to be seen and heard on a motorcycle:

- three beeps when you get near, and three again 500 m before the camera, even within the limit;
- a large card (limit, distance, kind, your speed, source) and a frame around the whole screen: amber within the limit (a black card
  after sunset),
  red over it, the frame flashing;
- over the limit, beeps every 3 seconds, every 2 from 500 m, every second from 200 m, until you slow down or pass it.
  When the camera's own limit is not known, the road's limit in Waze counts.

The beeps follow the phone's media volume, and lower the music. The card shows 🔇 when that volume is under 50 %.

## Install

1. In [Morphe Manager](https://morphe.software), add this source:
   **[one tap from the phone](https://morphe.software/add-source?github=Poissonmauve/waze-patches-lufop)**, or
   Sources → **+** → Remote → `https://github.com/Poissonmauve/waze-patches-lufop`.
2. If you already have Forsigh's own source, turn it off for Waze: this one contains all of its patches.
3. Patch Waze (version recommended by Morphe) with at least **Speed cameras**, **Lufop danger zones** and **Driving
   assistant** (it knows the road's limit).
4. In Waze: Settings → **Forsigh Patches** → **Alerts**. Turn **Speed cameras** on: it is off at first, and without it no
   source works. Three rows, Radarbot, Lufop and Blitzer.de, say how many cameras
   each one has and how fresh they are. Tap **Lufop**, then **Update**: its site opens in Waze,
   and after the site's check, if it asks for one, the zones import themselves.

A fourth row, **Mise à jour / Update**, says whether you have the newest version, and a tap opens Morphe's queue of apps to
update (once, in Morphe: Settings → Patcher → **Allow external triggers**). Morphe Manager also tells you when there is an update. The "Pre-release" switch of the source gives Forsigh's newest version
at once; without it, a version comes after three quiet days.

## Before you drive

**Warning drivers of speed checks is illegal in some countries**, at least Switzerland, Liechtenstein, Germany, France,
Ireland, Cyprus, Slovakia and North Macedonia (checked in December 2026; laws change). To pause Blitzer.de in a country,
write its code in Waze: Forsigh Patches → Alerts → Blitzer.de (`CH DE FR`, or `ALL` to switch it off). The countries paused
from the start are in [`lufop/exceptions.txt`](lufop/exceptions.txt); **an empty list means none is**. Radarbot and Lufop are
not filtered by country. You answer for the use you make of all this.

Cameras can be missing, moved or wrong. The sign on the road is what counts. Set everything up before you leave.

## Test it without driving

The phone stays on the table, and a fake position takes it on a real ten-minute drive: a Radarbot camera within the limit, a Lufop
zone too fast then slower, a **live** Blitzer.de camera too fast.

1. **The drive**, two files to download on the phone: [circuit.gpx](https://cdn.jsdelivr.net/gh/Poissonmauve/waze-patches-lufop@main/lufop/test/circuit/circuit.gpx) and
   [circuit-lufop.zip](https://github.com/Poissonmauve/waze-patches-lufop/raw/main/lufop/test/circuit/circuit-lufop.zip). Live cameras go away quickly: for a fresh one, Actions →
   [Test drive](../../actions/workflows/circuit.yml) → Run workflow, then download `circuit` at the bottom of the page (or
   `python3 lufop/circuit.py` on your own computer).
2. **The app that replays it:** [GPX Mock Location](https://f-droid.org/packages/su.mya.mocklock/) (free software), to select in Developer
   options → Select mock location app.
3. **In Waze:** Forsigh Patches → ghost mode on, to stay invisible to other drivers. Alerts → Lufop: import
   `circuit-lufop.zip`. It replaces your real file, which you import again afterwards.
4. Open `circuit.gpx` in GPX Mock Location, **Start**, and go back to Waze at once. Follow along with [circuit.md](lufop/test/circuit/circuit.md): what to hear, and at
   which minute.

If the arrow jumps to your real position, turn off Google's "Location Accuracy" during the test. At the end, stop the app and set the
mock location app back to "Nothing": **never drive with a fake position.** Without a route, Forsigh only looks straight ahead: on a
winding road, the alert comes later.

## When something breaks

| What | How you know |
|---|---|
| A source stops working | its row in Forsigh Patches → Alerts says so (⚠), and an issue opens here |
| Forsigh's code changes, or a test fails | nothing is published, you keep the last good version, an issue opens here |
| An update is bad | install an older one from [Releases](../../releases): Morphe Manager → Sources → + → Local |

## Privacy

Blitzer.de receives the area around you, rounded to about 5 km, never your exact position, and nothing at all in a paused
country. Radarbot's server only sees which country's list is asked for. This project has no server and collects nothing.

## How it is made

Every 6 hours, a [GitHub action](.github/workflows/build.yml) takes Forsigh, applies [our changes](lufop/apply.py), builds,
[drives past every kind of camera](lufop/test/Checks.java) from every source counting the beeps, and publishes only if all of it
passes. [Another one](.github/workflows/health.yml) checks that the real servers still answer. To take part:
[CONTRIBUTING.md](CONTRIBUTING.md).

GPLv3, like the projects it comes from ([credits](CREDITS.md)). Not affiliated with Waze, Google, Radarbot, Lufop, Blitzer.de
or Morphe; their names only say what this works with.
