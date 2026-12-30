# Niagara Launcher analysis

## Supported build
- `bitpit.launcher` 1.16.43 (1650), Android 8 / API 26+. The patches change only DEX code and the manifest, so all four ABIs are supported.
- Original: one universal APK, SHA-256 `dd4cd476f8d37a76816e76d0082aca0b87991575b61ee5af6be563c36b7d2fb2`.

## The touch delay
One UI Home (`com.sec.android.app.launcher`, log tag `HoneySpace`) covers the home app with a full-screen `recents_animation_input_consumer` until its closing animation ends, about 0.8 s after a swipe home is released. Swipe speed and length do not matter, and Niagara's own animation is not the cause. An app started in that time stays hidden just as long, because Shell merges the launch into the running recents transition.

## Fix One UI touch delay
`HomeActivity.onNewIntent` receives the Home intent within about 10 ms of release and starts one of the first two parts:

- **`TouchOverlay`** is a transparent accessibility overlay above the input consumer that forwards touches to Niagara from about 0.07 s. It uses Niagara's own accessibility service for locking the screen and needs Android 11.
- **`TouchReleaseActivity`** is the fallback without the service or after a landscape app. This invisible activity closes as soon as it has focus, which makes One UI let touches through from about 0.25 s.
- **`ClosingAnimation`** works with the overlay and needs `WRITE_SECURE_SETTINGS`. On a tap it sets the global `animator_duration_scale` to 0, which ends One UI's animation. The overlay passes the tap on once Niagara has focus and the scale is restored, so the app opens with its usual animation. The scale is saved first, in case Niagara dies in between.
- **`TouchSetup`** keeps the other parts working. 5 s after Niagara gets focus it takes `WRITE_SECURE_SETTINGS` from Shizuku (`pm grant` as the shell user) if it is missing. With the permission it restarts an accessibility service that is enabled but not connected, once per process, and turns a service that was on before on again. If the service is off again within 24 h of that, it was the user, so it stays off. Entries of other apps are kept.

Touches alone were not enough for scrolling. On every Home intent Niagara slides the list in with a spring that sets the offset of `RubberBandLayout` on every frame for about 0.5 s. Dragging the list past its end changes the same offset, so the spring undid it. `TouchLockoutEdits.stopSpringOnDrag` makes `setOverscroll(int)`, which only drags call, cancel that spring first; Niagara's other spring still brings the list back on release. The spring class, its field and its cancel method are R8-renamed. `cancel()` is found by its AndroidX error message, and the field as the only spring of the list that `HomeActivity` reads.

