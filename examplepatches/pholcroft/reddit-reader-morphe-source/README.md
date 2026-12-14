# Reddit Reader for Morphe

**0.3.0-dev.5** opens discussions at the post when you tap a compact title. The uppercase sort tabs scroll away with the Home header. **RIF views** uses the official Reddit Android app **2026.40.0 (2640091)** for data, navigation and media. Both views start off.

The bundle also includes the earlier **Reddit Reader** defaults and the official Reddit patches from **Morphe Patches 2.6.0-dev.11**. The earlier Reader patch supports **2026.40.0** and **2026.49.0**. The new views are available only on **2026.40.0**.

## Add to Morphe Manager

Tap [Add Reddit Reader to Morphe](https://morphe.software/add-source?github=pholcroft/reddit-reader-morphe-source) on Android, or paste this URL in **Sources → + → Remote**.

```text
https://github.com/pholcroft/reddit-reader-morphe-source
```

1. Enable **Pre-release patches** on the source card and refresh it. Check that **0.3.0-dev.5** appears. You can also [download the .mpp](https://github.com/pholcroft/reddit-reader-morphe-source/releases/download/v0.3.0-dev.5/reddit-reader-0.3.0-dev.5.mpp) and import it through **Sources → + → Local**.
2. In **Apps**, long-press **Reddit**, open **Patch sources**, and select only **Reddit Reader for Morphe** for this app. The bundle includes the official Reddit patches and their dependencies.
3. Patch a fresh **Reddit 2026.40.0 (2640091)** split bundle with **Complete hidden comment ads** and **Hide ads** selected. Keep **RIF views** selected for compact rows. Use your existing Morphe signing key for an in-place update. The separate **Reddit Reader** patch applies its own Compact defaults.

For the earlier Reader defaults on **2026.49.0**, also enable **Experimental app versions**. See [Morphe source documentation](https://github.com/MorpheApp/morphe-manager/blob/main/docs/patch-sources.md).

## Hide comment ads

In **Settings → Morphe → Ads**, enable **Hide comment ads** and restart Reddit when prompted. An existing installation remembers an earlier off setting. **Hide feed ads** is independent. The change applies to Reddit's own comments and to RIF comments.

**Complete hidden comment ads** is selected by default on 2026.40.0. It lets Reddit deliver its own empty ad result to the comment handler. This addresses a missing update that may contribute to stalls. Speed improvements on signed-in phones remain unconfirmed. See [testing and limitations](COMMENT-ADS.md). Deselect this patch when rebuilding to use Morphe's original handling.

## Enable the new views

Open **Settings → Morphe**. Both switches start off.

- **RIF feed** requests Reddit's thumbnail layout and draws compact post rows. Tap the title to read the post first or tap the count to jump to comments. Hold the title to show or hide actions. The thumbnail opens Reddit's viewer.
- **RIF comments** draws a compact thread header and nested text comments. Tap a body for actions. Tap a header to collapse or expand its branch.

With **RIF feed** enabled, tap **Hot** or **New** to change the order. **Top** and **Controversial** offer this hour, today, this week, this month, this year and all time. Swipe the strip sideways to reach more options. **Saved** opens Reddit's Saved screen. Press Back to return to the feed.

The strip appears on Home, Popular and community feeds. Home and Popular start with Reddit's **Best** order and keep separate selections for the current session. Guest Home may be empty for other sorts. Choose **Best** to restore the feed, or try the same sort on **Popular**. Reddit handles community sort preferences.

With **RIF comments** enabled, plain replies, linked comments and “more replies” use the same 10 dp spacing. The lines are grey by default. To colour them by depth, turn on **Settings → Morphe → Comments → Colorize comment indent lines** and choose a palette under **Line colors**. This also applies to compact replies. The separate Reddit Reader patch now leaves colour off by default on both supported versions. Existing saved choices take precedence.

Reopen the screen after changing a switch. Restart Reddit if the current list is cached. Switching off restores the renderer selected by Reddit and any other patches you chose.

This preview uses equivalent Android layouts based on RiF 5.6.22's list mode and Large text sizes. It uses the host's Compose AndroidView interop, list state, event callbacks and Glide image loader. It does not include the original RiF APK or a second Reddit client. It targets the 2640091 class layout only. No new views are enabled for 2026.49.0.

Reddit still draws the navigation controls, inline post media, rich or restricted content, loading rows and reply editor. Compact feed items may omit the author or link domain. The expanded actions are a subset of RiF's. The preview follows Android's light or dark configuration and uses English labels. See [verification notes](RIF-VIEWS.md).

## Build

Use [build-reader-bundle.py](scripts/build-reader-bundle.py) with the original Morphe `.mpp`, Morphe Desktop 2.7.0 JAR, JDK 21, Gradle 9.8.2 `lib` directory, and Android SDK platform and build-tools 36. Run `--help` for the arguments. The script checks the upstream bundle's SHA-256 before compiling the Reader patch.

The Reader source and build script in this repository are the changes layered onto Morphe Patches v2.6.0-dev.11. The upstream tag contains the corresponding upstream source. See [LICENSE](LICENSE) and [NOTICE](NOTICE). [Pinned upstream source and release](https://github.com/MorpheApp/morphe-patches/releases/tag/v2.6.0-dev.11)
