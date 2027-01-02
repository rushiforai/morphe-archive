# How the Telegram X patches work

Telegram X is obfuscated with R8, so most names change with every version. Two things are not obfuscated, because native
code or resources need their names:

- `org.drinkless.tdlib`, the Java interface of TDLib. TDLib is the library that does everything that involves Telegram.
- Strings, resource names, and the names of theme colors and properties.

The patches use these as much as possible.

## The TDLib hook

```
Telegram X  ── request ──>  TdlibHook.send     ──>  TDLib
            <── result ───  TdlibHook.receive  <──
            <── update ───
```

`tdlibHookPatch` replaces the two calls to the native methods of `Client` with calls to `TdlibHook`. A patch calls
`addTdlibInterceptor` with a class that implements `TdlibInterceptor`, which can

- change a request, answer it without sending it to Telegram, or hold it until the user decides (`onRequest`),
- change or remove an update (`onUpdate`),
- change a result (`onResult`), or send another request and use the result of that (`getNextRequest`).

`ChatStore`, `UserStore` and `MessageStore` always run first, and remember what Telegram really sent. Use
`StoredMessage.isRestricted` instead of `canBeSaved`, for example, because another interceptor may have changed that.

`TdlibHook.request` sends a request of the extension itself, and `injectUpdate` gives the app an update that TDLib never
sent. This is how a custom name appears everywhere without a restart.

| Patch                                | What it uses                                                                                |
|--------------------------------------|---------------------------------------------------------------------------------------------|
| Remove Telegram X sponsored messages | Answers the requests for ads with an empty result, and removes the channel of a proxy       |
| Hide birthday suggestion             | Removes `SuggestedActionSetBirthdate` from `UpdateSuggestedActions`                         |
| Unlock restricted content            | Changes `hasProtectedContent`, `canBeSaved` and `MessageProperties`, and replaces forwarding |
| Custom channel names                 | Changes the title of chats. The menu item uses the menu hook.                              |
| Keep deleted messages                | Replaces `UpdateDeleteMessages` with an edit that adds a mark                               |
| Reveal spoilers                      | Removes the spoiler formatting of received messages                                         |
| Ghost mode                           | Answers `ViewMessages`, `OpenMessageContent`, `SendChatAction` and `GetLinkPreview`, and changes `online` |
| Auto archive                         | Answers a chat that appears in the chat list with `AddChatToList`. See below.                |
| Hide people and messages             | Removes messages, notifications and chats from updates and results. See below.              |
| Ignore mentions in muted chats       | Removes the mentions from `UpdateNotificationGroup`                                         |
| Hide similar channels and bots       | Answers the requests for them with an empty result                                          |
| Ask before sending                   | Holds `SendMessage` while a dialog is open, and answers with an error that the app does not show |
| My messages                          | `ChatStore` knows which account opened a group. The rest uses the menu hook and a fingerprint. |
| Repeat message                       | Sends `ForwardMessages` to the same chat, as a copy                                         |
| Hide "Send as" button                | Removes the sender from `UpdateNewChat` and `UpdateChatMessageSender` if it is the user     |

### Auto archive

TDLib keeps the folder of a chat only while the chat is in a list. `MessagesManager::update_dialog_lists` moves it back to
the main list when it is removed, so the next message makes it appear there. Telegram itself also takes a chat out of the
archive if it gets a message and is not muted.

`AutoArchivePatch` looks at the positions in `UpdateNewChat`, `UpdateChatPosition`, `UpdateChatLastMessage` and
`UpdateChatDraftMessage`. That is a lookup by the id of the chat, and nothing at all while the options are off.

- A chat in the archive is remembered in `ArchiveChoices`, for the account that archived it.
- A remembered chat in the main list is archived right away.
- `ArchiveRules` has a type for each rule. It only applies after an incoming message, so turning a rule on does not send
  hundreds of requests, and a mistake can be undone.
- The app does not get the position in the main list while the chat is moved, so the chat does not flash there. It does
  if TDLib answers with an error.
- `AddChatToList` from the app means that the user moved the chat. Moving it to the main list forgets it, or makes an
  exception if a rule applies to it. Until TDLib answers, positions of that chat are ignored, because older ones can
  still arrive.

Secret chats and chats with yourself or Telegram are left alone.

### Hidden people and messages

`MessageFilter` decides what is hidden. It only looks at messages in groups and channels, and never at your own.
`HideMessagesPatch` applies it, which is more than removing messages from a list:

- The app asks for more messages from the last one it has, and takes an empty answer as the end of the chat. So if a
  whole page is hidden, the next page is requested before the app gets anything. `HistoryPage` finds where to go on.
- The chat list shows the newest message that is not hidden. If none is known, it is searched on the device, and until
  then the chat shows "Hidden message".