The [patch notes](patch-notes.md#niagara-touch-delay-setup) has the steps for the user. The patch does nothing on other phones, on the lock screen or when Niagara already has focus. The delay remains when Android starts Niagara from scratch, because `onNewIntent` is not called then.

Times from the release of the swipe on a Galaxy S25 (One UI 9), which explain the design:

- **Animation scale.** One UI reads the animator scale on every frame, so 0 ends its animation within 28 ms. The transition and window scales have no effect.
- **Invisible activity.** It has no effect in the task of the home app, or when it is finished before it has focus. Held for 900 ms, it lost every tap.
- **Rotation.** After a landscape app One UI hides the overlay until about 0.74 s. The invisible activity makes it rotate back at about 0.05 s.
- **Notifications.** They lie below the overlay, so it leaves the top 200 dp free. A banner for an incoming call reached 145 dp.
- **Starting apps.** Starting one before the scale is restored saves about 0.05 s but shows no opening animation.
- **Accessibility service.** Turned on within a second of an install, it stayed marked as crashed until it was turned off and on.

These did not show an app sooner: the Home or Back key, no or another animation, `FLAG_ACTIVITY_TASK_ON_HOME`, the Home intent first, a translucent or freeform helper, and `makeLaunchIntoPip`. A picture-in-picture helper did (0.21 s), but the system shows a card with its icon for about 0.5 s.

## Close apps into their icon
One UI Home sends `gesture_nav_contract_v1` with the Home intent and unpatched Niagara answers with the icon position (`CloseAppAnimationView`), but One UI's `GestureContract` only logs the answer. However, `AppCloseAnimationDelegate.findTargetView` first looks for the closing app in a list of status bar chips (`OnGoingChipInfo`: package, portrait and landscape rectangle), also when another home app is in use. The patch supplies that list:

- **`CloseToIcon`** collects the positions 0.5 s after Niagara regains focus following a Home intent. It sends them if they changed or if the contract's reply binder belongs to a new One UI Home process. Niagara owns the chip source that One UI gets: One UI unregisters from it when SystemUI connects again and brings its own list, for example after a crash, and the next return home sends the positions again. It gives up when One UI refuses three times in a row; if Shizuku does not start the service, that does not count.
- **`IconFinder`** runs Niagara's own icon search on a `CloseAppAnimationView` that is never shown. The class keeps its name and `onGlobalLayout` runs the search. The patch adds the `IconSearch` interface to it for the obfuscated members. `SendIconPositionFingerprint` finds the rectangle with the icon position and the field for the closing app; the other two fields are the only ones of their type. Every icon found needs a new view: the search also draws the icon, and `SurfaceView` without a surface delays repeated drawing by 100 ms on the main thread.
- **`ShellService`** runs as the shell user in a short-lived Shizuku user service, which `ShizukuAccess` starts for one call at a time. The shell user holds `STATUS_BAR_SERVICE`, but cannot bind One UI's gesture service, so it takes SystemUI's existing connection with `IActivityManager.peekService`. It calls `ILauncherProxy.onInitialize` with only a chip source, which leaves the other parts alone, and sends the list to the listener that One UI then registers. The transaction codes come from the classes in One UI Home's APK.

Niagara also hides the real icon and shows a copy in a `SurfaceView` on top of everything until One UI answers, which never happens, or 800 ms pass. With `Fix One UI touch delay` the list can be scrolled in that time, and the copy stayed in place. `CloseToIcon.takeContract` therefore removes the extra from the Home intent on Samsung phones, so Niagara never makes the copy. Both patches call it, because either can be used alone and their hooks run in any order.

Limits:

- SystemUI's own chips are lost until One UI Home restarts, because there is no known way to read them.
- The window fades out before it reaches the icon. One UI sets that curve, and the list only carries rectangles.
- If the user already opened the alphabet or the search page, the last positions stay in use. A message preview moves the rows below it, so the next swipe home can be slightly off.
- In landscape the window drifts slightly, because One UI does not convert the rectangle for the rotation.

The Shizuku API 13.1.5 is packed into the runtime. Its provider needs `rikka.sui` at startup; without it Niagara crashes. A test checks that the runtime brings every class it uses.

## Fix search keyboard
For about 0.7 s after a swipe home, input focus stays with the closing animation, and Android ignores `showSoftInput` from a window without focus. Niagara asks for the keyboard once, when the search page opens and its field does not have the focus yet. The field keeps the focus, so Niagara does not ask again. This is [Niagara's own bug](https://feedback.niagaralauncher.com/p/search-keyboard-not-opening), reported on Pixel, Motorola and Samsung phones. **Fix One UI touch delay** probably makes it more frequent, because it lets swipes through before Niagara has focus.

`SearchKeyboard` remembers a request made without window focus and repeats it when `HomeActivity` gets focus, if the search field is still in use. It posts the repeated request, because Android connects the field to the keyboard only after `onWindowFocusChanged`. `onPause` drops the request. Two places ask for this keyboard: `OpenSearchKeyboardFingerprint` finds the one for opening the page, and `ShowSearchKeyboardFingerprint` the event `SHOW_KEYBOARD_FOR_TOOLBAR_EDIT_TEXT`. Other text fields are left alone.

## Unlock premium
The account state has three flags: Pro, account access and trial. The patch sets the first two in the constructor. The account token and billing stay as they are.

Niagara's copy protection notices when the first flag says Pro but the stored token does not contain `"pro":true`. The check runs when a known entry of the app list is updated, and searches the token for the three base64 forms of the claim (`byI6dHJ1`, `cm8iOnRy`, `cHJvIjp0`). If it finds none, it sets the bits 1, 4, 16 and 2048 in the `flags` column of the `App` table and repeats after 0.3 s, about as often as the package name has characters. Entries with bit 16 make Niagara show a tile with hundreds of digits on the home screen, the `channel_version` tip.

Without Pro, Niagara skips the search and clears these bits. The patch therefore replaces the Pro flag with false where this check reads it (`ProTokenCheckFingerprint`), and nowhere else. Entries that an earlier patched version already marked are cleared when Niagara next updates them, which for most apps is when the app itself is updated. Installing the same Niagara version again does not update them. One marked entry that is not hidden is enough for the tile, and Niagara adds the tile when it loads the database.

To clear the marks at once, install the fixed version, type `/ba` in Niagara's search and press Enter, wait a few seconds, then force stop Niagara and open it again. `/ba` is the hidden command `REFRESH_APPS`, which updates every entry. On a version without the fix it does not clear them.

## Weather patches
Niagara's `weather2` request needs an account; without one it fails with `st missing` before anything is sent. **Use Open-Meteo weather** runs first in that coroutine:

- **`OpenMeteo`** requests the forecast, with the location rounded to two decimals (about 1 km). If that fails, Niagara sends its own request. Without an account, the hook replaces the `st missing` error with the one for an unreachable server, because only that one makes Niagara wait for a connection and retry (up to five times) instead of waiting for the next refresh (1 h by default).
- **`ForecastConverter`** turns the answer into Niagara's `WeatherResponse` JSON. The hook passes it to the code after the stock request, so Niagara parses and caches it as usual.

Open-Meteo has no temperatures per part of the day, so these come from the daily high and low. Where the sun does not rise or set, it answers with midnight; the converter sends 0, for which Niagara shows no sunrise or sunset. Open-Meteo sends only weather codes, so `ConditionTexts` adds the texts in the phone's language, or else the one Niagara asks for (it only knows OpenWeather's codes, so a Czech phone gets `en`), from Breezy Weather's translations (English where one is missing). To update it, run `scripts/generate-condition-texts.py` on a Breezy Weather checkout. The weather tile is a Pro feature. Open-Meteo is free for non-commercial use, and its data is licensed under CC BY 4.0.

**Open Breezy Weather:** the long press starts OpenWeather with a fixed intent. `WeatherApp` swaps in Breezy Weather's launcher activity if `org.breezyweather` is installed.

Both patches are based on [Heval's Morphe Patches](https://github.com/heval99/Heval-Morphe-Patches). yr.no was rejected as a source: outside the Nordic countries it has no rain probability, sunrise needs a second request, and its terms ask mobile apps to use a proxy.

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

## Updating
A fingerprint that still matches is not enough. Check these too:

1. `HomeActivity.onNewIntent` still receives the Home intent, and the manifest declares no `WRITE_SECURE_SETTINGS` and no Shizuku provider.
2. `ReturnHomeFingerprint` still finds the spring that slides the list in. If not, look in `HomeActivity`'s Home handling for the spring started with the offset of `AlphabetWaveView`. `setOverscroll(int)` is still called only by drags.
3. `CloseAppAnimationView.onGlobalLayout` still runs the icon search, and `SendIconPositionFingerprint` finds the rectangle that is sent to One UI.
4. The parser of the account token still passes the flags in the order Pro, account access, trial. The only flag that `ProTokenCheckFingerprint` reads is Pro, and without it the check still clears the bits and skips the wait. The three base64 strings occur in no other method.
5. Around the weather edits, the registers, fields and types still mean the same, as do the JSON names in the `backend.weather.model` serializers. The fetch contains the strings `weather2`, `lat`, `long` and `lang`, and the long press `uk.co.openweather.MainActivity`.
6. Both search keyboard fingerprints still find the search field, the `EditText` of the class that hides the keyboard when the results are scrolled, and no other place asks for its keyboard. Niagara still disables the field when search closes. If Niagara fixed the bug, drop the patch.

One UI updates can break the Samsung patches as well, so repeat the measurements above on the phone.

## Not tested
- **1.16.43 on a phone:** the touch delay and starting apps, both weather patches, and the Pro state and trial prompt. The touch delay was last measured with 1.16.37 and closing into the icon with 1.16.42, both on a Galaxy S25.
- **Search keyboard:** closing search again before Niagara has focus, after a landscape app, without `Fix One UI touch delay`, and phones other than Samsung. That the keyboard appears after a quick swipe was confirmed on the phone.
- **Touch delay:** the lock screen, real fingers, dragging an app out of a long press, a held tap that ends by focus or timeout, and denying the Shizuku request.
- **Close to icon:** work profile apps and the effect on the battery.
- ARMv7, x86 and x86_64.
