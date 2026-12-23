# Contributing to the The Weather Channel patches

These patches use code that several apps share:

- `shared/AdSdks.kt` makes the methods of the ad SDKs that ask for an ad return at once.
- `shared/Trackers.kt` turns the trackers off, in the manifest where they have a setting for it.
- `shared/RatingPrompts.kt` makes Google Play's review library answer as on a phone without the Play Store.

They throw when what they look for is gone.

`python .github/scripts/check_app.py weather-channel <weather-channel.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also try
the forecast and the radar.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
