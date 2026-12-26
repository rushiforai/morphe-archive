# Niagara Launcher analysis

## Supported build
- Package: `bitpit.launcher`, version `1.16.42` (version code `1649`), Android 8 / API 26+, target SDK 36. The original is a single universal APK with ARM64, ARMv7, x86 and x86_64 libraries. Support is declared for all four: the patches change only DEX code and the manifest, so the edits are the same for each. ARMv7, x86 and x86_64 have not been tested on a device or emulator.
- Original APK SHA-256: `1087c7abead122253c1177f4c0b62cc5d6fbdf32cd1d4b34422e7553aabcf622`
- `classes.dex` SHA-256: `28e4dae1966329b8f856a3865256e8c185e97c9c1468bb97c529ccc5af4b1071`

## Root cause
One UI Home (`com.sec.android.app.launcher`, log tag `HoneySpace`) covers the home app with a full-screen `recents_animation_input_consumer` until its closing animation ends, about 0.8 s after a swipe home is released. Swipe speed and length do not matter, and Niagara's own animation is not the cause. An app started in that time stays hidden just as long, because Shell merges the launch into the running recents transition.

## Patches
- **Fix One UI touch delay** — shortens the time Samsung phones ignore touches after swiping home. Not selected by default.
- **Close apps into their icon** — on Samsung phones, makes the closing app shrink towards its icon in Niagara. Needs Shizuku. Not selected by default.
- **Unlock premium** — unlocks Niagara Pro and skips the 7-day trial prompt. Selected by default: yes.
- **Open-Meteo weather** — gets the weather tile's forecast from Open-Meteo.com, so it works without a Niagara account. Selected by default: yes.
- **Open Breezy Weather** — long-pressing the hourly forecast opens Breezy Weather, if installed, instead of OpenWeather. Selected by default: yes.

`Unlock premium` forces the first two parameters of the R8-renamed account flags class `Lb/As6mB6CxoT;` `(Z,Z,Z)` constructor to true. The three-boolean state is built by the JWT account parser; the first flag is the Pro switch, the second is the account access switch and the third is the trial/no-claim value. The JWT parse, stored data and billing stay untouched. The class and method names are R8-renamed, so after an update check the JWT parser's constructor call and the three-boolean class shape again.

`HomeActivity.onNewIntent` receives the Home intent within about 10 ms of release and starts one of the first two mechanisms:

- **`TouchOverlay`** is a transparent accessibility overlay above the input consumer that forwards touches to Niagara from about 0.07 s. It uses Niagara's own accessibility service for locking the screen and needs Android 11.
- **`TouchReleaseActivity`** is the fallback without the service or after a landscape app. This invisible activity closes as soon as it has focus, which makes One UI let touches through from about 0.25 s.
- **`ClosingAnimation`** works with the overlay and needs `WRITE_SECURE_SETTINGS`. On a tap it sets the global `animator_duration_scale` to 0, which ends One UI's animation. The overlay passes the tap on once Niagara has focus and the scale is restored, so the app opens with its usual animation. The scale is saved first, in case Niagara dies in between.
- **`TouchSetup`** keeps the other parts working. 5 s after Niagara gets focus it takes `WRITE_SECURE_SETTINGS` from Shizuku (`pm grant` as the shell user) if it is missing. With the permission it restarts an accessibility service that is enabled but not connected, once per process, and turns a service that was on before on again. If the service is off again within 24 h of that, it was the user, so it stays off. Entries of other apps are kept.

Touches alone were not enough for scrolling. On every Home intent Niagara slides the list in with a spring that sets the offset of `RubberBandLayout` on every frame for about 0.5 s. Dragging the list past its end changes the same offset, so the spring undid it. `ReturnSpringEdits` makes `setOverscroll(int)`, which only drags call, cancel that spring first; Niagara's other spring still brings the list back on release. The spring class, its field and its cancel method are R8-renamed: after an update, look in `HomeActivity`'s Home handling for the spring started with the offset of `AlphabetWaveView`.

