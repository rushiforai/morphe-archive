## [2026.12.2](https://github.com/hexain99/morphe-patches/compare/v2026.12.1...v2026.12.2) (2026-12-21)

### ✨ New Features

* **Crack:** Add semantic search to Hyperthymesia's recall, used alone once the encoder model is ready and for rerolls, including those on a cloud model
* **Crack:** Show a short summary of what was learned on each Hyperthymesia learning run in 기억 변경 기록
* **Crack:** Show Hyperthymesia's learning progress in an Android notification titled 기억 배우는 중
* **Crack:** Let Hyperthymesia's composer work while editing the newest message
* **Crack:** Give Hyperthymesia's reminders to an autoPlay that answers the player's last message
* **Crack:** Keep Hyperthymesia's semantic indexing running in the background with a progress notification titled 의미 검색 준비 중 that opens the chat when tapped
* **Crack:** Add a 멈추기 button to stop a running 지금 배우기 session in Hyperthymesia
* **Crack:** Show a progress bar and a 멈추기 button on the learning page during Hyperthymesia's automatic learning
* **Crack:** Let users choose footer fill's decision model among those the judging connection offers
* **Crack:** Add export and import of AI connections in password-encrypted files

### 🔧 Improvements

* **Crack:** Rename Hyperthymesia's 뜻으로 찾기 labels to 의미 검색, including the model and connection setting and the composer pill
* Shrink the patches file by a third, from 7.2 MB to 4.9 MB
* **Crack:** Shrink the patches file by 2.1% by packing plugin bytecode into one XZ archive
* **Crack:** Show each background task that reports progress in its own notification instead of only the oldest one
* **Crack:** Move each AI connection's features onto their own screen, with one row per connection that counts and names the features using it
* **Crack:** Move footer fill's settings screen into Crack's settings under AI 연결 설정 and keep only the chat's switch, with an icon, in each story chat's settings
* **Crack:** Group the lore injector's and Hyperthymesia's chat settings rows together under 장기 기억
* **Crack:** Drop upgrade support for Hyperthymesia databases from before the vector_cache move and for checkpoints saved before times and causes were kept
* **Crack:** Add icons to the Hyperthymesia and lore injector chat settings rows so they line up with their neighbors
* **Crack:** Keep on-device embedding vectors when switching encoders so switching back reuses the existing index
* **Crack:** Open Hyperthymesia's memory page only after its entries have loaded, with a spinner on the row while loading
* **Crack:** List Gemini Helium under Gemini 4

### 🐛 Bug Fixes

* **Crack:** Fix Hyperthymesia reminders and recall pills missing on messages sent with a shortcut
* **Crack:** Fix chats keeping outdated messages, memory, or views when a message, reply, or rule changed while a part of the chat was being read
* **Crack:** Fix Hyperthymesia rerolls attaching reminders after the permission was withdrawn, reminders for rerolls were turned off, or the chat's memory plugin was switched
* **Crack:** Link a fork's Hyperthymesia memory when it is first entered, whether learning is on or off
* **Crack:** Make Crack's settings list scroll so rows added by plugins no longer run past the bottom of the screen
* **Crack:** Balance the top padding of Hyperthymesia's memory search results so the first and last rows have matching edges
* **Crack:** Keep Hyperthymesia's settings rows steady when returning from a sub-screen instead of redrawing them empty and shifting the rows below
* **Crack:** Keep manual 지금 배우기 running after leaving the app by holding the background service before reading chat history

### 🚀 Updated App Support

* **Crack:** Update the last-known-good bundle for Crack 2.2.12 to 01a29775

## [2026.12.1](https://github.com/hexain99/morphe-patches/compare/v2026.12.0...v2026.12.1) (2026-12-21)

### ✨ New Features

* **Crack:** Add text and URL conversion to the Lore injector patch, turning pasted text or a web page into a new lore pack
* **Crack:** Add a button to reset one chat's Hyperthymesia memories under 기억 관리
* **Crack:** Add battery optimization guidance to settings, with a way to request the exemption
* **Crack:** Add 판단 연결 setting to the lore injector's refiner so the user chooses which decision connection judges changes
* **Crack:** Add 추론 설정 방식 to the custom models screen to choose levels, a token budget, or no reasoning
* **Crack:** List the features that use each connection in AI 연결 설정, warn before a removal about the features that will ask nobody, and show this run's usage by connection and model
* **Crack:** Add collapsible AI code blocks that keep the latest reply open by default, with always-collapsed and always-open modes saved in plugin settings
* **Crack:** Add per-chat AI 답변으로도 기억 찾기 switch so Hyperthymesia also recalls by the story's last reply
* **Crack:** Show a progress bar and turn count on the Hyperthymesia learning page while 지금 배우기 runs

### 🔧 Improvements

