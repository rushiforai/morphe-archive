# Contributing to the AccuWeather patches

These patches use code that several apps share:

- `shared/AdSdks.kt` points the requests of Google's next generation ads SDK at the phone itself, so they fail.
- `shared/Trackers.kt` turns the trackers off, in the manifest where they have a setting for it.
- `shared/RatingPrompts.kt` makes Google Play's review library answer as on a phone without the Play Store.

They throw when what they look for is gone.

`python .github/scripts/check_app.py accuweather <accuweather.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also try
the forecast and the radar.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
