# Yair's Morphe Patches

These are my patches for [Morphe](https://morphe.software), an app that changes other Android apps. Add this source to
Morphe Manager once, and patches for more apps show up in it when I add them.

<a href="https://morphe.software/add-source?github=yair-654/yairs-morphe-patches">
  <img src="assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Apps

| App | Version | What you get |
|---|---|---|
| **[MySudo](#mysudo)** | 2.19.0 | Private contacts, no marketing tracker, no battery popup, backups to a file |
| **[RunCam](#runcam)** | 1.0.9 | No Google, no location, no internet |

Every patch is on by default. To skip one, turn it off in Morphe Manager before you patch. The only one you can't skip
is RunCam's **Remove Google**.

## Quick start

1. Install [Morphe Manager](https://morphe.software) and tap **Add to Morphe** above.
   To add it by hand: Sources, +, and enter `https://github.com/yair-654/yairs-morphe-patches`
2. Get the app in the version from the table, as a bundle (`.apkm`, `.apks` or `.xapk`).
3. Patch it in Morphe Manager, and install.

Then see the notes for your app: [MySudo](#setting-up-mysudo) or [RunCam](#setting-up-runcam).

---

## MySudo

For MySudo (`com.anonyome.mysudo`), version 2.19.0 only. It installs next to the original app as **MySudo Patched**.

> [!IMPORTANT]
> **You need an existing MySudo account and the original app.** Creating an account needs a Google check, and plans are
> bought through the Play Store. Both only work in the original.

| Patch | What it does |
|---|---|
| **Backup to a file** | Saves your encrypted backup to any file or folder, without Google Drive, and restores it after a reinstall. |
| **Disable call statistics** | Twilio, which carries the calls, no longer gets quality and usage statistics from your phone. It still handles the calls themselves. |
| **Disable crash reports** | Google's Crashlytics gets nothing from the app. The switch in Settings stays off. |
| **Disable install tracking** | MySudo no longer records which ad or link you installed or opened the app from. |
| **Install next to the original** | Renames the app, so you can keep the original. |
| **Keep contacts private** | MySudo no longer sends your contacts' phone numbers and email addresses to its server just because the app opens or you look at a contact. Names still show. |
| **Move account guide** | Shows how to bring your account from the original app, with a button to share the QR code. |
| **Remove battery popup** | The popup that keeps asking to turn off battery optimization never shows. If calls or messages come late, you can still allow background use in Android's settings. |
| **Remove marketing tracker** | Turns off Braze, which reports how you use the app and sends marketing messages. |

### Setting up MySudo

1. Keep the original app, and install the patched one next to it.
2. Open MySudo Patched. It shows how to move your account.
3. In Android's settings, you can turn off the original app's **Contacts** permission, so it can't read your phone's contacts.

<details>
<summary><b>Moving your account from another device</b> (easiest)</summary>

Tap **Show QR code** in MySudo Patched. On the other device, open the original MySudo, go to Settings > Backup &
Import/Export > Export to another device, and scan the code.

</details>

<details>
<summary><b>Moving your account on the same phone</b></summary>

A phone can't scan its own screen, so you need a second screen, such as a computer or tablet. It doesn't need MySudo.

1. Tap **Show QR code**, then **Share QR code**, and send the picture to the second screen. The code changes every 50
   seconds, so be quick.
2. In the original MySudo, go to Settings > Backup & Import/Export > Export to another device, and scan the second screen.
3. MySudo Patched keeps waiting in the background, with a notification. Open it when it's done, and delete the picture.

</details>

<details>
<summary><b>Backup files</b></summary>

Settings > Backup & Import/Export > **Save backup to a file**. To restore, tap **Restore from a file** on the first
screen after a reinstall, and enter your recovery password.

- Only MySudo Patched can save this file. The original app can't.
- Without your recovery password, the file can't be opened, and nobody can reset it.
- It restores your account, not everything on your phone. Sudo-to-Sudo messages may be lost.
- "Forgot recovery password?" starts a new account, which only works in the original app.

</details>

<details>
<summary><b>Your contacts</b></summary>

The original app asks MySudo's server which of your contacts have MySudo too. For that, it sends their phone numbers and
email addresses:

- **When it opens**, for contacts saved in MySudo and phone contacts you assigned to a Sudo.
- **When you look at a contact**, also one that's only on your phone.

With **Keep contacts private**, it only checks a person when you call or message them. It needs that to know whether the
call or message can be encrypted.

**Good to know**

- Until you call or message someone for the first time, they have no video call button and aren't suggested for group
  video calls, even if they have MySudo.
- Contacts you create inside MySudo are still saved to your account.
- **Private contact matching** in MySudo's settings still works, and uploads your contacts in scrambled form. It's off
  unless you turn it on.

</details>

### No warranty

These patches are provided as is, without any warranty. Use them at your own risk. I take no responsibility for lost
accounts, numbers, messages, missed calls, payments or anything else that goes wrong. This project is not made, endorsed
or supported by MySudo or Anonyome Labs.

---

## RunCam

For the RunCam app (`com.runcam.runcam`), version 1.0.9. Tested with the **Helmetcam2**. The Scope Cam 2S should work too,
but I haven't tested it yet.

| Patch | What it does |
|---|---|
| **Block online content** | RunCam doesn't connect to the internet. Facebook, Instagram, YouTube, Play Store and email links open in other apps, only after you confirm. "Like us on Facebook" in Profile becomes "Privacy patches", which lists the changes. |
| **Connect without location** | Removes the location permission. The camera is recognized by its address instead of the Wi-Fi name. |
| **Remove Google** | Removes the Play Store license check, which runs every time the original app opens, and the built-in Google code. Required: a patched app doesn't open without it. |
| **Remove unused permissions** | Removes access to the phone's camera and to system settings, which the app never uses. |

### Setting up RunCam

1. Uninstall the original app first. A patched app is signed with your own key, so it can't replace it.
2. Install the patched app and allow **Nearby devices**. Helmetcam2 needs Android 12 or newer.
3. **Keep the Network permission on** (GrapheneOS has a switch for it). RunCam doesn't connect to the internet, but
   Android requires it for any connection, even to your camera over Wi-Fi.

<details>
<summary><b>Connecting a Helmetcam2</b></summary>

1. Turn on Wi-Fi and Bluetooth on your phone, then turn on the camera and connect in the app.
2. The camera turns its Wi-Fi on, and Android asks to connect to it. Tap the camera.
3. If Android doesn't find it, search again, or join the camera in Wi-Fi settings. The app shows the name and password,
   and continues by itself once the phone is on the camera's Wi-Fi.

</details>

<details>
<summary><b>It doesn't connect</b></summary>

**With a VPN:** exclude RunCam in your VPN app, or Android won't let it reach the camera. If RunCam is already excluded
and is still blocked, remove it from the list and add it again. That can also be needed after you reinstall it.

**Without one:** Profile > More services > Privacy patches has a connection log at the bottom. It's never sent anywhere.
You can copy it into a [bug report](https://github.com/yair-654/yairs-morphe-patches/issues), but it lists the names of
Bluetooth devices around you, so remove any you don't want to share.

</details>

<details>
<summary><b>Known limits</b></summary>

- With a Scope Cam 2S, a home router that uses 192.168.1.1 can look like the camera while the camera is off.
- The demo video in the app doesn't play.

</details>

---

<details>
<summary><b>Building it yourself</b></summary>

```
./gradlew buildAndroid
```

You need JDK 21 and the Android SDK. The patches end up in `patches/build/libs/`.

Each app has its own folder in `patches/src/main/kotlin/app/yair/patches/`, and in `extensions/` for the code that is
added to the app. Publishing a release on GitHub with a tag like `v1.6` or `v1.6.1` builds the patches and attaches them
to it.

</details>

## Credits

Built on [Morphe](https://github.com/MorpheApp)'s patcher and patches template. This project isn't made by Morphe,
MySudo or RunCam.

## License

[GPL-3.0](LICENSE), with Morphe's [notice](NOTICE).
