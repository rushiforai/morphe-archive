# Contributing to the TradingView patches

These patches use code that several apps share:

- **Hide ads** makes the app's own banner view return before it asks for an ad.
- `shared/Trackers.kt` turns the trackers off, in the manifest where they have a setting for it.

They throw when what they look for is gone.

`python .github/scripts/check_app.py tradingview <tradingview.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also try
a chart and the watchlist.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