The user-side steps are in the [README](../README.md#niagara-touch-delay-setup). The patch does nothing on other manufacturers' phones, on the lock screen or when Niagara already has focus. The original delay remains when Android starts Niagara from scratch, because `onNewIntent` is not called.

## Close to icon
One UI Home sends `gesture_nav_contract_v1` with the Home intent and unpatched Niagara answers with the icon position (`CloseAppAnimationView`), but One UI's `GestureContract` only logs the answer. However, `AppCloseAnimationDelegate.findTargetView` first looks for the closing app in a list of status bar chips (`OnGoingChipInfo`: package, portrait and landscape rectangle), also when another home app is in use. The patch supplies that list:

- **`CloseToIcon`** collects the positions 0.5 s after Niagara regains focus following a Home intent. It sends them if they changed or if the contract's reply binder belongs to a new One UI Home process. Niagara owns the chip source that One UI gets: One UI unregisters from it when SystemUI connects again and brings its own list, for example after a crash, and the next return home sends the positions again. It gives up when One UI refuses three times in a row; if Shizuku does not start the service, that does not count.
- **`IconFinder`** runs Niagara's own icon search on a `CloseAppAnimationView` that is never shown. The class keeps its name and `onGlobalLayout` runs the search; the other members are found by type, and the patch checks their shape. Every icon found needs a new view: the search also draws the icon, and `SurfaceView` without a surface delays repeated drawing by 100 ms on the main thread.
- **`ShellService`** runs as the shell user in a short-lived Shizuku user service, which `ShizukuAccess` starts for one call at a time. The shell user holds `STATUS_BAR_SERVICE`, but cannot bind One UI's gesture service, so it takes SystemUI's existing connection with `IActivityManager.peekService`. It calls `ILauncherProxy.onInitialize` with only a chip source, which leaves the other parts alone, and sends the list to the listener that One UI then registers. The transaction codes come from the classes in One UI Home's APK.

Niagara also hides the real icon and shows a copy in a `SurfaceView` on top of everything until One UI answers, which never happens, or 800 ms pass. With `Fix One UI touch delay` the list can be scrolled in that time, and the copy stayed in place. `CloseToIcon.takeContract` therefore removes the extra from the Home intent on Samsung phones, so Niagara never makes the copy. Both patches call it, because either can be used alone and their hooks run in any order.

This replaces SystemUI as the source of the list. There is no known way to read its real chips, so those are lost until One UI Home restarts. The window fades out before it reaches the icon. One UI fades it along a fixed curve, and the list only carries rectangles, so the patch cannot change that. If the user has already opened the alphabet or the search page, the last positions are kept. Message previews move the rows below them, so the first swipe home after a new message can be slightly off.

The Shizuku API 13.1.5 is packed into the runtime. Its provider needs `rikka.sui` at startup; without it Niagara crashes. A test checks that the runtime brings every class it uses.

## Weather
Niagara's `weather2` request needs an account; without one it fails with `st missing` before anything is sent. `Open-Meteo weather` runs first in the fetch coroutine (`Lb/jD9qVSs1uucUE;`):

- **`OpenMeteo`** requests the forecast, with the location rounded to two decimals (about 1 km). If that fails, Niagara sends its own request. Without an account, the hook replaces the `st missing` error with the one for an unreachable server, because only that one makes Niagara wait for a connection and retry (up to five times) instead of waiting for the next refresh (1 h by default).
- **`ForecastConverter`** turns the answer into Niagara's `WeatherResponse` JSON. The hook passes it to the code after the stock request, so Niagara parses and caches it as usual.

Open-Meteo has no temperatures per part of the day, so these come from the daily high and low. Where the sun does not rise or set, it answers with midnight; the converter sends 0, for which Niagara shows no sunrise or sunset. Open-Meteo sends only weather codes, so `ConditionTexts` adds the texts in the phone's language, or else the one Niagara asks for (it only knows OpenWeather's codes, so a Czech phone gets `en`), from Breezy Weather's translations (English where one is missing). To update it, run `scripts/generate-condition-texts.py` on a Breezy Weather checkout. The weather tile is a Pro feature. Open-Meteo is free for non-commercial use, and its data is licensed under CC BY 4.0.

The long press starts OpenWeather with a fixed intent. `WeatherApp` swaps in Breezy Weather's launcher activity if `org.breezyweather` is installed.

