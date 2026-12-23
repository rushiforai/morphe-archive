# Contributing to the Soul Browser patches

These patches use code that several apps share:

- `shared/AdSdks.kt` points the requests of Google's next generation ads SDK at the phone itself, so they fail.

They throw when what they look for is gone.

`python .github/scripts/check_app.py soul-browser <soul-browser.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also try
some pages and a download.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
