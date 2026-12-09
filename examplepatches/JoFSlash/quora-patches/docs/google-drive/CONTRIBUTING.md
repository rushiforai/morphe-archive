# Contributing to the Google Drive patches

Drive is obfuscated, but its own screens (`com.google.android.apps.docs.*`) keep their names. It has no PairIP and no
check of its own signature. Version names look like `2.26.492.0.all.alldpi`; APKMirror leaves out `.alldpi`, so the
daily version workflow doesn't cover Drive yet (no `versions` in `.github/apps/google-drive.json`).

- **GmsCore support** always renames the package to `app.morphe.android.apps.docs`: Drive is a system app on most
  phones, so a re-signed one can't be installed over it. MicroG-RE gets the original package name and Google's platform
  certificate (`38918a45…`), one of the keys it accepts as Google's own; the rotated certificate isn't.
  Drive compares its package name with `com.google.android.apps.docs` in many places (Drive and the Docs editors share
  code) and names its own screens with it, so the patch changes every string that is exactly that. Without it,
  opening a file crashes with `InProcessPicoTarget is only accessible to Drive`. Two `switch`es on the package name
  compare hash codes and aren't changed; both only concern Google One.
- **Start tab** replaces what Drive reads from the preference `navigation_last_tab` (`Home`, `Starred`, `Shared` or
  `Drives`, which is Files).
- **Black theme** changes the dark background colors in the resources, for the screens made of views, and in
  Compose's ColorScheme constructor, found by its `toString`, for the rest. The wallpaper's colors tint them, so dark
  grays with a little color count too.
- **App lock** starts its own screen over every other one while the app is locked; a view over the content wouldn't cover
  dialogs. Only the main process locks: the state isn't shared with the few screens in other processes.
- **Hide Get more storage** and **Hide scan button** move the buttons into a parent that is gone, because the app looks
  them up and shows them itself.
- **Hide promos** stops GrowthKit's "show promo" methods, found by their `PromoContext` parameter, except the one for
  permission requests. Screens that block an outdated version stay.
- **Hide Google One banners** never fills the banner view model's two Compose states.
- **Hide Gemini** makes the account's `GenAiSettings` read as off.

The last three can't be seen in an account that gets no promos or Gemini, so they are only checked in the code.

The file menu is missing from `uiautomator dump`; use a screenshot to tap in it. The emulator test only starts the
app: signing in needs MicroG-RE with an account, so try changes on a phone, with a file made for the test.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