Both patches are based on [Heval's Morphe Patches](https://github.com/heval99/Heval-Morphe-Patches) (GPL-3.0, commit `df4d1e3`), made for Niagara 1.16.41. A direct yr.no source was rejected: outside the Nordic countries it has no rain probability, sunrise needs a second request, and its terms ask mobile apps to use a proxy.

After an update, find the fetch by the strings `weather2`, `lat`, `long` and `lang`, and the long press by `uk.co.openweather.MainActivity`. Then check the registers in `WeatherEdits` and the JSON names in the `backend.weather.model` serializers again.

## Findings
Times are from swipe release on a Galaxy S25 (One UI 9, Android 17), system animations at 1x.

- **Animation scales.** One UI Home reads the animator scale on every frame, so 0 ends a running animation within 22–28 ms. The transition and window scales have no effect.
- **Invisible activity.** It has no effect in the same task as home, or when finished before it has focus. Holding it for 900 ms lost every tap.
- **Rotation.** After a landscape app One UI hides the overlay until about 0.74 s. The invisible activity makes it rotate back at about 0.05 s.
- **Notifications.** Heads-up notifications lie below the overlay, so it leaves the top 200 dp free. An incoming-call banner reached 145 dp. Early Niagara taps in that strip are lost.
- **App launches.** Launching before restoring the scale is about 0.05 s faster but shows no opening animation.
- **Accessibility service.** Turning it on within a second of an install left it marked as crashed until it was turned off and on again.

## Approaches that failed
- **Launching differently.** Home or Back key, no or a custom animation, `FLAG_ACTIVITY_TASK_ON_HOME`, the Home intent first, a translucent or freeform helper and `makeLaunchIntoPip` did not show the app sooner.
- **Picture-in-picture helper.** It cancels the animation (app visible at about 0.21 s), but the system draws a card with its icon for about 0.5 s. A source rectangle or closing the helper early did not hide it.

## Validation
- **Automated.** Synthetic tests cover the manifest entries, the five hooks, the premium constructor edit, the weather edits, the forecast conversion, rejected inputs and build metadata. With `NIAGARA_TEST_ARCHIVE` set, they also check the original `classes.dex` hash, the hooks and the premium and weather edits in the real classes. For 1.16.42, Morphe Desktop patched the real APK with all four patches; it rebuilt and signed the APK (v2 signature), and the result has the expected package, version and permissions.
- **On the Galaxy S25, injected touches (1.16.37).**
  - Overlay: all 23 taps 66–738 ms after release arrived. Scrolling, long press, the alphabet bar, Recents, quick switch, the Home key, the notification shade and heads-up notifications worked.
  - Invisible activity: all taps at 0.32 s or later arrived; most at 0.22 s or earlier were lost.
  - App launches: Firefox had focus 0.1–0.16 s after the tap, against 0.67 s without `ClosingAnimation`. After a crash at scale 0, the scale was back within about 0.3 s (two runs).
- **Close to icon, on the Galaxy S25 (1.16.42, One UI Home 18.0.07.53).** With a list sent from adb, recordings showed Firefox closing towards its icon instead of the lower middle. From the patched app, Firefox and Settings closed towards their icons, and the positions matched those Niagara reports to One UI. Opening the search page or the alphabet right after the swipe kept the last positions; before that check, the search page sent an empty list. The positions were sent again after One UI Home was force-stopped, no helper process stayed behind, and with `Fix One UI touch delay` all three taps 0.3–0.5 s after the swipe opened Firefox. After a reboot Niagara started without Shizuku; once Shizuku ran, the first swipe home sent the positions and the second used them. The icon search first froze Niagara for 0.3–1.3 s (36–156 skipped frames, nine times in the log); with a new view per icon, three searches skipped none. After a SystemUI crash the first swipe home still closed to the lower middle; it sent the positions again and the next two used them. In landscape One UI uses the landscape rectangle without converting it for the rotation. It gets the portrait one, so Firefox drifted slightly left in both directions before the window faded. With Shizuku stopped, four swipes still used the positions sent before and a tap 0.4 s after the swipe opened Firefox. Once Shizuku ran again, Niagara sent the positions after another SystemUI crash without being restarted. Work profile apps and the effect on battery were not checked.
- **Scrolling during the closing animation, on the same phone.** Before `takeContract`, the Settings icon stayed in place for 0.8 s while its row scrolled away. After it, the icon moved with its row in five swipes and the log showed no `SurfaceView`. A drag that started about 0.07 s after release barely moved the list, while one at 0.3 s followed the finger. A system trace showed every touch reaching the list on time. With `ReturnSpringEdits`, five drags that started about 0.07 s after release followed the finger. Short ones returned to the normal position, up or down, and long ones opened the search page, as at 0.3 s.
- **Setup, on the same phone.** After an update without the permission, it came from Shizuku and the service was restarted. The service came back after it was switched off, stayed off the second time, and KDE Connect's service stayed on. Not checked: Android itself turning the service off, and denying the Shizuku request.
- **Not verified.** The lock screen, real fingers, the looks inside Niagara and dragging an app out of a long press. The later fixes for held taps (focus or a timeout arriving mid-tap, a second tap, short long-press delays) are only compiled. The two weather patches have not run on a device. The Pro state and trial prompt after the premium patch were not checked on a device. Purchases may not carry over to a re-signed build. Device checks for 1.16.42 are pending, including the touch timing and app launches on One UI and the weather and premium behavior.

## Measuring on a phone
Run with `adb shell sh`. This opens real apps, so keep runs short. Look up the position of a harmless app first; Firefox was at (400, 1663).

```sh
for d in 0.1 0.4 0.7 0.9; do
  am start -a android.settings.SETTINGS >/dev/null; sleep 4
  input swipe 540 2335 540 1100 120; log -t NIAT released
  sleep $d; log -t NIAT tap; input tap 400 1663; sleep 1.2
done
```

Then read `adb logcat -d -b main,system,events -v epoch` and filter for `NIAT`, `Focus entered window`, `input_interaction` and `START u0`. `input_interaction` names the window that received a touch.

- Stay away from Niagara for 4 s before each trial, or it can return to the search page. Pressing Home while already home also opens search.
- In `dumpsys input` the input consumer stays listed after it is gone. Check for `NOT_VISIBLE`.
- To turn the service on over adb, append to `enabled_accessibility_services`; never replace the list.

## Testing an update
```sh
NIAGARA_TEST_ARCHIVE=/absolute/path/to/niagara.apk ./gradlew test --rerun-tasks
```
