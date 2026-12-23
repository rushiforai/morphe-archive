# Contributing to the Bandcamp patches

These patches use code that several apps share:

- `shared/Trackers.kt` turns the trackers off, in the manifest where they have a setting for it.

They throw when what they look for is gone.

`python .github/scripts/check_app.py bandcamp <bandcamp.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also try
the collection and playing an album.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