* **Crack:** Enable the Hyperthymesia patch by default, with each chat still opting in from its own settings
* **Crack:** Download Hyperthymesia encoder packs from assets.hyperthymesia.cc by default so builds that do not set the option offer model downloads
* **Crack:** Shorten patch and option descriptions to concise single lines so they fit cleanly in patch lists
* **Crack:** Stop relative time words such as 오늘 and 내일 from matching Hyperthymesia memories
* **Crack:** Double the Hyperthymesia reminder budget to 700 code points per message
* **Crack:** Stop everyday Korean words from matching Hyperthymesia memories
* **Crack:** Stop the lore injector from calling another connection in place of a removed or mismatched one, and show the reason in API 및 모델
* **Crack:** Stop Footer fill from writing or judging with another connection in place of a removed one, and show that the chosen connection was removed
* **Crack:** Stop User note AI from asking another connection in place of a removed one, and show that the chosen connection was removed while keeping it chosen
* **Crack:** Stop Hyperthymesia from using a stand-in for a removed connection, so learning, checks and cloud packs send nothing until the player chooses again
* **Crack:** Draw Footer fill's connection and model settings with the AI plugin's shared picker, with a link to AI 연결 설정 when a connection is removed or lacks its key
* **Crack:** Draw User note AI's connection and model settings with the AI plugin's shared picker, with a link to AI 연결 설정 when a connection is removed or lacks its key
* **Crack:** Draw Hyperthymesia's learning, check and cloud pack connection settings with the AI plugin's shared picker, keeping the model when the new connection has it
* **Crack:** Draw the lore injector's API 및 모델 and AI 응답 교정 settings with the AI plugin's shared picker, and offer 로어 추출/변환 모델과 같음 for features that inherit it
* **Crack:** Offer each model's own reasoning values in the lore injector and User note AI settings, and recheck the models when another connection of the same provider is chosen
* **Crack:** Show what an AI failure's HTTP status means, such as 결제 또는 크레딧 필요 (HTTP 402), instead of the provider's own message
* **Crack:** Log an embedding's cost only from the tokens the provider reports, and name calls with unknown cost 비용 미상 on the cost screen
* **Crack:** Move the battery optimization screen into the AI connection settings and ask about lifting battery optimization when the first connection is added
* **Crack:** Keep Hyperthymesia learning a chat's batches while full batches of settled turns still wait

### 🐛 Bug Fixes

* **Crack:** Correct the Chat turn numbers description to say they appear at the bottom of story replies
* **Crack:** Stop the lore injector's refiner from sending judgments to the first OpenRouter credential when the API connection has no Decisions API, and explain on the refiner screen why no decision model is asked
* **Crack:** List a Hyperthymesia cloud pack under 데이터 전송 대상 only when its encoder would actually send
* **Crack:** End a Gemini call at once when its key is rejected instead of sending it again
* **Crack:** Put the 플러그인 관리 settings row after the AI rows so it no longer comes out above AI 연결 설정
* **Crack:** Make Hyperthymesia wait for a 5 second pause before learning from message edits and deletions so repeated edits no longer send the same turns again

## [2026.12.0](https://github.com/hexain99/morphe-patches/compare/v1.2.3...v2026.12.0) (2026-12-20)

### ✨ New Features

