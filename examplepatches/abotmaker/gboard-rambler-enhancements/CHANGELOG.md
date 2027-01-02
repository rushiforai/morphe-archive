# Changelog

## [4.3.0](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.2.0...v4.3.0) (2027-01-01)

**Dictate without internet, in more than 70 languages.** Some settings have new names and places, but your choices stay the same when you update. It's still a good idea to save a backup first under **Backup & restore**.

### ✨ New Features

* **Offline dictation:** Dictate without internet, using Telegram's small, highly efficient TinyASR models. Your phone turns your voice into text, so your voice isn't sent anywhere. Each language is a download of about 30 to 40 MB
* **Google, your phone, or automatic:** **Automatic** uses Google Rambler when you're online and your phone when you're not. The mic on your keyboard shows which one is on, and you can swipe it up or down to switch
* **Several offline languages:** Pick up to 4 languages you speak and switch between them with a button while you dictate. In the wrong one? Tap **Retry in Hindi**, or another of your languages, and the same recording is written down again
* **Paragraphs in long dictations:** Longer offline dictations are split into paragraphs, usually where you change the topic
* **See what an AI edit changed:** After a quick action like **Polish**, tap the small arrow on its button. Removed words are crossed out and new ones are underlined
* **Swap mic and menu:** Move the mic to the left side of the toolbar and the four-dots menu to the right
* **Accent color:** Pick one of seven colors for the settings, enter your own, or let it follow your phone like before
* **"New" labels:** After an update, new settings have a small **New** label until you open them
* **How to enable:** Keep the new **Rambler Offline Dictation** patch on when you patch. Then open **Rambler Enhancements**, tap **Online or offline**, choose **Automatic** or **On this phone**, and download your language. Google Rambler stays on until you change it. **Swap mic and menu** is off at first, under **Dictation**

### ✨ Improvements

* **Less sharing with Google:** **Share usage statistics** and **Improve for everyone** in Gboard's **Privacy** settings are now off unless you turned them on yourself. You can turn them back on at any time
* **Clearer, calmer settings:** Simpler names, fewer outlines and no red delete buttons. For example, **Voice dictionary & contacts** is now **Names, words and fixes**. You only see settings for the patches you chose
* **Stats in your backup:** Backups now include your dictation stats. They still never include what you dictated
* **Better problem reports:** Reports also show your keyboard language, free space, microphone permission and connection. They still never include what you typed or dictated
* **Spell checker name:** Android's list of spell checkers now shows your keyboard's own name instead of a second "Gboard spell checker"

### 🐛 Bug Fixes

