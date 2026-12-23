# Contributing to the 1DM patches

These patches use code that several apps share:

- `shared/AdSdks.kt` makes the methods of the ad SDKs that ask for an ad return at once.

They throw when what they look for is gone.

`python .github/scripts/check_app.py 1dm <1dm.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also try
a download and the browser.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
