# B.T.

`com.mecom.bt`, `COMPATIBILITY_BT`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Added 2026-11-08. Same binary as Berlingske: 4.5.8 (versionCode 117085), the same
dk.berlingske.webwrapper
classes, the same 30,851-method dex and the same Berlingske Media AS signer
(80d91716...ed92); only the package and launcher label ("B.T.") differ. COMPATIBILITY_BT and
COMPATIBILITY_BERLINGSKE therefore share the same patch code. Smoke-tested on both APKs; not
run on a device.

## Newer notes

2026-12-25 (4.5.8): "Follow system text size" now covers B.T. with Berlingske's patch code. WrapperActivity.onCreate is the same
apart from the user agent and the start address, and holds the app's only setTextZoom (a fixed 100). The app has no settings screen
and no text size setting of its own; whether bt.dk has one was not checked. Smoke test, CLI apply without -f and the stock-vs-patched comparison PASS on 2026-12-26.

2026-12-26 (4.5.8, seen on the emulator, "Follow system text size"): the same article at 1.0 and 1.3 has larger headline, intro and
caption, lines wrap and nothing is cut off. At 1.3 "Log ind" and "Menu" nearly touch.

**2026-12-26.** The smoke test applies all patches of the app in one run (before: one run per patch).
