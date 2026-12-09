# Contributing to the Steam patches

Steam is a React Native app, so its own screens (the library, Steam Guard, the search suggestions) are Hermes
bytecode, which these patches don't touch. The store and the community are web pages: the patches hook
`RNCWebViewClient`, whose names aren't obfuscated, and run scripts and styles in the pages from `extensions/steam`.

- **Keep away from the account.** `Pages.java` decides which pages may be changed: only the store and the
  community, and never signing in, the cart, paying, trading, confirmations or account pages. Every patch has to
  go through it. Don't log addresses: they can hold account names.
- **Other sites are asked by the app** (`GameInfo.java`), without Steam's cookies, as the store's content security
  policy doesn't let its pages do that.
- **Options reach the extension as replaced strings.** The string has to be returned by a method: the compiler
  merges a constant into other strings, and then there is nothing to replace.

`python .github/scripts/check_app.py steam <steam.apk> --cli <morphe-cli.jar> --install --expect-screen` patches
Steam with every patch and starts it, as the emulator test does. That only reaches the sign-in screen, so try
changes on a phone too, in a clone (the Clone app patch), and leave Steam Guard in the official app. This opens a
page in the clone:

```bash
adb shell am start -n com.valvesoftware.android.steam.community.clone/com.valvesoftware.android.steam.community.MainActivity \
    -a android.intent.action.VIEW -d https://store.steampowered.com/app/413150/
```

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