- A message is marked as read when it is on the screen, which a hidden one never is. So hidden messages are marked as
  read if the chat is open and everything before them is read. Until you open the chat, they count as unread. With
  "Hide read receipts" they stay unread, except in channels.
- The private chat with a hidden person is removed from the chat list, and from the unread badges. Searching for the
  person still finds it, and nothing is hidden inside.
- A bot that you stopped is blocked for Telegram, but is not hidden.

What is not hidden: members and reactions, replies that quote a hidden person, calls, and topics that count hidden
messages as unread.

### Restricted content

The app blocks saving, copying and screenshots itself, because of flags that Telegram sends. Changing these flags is
enough for that. Forwarding is different, because the server rejects it. `RestrictedForwarder` downloads the files,
copies them so Telegram sees new files, and sends new messages. These have no link to the original.

Only groups and channels are changed. Private chats, secret chats, disappearing messages and paid media are not.

A channel owner sees "Restrict saving content" as turned off in the app, because the app gets the changed flag.

## Patches with fingerprints

**The menu hook.** `menuHookPatch` adds items to the menu at the top right of a chat and of a profile. A patch calls
`addMenuItem` with a class that implements `MenuItem`. The app has the ids and titles of a menu in two arrays, and the
patch changes both before the menu is opened.

`messageMenuHookPatch` does the same for the menu that opens when a message is tapped, with `addMessageMenuItem` and
`MessageMenuItem`. "Repeat" and "Hide this person" are made with it. The item gets the message as Telegram sent it.

**Hide pinned messages.** The app saves for each chat which pinned message was closed last, with a key that has
`dismiss_pinned_` in it. The patch replaces reading this value, so each chat starts as if it was closed. "Pinned
message" in the menu of a chat shows them again, and the extension remembers that for the chat.

**Reliable file saving.** The app copies a file to the music or download folder itself. It gives up without an error if
the name is already used, if Telegram suggests no name or a name with a slash, or if the copy fails. The patch replaces
this with the media database of Android, and shows an error if it fails.

**Monet accent theme.** All built-in themes are classes with a method that returns the color of an id. The code for them
is generated, with one large switch. The patch changes what this method returns. The id of a color is different in each
version, but the app has a map with the name of each, and `MonetThemePatch.java` has a list of names and what they are
used for. The names are in `colors-and-properties.xml` of the
[source code](https://github.com/TGX-Android/Telegram-X/blob/main/app/src/main/other/themes/colors-and-properties.xml).
Colors with a meaning, such as errors and avatars, are not in the list. Themes that the user created are not changed.

**Remove link tracking.** Links are cleaned when they leave the app, which is in three methods: one opens a link, one
copies a text and one shares a text. Messages are not changed.

**Message times with seconds.** The app formats the time as before, and the extension adds the seconds after the last
number of the text. This keeps the language and the 12 or 24 hour format. The chat list uses the same method of the app
and is not changed.

**My messages.** The app can show only the messages of one person, from the menu of one of their messages. R8 inlined the
method for it, so the patch takes the five calls from there and puts them into an extension method.

**Hide archive.** Changes the field that says if the chat list needs the row, at every place that reads it.

**Hide phone number.** Telegram X has this itself, as a hidden feature for testers. The patch changes the check for it.

**Disable haptic feedback.** Every call to `performHapticFeedback` goes through the extension. So does
`setOnLongClickListener`, because Android itself vibrates after a long press unless the view turns it off.

**Sticker size and time.** Changes the number of pixels that the app calculates the size of a sticker from. The time is
drawn by one method for all messages with a bubble, which also draws the clock of an unsent message and can draw the
reactions. So it is only skipped for a sticker that was sent and has no reactions.

**Play voice messages one at a time.** When a message ends, the app looks for its place in the list and plays the next
one. The patch says that it has no place, which is what the app gets after the last one.

**Hide reaction effects.** All animations are added to one view above the app. A reaction that flies to its message has
to be played, because the app only shows it in the message after that. The effect around it stays in one place, and that
is how the patch knows which one to skip.

**Hide folder counters.** Changes the number to 0 before the app shows it, and for 0 it shows nothing.

**Hide channel button.** The button to join a channel is the same one as "Mute" and "Discuss". So it is only hidden for
these two, when the app is about to show it, and the button to join still works.

**Install as a separate app.** Two apps cannot have the same package name, content providers, permissions or account
type. The app has these in the manifest, in two strings, and as constants in its code, and the patch changes all of them.
If only the manifest was changed, sharing a file would crash, and the buttons of notifications would go to the official
app. Links to the Play Store keep the original name. Class names and resources do not have to be unique.

**Disable update checks.** An official update is signed with another key, so Android cannot install it over the patched
app.

**Settings.** "Low Mist" is a row in the settings of the app that opens an activity of the extension. It only shows the
settings of patches that were applied. Export and import save everything except `BLOCKED_PEOPLE` and
`OPENED_PINNED_MESSAGES`, which only make sense on one device.
