# Patch notes

Setup steps, limits and data that leaves the phone. How the patches work is in the analyses next to this file.

## Originals and updates

Select a lawfully acquired original of the listed version: an APK with all code, resources and native libraries, or a complete XAPK/APKM/APKS that Morphe can merge. Another distribution of the same version may contain different bytes, which the patches reject. If Manager cannot find the exact build, pick your original from storage.

With **Optimize for device architecture**, Manager merges only the split of the device's preferred ABI, so the archive must include it. Do not strip ARM64 libraries from eduVULCAN.

Keep the same app signing key for later updates. Manager keeps its own key for apps patched on the phone.

## eduVULCAN saved login

**Load messages from the web portal** needs your eduVULCAN portal login, because the portal session expires overnight. The app asks for it when Messages first needs it.

- **Storage:** the login and the Messages cookies are stored per account in the app's private data, encrypted with a non-exportable Android Keystore key. There is no unencrypted fallback. This does not protect against a compromised or rooted device.
- **Use:** the password is sent only to `https://eduvulcan.pl`, when the session has expired. Automatic logins stop after a rejected password, after three unexplained failures, or when the portal asks for 2FA, consent or a password change.
- **Removal:** long-press the app icon, choose **Logowanie Wiadomości**, then **Usuń i wyłącz**. Logging out, removing the account or clearing the app's data also deletes it.

## Niagara touch delay setup

**Fix One UI touch delay** works without setup, but these two steps make it faster:

- **Accessibility service:** turn on Niagara under **Settings > Accessibility**. Touches then work almost at once after swiping home. This needs Android 11.
- **Animation permission:** with the service on, this lets apps open without waiting for One UI's closing animation. Niagara gets it from [Shizuku](https://shizuku.rikka.app) if that is running: allow the request, which appears once. Without Shizuku, grant it from a computer. Either way, once is enough. It survives updates but not an uninstall.

```sh
adb shell pm grant bitpit.launcher android.permission.WRITE_SECURE_SETTINGS
```

With the permission, the patch briefly sets the system-wide animator scale to 0 on a tap and then restores it. It also restarts the accessibility service if it shows as crashed, for example after an app update, and turns it on again if Android turned it off. If you turn it off yourself, it therefore comes back once. Turn it off again within 24 hours and it stays off.

## Niagara close-to-icon setup

**Close apps into their icon** needs One UI's swipe gestures and [Shizuku](https://shizuku.rikka.app); adb cannot replace it here. Start Shizuku, go to the home screen and allow the request, which appears once. To change the answer later, use the Shizuku app. Without Shizuku, for example after a reboot, One UI's normal animation plays.

- After rearranging the home screen, the first swipe home still uses the old positions.
- Apps with a live chip in the status bar no longer close into the chip.
- One UI keeps the positions until it restarts. Restart the phone if you stop using Niagara.

## Niagara weather

**Use Open-Meteo weather** sends the forecast location, rounded to about 1 km, to [Open-Meteo.com](https://open-meteo.com) (data under CC BY 4.0). The weather tile is a Pro feature, so select **Unlock premium** too. If Open-Meteo cannot be reached, Niagara uses its own server, which needs an account.

## StepsApp MicroG setup

**MicroG support** requires [Morphe MicroG 8](https://morphe.software/microg). For Google sign-in, add your account in MicroG. Account and push registration requests can reach Google through MicroG.

Google Fit does not work, because MicroG does not support it: the sync stops with an error about permissions. The trackers in StepsApp get an empty advertising ID.
