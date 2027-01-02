# FAQ & Troubleshooting

Quick answers for common setup, AI Rewrite, Rambler dictation, and compatibility issues. If your issue isn't covered here, open **Rambler Enhancements -> Help -> Something not working?**. It makes a report with your versions, phone model and settings that you can copy, share or attach to a [GitHub issue](https://github.com/abotmaker/gboard-rambler-enhancements/issues). It never includes what you typed or dictated, or your API keys. It does list the apps where the keyboard was used, so read it before you post it publicly.

> **Some settings have new names since `v4.3.0`.** This page uses the new names. On an older version, see [Old and new setting names](#old-and-new-setting-names). The search bar at the top of the settings also finds most settings by their old name.

---

## Setup & Installation

### How should I add this patch source in Morphe Manager?
Use the one-tap Morphe deep link instead of pasting raw GitHub URLs manually:
- **Gboard Rambler Enhancements:** https://morphe.software/add-source?github=abotmaker/gboard-rambler-enhancements&name=Gboard%20Rambler%20Enhancements&app=com.google.android.inputmethod.latin&appName=Gboard
- **GboardWu (optional, more features):** https://morphe.software/add-source?github=jasonwu1994/Gboard-patches&name=GboardWu&app=com.google.android.inputmethod.latin&appName=Gboard

If you want to test pre-release fixes from the `dev` branch, turn on **Use pre-releases** in Morphe Manager and refresh your sources before patching.

### Do I need GboardWu too? Which Gboard versions work?
No, not in versions after `v3.1.0-dev.2`. This pack works on its own on **Gboard `18.8.3`** and installs as **Gboard Rambler**, with Rambler already on. (`v3.1.0-dev.2` and older need GboardWu.)

You can still use both packs together, on **Gboard `18.8.3`** (GboardWu `v5.0.0+`, recommended) or the older **`18.5.4`** (GboardWu `v4.5.0+`). Don't turn on Rambler patches from another pack at the same time.

### I added GboardWu and this pack, but only one of them is used
Morphe Manager's normal mode uses one source at a time. Turn on **Expert mode** in its settings, then patch again with both sources turned on.

### The app won't install after I added a GboardWu patch
In `v4.0.1-dev.7` and older, picking only some GboardWu patches could leave the app with Google's own ID, and Android refuses to install that. Update this pack, or also turn on GboardWu's **Package Rename** and **Add Gboard Signature Bypass**.

In newer versions, **App Name & ID** sets the name and ID whenever GboardWu's **Package Rename** is off. Rambler and AI Rewrite keep working too, even without GboardWu's own patches for them. One thing still needs **Package Rename**: opening **Developer options** from GboardWu's page.

### It says "Rambler is off"
Open **Rambler Enhancements** and tap **Turn on**. The keyboard restarts for a second and you can try it right there. This happens when you chose **No thanks** in Google's introduction, or when you are new to Rambler and use GboardWu, which starts with normal voice typing. On Gboard `18.5.4`, choose Rambler in GboardWu under **Advanced Voice Typing** instead.

### Can I add or remove GboardWu later without losing my settings?
Yes, if you patch with the same Morphe Manager and the same app ID. Both ways use the same ID by default, so the new version installs over the old one and keeps everything. If you changed the ID in GboardWu's **Package Rename**, type the same ID in **App Name & ID** before you patch without GboardWu.

### Patching stops with "You typed the app ID ..."
You typed an ID in this pack's **App Name & ID** patch, but GboardWu's **Package Rename** is on and sets the ID. Type your ID in GboardWu's **Package Rename** patch and set the one in **App Name & ID** back to its default. Morphe stops here on purpose: otherwise you would get a second, empty keyboard.

### I have root, or a phone that skips signature checks, and want to keep Google's app ID
These steps are also needed with GboardWu if its **Package Rename** is off. Root installs without GboardWu have **not been tested yet**, so keep a way back to your current keyboard.
- **Root install in Morphe Manager:** **App Name & ID** should be skipped automatically. If it isn't, turn it off.
- **Root install from the command line:** add `-d "App Name & ID"`, because the command line doesn't skip it.
- **No signature checks (CorePatch and similar):** type `com.google.android.inputmethod.latin` as the app ID in **App Name & ID**. Otherwise the update installs as a second keyboard.

### Where do I find the settings after patching?
Open **Gboard Settings -> Rambler Enhancements** (with GboardWu: **Gboard Settings -> Patches -> Rambler Enhancements**, at the top), **Gboard Settings -> Voice typing -> Rambler voice typing**, or tap the **Rambler** icon on Gboard's toolbar.

---

## AI Rewrite & AI service

### "Describe your edit" is missing or I only see the old Writing Tools UI (EU / Germany / Galaxy Fold / tablets)
Google keeps Writing Tools V2 off by default in several regions and on unfolded foldables/tablets.
- Update to **Rambler Enhancements `v3.0.1` or newer** (with Gboard `18.8.3` and GboardWu `v5.0.1+`). It automatically unlocks Writing Tools V2 and the V2 toolbar flag with no manual setup.
- After installing the repatched APK, **force-stop Gboard once** and reopen Writing Tools.

### Built-in styles (Proofread, Add Emojis, Formal, etc.) still say "Your text is already perfect" or ignore my API key
Your **AI service** is only used for **"Describe your edit"** and your **saved prompts**. Gboard's built-in style buttons still go to Google's server, which can refuse edits or truncate longer text.
- **Workaround:** Under **AI -> AI Rewrite & saved prompts**, tap **+ Add saved prompt** (for example, `Add relevant emojis` or `Proofread and fix grammar`) and keep **On bar** selected. Tapping that prompt uses your AI service instead of Google's server.

### Long paragraphs, translations, or script conversions get cut off or hallucinate on Google's server
Google's built-in Gboard Server model has a tight output limit (~256 tokens) and frequently struggles with long paragraphs, translations, or non-Latin scripts.
- Open **Rambler Enhancements -> AI -> AI service**, choose a service, paste your key and turn on **Use my AI service**. The top of **AI Rewrite & saved prompts** shows who does your edits, for example **Edits use: Groq**.
- **Groq (free tier, selected by default)** is usually the fastest (~250 to 600 ms). Gemini (free tier), OpenRouter (free tier) and OpenAI are also built in, with a link to get a key for each. For Ollama or another server, tap **Advanced (custom server or model)**.
- Tap **Test connection** to check your key before saving.

### My own server (Ollama, LM Studio, llama-server) can't be reached
- Use a version after `v3.1.0-dev.2`. Older versions could not reach servers that use `http://`.
- `http://` works for your own phone (`127.0.0.1`, `localhost`) and your home network (such as `192.168.x.x` or a `.local` name). Any other server needs `https://`, so nobody on the way can read your key or text.
- On Android 17, tap **Allow** when Android asks about devices on your network. If you tapped **Don't allow**, turn on **Nearby devices** for the keyboard in Android's app settings.
- The server must listen on your network, not only on itself. For Ollama, start it with `OLLAMA_HOST=0.0.0.0`.

### My AI service shows an error. What does it mean?
| Message | What to do |
|---|---|
| **Couldn't reach Groq** (or your service) | Your text didn't arrive there. Check your internet connection. |
| **Couldn't send this to Groq** | Your text never left for your service. Please send a report from **Help**. |
| **Google's AI is doing this edit** | You have no AI service yet, or it is paused. Turn it on at the top of **AI Rewrite & saved prompts**. |
| **Rejected your API key** | Open **AI service** and paste the key again. Keys are not included in backups, so you need to add them again on a new phone. |
| **Limit reached** | You have used up the free allowance for now. Wait a moment, or add a backup service. |
| **Can't find the model** | Open **AI service -> Advanced** and check the model name and server address. |
| **Has a problem right now (HTTP 5xx)** | The service itself is having trouble. Try again later. |

To keep working when one service fails, open **AI service** and tap **Backup services**.

### Does my AI service affect dictation speed or accuracy?
Not on its own. Rambler turns your speech into text without it. It adds a short wait after you speak only if you turn on **Translate what I say** or **Use custom prompts** under **AI -> Translate & AI actions**.

### What is sent to my AI service?
The text you translate or edit with it, and what to do with it, such as "make it shorter". Never your voice. You can also ask it to find a setting. Then it only gets your search and the names and descriptions of settings.

### Are my API keys stored safely? Are they exported in backups?
Each provider's API key is encrypted at rest using **Android Keystore (`AES-256-GCM`)** and is **never** included when you export a `.json` backup.

### Opening AI Rewrite on an empty text box cuts off "What do you want to write?"
Fixed in **`v3.0.2-dev.1`** (available on `dev` pre-releases and included in the next stable release).

---

## Rambler Voice Dictation: Speed, Languages & Layout

### Holding the space bar doesn't start dictation, or it doesn't stop when I let go
- Check that **Dictating -> Dictation -> Hold space bar to dictate** is on.
- Check **Space bar mode** just below it. **Hold** stops when you let go. **Toggle** keeps listening until you stop it. **Both** keeps listening after a quick press, or stops when you let go of a longer hold.
- `v3.1.0-dev.2` and older could keep listening if the hold was interrupted. Update to a newer version.

### Rambler became slow or stopped detecting Hindi, Bangla, or other non-English languages
If Rambler suddenly feels much slower than stock GboardWu or sticks to English when you speak another language, check these settings in **Rambler Enhancements**:
1. **Names, words and fixes -> Advanced -> Strict name check:** Turn this **OFF**. It adds extra instructions to every dictation, which can slow it down and pull other languages toward English. *(Off by default since `v3.0.2`.)*
2. **Names, words and fixes -> Advanced -> Double-check names:** Make sure this is **OFF**. It is experimental and listens twice, which is slower and uses more data.
3. **Names, words and fixes -> Use saved words:** If you synced hundreds of English contact names, try turning this off to see if they are pulling your dictation toward English.
4. **Writing style by app:** Check whether you have an English instruction for all apps, since strong English instructions can keep Rambler from switching languages cleanly.
5. **Dictation -> Don't change earlier text:** In very long notes or chats, sending the surrounding text takes extra time. Turning this **ON** stops that.
6. **Voice animation -> Listening animation:** On slower phones, choose **Gboard Default** to check whether the animation is causing the lag.

### "Send it" or "search it" does nothing
- Turn on **Send by voice** or **Search by voice** first, and say the phrase at the very end.
- **"Send it" needs a Send key.** It only works in apps where the keyboard shows a Send key instead of `↵` (new line). In WhatsApp, turn on **Settings -> Chats -> Enter is send**.
- **The phrase isn't in your text either?** Rambler sometimes takes it as a command and leaves it out, so there is nothing left to react to. For searching, turn on **Search automatically** and pick your apps. The search then starts as soon as you finish speaking.

### Rambler keeps getting the same word or name wrong
- **Save the right spelling:** open **Names, words and fixes**, tap **+ Add words** and add it. Check that **Use saved words** is on.
- **Or let Rambler learn it:** turn on **Auto-learn from my fixes** on the same page. Then correct the word in the text box within 60 seconds of dictating it. After you make the same fix twice, Rambler does it for you.
- **It learned the wrong thing?** Open **Learned fixes** and delete it. Also check **Saved words** for a wrong spelling.

### I can't use my keyboard while Rambler is listening or loading
- When **Minimize keyboard button** is enabled, Rambler uses the full panel over the keyboard area. Tap the **`⌄⌄` minimize arrow** on the Rambler bar to collapse back to your keys at any time, or **`✕`** to cancel dictation.
- If you prefer Gboard's compact top toolbar that keeps your keys visible automatically, turn **OFF** **Dictating -> Dictation -> Minimize keyboard button**.

### Hindi / Indic dictation comes out in Hinglish (Latin letters) instead of Devanagari
Stock Rambler often romanizes Indic speech when your active keyboard layout uses Latin letters.
- For automatic native-script conversion after dictation, set up an **AI service**, then open **AI -> Translate & AI actions** and turn on **Translate what I say** or add a **custom prompt** such as `Convert this to natural Hindi in Devanagari script`.
- To do it only when you want, use the same instruction as a **saved prompt** in AI Rewrite.

---

## Dictating Without Internet

### How do I dictate offline?
1. Keep the **Rambler Offline Dictation** patch on when you patch (`v4.3.0` or newer).
2. Open **Dictating -> Online or offline** and choose **Automatic** or **On this phone**.
3. Download your language under **Your languages**. If it isn't listed, tap **Add another language**. You need internet for this once.

**Automatic** uses Google Rambler when you're online and your phone when you're not. The mic on your keyboard shows which one is on.

### What doesn't work offline?
- **Rambler's cleanup and writing styles** need Google Rambler. Your phone writes down what you say as it is.
- **Changing text by voice** needs Google Rambler too. Offline, your words are added at the cursor. If you select text first, they replace it.
- **Translation, custom prompts and Quick actions** use your own AI service, so they need internet, even when your phone does the dictation.
- **Shortcuts, replacements, history, pause and live preview** work. Up to 200 of your saved words help with spelling.

### My phone writes nonsense, or in the wrong language
Your phone listens for one language at a time.
- **Only use one language?** Open **Languages you speak** and pick it. Otherwise your phone follows the language of your keyboard.
- **Use several?** Pick up to 4 there. While you dictate, tap the button with the language, such as **EN**, to switch. What you said before stays in the first language.
- **Already done talking?** Tap **Retry in Hindi**, or another of your languages, above the keyboard. The same recording is written down again. It's only kept while the button shows.
- **Want a hint?** Turn on **Suggest the right language**. It tells you when it sounded like another of your languages, and never switches by itself.

### The mic button starts something else
Hold the space bar instead. The mic can open Gboard's own voice typing when Rambler isn't available for your keyboard language. On some Gboard versions the mic always uses Google Rambler. If that's the case for you, the **Online or offline** page says so.

---

## On-Device AI, Privacy & Work Apps

### Why don't Gboard's "Private Inference (AICore / Astrea)" or on-device Gemini Nano work?
Two Android platform restrictions apply to non-root patched Gboard:
1. **Gboard's Private Inference (`AICore` / `Astrea`)** is Google's *Private AI Compute* cloud enclave (not local Gemini Nano) and requires eligible Pixel hardware/accounts plus Google's official release signature.
2. **On-device Gemini Nano via AICore:** Even on non-Pixel phones where AICore and Gemini Nano are installed and active, Android AICore enforces a foreground-Activity-only policy for third-party / re-signed apps and rejects inference calls from an active keyboard (`InputMethodService`) with `statusCode = 30 (BACKGROUND_USE_BLOCKED)`.

If you want **100% offline, on-device AI Rewrite** without root, you can run a local OpenAI-compatible server on your phone (such as Termux + `llama-server` or a local Ollama-compatible app) and enter `http://127.0.0.1:<port>/v1` under **AI service -> Advanced (custom server or model)**. No API key is needed.

### Microsoft Teams / Intune work apps block patched Gboard
When Microsoft Teams or other work apps are managed by an organization's Microsoft Intune policy, the app checks the active keyboard's package name and official signing certificate directly through Android. A patched or re-signed Gboard cannot spoof that check.
- **Workaround:** Keep stock Gboard (or another IT-approved keyboard like Samsung Keyboard or SwiftKey) installed alongside patched Gboard and switch to it with the globe/keyboard switcher icon when typing in managed work apps.

---

## Waveforms & Dictation Sounds

### Custom Hex waveforms don't appear
- Requires **Android 13+** and the **Waveform Animation** patch selected when patching in Morphe Manager.
- Under **Dictating -> Voice animation**, make sure **Listening animation** is not set to **Gboard Default**.

### Dictation sounds aren't playing
- Sounds are off by default. Turn them on under **Dictating -> Dictation -> Sounds**. They need the **Productivity Tools** patch.
- Sounds automatically stay muted when your phone is in **Silent** or **Vibrate** mode, or when **Headphones only** is enabled and no headphones are connected.

---

## Moving to a new phone

Open **Your data -> Backup & restore**, save your settings to a file, and restore that file on the new phone. Your dictation stats are included since `v4.3.0`. API keys and dictation history are not, so add your keys again under **AI service**. Offline languages need to be downloaded again too.

---

## Old and new setting names

| Older versions | Now |
|---|---|
| Rambler Settings, Dictation & reliability | **Dictation** |
| Waveform & Sounds, Waveform animation (Hex) | **Voice animation**. Sounds moved to **Dictation** |
| Custom Instructions, Instructions & app rules | **Writing style by app** |
| Voice actions, snippets & replace, Voice actions and replacements | **Voice commands and shortcuts**. Replacements and learned fixes moved to **Names, words and fixes** |
| Dictionary & Contacts, Voice dictionary & contacts | **Names, words and fixes** |
| Use dictionary words | **Use saved words** |
| Stored words | **Saved words** |
| Strict name & word guard | **Strict name check**, under Advanced |
| Dual-stream phonetic arbitration | **Double-check names**, under Advanced |
| Append-only dictation, Add new words only, never rewrite | **Don't change earlier text** |
| AI Rewrite enhancements | **AI Rewrite & saved prompts** |
| Custom LLM API (BYOK) | **AI service** |
| AI post-processing | **Translate & AI actions** |
| Dictation stats & history | **Stats and history** |
| Data & backup | **Backup & restore**. Language and accent color are under **App settings** |
