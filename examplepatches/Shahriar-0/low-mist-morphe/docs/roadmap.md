# Roadmap

What [HushTelegram](https://github.com/SysAdminDoc/HushTelegram) can do, and what of it Low Mist has. HushTelegram
patches the official Telegram app. Telegram X is a different app with its own code, so each feature is written from
scratch here, and some make no sense for it.

HushTelegram had 84 patches when this was written.

| State | Features |
|---|---|
| Done | 33 |
| Already part of Telegram X | 17 |
| Telegram X has nothing like it | 19 |
| Not planned | 15 |

So nothing from HushTelegram is left to do. New ideas are more useful from here on than what remains below.

## Requested, and not from HushTelegram

| Feature | State |
|---|---|
| Stop asking for a birthday | Done: Hide birthday suggestion |
| Music that is sometimes not saved | Done: Reliable file saving |
| Forward and save from private channels, and take screenshots | Done: Unlock restricted content |
| Hide pins by default | Done: Hide pinned messages |
| Custom names for channels | Done: Custom channel names |
| Hide the accounts you block | Done: Hide people and messages |
| Hide people without blocking them, only on this device | Done: Hide people and messages |
| Export and import | Done: Settings > Low Mist > Backup |
| Archive chats again after they were removed, with rules and exceptions | Done: Auto archive |

## Done

| HushTelegram | Low Mist |
|---|---|
| Hide ads | Remove Telegram X sponsored messages |
| Hide sponsored proxy channel | Remove Telegram X sponsored messages |
| Hide promotional banners | Hide birthday suggestion. Telegram X has no other banners of this kind. |
| Bypass channel restrictions | Unlock restricted content, for saving, copying, forwarding and screenshots. Opening chats that Telegram blocks is not part of it. |
| Keep deleted messages | Keep deleted messages, until the chat is loaded again |
| Reveal spoilers | Reveal spoilers |
| Disable update checks | Disable update checks |
| Dynamic colors | Monet accent theme |
| AMOLED black | Monet accent theme, with "Black background". Telegram X also has its own "Night Black". |
| Save downloaded files | Reliable file saving fixes saving a file. It does not copy every download by itself. |
| HushTelegram settings | Settings > Low Mist, with export and import |
| Hide blocked users in groups | Hide people and messages. Also hides the chat, and people you did not block. |
| Hide messages by keyword | Hide people and messages > Hidden words. No regular expressions yet. |
| Suppress screenshot notification | Ghost mode > Hide screenshot notice |
| Disable draft link previews | Ghost mode > Do not look up links |
| Ignore mentions in muted chats | Ignore mentions in muted chats |
| Strip link tracking | Remove link tracking, for links you open, copy or share |
| Message times with seconds | Message times with seconds |
| My messages | My messages, in the menu of a group |
| Hide recommendations | Hide similar channels and bots |
| Disable pull to archive | Hide archive. Telegram X can only collapse the row, and pulling down shows it again. |
| Hide phone number | Hide phone number. Telegram X has it, but only testers can turn it on. |
| Turn off haptic feedback | Disable haptic feedback |
| Ask before sending a sticker | Ask before sending, also for GIFs, voice messages and video messages |
| Add Repeat to the message menu | Repeat message. Not for polls, and not in channels. |
| Change sticker size | Sticker size and time. Also for single large emoji. |
| Hide time on stickers | Sticker size and time |
| Play voice messages one at a time | Play voice messages one at a time, also for video messages |
| Turn off reaction effects | Hide reaction effects. Large reactions that you send by holding one stay. |
| Hide Send as button | Hide "Send as" button. It stays in groups where you already write as a channel. |
| Hide folder tab counters | Hide folder counters |
| Hide channel bar buttons | Hide channel button, for "Mute" and "Discuss". The button to join stays. |
| Install as a separate app | Install as a separate app. Not selected by default. |

## Already part of Telegram X

| HushTelegram | Where |
|---|---|
| Silence people outside your contacts | "Silence Non-Contacts" in the notification settings |
| Hide sender names when forwarding | "Send as copy" when forwarding, each time |
| Show user and chat IDs | "Show Peer IDs in Profiles" in the experimental settings |
| Use system font | "Use System Fonts" |
| Disable double-tap reactions | "Quick Reaction" can be turned off |
| Open links externally | "In-app Browser" can be turned off |
| Start the camera on the rear lens | "Start with rear-facing camera", for video messages |
| Exact numbers | Members, views and reactions are never shortened |
| Disable chat swipe actions | The chat list has none. The ones for messages are "Swipe actions" in Themes and Chats. |
| Hide keyboard on scroll | "Hide keyboard on chat scroll" in Themes and Chats |
| Proxy in the chat list menu | The side menu has it, if at least one proxy was added |
| Folders by chat type | The chat list can show only private chats, groups, channels, bots or unread chats |
| Chat preview buttons | Opening the chat is one of the actions of the preview |
| Swipe back on profiles | Works on the first tab, and from the left edge on the others |
| Quiet contacts nag | "Never" in the question about contacts |
| Never send an uncropped photo | It sends a new picture that is made from the cropped part |
| Keep captions with their photos | Each photo has its own caption |

## Later

Hiding the replies of others to hidden people. It is not reliable yet, because Telegram X often gets a reply before the
message it replies to, and only then can the extension know whose message that is.

## Telegram X has nothing like it

Going by its source code.

| HushTelegram | Why |
|---|---|
| Hide Stories | Telegram X has no story bar |
| Hide Premium, gifts and Stars | Telegram X does not sell these |
| Hide popular apps | No list of apps in the search |
| Hide greeting stickers | No greeting stickers |
| Hide translate bar | No translate bar |
| Hide Telegram Features and Invite Friends | No such rows |
| Holiday look all year | No Santa hat or snow |
| Allow chat blur on slower phones | No chat blur |
| Black and white launch logo | Another launch screen |
| HushTelegram icon and name | The brand of HushTelegram |
| Disable pull to next channel | Scrolling past the end of a channel does nothing |
| Keep videos muted on volume keys | The volume keys do not turn on the sound of a video |
| Hide gallery camera tile | The list of pictures has no camera |
| Gallery camera on tap | The same |
| Hide contacts on Telegram | No contacts below the chat list |
| Hide Contacts tab | No such tab |
| Use normal paste | It does not add formatting to text that you paste |
| Faster downloads | TDLib downloads the files, and the app cannot change how |
| Disable analytics | The code for reports is not part of Telegram X |

## Not planned

| HushTelegram | Why |
|---|---|
| Bypass integrity check | Telegram can see it, and the patches do not need it |
| Free proxies | Sends your traffic through servers of strangers |
| Auto-forwarding rules | Telegram may limit an account that sends messages by itself |
| Bot token sign-in | Needs large changes for very few users |
| Disable call debug upload | To be looked at again if Telegram X really uploads these |
| Use registered Telegram API credentials | Only for people who build the app |
| Use registered Maps API key | Only for people who build the app |
| Repair Firebase push registration | Only needed if notifications do not arrive |
| UnifiedPush notifications | The same. It needs a large part of the app to change. |
| Translate with an outside service | Sends messages to another company. Telegram X can translate with Telegram itself. |
| Lyrics and song dates | Sends what you listen to to another company |
| Voice messages in the music player | The bar at the top already has pause, speed and close |
| Text direction | Useful to very few people |
| More app icons | The same |
| Test server sign-in | Only for developers of Telegram apps |
