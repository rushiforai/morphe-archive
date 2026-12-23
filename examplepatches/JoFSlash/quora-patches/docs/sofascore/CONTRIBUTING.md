# Contributing to the Sofascore patches

These patches use code that several apps share:

- `shared/AdSdks.kt` makes the methods of the ad SDKs that ask for an ad return at once.
- `shared/Trackers.kt` turns the trackers off, in the manifest where they have a setting for it.

They throw when what they look for is gone.

`python .github/scripts/check_app.py sofascore <sofascore.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also try
the matches and a match page.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
