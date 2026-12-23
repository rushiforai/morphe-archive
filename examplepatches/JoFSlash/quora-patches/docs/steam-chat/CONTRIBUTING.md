# Contributing to the Steam Chat patches

Steam Chat is a React Native app: its screens are Hermes bytecode (version 96) in `assets/index.android.bundle`.
`shared/HermesBundle.kt` changes it in place. It can make a string read as another one the bundle already has, and
make a named function return at once. Both throw when what they look for is gone.

`python .github/scripts/check_app.py steam-chat <steam-chat.apk> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the sign-in screen, so try changes to
the chat on a phone.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
