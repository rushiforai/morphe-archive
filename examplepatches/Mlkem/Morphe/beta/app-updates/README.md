# App updates beta

Open **Sources → + → Remote** and paste the manifest URL below. If **mlkemac app updates** is already installed as a remote source, open its card and tap **Update**. The current version is **1.0.0-beta.2**.

```text
https://raw.githubusercontent.com/Mlkem/Morphe/dev/beta/app-updates/patches-bundle.json
```

On that source, enable **Pre-release patches** and **Experimental app versions**, then check that the app is selected under **Apps**. The main collection and this beta use separate source identities in Morphe. For a build patched with the main collection, select the new original APK and this beta’s patches manually the first time. After installation, the app’s **Patch source used** row should include this beta.

For a local import, use [mlkemac-app-updates-1.0.0-beta.2.mpp](mlkemac-app-updates-1.0.0-beta.2.mpp). Local imports require a fresh file for each source update.

| Tested ARM64 app | Build | Verified patch selection |
| --- | --- | --- |
| Walmart Canada 26.41.4 | 26410415 | All 15 Walmart patches applied together, including Patch Tools, price history, stock availability and Aeroplan. The optional Remove Shop patch is off by default. |
| Music League 2.0.0 | 515 | Disable ad SDK manifest components and Hide tab bar ad banner and reserved space. The native tab-bar placement calls both patched layout methods. |
| PushPress Members 3.49.0 | 1850681661 | Workouts: force CrossFit class. |
| Anker eufy 6.1.40_33274 | 33274 | Hide Discover, Smart and Shop, hide promotions, and auto-confirm mobile-data streaming. Use all splits, including the feature asset pack. Each option is independent. |
| GPS Emulator 3.44 | 344 | Disable Play Store updates for tested app versions (optional). |
| Open With 1.5 | 23 | Disable Play Store updates for tested app versions (optional). |

GPS Emulator and Open With now have explicit app-version targets for the existing optional Play Store update setting. The universal patch remains available separately. Morphe Desktop rebuilt the listed combinations. Signed-in app behavior and camera streaming still need device testing. The main collection has its own release feed. [Validation details](validation.json).
