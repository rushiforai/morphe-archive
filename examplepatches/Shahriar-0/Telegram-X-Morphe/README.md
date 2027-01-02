# Low Mist Patches

A collection of custom patches for Android applications, built for use with Morphe.

## ❓ About

Custom patches for multiple Android applications.


### How to use these patches

Click here to add these patches to Morphe: https://morphe.software/add-source?github=Shahriar-0/low-mist-morphe

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.2.0](https://github.com/Shahriar-0/low-mist-morphe/releases/tag/v1.2.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;30 patches total
<details open>
<summary>📦 Telegram X&nbsp;&nbsp;•&nbsp;&nbsp;30 patches</summary>
<br>

**🎯 Supported versions:**

| 0.29.3.1840-arm64-v8a | 0.29.3.1840-arm | 0.29.3.1840-nop-arm |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Ask before sending](#ask-before-sending) | Adds options to ask before a sticker, GIF, voice message or video message is sent. |  |
| [Auto archive](#auto-archive) | Adds options to return archived chats to the archive when there is a new message, and to archive whole types of chats with exceptions. |  |
| [Custom channel names](#custom-channel-names) | Adds an option to the menu of channels and groups to give them another name that only you see. |  |
| [Disable haptic feedback](#disable-haptic-feedback) | Adds an option to not vibrate when something is tapped or held. |  |
| [Disable update checks](#disable-update-checks) | Stops Telegram X from offering updates, which cannot be installed over a patched app. |  |
| [Ghost mode](#ghost-mode) | Adds options to hide read receipts, typing, being online, screenshots and the links you type. |  |
| [Hide "Send as" button](#hide-send-as-button) | Adds an option to hide the button next to the text field that changes who you write as. |  |
| [Hide archive](#hide-archive) | Adds an option to remove the archive from the chat list, so it is not opened by accident. |  |
| [Hide birthday suggestion](#hide-birthday-suggestion) | Stops Telegram X from asking for a birthday. |  |
| [Hide channel button](#hide-channel-button) | Adds an option to hide the mute or discuss button at the bottom of channels. |  |
| [Hide folder counters](#hide-folder-counters) | Adds an option to hide the number of unread chats on the tabs of the chat list. |  |
| [Hide people and messages](#hide-people-and-messages) | Hides the people you block, and adds options to hide other people without blocking them, and messages with words that you choose. |  |
| [Hide phone number](#hide-phone-number) | Adds an option to cover your own phone number in the menu, the settings and your profile. |  |
| [Hide pinned messages](#hide-pinned-messages) | Adds an option to hide the pinned messages of every chat until they are opened from the chat menu. |  |
| [Hide reaction effects](#hide-reaction-effects) | Adds an option to hide the effect around a new reaction. |  |
| [Hide similar channels and bots](#hide-similar-channels-and-bots) | Adds an option to hide the similar channels and bots in profiles. |  |
| [Ignore mentions in muted chats](#ignore-mentions-in-muted-chats) | Adds an option to get no notification for mentions, replies and pinned messages in chats you muted. |  |
| [Install as a separate app](#install-as-a-separate-app) | Gives Telegram X another package name, so it can be installed next to the official one. It has its own login and data. Notifications may not arrive while it is closed. Do not use this together with "Clone app". | • Package name<br>• App name |
| [Keep deleted messages](#keep-deleted-messages) | Adds an option to keep showing messages after the sender deletes them. |  |
| [Message times with seconds](#message-times-with-seconds) | Adds an option to show the seconds in the time of messages. |  |
| [Monet accent theme](#monet-accent-theme) | Adds an option to use the wallpaper colors of Android for the themes of Telegram X. Needs Android 12 or later. |  |
| [My messages](#my-messages) | Adds "My messages" to the menu of a group, which shows only the messages you sent. |  |
| [Play voice messages one at a time](#play-voice-messages-one-at-a-time) | Adds an option to stop after a voice message or video message, instead of playing the next one. |  |
| [Reliable file saving](#reliable-file-saving) | Fixes saving music and other files, which sometimes does nothing and shows no error. |  |
| [Remove Telegram X sponsored messages](#remove-telegram-x-sponsored-messages) | Removes sponsored messages, search results and video ads, and the channel a proxy adds to the chat list. |  |
| [Remove link tracking](#remove-link-tracking) | Removes tracking from links that are opened, copied or shared. |  |
| [Repeat message](#repeat-message) | Adds "Repeat" to the menu of a message, which sends the same message again. |  |
| [Reveal spoilers](#reveal-spoilers) | Adds an option to always show text and media that is hidden as a spoiler. |  |
| [Sticker size and time](#sticker-size-and-time) | Adds options to change the size of stickers in chats, and to hide the time on them. |  |
| [Unlock restricted content](#unlock-restricted-content) | Allows saving, copying, forwarding and taking screenshots in channels and groups that restrict it. |  |

</details>

<!-- PATCHES_END -->

Open **Low Mist** in the settings of Telegram X to turn features on and off. The [roadmap](docs/roadmap.md) has what is
planned next.

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

On Windows, `scripts/dev.ps1` does all of this, and can also patch and install the app.
See [Development](docs/development.md), and [How the Telegram X patches work](docs/telegram-x.md).

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Low Mist Patches are licensed under the [GNU General Public License v3.0](LICENSE)