* **Send by voice:** If a text box has no Send key, you now see a message that explains it. "Send message" now works as a send phrase too, unless you chose your own phrases ([#36](https://github.com/abotmaker/gboard-rambler-enhancements/issues/36))
* **Stats:** Changing a word by voice no longer counts your whole text again, and Hindi, Thai, Japanese and many other languages are counted properly. Paused time no longer counts, so "× faster" may be a bit lower than before. Your earlier totals stay the same
* **Streak:** It can now go past 14 days, and changing time zones no longer breaks it
* **Quick actions bar:** With the timer line on, touching the bar now pauses the timer, and swiping down also works when you start on a button
* **AI Rewrite:** Answers from your own AI service now show on Gboard 18.8.4 too
* **History:** On January 1, dictations from December 31 now show under "Yesterday"
* **Settings search:** Searching for something like "please kubernetes" now finds your saved word

## [4.3.0-dev.6](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.3.0-dev.5...v4.3.0-dev.6) (2027-01-01)

**This test version lets you swipe the mic to switch between online and offline dictation, and swap the mic with the four-dots menu.** Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### ✨ New Features

* **Swipe mic to switch:** Swipe up or down on the keyboard's mic to cycle between **Google Rambler**, **Automatic**, and **On this phone** in either direction, with a quick bounce on the icon. Normal taps, holding the mic to talk, and swiping down elsewhere on the toolbar still work as usual
* **Swap mic and menu:** Move the mic to the left side of the toolbar and the four-dots menu to the right, while keeping the buttons and suggestions in the middle in their normal order
* **How to enable:** **Swipe mic to switch** is on by default once you have offline dictation, and can be turned off under **Rambler Enhancements → Online or offline**. **Swap mic and menu** is off at first. Turn it on under **Rambler Enhancements → Dictation**

## [4.3.0-dev.5](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.3.0-dev.4...v4.3.0-dev.5) (2027-01-01)

**This test version splits long offline dictations into paragraphs and shares less with Google by default.** Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### ✨ New Features

* **Paragraphs in long dictations:** Longer offline dictations are now split into paragraphs, usually where you change the topic. Short ones stay as they are. It needs a small extra download (under 1 MB), which comes with your language. If you already have one, open **Online or offline** once to get it. You can turn it off on the same page

### ✨ Improvements

* **Less sharing with Google:** **Share usage statistics** and **Improve for everyone** in Gboard's **Privacy** settings are now off unless you turned them on yourself. You can turn them back on at any time
* **Spell checker name:** Android's list of spell checkers now shows your keyboard's own name instead of a second "Gboard spell checker"
* **Safer language downloads:** Every offline language file is now checked, and a damaged or changed file is refused. Languages you already have keep working

### 🐛 Bug Fixes

* **Offline dictation:** An error in the offline engine no longer closes the whole keyboard. You keep what you said so far
* **Quick actions bar:** With the timer line on, touching the bar now pauses the timer, and it continues with the time that was left. Swiping down also works when you start on a button
* **History:** On January 1, dictations from December 31 now show under "Yesterday"
* **Settings search:** Searching for something like "please kubernetes" now finds your saved word

## [4.3.0-dev.4](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.3.0-dev.3...v4.3.0-dev.4) (2026-12-31)

**This test version lets you switch languages while you dictate offline, and makes your stats more accurate.** Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### ✨ New Features

* **Several offline languages:** Pick up to 4 languages you speak and switch between them with a button while you dictate. What you said before stays in the first language
* **Wrong language? Try again:** After an offline dictation, tap **Retry in Hindi**, or another of your languages, to have the same recording written down again. You don't have to repeat yourself, and one tap brings the first text back
* **Language suggestions:** If it sounded like another of your languages, you can get a hint such as "Heard Hindi, switch?". It works on your phone and never switches by itself
* **"New" labels:** After an update, new settings have a small **New** label until you open them
* **How to enable:** Open **Rambler Enhancements**, tap **Online or offline** and choose your languages under **Languages you speak**. Each one needs to be downloaded once. Suggestions are off at first. Turn on **Suggest the right language** on the same page

### ✨ Improvements

* **Stats in your backup:** Backups now include your dictation stats, so you can bring them back after a reinstall. They still never include what you dictated
* **Stats for offline dictation:** Speed and waiting time are now measured offline too

### 🐛 Bug Fixes

* **Word count:** Changing a word by voice no longer counts your whole text again. Hindi, Thai, Japanese and many other languages are now counted properly. Your earlier totals stay the same
* **Speed and time saved:** Time spent paused no longer counts. "× faster" now includes the wait for your text, just like time saved, so it may be a bit lower than before
* **Shortcuts:** They count as the words you say, and you get credit for all the typing they save
* **Streak:** It can now go past 14 days, and changing time zones no longer breaks it
* **Mic icon:** The mic could go back to Google's icon when you switched apps, even with **Automatic** or **On this phone** on. It now stays right

## [4.3.0-dev.3](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.3.0-dev.2...v4.3.0-dev.3) (2026-12-30)

**This test version adds dictation that works without internet.** Some settings also have new names and places, but your choices stay the same. It was tried on a real phone with Gboard 18.8.3 and GboardWu. Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### ✨ New Features

* **Offline dictation:** Dictate without internet, using Telegram's small TinyASR models. Your phone turns your voice into text, so your voice isn't sent anywhere. It supports more than 70 languages, and each download is about 30 to 40 MB
* **Google, your phone, or automatic:** Choose who does the work. **Automatic** uses Google Rambler when you're online and your phone when you're not. The mic on your keyboard shows which one is on
* **Works with your other features:** Pause, live preview, shortcuts, replacements, history and saved words work offline too. Translation, prompts and quick actions use your own AI service, so they still need internet. Writing styles and Rambler's cleanup need Google Rambler
* **How to enable:** Keep the new **Rambler Offline Dictation** patch on when you patch. Then open **Rambler Enhancements**, tap **Online or offline**, choose **Automatic** or **On this phone**, and download your language. Google Rambler stays on until you change it

### ✨ Improvements

* **Clearer settings:** Many settings have simpler names and are easier to find. For example, **Voice dictionary & contacts** is now **Names, words and fixes**
* **Settings that fit your patches:** You only see settings for the patches you chose
* **Better problem reports:** Reports now also show your keyboard language, free space, microphone permission, and whether you're online or using a VPN. They still never include what you typed or dictated, and nothing is sent until you choose
* **Calmer delete buttons:** They are no longer red

### 🐛 Bug Fixes

* **Send by voice:** If a text box has no Send key, you now see a message that explains it. Before, nothing happened. Some apps have an "Enter sends" setting that adds the key. "Send message" now works as a send phrase too, unless you chose your own phrases ([#36](https://github.com/abotmaker/gboard-rambler-enhancements/issues/36))

## [4.3.0-dev.2](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.3.0-dev.1...v4.3.0-dev.2) (2026-12-30)

**This test version shows what an AI edit changed in your text.** Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### ✨ New Features

* **See what changed:** After a quick action like **Polish**, tap the small arrow on its button. Removed words are crossed out and new ones are underlined. After a translation or a big rewrite, you see your original text instead
* **How to enable:** The arrow appears by itself when you use **Quick actions**. They need your own AI service and are off at first. Turn them on with **Show quick actions**

### ✨ Improvements

* **Your last action stays in view:** With many quick actions, the row no longer jumps back to the start after an edit

## [4.3.0-dev.1](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.2.0...v4.3.0-dev.1) (2026-12-30)

**This is a test version with a calmer look for the settings.** Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### ✨ New Features

* **Accent color:** Pick the color of the settings screens. Choose one of seven colors, enter your own, or let it follow your phone like before. A few small details on the keyboard, such as the translation label in the live preview, use it too
* **How to enable:** Open **Rambler Enhancements** and tap **Accent color** in the **Help** section

### ✨ Improvements

* **Calmer settings:** Cards have no outlines, titles are less bold and icons are simpler. Buttons and labels that only repeated the title are gone
* **Tidier AI service window:** Showing your key, backup services and advanced options take up less space, and the **Save** button in every window has a normal shape again

## [4.2.0](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.1.0...v4.2.0) (2026-12-29)

**Describe the setting you want, see more while you dictate, and enjoy cleaner settings.** Your settings stay the same when you update. It's still a good idea to save a backup first under **Backup & restore**.

### ✨ New Features

* **Gboard - Smart search:** Describe what you want in your own words, such as "stop adding periods" or "hold space to talk", and find the right setting. It works offline in English, Russian, Ukrainian and Traditional Chinese
* **Gboard - Ask your AI service:** If the search isn't sure and you have your own AI service, you can ask it to find the setting. It only gets your search and the names and descriptions of settings, never your dictations, prompts or keys
* **Gboard - Live preview badges:** Show small labels in the live preview when translation or a writing style is on for the app you're in
* **Gboard - Quick actions timer:** Show a thin line that tells you how long the bar stays. Touching the bar pauses it, and swiping down closes it
* **Gboard - Words on the paused bar:** Show the last words you said while you pause, or a word count when live preview is on
* **Gboard - Test a prompt before saving:** Try a saved prompt or custom quick action on a sample sentence right in the editor
* **Gboard - How to enable:** Smart search is ready to use in the search bar of **Rambler Enhancements**. The badges, timer and paused words are off at first. Turn them on under **Live transcription preview**, **Show quick actions** and **Dictation**

### ✨ Improvements

* **Gboard - Longer saved prompts:** A prompt can now have up to 8,000 characters instead of 1,000, and the editor tells you when it's too long. Long prompts can be slower and use up free limits faster ([#33](https://github.com/abotmaker/gboard-rambler-enhancements/issues/33))
* **Gboard - Cleaner settings:** Dialogs, text boxes and switches share one modern look, and your apps show their real icons
* **Gboard - See it before you turn it on:** New previews show how the live preview, space bar gestures and waveform look, and a **Try** button lets you test right away
* **Gboard - History and stats:** Dictations are grouped by day and can be filtered by app. Stats now show your last 7 days and your streak
* **Gboard - Better with every theme:** The live preview, quick actions and paused bar match light, dark, black and see-through keyboard themes more closely
* **Gboard - Clearer patch descriptions:** The list in Morphe now says in plain words what each patch does. The patches and their names are the same

### 🐛 Bug Fixes

* **Gboard - Live preview:** Always show the last two lines while you talk. Before, the newest words could end up hidden below the box ([#35](https://github.com/abotmaker/gboard-rambler-enhancements/issues/35))

## [4.2.0-dev.3](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.2.0-dev.2...v4.2.0-dev.3) (2026-12-29)

**This is a test version.** It was tried on a real phone with Gboard 18.8.3 and GboardWu. Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### ✨ New Features

* **Gboard - Live preview badges (opt-in):** Show small pills in the live preview when automatic translation or a per-app writing style is active for the current app
* **Gboard - Quick actions timer & swipe (opt-in):** Show a thin countdown line under the quick actions bar while it waits to auto-close. Touching or scrolling the bar pauses the timer, and swiping down closes it right away
* **Gboard - Paused bar text peek (opt-in):** Show the last few captured words (or a word count when live preview is on) right inside the paused dictation bar
* **Gboard - Test prompts inside the editor:** Try any saved prompt or custom quick action on a sample sentence right inside the edit dialog and see the result and speed before saving
* **Gboard - How to enable:** All three keyboard extras start off and show a preview of how they look in settings. Find them under **Live transcription preview**, **AI Rewrite & saved prompts -> Show quick actions**, and **Dictation -> Pause & resume**

### ✨ Improvements

* **Gboard - Cleaner settings & dialogs:** Unified rounded Material 3 styling across dialogs, text fields and switches, real app icons in the app picker and rule cards, and compact icon buttons on saved prompt cards
* **Gboard - Visual guides & quick testing:** Added an interactive mockup card on the **Live transcription preview** screen, a Spacebar swipe diagram in **Dictation**, a **Try** button on subpages to test right away, and a **Dark / AMOLED / Light** preview toggle for the waveform
* **Gboard - History & stats:** Dictation history now groups entries by **Today**, **Yesterday**, and **Earlier** with app filter chips, and the full **Stats** screen adds a 7-day bar chart and active streak
* **Gboard - Smart theme matching:** Live preview, badges, countdown timer, paused peek, dialogs and previews now adapt contrast cleanly across Material You dark/light, AMOLED, Frosted Glass, custom keyboard themes, and mismatched system/keyboard dark modes

## [4.2.0-dev.2](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.2.0-dev.1...v4.2.0-dev.2) (2026-12-28)

**Please update if you installed 4.2.0-dev.1.** It couldn't show your saved prompts for AI Rewrite, and saving a new one replaced the old ones. Sorry about that! This is still a test version.

### 🐛 Bug Fixes

* **Gboard - Saved prompts:** Show and save your prompts again ([#33](https://github.com/abotmaker/gboard-rambler-enhancements/issues/33)). If you didn't save, edit or star a prompt in 4.2.0-dev.1, your old ones come back after this update. If you did, restore a backup you made before that version
* **Gboard - Saved prompts:** If your prompts can't be read, nothing is saved over them anymore

If you made a backup in 4.2.0-dev.1, please make a new one. Your saved prompts are missing from it.

## [4.2.0-dev.1](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.1.0...v4.2.0-dev.1) (2026-12-28)

**This is a test version.** It was tried on a real phone with Gboard 18.8.3 and GboardWu. Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### ✨ Improvements

* **Gboard - Longer saved prompts:** A prompt can now have up to 8,000 characters instead of 1,000, so you can paste in a list of local words, slang or names. Long prompts can make each edit slower and use up free limits faster. They work best with your own AI service ([#33](https://github.com/abotmaker/gboard-rambler-enhancements/issues/33))
* **Gboard - See when a prompt is too long:** The editor shows the length of a long prompt and tells you if it's over the limit. Before, the end was cut off without telling you
* **Gboard - Clearer patch descriptions:** The list in Morphe now says in plain words what each patch does. The patches and their names are the same

### 🐛 Bug Fixes

* **Gboard - Live preview:** Always show the last two lines while you talk. Before, the newest words could end up hidden below the box ([#35](https://github.com/abotmaker/gboard-rambler-enhancements/issues/35))

## [4.1.0](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.0.0...v4.1.0) (2026-12-28)

**See your words as you talk, use more than one AI key, and patch with the newest Morphe version again.** Your settings stay the same when you update. It's still a good idea to save a backup first under **Backup & restore**.

### ✨ New Features

* **Gboard - Live preview (experimental):** See your words above the keyboard while you talk, as a floating pill or a docked bar. Rambler still writes the final text
* **Gboard - More than one API key:** Add up to 5 keys for the same AI service. When one hits its limit, the next one is used
* **Gboard - Several backup services:** Pick more than one and choose their order. They step in when your main service is rate limited, down, too slow or can't be reached, and the keyboard tells you which one was used
* **Gboard - AI service for each prompt:** Let a prompt use a different service, for example Groq for quick fixes and Gemini for longer rewrites
* **Gboard - Restore default settings:** Put all switches and options back to how they started, under **Backup & restore**. Your words, writing styles, prompts, shortcuts, AI service, history and stats stay
* **Gboard - How to enable:** Live preview is off at first. Turn it on under **Rambler Enhancements -> Dictating -> Live transcription preview**. Keys and backup services are under **AI service**. For a prompt, open it and choose under **AI service for this prompt**

### ✨ Improvements

* **Gboard - Ready as soon as you add a key:** Adding your first AI service now also turns on **Quick actions** and puts the button on your toolbar. If you turned them off or arranged the toolbar yourself, nothing moves
* **Gboard - See who does your edits:** **AI Rewrite & saved prompts** now shows whether your own AI service or Google's AI is used
* **Gboard - Minimize keyboard:** Shrinking and opening the keyboard while you talk is smoother and faster
* **Gboard - Fewer and clearer messages:** Messages say what really happened and name the AI service that failed. If you keep typing while the AI is working, the change is skipped quietly
* **Gboard - Problem report:** When voice typing stops with an error, the report now says why. It still never includes your text
* **Gboard - Removed:** **Use Gboard if my service fails** is gone from AI Rewrite. If your AI service fails, your text stays as it was. Pick a backup service if you want one

### 🐛 Bug Fixes

* **Gboard - Patching:** Works with the newest Morphe patcher again. It stopped at **Rambler Cursor-Aware Editing** with "Helper assembler already supplied exception metadata". If you also use GboardWu, that one needs its own update (5.3.0-dev.2 or newer) for the new patcher
* **Gboard - Pause:** Keep your words when you switch to another app or text box, or lose your connection while paused
* **Gboard - Saved prompts:** Fix your own buttons, such as "Translate to English", only polishing the text in the older AI Rewrite panel, which GboardSamsung uses
* **Gboard - Using it with GboardWu:** Pick only the GboardWu patches you want. Before, the app wouldn't install unless **Package Rename** was on too
* **Gboard - Using it with GboardSamsung:** Fix its "Cursor control" taking over when you hold the space bar to talk. Keep **Samsung Spacebar Gestures** unchecked
* **Gboard - Small voice bar:** Match the bar to dark and black themes. It could stay white with icons you couldn't see
* **Gboard - Messages you never saw:** Messages now show even if the keyboard isn't allowed to send notifications
* **Gboard - Restoring a backup:** Fix your API key being saved under the wrong AI service. Backups never hold keys, so you may need to add that key again

If **Package Rename** is on in GboardWu, nothing changes for you. If you turned it off on purpose to keep Google's app ID (root, or a phone that skips signature checks), turn off **App Name & ID** or type Google's ID there before you update.

## [4.0.1-dev.10](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.0.1-dev.9...v4.0.1-dev.10) (2026-12-28)

**This is a test version.** The new settings were opened on a real phone with Gboard 18.8.3 and GboardWu, but switching to another key or backup has only passed automatic tests so far. Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### ✨ New Features

* **Gboard - More than one API key:** Add up to 5 keys for the same AI service. When one hits its limit, the next one is used. Keys from the same account often share one limit, so a backup service usually helps more
* **Gboard - Several backup services:** Pick more than one and choose their order. They step in when your main service is rate limited, down, too slow or can't be reached
* **Gboard - AI service for each prompt:** Let a prompt use a different service, for example Groq for quick fixes and Gemini for longer rewrites. If it isn't available, your usual service is used
* **Gboard - How to enable:** Keys and backups are under **Rambler Enhancements -> AI service**. For a prompt, open it and choose under **AI service for this prompt**. Your current settings stay as they are

### ✨ Improvements

* **Gboard - Clearer backup message:** When a backup takes over, the keyboard says which service failed and which one was used. This now also shows for translation and custom prompts right after dictation
* **Gboard - Backup services are easier to find:** They have their own button in the **AI service** window instead of being under **Advanced**

## [4.0.1-dev.9](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.0.1-dev.8...v4.0.1-dev.9) (2026-12-27)

**This is a test version.** Patching was tested with the new and older Morphe patchers on Gboard 18.8.3, but the new messages haven't been tried on a phone yet. Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### 🐛 Bug Fixes

* **Gboard - Patching:** Works with the newest Morphe Manager pre-release (2.14.0-dev.1) again. Patching stopped with an error at **Rambler Cursor-Aware Editing**
* **Gboard - Quick actions:** Tell you why when a tap can't change the text. Before, the buttons could just disappear

### ✨ Improvements

* **Gboard - Fewer messages:** If you keep typing or send your message while the AI is still working on it, the change is skipped quietly. Timeouts and similar errors stay quiet then too
* **Gboard - Quick actions:** No more "Applied" or "Restored original" message after every tap, because you can already see the text change
* **Gboard - Clearer messages:** They now say what really happened, instead of always blaming the cursor

## [4.0.1-dev.8](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.0.1-dev.7...v4.0.1-dev.8) (2026-12-27)

**This is a test version.** The new animation was tried on a real phone with Gboard 18.8.3 and GboardWu, and the GboardWu fixes were tested on an emulator. Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### ✨ Improvements

* **Gboard - Minimize keyboard:** Shrinking and opening the keyboard while you talk is smoother and faster. The dictation row now slides down and becomes the small bar, and rides gently back up with the keyboard when you open it again
* **Gboard - Live preview:** The preview no longer hangs over the keys for a moment when you open the keyboard again

### 🐛 Bug Fixes

* **Gboard - Using it with GboardWu:** Pick only the GboardWu patches you want, for example just the clipboard one. Before, the app wouldn't install unless **Package Rename** was on too
* **Gboard - Using it with GboardWu:** Rambler and AI Rewrite keep working when you add a few GboardWu patches later. Your settings stay too
* **Gboard - Using it with GboardWu:** The keyboard also starts when GboardWu's **Add Gboard Signature Bypass** is off
* **Gboard - Live preview:** Close the preview's connection as soon as you cancel. It could stay open in the background for a while

If **Package Rename** is on, nothing changes for you. If you turned it off on purpose to keep Google's app ID (root, or a phone that skips signature checks), turn off **App Name & ID** or type Google's ID there before you update.

## [4.0.1-dev.7](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.0.1-dev.6...v4.0.1-dev.7) (2026-12-27)

**This is a test version.** The pause fixes were tested on an emulator, and the build was tried on a real phone with Gboard 18.8.3 and GboardWu. Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### ✨ Improvements

* **Gboard - Problem report:** When voice typing stops with an error, the report now says why, for example no connection, a microphone problem or Google's usage limit. This makes it easier to help you
* **Gboard - Send and search by voice:** The settings now explain when **Send by voice** works, and what to try if **Search by voice** does nothing

### 🐛 Bug Fixes

* **Gboard - Pause:** Keep your words when you pause and go to another app or text box. Sometimes they were deleted without telling you
* **Gboard - Pause:** If your connection drops while you pause, you now see Gboard's retry button. Before, it looked paused as normal but that part was missing from your text
* **Gboard - Pause:** If you carry on after a pause but say nothing, or leave the app, the paused bar comes back with your earlier words. Before, they could turn up in your next dictation

## [4.0.1-dev.6](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.0.1-dev.5...v4.0.1-dev.6) (2026-12-27)

**This is a test version.** It has been tested on a real phone with Gboard 18.8.3 and GboardWu. Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### 🐛 Bug Fixes

* **Gboard - Live preview:** Fix the preview floating in the middle of the screen when the keyboard is minimized. It now sits right above the small voice bar and follows it when you open the keyboard again
* **Gboard - Live preview:** Stop the preview from covering your text and the buttons when Gboard shows the small voice bar next to the cursor
* **Gboard - Live preview:** Stop the **Docked bar** from covering the text box. Apps now move up to make room for it
* **Gboard - Live preview:** Keep your words on screen when you pause. When you carry on, new words are added after them
* **Gboard - Small voice bar:** Match the bar to dark and black themes even when **Minimize keyboard button** is off. It could stay white with icons you couldn't see

## [4.0.1-dev.5](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.0.1-dev.4...v4.0.1-dev.5) (2026-12-26)

**This is a test version.** The new parts have been tested on an emulator, but not on a real phone yet. Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### ✨ Improvements

* **Gboard - Restore default settings:** Put all switches and options back to how they started, under **Backup & restore**. Your words, writing styles, prompts, shortcuts, AI service, history and stats stay

### 🐛 Bug Fixes

* **Gboard - Live preview:** Fix the last word staying very faint if you let go of the space bar right as it appears

## [4.0.1-dev.4](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.0.1-dev.3...v4.0.1-dev.4) (2026-12-26)

**This is a test version.** It has been tested on a real phone with Gboard 18.8.3 (including with GboardWu), but not yet on Gboard 18.5.4. Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### ✨ Features

* **Gboard - Live transcription preview (experimental):** Opt-in live caption overlay above the keyboard while speaking, available under **Dictating → Live transcription preview** (off by default). Shows a compact voice-reactive 3-bar coral indicator as soon as the mic opens, streams live words with two-tone committed/partial contrast, and smoothly hands off to Rambler's polished output without touching the app's text box
* **Gboard - Live preview customization:** Choose between **Floating pill** or slim edge-to-edge **Docked bar**, **2 lines** or **Compact (1 line)** (auto-collapses to 1 line in landscape), **Fast (keyboard)** vs **Multilingual (slower)** preview language mode, and whether to show the indicator while waiting. Supports Material You dynamic surface tinting, RTL/LTR scripts, backup/restore, settings search, and Russian/Ukrainian translations

## [4.0.1-dev.3](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.0.1-dev.2...v4.0.1-dev.3) (2026-12-26)

**This is a test version.** It has been tested on an emulator together with GboardSamsung, but not on a real phone yet. Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### 🐛 Bug Fixes

* **Gboard - Holding the space bar with GboardSamsung:** Fix GboardSamsung's "Cursor control" overlay hijacking space bar hold-to-dictate even when **Samsung Spacebar Gestures** is unchecked (when **Cursor Magnifier** or **Shift Case Cycling** is selected). You can now keep those patches on while using space bar hold and slide-up hands-free (keep **Samsung Spacebar Gestures** unchecked)

### ✨ Improvements

* **Gboard - Cleaner AI service settings:** Remove the **Use Gboard if my service fails** fallback option in AI Rewrite. When your own AI service fails, your text stays untouched with a clear error message instead of falling back to Google's unstable server; use **Backup AI service** under **Advanced** if you want a backup

## [4.0.1-dev.2](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.0.1-dev.1...v4.0.1-dev.2) (2026-12-24)

**This is a test version.** It has been tested on an emulator, including updating from 4.0.0 and 4.0.1-dev.1, but not on a real phone yet. Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### ✨ Improvements

* **Gboard - See who does your edits:** The top of **AI Rewrite & saved prompts** now says whether your edits use your own AI service or Google's AI. If your service is missing or paused, you can fix it there with one tap
* **Gboard - No more silent switch to Google:** If you tap a saved prompt without an AI service, a short message now says that Google's AI is doing the edit. It only shows up now and then
* **Gboard - Clearer messages when your AI service fails:** Messages now name the service, such as "Couldn't reach Gemini", and tell you when Google's AI is used instead
* **Gboard - One switch for your AI service:** It is now called **Use my AI service** and lists everything it is used for. If you turn on translation, custom prompts or quick actions while it is paused, you are asked whether to turn it on
* **Gboard - Ready as soon as you add a key:** Adding your first AI service now also turns on **Quick actions**, and offers translation and custom prompts, which stay off until you choose them. If you had quick actions off on purpose, they stay off
* **Gboard - Quick actions on your toolbar:** The button now goes straight onto your toolbar the first time you turn quick actions on, so you no longer have to look for it in the four-dots menu. The GIF button moves to that menu to make room, or Stickers if there is no GIF button. Drag it off and it stays off. If you have arranged the toolbar yourself, nothing moves, and you get an **Add to toolbar** button instead
* **Gboard - One tap less:** Turning on translation, custom prompts or quick actions without an AI service asks for a key as before, and now turns the feature on once you save

### 🐛 Bug Fixes

* **Gboard - Messages you never saw:** Android hides short messages from a keyboard that isn't allowed to send notifications, so you couldn't tell why an edit failed. They now appear in a small bubble above the keyboard instead
* **Gboard - Adding a key:** Fix **Save** being hidden behind the keyboard while you type your key
* **Gboard - Restoring a backup:** Fix your API key being saved under the wrong AI service when the backup used a different one. Backups never hold keys, so you may need to add the key for that service again

## [4.0.1-dev.1](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.0.0...v4.0.1-dev.1) (2026-12-24)

**This is a test version.** The fix below has been tested on an emulator with GboardSamsung, but not on a real phone yet. Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings.

### 🐛 Bug Fixes

* **Gboard - Your saved prompts in AI Rewrite:** Fix your own buttons, such as "Translate to English", only polishing the text instead of doing what you asked. This happened in the older AI Rewrite panel, which GboardSamsung uses by default
* **Gboard - Switching between saved prompts:** In that same panel, fix a button sometimes not reacting to a tap, and earlier prompts being mixed into the next one

### ✨ Improvements

* **Gboard - More helpful reports:** A report from **Rambler Enhancements -> Help** now shows whether your prompt was sent, by its length only. It still never includes your text

## [4.0.0](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v3.0.2...v4.0.0) (2026-12-22)

**Unlock Gboard's Rambler AI voice typing on more Android phones, with more control and extra features. It now works without GboardWu, too.** If you already use both packs, update as usual: your keyboard's name and settings stay the same. It's still a good idea to save a backup first under **Data & backup**, which is called **Backup & restore** after the update.

### ✨ New Features

* **Gboard - Works on its own:** You no longer need GboardWu. Patch Gboard 18.8.3 with just this pack and you get **Gboard Rambler**, a separate keyboard next to Google's Gboard, with Rambler and AI Rewrite already on. Already using GboardWu? You can keep using it if you wish
* **Gboard - Slide while you talk:** Hold the space bar to talk, then slide up to go hands-free or left to cancel
* **Gboard - Quick actions:** Polish, shorten, translate or change the tone of your text with one tap, or describe your own edit. Tap **Original** to go back *(needs an AI service)*
* **Gboard - Speak one language, send another:** Translate what you say, everywhere or only in the apps you choose *(needs an AI service)*
* **Gboard - Custom prompts:** Let AI change your text right after you speak, always, in chosen apps, or when you start with a certain word *(needs an AI service)*
* **Gboard - Pause and carry on:** Tap the pause button or slide right on the space bar, think, then continue without losing what you said
* **Gboard - Backup AI service:** Pick a second AI service that steps in when your main one fails
* **Gboard - Easier start:** New users see a short welcome with a **Try it** button. If Rambler is off, turn it on with one tap at the top of the settings
* **Gboard - Something not working?:** Make a report to share when you need help. It never includes your text or API keys, and nothing is sent until you choose
* **Gboard - How to enable:** Sliding and Pause are on by default. You can turn Pause off under **Rambler Enhancements -> Dictation**. Quick actions, translation and custom prompts are under **Translate & AI actions**, and the backup service is under **AI service -> Advanced**

### ✨ Improvements

* **Gboard - Simpler settings:** The main screen is grouped by what you want to do, the texts are in plain language, and technical options are tucked away under **Advanced**. Your past dictations are one tap away on the stats card
* **Gboard - Search finds everything:** Search every setting, and also your saved words, shortcuts, prompts and past dictations. Any part of a word works, and so do small typos
* **Gboard - Clearer AI errors:** See what went wrong, such as no internet, a wrong key or a used-up limit, and tap **Retry**. Your text stays as it was
* **Gboard - Made for Gboard 18.8.3:** This is now the recommended version. The older 18.5.4 still works, but only together with GboardWu
* **Gboard - Russian & Ukrainian:** Both translations are updated for the new settings
* **Gboard - Removed:** The experimental **Prefer native Indic script** switch is gone because it didn't work reliably. A custom prompt can change the script instead *(needs an AI service)*

### 🐛 Bug Fixes

* **Gboard - Lost dictations on a slow connection:** Fix your words sometimes disappearing without a message when you let go of the space bar
* **Gboard - Microphone staying on:** Fix Rambler sometimes listening on after a space bar hold was interrupted. Your words are kept
* **Gboard - Private text stays out of history:** Words you dictate in password fields or private (incognito) tabs are no longer saved
* **Gboard - Learning from your fixes:** Fix a word sometimes never being learned, however often you corrected it
* **Gboard - Your own AI server:** Fix servers on your phone or home network, such as Ollama, never connecting. On Android 17, the keyboard asks for permission first
* **Gboard - App counts in the settings:** Fix odd codes such as `%1$d apps` showing instead of the number of apps

## [4.0.0-dev.3](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.0.0-dev.2...v4.0.0-dev.3) (2026-12-22)

**This is a test version.** It has passed all automatic tests and is installed on one real phone, together with GboardWu. Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings. Reports from people who don't use GboardWu help the most.

### ✨ Improvements

* **Gboard - Search finds everything:** The search bar in the settings now looks through every page and pop-up, and also your saved words, learned fixes, shortcuts, prompts, app rules and past dictations. It never searches your API keys
* **Gboard - Easier to find things:** Type any part of a word, in any order. Small typos are fine too. The words you searched for are highlighted, and tapping a result takes you to the right setting
* **Gboard - Search in dictation history:** You can now type the words in any order there too

### 🐛 Bug Fixes

* **Gboard - Learning from your fixes:** Fix a word sometimes never being learned, however often you corrected it. This happened when a wrong spelling had been learned first, or when you left the word uncorrected once
* **Gboard - How to enable:** Learning is off until you turn it on under **Rambler Enhancements -> Voice actions and replacements -> Auto-learn from my fixes**

## [4.0.0-dev.2](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v4.0.0-dev.1...v4.0.0-dev.2) (2026-12-22)

**This is a test version.** The fixes below have been tested on an emulator, but not on a real phone yet. Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings. Reports from people who don't use GboardWu help the most.

### 🐛 Bug Fixes

* **Gboard - Lost dictations on a slow connection:** Fix your words sometimes disappearing without a message when you let go of the space bar. They are now typed as soon as Google replies. If you have no connection, tap **Retry** on the keyboard once you're back online
* **Gboard - "Rambler is off" shown by mistake:** Fix the settings saying Rambler is off while it's on, if you use GboardWu

### ✨ Improvements

* **Gboard - More helpful reports:** If a dictation stops on its own, a report from **Rambler Enhancements -> Help** now shows what stopped it. It still never includes your text

## [4.0.0-dev.1](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v3.1.0-dev.2...v4.0.0-dev.1) (2026-12-22)

**This is a test version.** It has been tested on an emulator, but not on a real phone yet. Save a backup first under **Backup & restore**. If something goes wrong, please send a report from the **Help** section of the settings. It helps most to know how it works without GboardWu, and how the update went if you use both. Root installs without GboardWu are not tested yet.

### ✨ New Features

* **Gboard - Works on its own:** You no longer need GboardWu. Patch Gboard with just this pack and you get **Gboard Rambler**, a separate keyboard next to Google's Gboard, with Rambler and AI Rewrite already on
* **Gboard - Still works with GboardWu:** If you use both packs, update as usual. Your keyboard's name and settings stay the same
* **Gboard - Easier start:** New users see a short welcome with a **Try it** button. If Rambler is off, a card at the top of the settings lets you turn it on with one tap
* **Gboard - Spare AI service:** Pick a second AI service that steps in when your main one fails
* **Gboard - Something not working?:** Make a report with your phone model, settings and recent errors, then copy it, share it or open a GitHub issue. It never includes your text or API keys, and nothing is sent until you choose
* **Gboard - How to enable:** The spare service is under **Rambler Enhancements -> AI service -> Advanced**, and the report is under **Rambler Enhancements -> Help**

### ✨ Improvements

* **Gboard - Made for Gboard 18.8.3:** This is now the recommended version. The older 18.5.4 still works, but only together with GboardWu
* **Gboard - Simpler settings:** The main screen is grouped by what you want to do, texts are in plain language, and technical options are tucked away under **Advanced**. Searching for an old name still finds most settings
* **Gboard - Dictation history on the main screen:** Open your past dictations right from the stats card
* **Gboard - Clearer AI errors:** See what went wrong, such as no internet, a wrong key or a used-up limit, and tap **Retry**. Your text stays as it was
* **Gboard - Russian & Ukrainian:** Both translations are updated for the new settings

### 🐛 Bug Fixes

* **Gboard - Microphone staying on:** Fix Rambler sometimes listening on after a space bar hold was interrupted. Your words are kept
* **Gboard - Private text stays out of history:** Words you dictate in password fields or private (incognito) tabs are no longer saved
* **Gboard - Your own AI server:** Fix servers on your phone or home network, such as Ollama, never connecting. On Android 17, the keyboard asks for permission first

## [3.1.0-dev.2](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v3.1.0-dev.1...v3.1.0-dev.2) (2026-12-21)

### ✨ New Features

* **Gboard - Quick Actions:** Tap a button on your keyboard to instantly translate, fix grammar, or change the tone of everything you wrote, with a 1-tap "Original" to go back
* **Gboard - Custom edit:** Tap the pencil button in Quick Actions, type or speak what you want (like "make it shorter" or "translate to Hindi"), and it's applied right away. You can keep editing as many times as you like
* **Gboard - Pause & resume dictation:** Pause while speaking, think for a moment, then continue without losing what you've said (experimental)
* **Gboard - Undo after AI edits:** A small "Original" button lets you bring back your text after an AI edit
* **Gboard - How to enable:** Open **Rambler Enhancements -> AI post-processing -> Quick Actions**, choose when it appears, then add Quick Actions to your keyboard from the 4-dots menu

### ✨ Improvements

* **Gboard - Quick Actions look:** The buttons and edit box now match your keyboard theme
* **Gboard - Quick Actions behavior:** Quick Actions stay open while you have text, and you can choose how long they stay before hiding
* **Gboard - Combining edits:** Quick Actions buttons now build on your custom edit instead of discarding it

### 🐛 Bug Fixes

* **Gboard - Custom edit:** Fix the edit box closing right after opening, and spoken edits not being applied
* **Gboard - Pause & resume:** Fix the pause bar disappearing, the play button freezing, and buttons turning white

## [3.1.0-dev.1](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v3.0.2...v3.1.0-dev.1) (2026-12-20)

### ✨ New Features

* **Gboard - Spacebar swipe gestures:** Hold Spacebar to blur the keyboard and slide left to Cancel or up to Lock hands-free (on by default)
* **Gboard - AI post-processing:** New hub screen to run BYOK translation or custom prompts right after dictation (opt-in)
* **Gboard - Voice translation:** Auto-translate dictations globally or per app with tone options and optional bilingual output
* **Gboard - Custom prompts:** Run saved instructions automatically per app or via spoken triggers, with starter prompts included
* **Gboard - App rules in AI post-processing:** Optionally forward per-app tone, casing, and punctuation rules while preserving the target language
* **Gboard - Russian & Ukrainian translations:** Sync all 103 new settings strings and Slavic plural forms

### 🐛 Bug Fixes

* **Gboard - App count badges:** Fix literal `%1$d apps: %2$s` placeholders shown on 5 settings badges
* **Gboard - AI post-processing:** Prevent same-field keyboard reloads from cancelling in-flight requests and relax trailing-space matching
* **Gboard - Custom Instructions:** Remove the unreliable experimental "Prefer native Indic script" toggle in favor of AI post-processing

## [3.0.2](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v3.0.1...v3.0.2) (2026-12-18)

### ✨ New Features

* **Gboard - UI Localization & Language Selector:** Added a full `settings-text/` XML localization layer covering all Rambler Enhancements screens, dialogs, stats, search entries, and Gboard's Voice Typing preference items, plus an in-app **UI language** picker (defaults to **System default**, applies immediately without restarting Gboard, and round-trips through JSON Backup & Restore). ([#17](https://github.com/abotmaker/gboard-rambler-enhancements/issues/17))
* **Gboard - Russian & Ukrainian Translations (Thanks @MANCrimSon!):** Huge thanks to [@MANCrimSon](https://github.com/MANCrimSon) for proposing localization support and contributing complete Russian (`ru`) and Ukrainian (`uk`) translations (802 strings and 25 Slavic plural forms each), alongside a partial Traditional Chinese (`zh-Hant`) bundle with automatic per-key English fallback. ([#17](https://github.com/abotmaker/gboard-rambler-enhancements/issues/17), [#18](https://github.com/abotmaker/gboard-rambler-enhancements/pull/18))
* **Gboard - How to enable:** Open **Rambler Enhancements -> Data & backup -> UI language** (or search **UI language** in the Settings Hub) to switch between **System default**, English, Russian, Ukrainian, and Traditional Chinese.

### ✨ Improvements

* **Gboard - Strict Name & Word Guard Now Opt-In:** Changed **Strict name & word guard** to off by default so fresh installs avoid extra experimental biasing instructions that can add latency or interfere with multilingual dictation (such as Hindi or Bangla).
* **Gboard - Contributor Translation Guide & CI Validation:** Added `TRANSLATING.md` with instructions for adding new locale XML files without touching Java or Kotlin code, and updated GitHub Actions CI to run build, lint, and localization validation checks on both `main` and `dev`.

### 🐛 Bug Fixes

* **Gboard - Persistent Auto-Sync Contact Names Toggle:** Added a persistent **Auto-sync contact names** switch under **Dictionary & Contacts** (off by default) so background startup contact syncing stays permanently disabled across keyboard restarts, app updates, and sync history resets until manually enabled. Resetting sync history no longer triggers automatic re-imports and preserves manually curated dictionary entries, and the setting round-trips through JSON Backup & Restore. ([#16](https://github.com/abotmaker/gboard-rambler-enhancements/issues/16))
* **Gboard - Empty Text Box AI Rewrite Layout Fix:** Moved the saved-prompt quick chip bar inside Gboard's measured Writing Tools header container so tapping the AI Rewrite toolbar icon in an empty text box automatically reserves enough drawer height and no longer clips the "What do you want to write?" input box behind the keyboard toolbar.

## [3.0.2-dev.3](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v3.0.2-dev.2...v3.0.2-dev.3) (2026-12-16)

### ✨ New Features

* **Gboard - UI Localization & Language Selector:** Added a full `settings-text/` XML localization layer covering all Rambler Enhancements screens, dialogs, stats, search entries, and Gboard's Voice Typing preference items, plus an in-app **UI language** picker (defaults to **System default**, applies immediately without restarting Gboard, and round-trips through JSON Backup & Restore). ([#17](https://github.com/abotmaker/gboard-rambler-enhancements/issues/17))
* **Gboard - Russian & Ukrainian Translations (Thanks @MANCrimSon!):** Huge thanks to [@MANCrimSon](https://github.com/MANCrimSon) for proposing localization support and contributing complete Russian (`ru`) and Ukrainian (`uk`) translations (802 strings and 25 Slavic plural forms each), alongside a partial Traditional Chinese (`zh-Hant`) bundle with automatic per-key English fallback. ([#17](https://github.com/abotmaker/gboard-rambler-enhancements/issues/17), [#18](https://github.com/abotmaker/gboard-rambler-enhancements/pull/18))
* **Gboard - How to enable:** Open **Rambler Enhancements -> Data & backup -> UI language** (or search **UI language** in the Settings Hub) to switch between **System default**, English, Russian, Ukrainian, and Traditional Chinese.

### ✨ Improvements

* **Gboard - Contributor Translation Guide & CI Validation:** Added `TRANSLATING.md` with instructions for adding new locale XML files without touching Java or Kotlin code, and updated GitHub Actions CI to run build, lint, and localization validation checks on both `main` and `dev`.

## [3.0.2-dev.2](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v3.0.2-dev.1...v3.0.2-dev.2) (2026-12-15)

### 🐛 Bug Fixes

* **Gboard - Persistent Auto-Sync Contact Names Toggle:** Added a persistent **Auto-sync contact names** switch under **Dictionary & Contacts** (off by default) so background startup contact syncing stays permanently disabled across keyboard restarts, app updates, and sync history resets until manually enabled. Resetting sync history no longer triggers automatic re-imports and preserves manually curated dictionary entries, and the setting round-trips through JSON Backup & Restore. ([#16](https://github.com/abotmaker/gboard-rambler-enhancements/issues/16))

### ✨ Improvements

* **Gboard - Strict Name & Word Guard Now Opt-In:** Changed **Strict name & word guard** to off by default so fresh installs avoid extra experimental biasing instructions that can add latency or interfere with multilingual dictation (such as Hindi or Bangla).

## [3.0.2-dev.1](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v3.0.1...v3.0.2-dev.1) (2026-12-13)

### 🐛 Bug Fixes

* **Gboard - Empty Text Box AI Rewrite Layout Fix:** Moved the saved-prompt quick chip bar inside Gboard's measured Writing Tools header container so tapping the AI Rewrite toolbar icon in an empty text box automatically reserves enough drawer height and no longer clips the "What do you want to write?" input box behind the keyboard toolbar.

## [3.0.1](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v3.0.0...v3.0.1) (2026-12-13)

### 🐛 Bug Fixes

* **Gboard - Unlock AI Rewrite V2 on All Regions, Foldables & Tablets:** Forced `enable_writing_tools_v2` and `enable_writing_tools_v2_on_toolbar` to `true` when **Fix "Describe your edit" (v10)** is enabled (ON by default). Fixes accounts in EU/non-rollout regions and unfolded foldables or tablets getting stuck on Writing Tools V1 (missing the **Describe your edit** button and causing saved prompts to bypass Custom LLM API BYOK).

## [3.0.0](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v2.1.1...v3.0.0) (2026-12-13)

### ✨ New Features

* **Gboard - AI Rewrite V2 (Describe your edit Fix & 1-Tap Saved Prompts):** Fixed custom "Describe your edit" instructions in Gboard's AI Rewrite on Gboard 18.8.3, added a `☆` quick-save button to save any instruction once, and added native 1-tap saved prompt pills directly on Gboard's AI Rewrite bar and above "Describe your edit".
* **Gboard - Custom LLM API (BYOK) for AI Rewrite V2:** Optional Bring-Your-Own-Key backend for **Describe your edit** and **Saved AI Rewrite prompts** with 1-tap presets for **Groq (Free · Default, `qwen/qwen3.8-27b`, ~250-600 ms)**, **Gemini (Free, `gemini-3.5-flash-lite`)**, **OpenRouter (Free, `openrouter/free`)**, **OpenAI (`gpt-6-luna`)**, and local OpenAI-compatible endpoints (such as Ollama) for unlimited rewrite length and accurate translation. Built-in styles stay on fast stock Gboard Server.
* **Gboard - Encrypted Per-Provider API Keys, Key Links & Fallback Toast:** Switch providers anytime with direct **Get free API key ↗** links, a live **Test API connection** button, per-provider keys encrypted locally via Android Keystore (AES-256-GCM) and excluded from JSON backups, plus automatic fallback to Gboard Server with a brief toast if your custom API fails.
* **Gboard - AI Rewrite Bar & Built-In Style Manager:** Choose where saved prompts appear on the AI Rewrite bar, hide or restore built-in styles, and add, edit, reorder, or delete prompts (all included in JSON Backup & Restore).
* **Gboard - How to enable:** Open **Rambler Enhancements -> AI Rewrite enhancements** to manage saved prompts and built-in styles, or tap **Custom LLM API (BYOK)** directly from Settings Home (single tap) to pick a provider preset (Groq free tier is pre-filled by default), paste your API key, test the connection, and save.

### ✨ Improvements

* **Gboard - Dedicated AI Rewrite Enhancements Hub Section:** Promoted **AI Rewrite enhancements** into its own top-level Settings Home section with dedicated **AI Rewrite & saved prompts** and 1-tap **Custom LLM API (BYOK)** rows, custom sparkle and key icons, and updated Hub search entries.
* **Gboard - Survive Screen Rotation Enabled by Default:** Screen rotation recovery is now enabled by default while keeping saved preferences intact, **Rescue detached transcript to clipboard** remains opt-in, and the **Try Rambler here** dictation sandbox stays open across screen rotations.

### 🐛 Bug Fixes

* **Gboard - Gboard Server v10 Prompt Reliability & Recovery:** Compacted the v10 prompt header, added `<DRAFT>` prefill and translation examples to reduce context-echo cutoffs on `composer_stylization_base`, and added safe recovery for truncated or untagged drafts while rejecting request replays and chatbot refusals.
* **Gboard - Auto-Learn Cursor-Drag Freeze Fix:** Auto-Learn now relies on text updates Gboard already provides while tracking corrections instead of issuing an extra editor read that could freeze the keyboard while dragging the cursor. ([#11](https://github.com/abotmaker/gboard-rambler-enhancements/issues/11))
* **Gboard - Clickable AI Rewrite Settings Controls:** Fixed **Provider, model & API key**, **Saved prompt position on AI Rewrite bar**, and **Show all built-in styles** rows appearing disabled, and preserved saved BYOK credentials when pausing and resuming.

## [2.1.2-dev.4](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v2.1.2-dev.3...v2.1.2-dev.4) (2026-12-13)

### ✨ Improvements

* **Gboard - 1-Tap Custom LLM API (BYOK) Access:** Tapping **Custom LLM API (BYOK)** from the Settings Home hub now opens the BYOK configuration dialog in a single tap instead of opening an intermediate screen, with an **Enable custom LLM API for AI Rewrite** checkbox right at the top to toggle or switch providers in one place.

## [2.1.2-dev.3](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v2.1.2-dev.2...v2.1.2-dev.3) (2026-12-13)

### ✨ New Features

* **Gboard - Custom LLM API (BYOK) for AI Rewrite:** Optional Bring-Your-Own-Key backend for **Describe your edit** and **Saved AI Rewrite prompts** supporting **Groq (Free · Default, `qwen/qwen3.8-27b`)**, **Gemini (Free, `gemini-3.5-flash-lite`)**, **OpenRouter (Free, `openrouter/free`)**, **OpenAI (`gpt-6-luna`)**, and local OpenAI-compatible endpoints (e.g. Ollama) for unlimited length and accurate translation without Google's ~256-token server cap. Built-in styles stay on fast stock Gboard Server.
* **Gboard - Encrypted Per-Provider API Keys & Key Links:** Switch providers anytime with 1-tap presets, direct **Get free API key ↗** links per provider, live **Test API connection**, and per-provider API keys encrypted locally via Android Keystore (AES-256-GCM) and never exported in JSON backups.
* **Gboard - Automatic Fallback with Toast Notification:** Optional **Fallback to Gboard Server if API fails** (ON by default) automatically falls back to Google's server and shows a brief toast with the provider/HTTP status when your custom API fails.
* **Gboard - How to enable:** Open **Rambler Enhancements → AI Rewrite enhancements → Custom LLM API (BYOK)**, pick a provider preset (Groq free tier is pre-filled by default), paste your API key, tap **Test API connection**, and **Save**.

### ✨ Improvements

* **Gboard - Dedicated AI Rewrite Enhancements Section:** Promoted **AI Rewrite enhancements** into its own top-level Hub section with dedicated **AI Rewrite & saved prompts** and **Custom LLM API (BYOK)** rows, custom sparkle & key icons, consistent AI Rewrite naming, and updated Hub search entries.

### 🐛 Bug Fixes

* **Gboard - Gboard Server Prompt Reliability & Recovery:** Compacted the v10 prompt header, added `<DRAFT>` prefill and translation examples to avoid context-echo cutoffs on `composer_stylization_base`, and added safe recovery for truncated/untagged drafts while rejecting request replays and chatbot refusals.
* **Gboard - Clickable AI Rewrite Settings Rows:** Fixed **Provider, model & API key**, **Saved prompt position on AI Rewrite bar**, and **Show all built-in styles** rows appearing disabled/unclickable, and ensured pausing/resuming BYOK preserves saved credentials.

## [2.1.2-dev.2](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v2.1.2-dev.1...v2.1.2-dev.2) (2026-12-11)

* **Fixed “Describe your edit” in Gboard’s AI Rewrite.** Custom instructions could return an error or produce no rewrite. You can now submit an instruction such as “Make this shorter and friendlier” and get a rewritten draft.
* **Save an instruction once and run it from the toolbar.** Tap `☆` next to **Describe your edit** to save an instruction. Tap a saved prompt above the input or on the **AI Rewrite** bar to run it. Use **Show on AI Rewrite bar** to choose which prompts appear on the toolbar panel.
* **Choose what appears on the AI Rewrite bar.** Tap **⚙ Manage** or open **Rambler Enhancements → Appearance & prompts → AI Write & saved prompts**. Hide or restore built-in styles, choose where saved prompts appear, and add, edit, reorder, or remove prompts. JSON Backup & Restore includes your saved prompts and bar settings.
* **Fixed an Auto-Learn freeze when dragging the cursor after dictation.** Auto-Learn now uses the text updates Gboard already provides while tracking corrections, avoiding an extra editor read that could block the keyboard during a drag. ([#11](https://github.com/abotmaker/gboard-rambler-enhancements/issues/11))

**Updating**

Refresh the Rambler Enhancements source in Morphe Manager and reapply the patches with **Rambler AI Write & Saved Prompts** selected. The patch is selected by default. The custom rewrite fix was tested on Gboard **18.8.3** with GboardWu **v5.0.1** using the Gboard-server backend.

## [2.1.2-dev.1](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v2.1.1...v2.1.2-dev.1) (2026-12-10)

* **Survive screen rotation is on by default.** Saved choices are preserved, and **Rescue detached transcript to clipboard** remains opt-in.
* **Keep the dictation sandbox open when rotating.** The **Try Rambler here** editor stays in place when the settings screen rotates.

## [2.1.1](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v2.1.0...v2.1.1) (2026-12-10)

* **Fix Rambler failing to start.** Corrected a rotation patch error that could prevent Android from loading Rambler even with **Survive screen rotation** turned off. Refresh the Morphe source and reapply the patches to update an affected installation.

## [2.1.0](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v2.0.0...v2.1.0) (2026-12-10)

* **Minimize the keyboard while dictating.** Tap `⌄⌄` to collapse the keyboard, `⌨️` to reopen it, or `✕` to cancel dictation. The minimize button is on by default and respects saved preferences. The compact bar has better contrast on custom themes.
* **Keep dictating through screen rotation.** Enable **Survive screen rotation** to give Rambler up to 2.5 seconds to reconnect to the original text field. Optionally enable **Rescue detached transcript to clipboard** to save finalized text if the field stays detached. Both settings are off by default and included in JSON backups.
* **Find and try settings faster.** The redesigned Material You hub adds live search, a dictation sandbox, and waveform presets with listening, processing, and commit previews.
* **Set up rules and snippets faster.** Custom instructions, app and language rules, and voice snippets have starter templates. Deleted history entries can be restored with **Undo**.
* **Try Devanagari output for Hindi.** The experimental **Prefer native Indic script** setting works with online and on-device requests. Output script can vary.
* **Open the hub from Gboard.** Rambler Enhancements has its own section at the top of GboardWu Patches and an entry in Gboard’s Voice typing settings when Rambler is selected.

## [2.1.0-dev.8](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v2.1.0-dev.7...v2.1.0-dev.8) (2026-12-10)

* **Minimize keyboard button** is now on by default. You can turn it off under **Rambler Enhancements → Dictation & reliability → Dictation behavior**. Saved preferences are preserved.
* With **Minimize keyboard button** enabled, the active Rambler bar adds a **✕** beside the collapse and expand controls. Tapping **✕** cancels dictation and leaves the minimized bar available.
* The minimized bar uses a contrasting background when a custom dark, AMOLED, gradient, or photo theme leaves the pill white with light icons.
* **Survive screen rotation** gives an active dictation up to 2.5 seconds to reconnect to its original text field.
* **Rescue detached transcript to clipboard** copies finalized dictation if the original field stays detached. Both settings are off by default and included in JSON Backup & Restore.

## [2.1.0-dev.7](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v2.1.0-dev.6...v2.1.0-dev.7) (2026-12-09)

### ✨ New Features

* **Gboard - Minimize Keyboard Button:** Adds an opt-in **Minimize keyboard button** toggle that restores Gboard's native `⌄⌄` collapse button on the Rambler voice typing bar so you can minimize the keyboard while continuing to dictate and tap `⌨️` to expand it again, without conflicting with GboardWu or Hex waveforms.
* **Gboard - How to enable:** Open **Rambler Enhancements → Dictation & reliability → Dictation behavior → Minimize keyboard button** (off by default, included in JSON backups, takes effect on the next dictation session).

## [2.1.0-dev.6](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v2.1.0-dev.5...v2.1.0-dev.6) (2026-12-09)

* **Prefer native Indic script** is labeled **Experimental** in settings and search. Both explain that the feature is very unstable and native-script output is not guaranteed.

## [2.1.0-dev.5](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v2.1.0-dev.4...v2.1.0-dev.5) (2026-12-09)

### 🐛 Bug Fixes

* With **Prefer native Indic script** on and a Hindi keyboard active, Rambler now selects the speech locale `hi-IN` when Gboard supports it. This lets a keyboard tagged `hi-Deva-IN` pass an accepted Hindi language tag to the recognizer.

## [2.1.0-dev.4](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v2.1.0-dev.3...v2.1.0-dev.4) (2026-12-09)

### 🐛 Bug Fixes

* **Prefer native Indic script** now also sends the script preference with online Rambler requests. It asks for Hindi in Devanagari and keeps English and French in Latin script for mixed-language dictation. Online instructions respect the **Disabled apps** list.

## [2.1.0-dev.3](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v2.1.0-dev.2...v2.1.0-dev.3) (2026-12-09)

### ✨ Improvements

* Added **Prefer native Indic script** under **Instructions & app rules → Rambler output script**. It asks on-device Rambler to use native scripts such as Devanagari for Indic speech and keep English in Latin script. The setting is off by default and is included in backups.

## [2.1.0-dev.2](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v2.1.0-dev.1...v2.1.0-dev.2) (2026-12-09)

### ✨ Improvements

* **Gboard - abotmaker patches Branding & Community Links:** Rebrand the Rambler voice typing section as "Rambler Enhancements (abotmaker patches)" with a single Open Hub button, crisp vector icons, and direct GitHub Issues & X (@akhileshutup) rows, mirrored by a new "abotmaker patches" subtitle and Community & support card in the Rambler Enhancements Hub
* **Gboard - Rambler-Only Voice Typing Entry:** Show the Rambler Enhancements entry on Gboard's Voice typing screen only when Rambler dictation is selected, hiding it automatically when switching to Standard dictation
* **Gboard - GboardWu Patches Top Section:** Inject a dedicated "Rambler Enhancements (abotmaker patches)" section at the very top of the GboardWu Patches screen, styled to match the host palette and installed patch-order independently at app startup

### 🐛 Bug Fixes

* **Gboard - Starter Template Editors:** Fix rule names, voice snippet triggers, and per-language tags not auto-updating when switching starter templates, preserve user-typed custom values, and track the active template chip correctly across Default instruction, Per-App Rule, Per-Language Rule, and Snippet editors

## [2.1.0-dev.1](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v2.0.0...v2.1.0-dev.1) (2026-12-09)

### ✨ Improvements

* **Gboard - Material You & M3 Expressive Settings UI:** Refresh Rambler Settings with dynamic Material You (Monet) colors on Android 12+, M3 Expressive grouped cards, custom animated pill switches, procedural category icons, and an edge-to-edge custom top bar with proper status bar, display cutout, and keyboard inset handling
* **Gboard - Hub Settings Search & Try Rambler Sandbox:** Add live settings search on the Hub that filters across all sections and deep-jumps directly to the matching setting with a brief highlight, plus a collapsible "Try Rambler here" dictation sandbox with a Search bar mode toggle (`IME_ACTION_SEARCH`) for testing triggers and auto-search in place
* **Gboard - No-Flicker Controls & Inline 1-Tap Chips:** Update toggles and dependent rows in place with smooth layout transitions instead of rebuilding the screen, and replace modal pickers with inline 1-tap chips for Sound style (with instant Start + Commit auditioning), Sound volume, and Spacebar trigger mode
* **Gboard - Waveform Commit Preview & 1-Tap Presets:** Keep the live waveform preview persistent across stage switches and edits, add a looping Commit stage preview (`Listening | Processing | Commit`), pause animation off-screen, and add 5 curated 1-tap Waveform Presets (`Hex Pearl`, `Ocean Glow`, `Amber Warmth`, `Neon Matrix`, `Minimal`)
* **Gboard - Starter Templates & History Undo:** Add 1-tap starter template chips to the Default instruction, Per-App Rule, Per-Language Rule, and Voice Snippet editors, upgrade History actions (`Copy`, `Fix & learn`, `Delete`) to `>= 36dp` pill buttons, and add an inline Undo bar when deleting a history entry

## [2.0.0](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.3.10...v2.0.0) (2026-12-08)

### ✨ New Features

* **Gboard - Smart Cursor After Edit:** Automatically place the cursor right after the modified words following mid-text edits instead of jumping to the end (`jetson_position_cursor_after_last_diff`, ON by default on Gboard 18.8+)
* **Gboard - Keep Transcript on Undo:** Preserve the saved raw transcript and exact rewritten span when reverting from "Full transcript" back to "Cleaned up" (`rambler_preserve_rewritten_text_on_revert`, ON by default) so you can toggle back and forth freely without over-deleting earlier text
* **Gboard - Strict Name & Word Guard:** Enable Google's phoneme-to-grapheme contact/dictionary biasing guard via `user_preferences` (`enable_experimental_instructions_for_biasing` + `experimental_instructions_as_user_preferences`, ON by default) to prevent false substitutions of ordinary words with similar-sounding contacts or dictionary entries
* **Gboard - Dual-Stream Phonetic Arbitration (Experimental):** Add an opt-in experimental toggle (`enable_dual_stream_biasing_arbitration` + `enable_window_phonetic_arbitration`, OFF by default) that runs biased and unbiased recognition in parallel and keeps only phonetically matched contact/dictionary swaps (~2× voice upload bandwidth)
* **Gboard - Per-Language Instructions:** Add per-locale custom instructions (`experimental_instructions_per_locale`) with a common language picker, BCP-47 tag normalization, and collision-safe formatting that stacks alongside your Default and per-app rules — all new settings and language rules are included in JSON Backup & Restore
* **Gboard - How to enable:** Smart cursor after edit and Keep transcript on undo live under Rambler Settings → Dictation & reliability → Dictation behavior; Strict name & word guard and Dual-stream phonetic arbitration live under Voice dictionary & contacts → Accuracy & matching; Per-language rules live under Instructions & app rules → Per-language rules

### ✨ Improvements

* **Gboard - Target Picker Cleanup:** Remove the experimental `18.8.0.1022711984-beta-arm64-v8a` target so Morphe Manager's APK picker lists only verified release builds (`18.8.3.1022711984-release-arm64-v8a` Recommended and `18.5.4.993608717-release-arm64-v8a`)

### 🐛 Bug Fixes

* **Gboard - Dictation Sounds:** Keep Gboard's original mic beep working when Dictation sounds is turned off (fixes cross-package `IllegalAccessError` on `RamblerDictationSounds`) and clarify the toggle description (fixes [#3](https://github.com/abotmaker/gboard-rambler-enhancements/issues/3))
* **Gboard - Strip Trailing Period:** Also remove Chinese and Japanese full stops (`。`, `．`, `｡`), Devanagari danda (`।`), and Urdu full stops (`۔`) across both Strip trailing period and Auto-strip period in search bars while preserving ellipses, standalone marks, and abbreviations (fixes [#2](https://github.com/abotmaker/gboard-rambler-enhancements/issues/2))
* **Gboard - Remember Corrected Words Sync:** Refresh Gboard's live native "Remember corrected words" switch immediately when returning from Rambler Enhancements settings and eliminate redundant flag recomputes during bidirectional sync

## [1.3.10](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.3.9...v1.3.10) (2026-12-06)

### ✨ Improvements

* **Gboard - 18.8.3 Support:** Add verified support for `18.8.3.1022711984-release-arm64-v8a` alongside GboardWu `v5.0.0+` while keeping `18.5.4.993608717-release-arm64-v8a` (GboardWu `v4.7.x`) fully supported and preserving all existing user settings
* **Gboard - Waveform Animation:** Add a subtle same-color outward sweep and upward lift when dictated text commits (preserves your chosen waveform color, honors Reduce Motion, stays quiet on cancel, and adds 0 ms delay)

### 🐛 Bug Fixes

* **Gboard - Rambler Settings Page:** Inject all Rambler Enhancements controls into `res/xml/setting_rambler_voice_typing.xml` in addition to `res/xml/setting_jetson_voice.xml` so entries stay visible when GboardWu `v5.0.0+` enables Gboard's Voice corrections layout
* **Gboard - Personal Dictionary & Contacts (`MUSE_STATS`):** Resolve the active speech-biasing list (proto field `#3`, `d` on `18.8.x` / `b` on `18.5.4`) directly from Gboard's recognizer instead of the first repeated list field, tag added entries as `USER_ADDED` for proper capitalization, sync deletions across Gboard's native Voice corrections lists, and enable `MUSE_STATS` persistence flags idempotently for standalone `18.8.3` builds
* **Gboard - Remember Corrected Words Sync:** Sync Rambler Enhancements' "Use dictionary words" toggle bidirectionally with Gboard's native "Remember corrected words" switch (`enable_user_contact_biasing`) so both controls stay in sync without reverting each other

## [1.3.9](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.3.8...v1.3.9) (2026-12-05)

### ✨ New Features

* **Gboard - Dictation Sounds:** Add optional Start & Commit sounds in 5 styles (Soft, Click, Wood, Thock, Classic) — plays on mic start and text insert only, and automatically mutes Gboard's built-in mic beep
* **Gboard - Dictation Sounds:** Add Sound volume (Subtle / Medium / Loud), Headphones & earbuds only mode, Silent/Vibrate speaker protection, live preview, and Backup & Restore support
* **Gboard - How to enable:** Open Rambler Settings → Dictation & reliability → Dictation feedback, toggle "Dictation sounds" ON, and tap "Sound style" to preview and pick a sound

### ✨ Improvements

* **Gboard - Settings UI:** Redesigned the Sound style, Sound volume, and Spacebar mode popups into cleaner rounded cards
* **Gboard - Dictation Haptics:** Fixed double haptics when cancelling and added subtle haptic feedback when dictation fails or returns no text

## [1.3.8](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.3.7...v1.3.8) (2026-11-28)

### 🐛 Bug Fixes

* **Fix Dictation Haptics staying silent when Android "Touch feedback" is OFF:**
  * Removed the early bailout on `Settings.System.HAPTIC_FEEDBACK_ENABLED == 0` for the explicit opt-in **Dictation haptics** toggle.
  * On Android 13+, uses `USAGE_TOUCH` when system Touch feedback is ON and falls back to `USAGE_ALARM` (pure vibrator channel, no sound) when Touch feedback is OFF so `VibratorManagerService` does not silently drop the cue.
  * Uses crisp hardware haptic primitives (`PRIMITIVE_CLICK` / `PRIMITIVE_TICK`) on Android 11+ when supported, with automatic fallbacks to `EFFECT_CLICK` / `EFFECT_TICK` and `createOneShot`.

## [1.3.7](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.3.6...v1.3.7) (2026-11-28)

### ✨ New Features

* **Opt-in Rambler Dictation Haptics:**
  * Toggle **Dictation haptics** ON under **Dictation & reliability → Dictation behavior** (defaults to **OFF**; plays a click preview when enabled).
  * Plays a crisp `EFFECT_CLICK` when Rambler starts listening (`onVoiceStart`) and a softer `EFFECT_TICK` when listening stops (`onListeningStop`), guarded against duplicate or unpaired stop callbacks.
  * Respects Android's system **Touch feedback** setting (`HAPTIC_FEEDBACK_ENABLED`), uses `VibratorManager` on Android 12+ and `VibrationAttributes.USAGE_TOUCH` on Android 13+, and is included in portable `.json` Backup & Restore.

## [1.3.6](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.3.5...v1.3.6) (2026-11-27)

### ✨ Improvements

* **Auto-Learn From My Fixes is now opt-in (Beta):**
  * Defaults to **OFF** until explicitly enabled under **Voice actions, snippets & replace → Auto-learn from fixes (Beta)**.
  * Adds a **`BETA`** pill badge next to the **Auto-learn from my fixes** toggle and hides the sub-rows while OFF (unless you already have saved learned fixes to review or clear).

## [1.3.5](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.3.4...v1.3.5) (2026-11-27)

### ✨ New Features

* **Auto "Learn From My Fixes" (adapted from Hex by Anomaly, MIT):**
  * Silently watches each Rambler dictation locally in memory for 60s using 32-character before/after text anchors (never active in password or incognito/`IME_FLAG_NO_PERSONALIZED_LEARNING` fields).
  * Detects manual word fixes and quick delete-and-redictate corrections (within 20s, while cleanly ignoring apps clearing the box on Send).
  * After **2 consistent corrections** with zero contradictions, automatically promotes the 1–3 word pair into an active whole-word replacement rule (preserving casing and yielding to manual **Find & Replace** rules) and best-effort seeds the word into your `MUSE_STATS` voice dictionary when enabled.
  * Tracks contradictions on untouched dictations to automatically retire false rules.
  * **Auto-learn Toast notification (ON by default, toggleable):** Shows a brief `Rambler learned: "<heard>" → "<meant>"` toast whenever a new fix is automatically learned.
  * **Review & Manage UI:** Open **Voice actions, snippets & replace → Auto-learn from fixes → Learned fixes** to view active/paused rules, **Pause / Resume / Delete**, promote pending `1/2` tracked fixes with **Learn now**, or **Clear all**.
  * Included in portable `.json` Backup & Restore (toggles, learned/tracked records, and paused IDs).

### ✨ Improvements

* **Crisp Morphe patch cards:** Shortened all 7 patch descriptions so Morphe Manager displays clean, scannable cards without crowding.

## [1.3.4](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.3.3...v1.3.4) (2026-11-26)

### ✨ New Features

* **Smart Search Bars (Zero Extra Taps):**
  * **Auto-strip period in search bars (ON by default):** Automatically removes stray trailing periods in Search bars and browser address bars (while preserving abbreviations like `Dr.`, `U.S.`, `e.g.`, `...`).
  * **Auto-search on commit (opt-in, pick your own apps):** Dictate into Search bars or browser address bars (Chrome, YouTube, Play Store, Settings, etc.) and submit immediately without tapping Search or saying `"hit search"`. Strictly restricted to your selected apps and safe single-line Search / browser URI fields (never submits normal web forms, chats, or comment boxes).
  * **How to activate:** **Rambler toolbar icon** (or **Gboard Settings → Voice typing → Rambler voice typing**) → **Voice actions, snippets & replace → Search bars** → toggle **Auto-search on commit** ON and pick your apps.
  * Included in portable `.json` Backup & Restore.

## [1.3.3](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.3.2...v1.3.3) (2026-11-26)

### 🐛 Bug Fixes

* **Fix `VerifyError` crash on keyboard open when stacking with GboardWu `v4.5.0+` (`SoftKeyboardView.dispatchTouchEvent`):**
  * Restores all `v1.3.0`/`v1.3.1` features (Long-press Spacebar for Rambler with Cursor Trackpad compatibility, draggable Rambler Toolbar quick-access button, 1-Tap Fix & Learn, and private Dictation History card).
  * Upstream GboardWu `v4.5.0` added `GboardClipboardSelectAllPatch`, which wraps `SoftKeyboardView.dispatchTouchEvent(MotionEvent)Z` via `addInstructions` with an internal `:stock` branch label. Prepending a 3-code-unit `invoke-static` at index `0` shifted that branch from `0x4` to `0x7` while its un-rebound label stayed at `0x7`, producing `VerifyError: [0x7] branch offset of zero not allowed`.
  * `installSpacebarTriggerHooks` now wraps `SoftKeyboardView.dispatchTouchEvent` via a verbatim rename (`morpheRamblerStockDispatchTouch`) plus a branchless 4-instruction wrapper — shifting zero instructions inside any pre-existing wrapper so stacking with GboardWu `v4.5.0+` verifies cleanly in **both** patch orders.
  * Hardens `LanguagePickerExtension.getInitialKeyboardState`'s wrapper to use `addInstructionsWithLabels` so its internal label also survives any other patch prepending instructions to it.

## [1.3.2](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.3.1...v1.3.2) (2026-11-26)

### ⏪ Temporary Rollback

* **Temporarily rolled back to the `v1.2.2` patchset** (pausing the `v1.3.0`/`v1.3.1` Spacebar long-press, Toolbar quick-access button, and Fix & Learn changes) while investigating reports of the keyboard crashing on startup for some users when stacking `v1.3.0+` alongside GboardWu.
* Published as `v1.3.2` so Morphe Manager automatically updates users already on `v1.3.0` / `v1.3.1` back to the stable `v1.2.2` build without needing to remove and re-add the source.
* All `v1.3.1` work remains preserved on the `dev` branch and will be re-enabled once the root cause is identified and fixed.

## [1.3.1](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.3.0...v1.3.1) (2026-11-25)

### 🐛 Bug Fixes

* **Long-press Spacebar when Cursor Trackpad (`free_cursor`) is enabled:**
  * Gboard's Spacebar softkey XML switches stationary Spacebar long-press from `SHOW_SYSTEM_IME_PICKER (-10022, "space")` to `SWITCH_KEYBOARD (-10004, "free_cursor", LONG_PRESS)` whenever Cursor Trackpad (`free_cursor` + `enable_scrub_move` + default-on `enable_free_cursor_by_long_press_space`) is enabled (including via GboardWu's Cursor Trackpad patch).
  * `RamblerSpacebarTrigger` now intercepts **both** stock Spacebar long-press (`-10022, "space"`) and Cursor Trackpad Spacebar long-press (`-10004, "free_cursor", LONG_PRESS`), while keeping dedicated Trackpad button taps (`PRESS`) and swipe-on-Spacebar 2D Cursor Trackpad (`-10104`) completely working.
  * Guards active Spacebar holds in **Smart hybrid** and **Hold to talk** modes against accidental `-10104` `free_cursor` triggers from slight thumb drift while speaking.
  * Hardens `ModuleManager` fallback lookup to resolve `AgenticDictationExtension` via its registered module interfaces if constructor capture was not yet populated.

## [1.3.0](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.2.2...v1.3.0) (2026-11-25)

### ✨ New Features

* **Long-press Spacebar for Rambler (Zero Extra Height, Conflict-Free):**
  * Repurposes stationary Spacebar long-press (`-10022`, `"space"`) inside `LanguagePickerExtension` to start/stop Rambler dictation directly under your thumb — leaving normal Spacebar taps, Spacebar cursor-glide / Cursor Trackpad, Globe taps, floating globe long-presses, and the bottom-right keyboard switcher button completely untouched.
  * Automatically clears `NO_IME_PICKER` when enabled so single-language keyboards also dispatch Spacebar long-press cleanly.
  * **3 Configurable Trigger Modes** (in **Dictation & reliability → Quick access**, plus an ON/OFF switch):
    * **Smart hybrid (default, like Hex on macOS):** quick release (`< 0.6s` after trigger) stays hands-free; keep holding while speaking (`>= 0.6s`) and lift your thumb to immediately stop & transcribe.
    * **Hold to talk (Push-to-Talk):** hold Spacebar while speaking; lifting your thumb immediately stops listening & transcribes.
    * **Toggle (Hands-free):** hold to start, lift your thumb and talk freely; stop via auto-stop, mic button, or another Spacebar long-press.
  * Inspects `AgenticDictationExtension`'s live UI state (`LISTENING` / `WAITING`) before stopping on release so lifting your thumb never accidentally starts a new session if Rambler already auto-stopped or finished.
* **Draggable "Rambler" Toolbar Quick-Access Button:**
  * Adds a toggleable **"Rambler"** button in Gboard's 4-dots toolbar menu (pinable to the top strip) that opens **Rambler Enhancements** in 1 tap (dynamically fingerprinted for both Gboard 18.5.4 and 18.8.0+).
* **1-Tap "Fix & Learn" from Dictation History:**
  * Tap **Fix & Learn** on any saved dictation entry to pick a misheard word chip, type the right spelling, and simultaneously save a **Find & Replace** rule (global or scoped to that app) and add the word to your **MUSE_STATS** voice dictionary in one tap.
* **Private Dictation History Card:**
  * Keeps your recent dictated text tucked behind a **"View dictation history"** card inside **Dictation stats & history** instead of showing text immediately on screen.
* **Backup & Restore:** Includes `toolbarButtonEnabled`, `spacebarLongPressRamblerEnabled`, and `spacebarLongPressMode` in portable `.json` backups.

### 🐛 Bug Fixes

* **Gboard 18.8.0+ constructor register safety:** Moves `RamblerContactsRuntime.onRamblerStart(Context)` immediately after `super.<init>()` in `AgenticDictationExtension.<init>` so R8's parameter register reuse before `return-void` on Gboard 18.8.0+ cannot cause a DEX `VerifyError`.

## [1.2.2](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.2.1...v1.2.2) (2026-11-25)

### ✨ New Features

* **On-Device Dictation Stats:**
  * Adds a private, 100% local stats card at the top of the **Rambler Enhancements** hub and inside **Dictation stats & history**: tracks **total words dictated**, **completed sessions**, **weighted average speaking WPM**, **average cloud commit latency** (measured directly from `AgenticDictationExtension.onListeningStop` to commit, matching Gboard's own `fhv` latency measurement), **daily totals**, **peak WPM**, and **estimated time saved vs. typing** (honestly subtracting both speaking time and cloud wait time).
  * Includes a configurable **Typing speed baseline** (`30–60 WPM`, default `40 WPM` mobile average), a **Track local dictation stats** toggle (independent of text history so numeric stats can stay on without saving dictated text), and one-tap **Reset stats**.
  * **Privacy-first:** Stores only aggregate numeric counters on device and is intentionally excluded from `.json` settings backups.

## [1.2.1](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.2.0...v1.2.1) (2026-11-24)

### ✨ UX & Settings Refactor

* **Zero-Duplication 7-Category Settings Hierarchy:**
  * **Clean `Rambler voice typing` screen (17 rows → 7 focused entries):** Replaces duplicated inline toggles and overlapping `Custom instructions` / `Per-app custom instructions` rows with one clean **Instructions & app rules** row at the top and one **Rambler Enhancements** category (`Waveform animation (Hex)`, `Dictation & reliability`, `Voice actions, snippets & replace`, `Voice dictionary & contacts`, `Dictation history`, and `Backup & restore (.json)`).
  * **Compact `Rambler Enhancements` Dashboard Hub (36-card scroll wall → 7 live-status cards):** Opening **Rambler Enhancements** now shows 7 concise at-a-glance status cards that drill into the exact same focused subpages.
  * **Dictation & reliability subpage:** Brings **Strip trailing period** and **Max dictation duration** together with **Append-only**, **Cursor-aware editing**, **Re-select after edit**, **App context**, and **Auto parallel retry** in one logical place.
  * **Streamlined subpages:**
    * **Voice actions, snippets & replace:** Hides Send/Search trigger phrase editor rows when their toggle is OFF.
    * **Voice dictionary & contacts:** Merged into one screen (10 cards → 5 compact rows) with a tappable searchable **Stored words** browser/remover, compact **Import / Export / Clear** action bar, and inline contact sync status (hides **Reset sync history** when 0 contacts are synced).
    * **Dictation history:** Inline search bar, Clear all, and scrollable history list right on the page (1 tap to view, search, copy, or delete — no nested dialog).

## [1.2.0](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.1.8...v1.2.0) (2026-11-24)

### ✨ New Features

* **Rambler Productivity Tools** (new 7th patch, enabled by default):
  * **Hands-Free Voice Send & Search Suffixes (opt-in):** Say a customizable end phrase (default: `"hit send"` / `"send it"` or `"hit search"` / `"search it"`) in one breath to strip the trigger, commit the clean message, and immediately trigger the field's Send or Search IME action. Strictly gated on `EditorInfo.imeOptions` (never triggers or strips in Notes, composers, or fields with `IME_FLAG_NO_ENTER_ACTION`).
  * **Deterministic Voice Snippets:** Map spoken triggers (e.g. `"my email"`, `"calendar link"`) to exact literal expansions expanded client-side before commit so Rambler never misspells URLs, emails, handles, or templates.
  * **Post-Dictation Find & Replace + Strip Trailing Period:** Define plain-text or regex replacements (optional case-sensitive and per-app scope) plus an optional **Strip trailing period** toggle for casual chat (preserving ellipses `…` and abbreviations like `e.g.` / `Dr.`).
  * **Local Dictation History:** Private on-device ring buffer (last 50 committed Rambler dictations) with ON/OFF toggle, search filter, one-tap copy, single-entry delete, and Clear all.
  * **Auto Parallel Retry on Flaky Networks:** Live toggle enabling Gboard's `agentic_dictation_enable_auto_parallel_retry` + `enable_pcm_audio_caching_for_offline_fallback` + `jetson_defer_error_propagation_on_network_failure` so transient Wi-Fi/5G drops silently replay buffered audio in parallel.
  * **Longer Dictation Sessions:** Configurable `jetson_max_session_duration_seconds` (Default, 2–30 min presets, or custom 30–3600s) so long voice dumps aren't cut off early.
  * **One-Tap Settings Backup & Restore (`.json`):** Export and import all Rambler Enhancements config (Hex waveform, per-app rules, snippets, find/replace rules, voice actions, behavior toggles, and `MUSE_STATS` voice dictionary words) as a single JSON file (excluding private dictation history).
* **Per-App Behavior Overrides:** Extend Per-App rules with tri-state overrides (**Default / Force ON / Force OFF**) for **Append-only dictation**, **App context**, and **Strip trailing period** — refreshed live via `AgenticDictationExtension.onActivateInternal(EditorInfo)` before every dictation starts (supports behavior-only app rules without needing a custom prompt).

## [1.1.8](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.1.7...v1.1.8) (2026-11-23)

### 🐛 Bug Fixes

* **Gboard:** Fix **Per-app custom instructions** being skipped whenever **App context** is turned off and **Default custom instructions** is left empty (Setup A). Gboard's early-exit branch in `AgenticDictationExtension`'s session Bundle builder jumped directly to the `return-object` label, bypassing the hook inserted ahead of it; replacing `return-object` in place and appending the return after the hook ensures all branch paths resolve per-app rules.

## [1.1.7](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.1.6...v1.1.7) (2026-11-23)

### ✨ New Features

* **Gboard:** Add **Per-app custom instructions** in **Gboard Settings → Voice typing → Rambler voice typing** and **Rambler Enhancements**:
  * **Default instruction + Named app rules:** keep Gboard's Default empty to apply custom instructions **only in selected apps** (with a one-tap **Use only in selected apps** quick-setup shortcut to move an existing Default prompt into an app rule), or define multiple named style rules for different app groups (optionally combining with Default).
  * **Searchable installed-apps picker:** filter installed apps by name or package (plus manual package entry), backed by a zero-permission `<queries>` launcher manifest entry for Android 11–17.
  * **Disabled apps:** exclude specific apps so no `<custom_instruction>` is ever sent there while keeping `<app_context>` untouched.

## [1.1.6](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.1.5...v1.1.6) (2026-11-23)

### ✨ Improvements

* **Gboard:** Add a live **Re-select after edit** toggle (`jetson_reselect_after_edit`, **off by default**) in **Gboard Settings → Voice typing → Rambler voice typing → Dictation behavior** and **Rambler Enhancements**. Previously, editing highlighted text automatically kept the edited span selected, causing follow-up dictations to keep rewriting that selection instead of appending cleanly.

## [1.1.5](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.1.4...v1.1.5) (2026-11-23)

### 🐛 Bug Fixes

* **Gboard:** Read, write, and listen directly to Gboard's live `Preferences` (`qvt` Proto Preference v1) store for **Append-only dictation**, **App context**, **Cursor-aware editing**, and **Use dictionary words**. Previously, native `SwitchPreferenceCompat` rows in **Gboard Settings → Voice typing → Rambler voice typing** wrote into Gboard's Proto Preference store while runtime flag checks read Android's `<package>_preferences.xml` — causing **Append-only dictation** to stay at 2,000 surrounding chars (rewriting earlier sentences) and **App context** to keep sending `Input Type: CapSentences` (fighting lowercase Custom instructions) even after flipping those switches!

## [1.1.4](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.1.3...v1.1.4) (2026-11-23)

### ✨ Improvements

* **Gboard:** Show **Gboard Rambler Enhancements** directly inside Morphe Manager's **Need help finding the APK?** picker (`18.5.4.993608717-release-arm64-v8a` stable + `18.8.0.1022711984-beta-arm64-v8a` experimental).
* **Gboard:** Make the bundle a single-app Gboard source (`com.google.android.inputmethod.latin`) so Morphe Manager automatically shows the **Updated / Repatch** indicator and changelog on installed Gboard / GboardWu builds whenever a new release ships.

## [1.1.3](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.1.2...v1.1.3) (2026-11-23)

### 🐛 Bug Fixes

* **Apply Rambler flag overrides on initial flag creation (`oki.x()`):** Insert `RamblerFlagRuntime.applyResolvedFlag(...)` before the **first** post-loop `if-eqz vSnapshot` check (`if (okrVar != null)`) instead of matching a later `if-eqz` where R8 reused `v0` for `this.e`. Previously, default-only flags (`agentic_dictation_enable_custom_instruction`, `enable_user_feature_cache`, `show_rambler_dict_settings`, `jetson_enable_cursor_awareness`, `agentic_dictation_enable_app_info_context`) skipped the hook when initialized for the first time (`okrVar == null`), preventing Custom Instructions, MUSE_STATS Personal Dictionary / Contact Names, Cursor-Aware Editing, and App Context from activating at runtime.

## [1.1.2](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.1.1...v1.1.2) (2026-11-23)

### 🐛 Bug Fixes

* **Fix ART DEX `VerifyError` in `RamblerDynamicConfig.<clinit>()`:** D8 folded static constant defaults into DEX `static_values` with a 0-register `<clinit>`, so rewriting `<clinit>` in place left `registers = 0` while referencing `v0` (`register index out of range (0 >= 0)`), preventing all 6 Rambler features and the explicit Android 14–17 settings launcher from initializing at runtime. `rewriteDynamicConfigClinit` now replaces `<clinit>` with a fresh `MutableMethodImplementation(2)`.
* **Preserve `.catch` try/catch metadata on `ramblerEnhancementsAppendCommit`:** Copy `.catch` exception handlers onto `MutableMethodImplementation` in `addHelperMethodIfMissing` so ART's DEX verifier validates the `move-exception` handler block in `AgenticDictationExtension` cleanly.

## [1.1.1](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.1.0...v1.1.1) (2026-11-23)

### 🐛 Bug Fixes

* **Android 14–17 settings launch:** Fix *"No application found to handle the action"* when tapping **Waveform animation (Hex)**, **Manage voice dictionary**, **Contact names sync**, or **Rambler Enhancements** on Android 14+ (API 34–37) by converting the internal preference intent into an explicit `ComponentName(context.getPackageName(), RamblerEnhancementsActivity)` inside `Preference.performClick()` (fully compatible with GboardWu's `Package Rename` and `android:exported="false"`).
* **Edge-to-edge padding:** Enable `fitsSystemWindows` on `RamblerEnhancementsActivity` so content clears the status and navigation bars on Android 15–17.
* **Morphe source manifest:** Use `LocalDateTime` format (without trailing `Z`) in `patches-bundle.json` so Morphe Manager parses updates cleanly.

## [1.1.0](https://github.com/abotmaker/gboard-rambler-enhancements/compare/v1.0.0...v1.1.0) (2026-11-23)

### ✨ New Features

* **Rambler voice typing settings:** Expose every selected patch directly inside Gboard's native **Settings → Voice typing → Rambler voice typing** screen in Material You style:
  * **Custom instructions** — inline dialog editor.
  * **Waveform** → **Waveform animation (Hex)** — jumps directly to Listening/Processing animations, colors, and Hex tuning.
  * **Voice dictionary & contacts** → live **Use dictionary words** switch (`enable_user_contact_biasing`), **Manage voice dictionary** (`MUSE_STATS` Add / Import `.txt` / Export `.txt` / Remove / Clear), and **Contact names sync**.
  * **Dictation behavior** → live native switches right on the page for **Append-only dictation**, **Cursor-aware editing**, and **App context** (synced live with **Voice typing → Rambler Enhancements**).

## [1.0.0](https://github.com/abotmaker/gboard-rambler-enhancements/releases/tag/v1.0.0) (2026-11-23)

### ✨ New Features

* **Rambler Waveform Animation (Hex):** Ported from [Hex by Anomaly](https://github.com/anomalyco/hex) (MIT):
  * **Listening** *(while you speak)*: **Hex Dot Scope** (braided dual-trace dot oscilloscope with phosphor trails), **Hex Android Wave** (7-row scrolling dot sine wave), or **Gboard Default**.
  * **Processing** *(after you stop speaking, while transcribing)*: **Flow**, **Pulse**, or **Sweep**.
  * Independent **Listening** & **Processing** colors + minimal **Hex tuning** (**Strip trace** vs **iOS halo**, dot spacing, glow strength, voice response).
* **Rambler Custom Instructions:** Enables `agentic_dictation_enable_custom_instruction` and persistent custom style/formatting rules.
* **Rambler Personal Dictionary (`MUSE_STATS`):** Enables `UserFeatureCache` biasing words with add, `.txt` import/export, remove, and clear controls.
* **Rambler Contact Names:** Seeds up to 1,000 phone contact names into `MUSE_STATS` with manual sync and history reset.
* **Rambler Cursor-Aware Editing:** Enables cursor-aware editing, selected-text-only spoken edits, post-edit reselection, and a live **Append-only dictation** toggle with clean cursor-boundary spacing.
* **Rambler App Context:** Enables sharing active app/field metadata with a live toggle.
* **GboardWu coexistence:** Conflict-free hooks (`oki.x()` and `AgenticDictationExtension.<init>`) with dynamic bytecode fingerprinting — verified on Gboard `18.5.4.993608717-release-arm64-v8a`; newer versions are unverified.
