# Contributing to the Memento Database patches

These patches use code that several apps share:

- `shared/Trackers.kt` turns the trackers off, in the manifest where they have a setting for it.

They throw when what they look for is gone.

`python .github/scripts/check_app.py memento <memento.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also try
a library, an entry and its sync.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