* **Crack:** Add Inject JavaScript patch that runs a bundle of your own from a file or URL before Crack's own bundle, off by default and failing without a bundle file or URL
* **Crack:** Skip the PairIP license check in every build so re-signed, sideloaded Crack launches instead of closing at start
* **Crack:** Add Extract native libraries patch for x86_64 emulators that translate arm64, off by default
* **Crack:** Block analytics, crash reports and install attribution in every build
* **Crack:** Add Redirect Cracker shop to web patch that opens the web shop instead of the Cracker shop screen and purchase sheet
* **Crack:** Add Number chat turns patch that shows the turn number (N턴) at the bottom of each reply in story chats
* **Crack:** Add Show developer tools patch that adds the 개발자 도구 row to Settings, off by default
* **Crack:** Add Spoof package name patch so a build installed under another package name, such as a cloned app, reports com.wrtn.character
* **Crack:** Add No seasonal app icons patch that keeps the usual launcher icon instead of the Halloween or Christmas ones
* **Crack:** Add My works tab instead of Kuji patch that puts a 내 작품 tab in place of the 쿠지 tab in the bottom bar
* **Crack:** Add Disable hot updates patch that stops hot-updater downloads and launches a fixed last-known-good bundle
* **Crack:** Add Pin last-known-good bundle patch that makes Crack run the pinned bundle by downloading it by URL and checking its SHA-256
* **Crack:** Add Hide adult recents patch with a switch under 채팅방 설정 → 전체 설정 that hides an open adult story chat in the Recents screen while screenshots keep working
* **Crack:** Add Lore injector patch that adds lore matching the conversation to sent messages and extracts new lore from chats with your own AI connection
* **Crack:** Add response refiner (응답 교정) to the Lore injector that corrects contradictions and cut-off sentences in a finished reply, optionally asking a decision model first
* **Crack:** Add whole-chat lore extraction, AI merging of duplicate entries with undo, restore points, and JSON import and export of lore packs to the Lore injector
* **Crack:** Add entry history, contradiction and cost logs, in-chat progress badges, and backup merge choices to the Lore injector
* **Crack:** Add 삽입 흔적 전체 정리 to the Lore injector to strip injected lore blocks from every message in a chat at once
* **Crack:** Lock the chat input while the Lore injector holds a sent message for its lore
* **Crack:** Add option to run Lore injector automatic extraction only in chats with a lore pack
* **Crack:** Add User note AI patch that compresses and reviews a note with your own AI connection in a folding section under the note text
* **Crack:** Add Extract chat text patch that saves a story chat's turns or messages as txt files to the Download folder from the chat's settings
* **Crack:** Add AI connection settings (AI 연결 설정) in Crack's settings for Gemini, DeepSeek, OpenAI-compatible servers and Firebase AI Logic, shared by the Lore injector and User note AI
* **Crack:** Add ChatGPT (Codex) sign-in with a device code as an AI connection
* **Crack:** Add Google Antigravity sign-in as an AI connection, offering the models the account can call and showing its remaining quota
* **Crack:** Add Anthropic API connection with Claude models to the AI connections
* **Crack:** Add OpenRouter AI connection with OAuth sign-in for an API key and custom models
* **Crack:** Add Install plugins from URLs patch with a 플러그인 관리 screen in settings that installs a plugin from its manifest URL and updates it at every launch
* **Crack:** Add Palace 정보 page under 버전 정보 in settings showing the plugins in the build and the open-source licenses
* **Crack:** Add Hyperthymesia patch, off by default, a per-chat memory for story chats with rules recalled as reminders by @ search and chips above the chat input and optionally sent with messages
* **Crack:** Add learning from completed turns to Hyperthymesia, automatically or with 지금 배우기, using your own AI connection
* **Crack:** Add search by meaning (뜻으로 찾기) to Hyperthymesia with on-device encoder models or cloud embedding models
* **Crack:** Add Hyperthymesia pages to browse, search, edit and delete remembered entries and see a changelog of memory changes
* **Crack:** Add export and import of Hyperthymesia memories as one gzipped file with optional password encryption
* **Crack:** Add optional continuity check to Hyperthymesia that flags a reply contradicting memory with a pill under the reply
* **Crack:** Add Fill cut-off footers patch that completes a reply's fixed-format footer when it was cut off by the length limit, turned on per chat from its settings and off by default
* **Crack:** Keep plugin tasks such as model calls and lore extraction running while the app is in the background, with progress in a notification

### 🚀 Updated App Support

* **Crack:** Add support for Crack 2.2.12

## [1.2.3](https://github.com/hexain99/morphe-patches/compare/v1.2.2...v1.2.3) (2026-12-13)

### 🚀 Updated App Support

* **NewX:** Support 12.50.0-prod.01 ([0e4781d](https://github.com/hexain99/morphe-patches/commit/0e4781d93fb489c52ae4e696805e07e34cf43256))

## [1.2.2](https://github.com/hexain99/morphe-patches/compare/v1.2.1...v1.2.2) (2026-11-19)

### 🐛 Bug Fixes

* **NewX:** Move account order setting to Piko Settings ([e97dd12](https://github.com/hexain99/morphe-patches/commit/e97dd12435fdbd9c1adcaa9ced9b3f2ccdca5e6a))

## [1.2.1](https://github.com/hexain99/morphe-patches/compare/v1.2.0...v1.2.1) (2026-11-19)

### 🐛 Bug Fixes

* **NewX:** Load accounts when the composer account switcher opens ([d051f0d](https://github.com/hexain99/morphe-patches/commit/d051f0d04aabd78d6c5b89c3af2146d12b472ce5))

## [1.2.0](https://github.com/hexain99/morphe-patches/compare/v1.1.0...v1.2.0) (2026-11-19)

### ✨ New Features

* **NewX:** Add Custom account order patch ([dc4e784](https://github.com/hexain99/morphe-patches/commit/dc4e7846732426ce1d86755cefc65bcc5c94fee2))

## [1.1.0](https://github.com/hexain99/morphe-patches/compare/v1.0.0...v1.1.0) (2026-11-18)

### ✨ New Features

* Target NewX alongside Piko pre-release patches ([47b2456](https://github.com/hexain99/morphe-patches/commit/47b2456b516482930859d47ee1019c0a25563938))

## 1.0.0 (2026-11-18)

### ✨ New Features

* Set up Twitter/X patches designed to work alongside Piko ([97c2a71](https://github.com/hexain99/morphe-patches/commit/97c2a718a5ee6e37b0bb803c9d0e12606c80f3a5))
