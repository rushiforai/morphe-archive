## [2026.12.12](https://github.com/hexain99/morphe-patches/compare/v2026.12.11...v2026.12.12) (2026-12-31)

### ⚠ BREAKING CHANGES

* **Crack - Hyperthymesia:** Change Hyperthymesia to one switch per chat, `이 채팅에서 사용`, which is off until you turn it on or enable `모든 채팅에서 사용`

### ✨ New Features

* **Crack - Hyperthymesia:** Add an advanced `AI로 검색문 만들기` switch that has a model write semantic search queries from your draft and recent messages, with its own connection, model and reasoning to pick

### 🔧 Improvements

* **Crack - Lore injector:** Review a corrected reply change by change, with each original struck through and a checkbox to refuse it, plus a tab showing the whole reply
* **Crack - Hyperthymesia:** Move settings shared by all chats to one page, with less-used ones under `고급 설정`, and give the decision model its own connection
* **Crack - Hyperthymesia:** Download a semantic search model that is not on the phone when you choose it, then switch to it
* **Crack - Hyperthymesia:** Add a search button to the title bar of the memory page, replacing the always-visible search box
* **Crack - Pin last-known-good bundle:** Update the pinned Crack 2.2.13 bundle to the latest one, which plays situation videos in story chats

### 🐛 Bug Fixes

* **Crack - Hyperthymesia:** Fix speaking-style lines appearing for characters who are not in the scene, by finding characters only by name or cue outside code blocks
* **Crack - External image gallery:** Fix images leaving gaps in the gallery after an external image that is missing from its host

## [2026.12.11](https://github.com/hexain99/morphe-patches/compare/v2026.12.10...v2026.12.11) (2026-12-30)

### ✨ New Features

* **Crack - Quality of life:** Add a `쿠지 요청 버튼 숨기기` switch that hides the Kuji request button and its bubble on story pages
* **Crack - Hyperthymesia:** Remember how characters address each other, including 반말 or 존댓말, and send it with messages only when recall finds both characters in your draft or the AI's last two replies
* **Crack - Quality of life:** Add a `기본 대화 세트 숨기기` switch, on by default, that hides Crack's built-in chat sets, and rename the hide-all switch `모든 대화 세트 숨기기`

### 🔧 Improvements

* **Crack - Hyperthymesia:** Group automatic memories into one count in the composer and above sent messages, and open them in a sheet that also lists memories left out for lack of space
* **Crack - Quality of life:** Open the query parameter editor on a long press for any chat image with two or more parameters, and rename its switch to `이미지 쿼리 파라미터 편집`
* **Crack - Hyperthymesia:** Keep times in learned memories correct by dating them from the story's own dates or a named event, so "내일" no longer drifts
* **Crack - Hyperthymesia:** Tell the story's AI that a "내일" or "어제" in an older memory does not count from today
* **Crack - Hyperthymesia:** Show the memory review the newest message each memory is from, so newer facts win over older conflicting ones
* **Crack - Hyperthymesia:** Attach memories to your message when the last reply is missing or cannot hold them, with `AI의 직전 답변에 붙이기` on
* **Crack - Hyperthymesia:** Check replies against every memory recall finds, with no limit of three, including memories found by your message or earlier replies
* **Crack - Pin last-known-good bundle:** Update the pinned bundle for Crack 2.2.13 to the latest forced update

### 🐛 Bug Fixes

* **Crack - Hyperthymesia:** Fix memories counting as older than newer ones after earlier messages are deleted from a chat
* **Crack - Quality of life:** Fix the empty event flow sheet showing over the chat input after unfolding a foldable phone

## [2026.12.10](https://github.com/hexain99/morphe-patches/compare/v2026.12.9...v2026.12.10) (2026-12-29)

### ✨ New Features

* **Crack - Quality of life:** Add a `대화 세트 숨기기` switch that hides chat sets from the mode picker and chat settings
* **Crack - Hyperthymesia:** Add a `판단 모델로 필요한 기억부터 붙이기` switch, on at first, that puts the memories the scene needs first, among recalled and always-on ones, and replaces the linked-memory check

### 🔧 Improvements

* **Crack - Quality of life:** Remove the `예전 스토리 페이지로 보기` switch, since Crack no longer has the older story page
* **Crack - Hyperthymesia:** Recall every memory above the semantic search cutoff, limited only by character budgets that double with `AI의 직전 답변에 붙이기`
* **Crack - Hyperthymesia:** Loosen the default semantic search cutoffs of the on-device models so fewer relevant memories are missed
* **Crack - Hyperthymesia:** Recall memories by the AI's two newest replies, and turn on `AI 답변으로도 기억 찾기` by default
* **Crack - Hyperthymesia:** Remove the size limit on the always-on memory list, so learning keeps every fact the story needs
* **Crack - C4 · Crack Chat arChiving Cabinet:** Shrink the plugin by about 40% by finding chat pictures with Crack's own Markdown reader, which loads faster at app start
* **Crack - Quality of life:** Keep the story page tab swipe following your finger while the next tab loads

### 🐛 Bug Fixes

* **Crack - Quality of life:** Fix the unsafety badge missing from story page thumbnails
* **Crack - Hyperthymesia:** Recall memories that messages not yet learned from mention, instead of holding them back
* **Crack - Hyperthymesia:** Keep the memory graph still, without floating cards, and stop new memories from moving unchanged cards
* **Crack - Hyperthymesia:** Fix the chat pausing when the learning model repeats a refused answer, by telling it why the answer was refused on the retry
* **Crack - Quality of life:** Fix long-pressing SVG images to edit their values being missed on some servers, without sending requests to the image's server

### 🚀 Updated App Support

* **Crack - Pin last-known-good bundle:** Update the pinned bundle for Crack 2.2.13 to `01a2c0f9`

## [2026.12.9](https://github.com/hexain99/morphe-patches/compare/v2026.12.8...v2026.12.9) (2026-12-28)

### ✨ New Features

* **Crack - Hyperthymesia:** Add a `기존 기억 다시 살펴보기` button on the learning page that reviews and updates all the memories of a chat
* **Crack - Image cache size:** Add a `저장된 이미지 지우기` button on the `이미지 캐시` screen that deletes every stored image
* **Crack - Hyperthymesia:** Add a `기억을 떠올리는 기준` setting that makes semantic search recall memories more strictly or loosely
* **Crack - Spending statistics:** Show when your remaining crackers expire
* **Crack:** Add `C4 · Crack Chat arChiving Cabinet` patch that saves a chat with its pictures, memory, and user note as an HTML file
* **Crack:** Add `RE-Member` patch that reminds the AI of the long-term memories that fit your message, and can rewrite Crack's chat summaries with your AI connection
* **Crack:** Add `Wiki index` patch that gives the AI the parts of a story's wiki that fit your message, in the story chats where you turn it on
* **Crack - Quality of life:** Add an `입력창 주변 잘못 눌림 막기` setting that stops taps around the input of a story chat from sending a suggested reply
* **Crack - Hyperthymesia:** Add an `AI의 직전 답변에 붙이기` setting that attaches memories to the AI's last reply, so they no longer use up your message's 2,000 characters

### 🔧 Improvements

* **Crack - User note AI:** Show a message when the settings could not be saved
* **Crack - Spending statistics:** Speed up loading a year's usage history for the first time
* **Crack:** Avoid extra charges from repeated requests when a model refuses or filters one
* **Crack:** Group the long-term memory patches together in the patch list and in Crack's settings
* **Crack - Quality of life:** Update the model status in the chat mode pickers when you send a message too
* **Crack - Hyperthymesia:** Remove the `다시 생성에도 기억 붙이기` setting, so rerolls always get memories while `메시지에 기억 붙여 보내기` is on

### 🐛 Bug Fixes

* **Crack - Spending statistics:** Fix a wrong start time being used for some replies
* **Crack:** Stop asking you to sign in to ChatGPT or Google again when their sign-in server cannot be reached
* **Crack:** Retry OpenRouter requests that fail with a temporary error
* **Crack:** Use the new connection's default model after you remove a connection and choose another
* **Crack:** Fix several problems with AI sign-in, Azure addresses, thinking settings, and the quota display
* **Crack:** Fix text that plugins add to a message staying in it after a stop, reroll, or edit
* **Crack:** Fix number settings when you type a value above the limit or leave the box empty
* **Crack:** Fix background notifications staying after a crash
* **Crack - External image gallery:** Fix images staying blurred with `스포일러 방지` on when their address has parentheses or an apostrophe
* **Crack - External image gallery:** Keep the finished draft when `다시 만들기` is stopped or fails
* **Crack - External image gallery:** Fix false warnings in drafts, problems with adding and removing variables, and the image viewer reloading while you drag its strip
* **Crack - Hyperthymesia:** Fix Crack's own memory of a chat always being read as empty
* **Crack - Chat mode prompts:** Fix saved prompts being lost when they could not be read at start
* **Crack - Install plugins from URLs:** Fix plugins staying on an old build after a Crack update
* **Crack - Install plugins from URLs:** Fix the plugin list after a failed save, and show shorter error messages
* **Crack - Show reply details:** Stop counting deleted replies in turn numbers
* **Crack - Lore injector:** Use DeepSeek's default model when you switch to DeepSeek
* **Crack - Lore injector:** Keep the refiner's own prompt empty when you clear it
* **Crack - Lore injector:** Fix the wrong screen closing after a cloud merge or a version restore
* **Crack - Lore injector:** Fix failed saves not being retried, the wrong model being used with OpenAI-compatible servers, and several status texts
* **Crack - Hyperthymesia:** Fix memories not being recalled for names that start like an everyday word, such as 우리엘 or 이미지
* **Crack - Hyperthymesia:** Fix a name being replaced twice when you choose a memory's first holder again
* **Crack - Hyperthymesia:** Fix `다시 시도` not downloading a search model again after a failed download
* **Crack - Hyperthymesia:** Stop preparing a chat's memories for search as soon as you turn Hyperthymesia off in it
* **Crack - Hyperthymesia:** Update memories after you delete a message even while learning is paused
* **Crack - Hyperthymesia:** Fix learning stopping after a failed reply or when memories change while it runs
* **Crack - Hyperthymesia:** Fix memory recall and reply checks after a reroll or an edit
* **Crack - Hyperthymesia:** Fix several problems with recall, semantic search, change history, learning settings, and wiki import
* **Crack - Collapsible code blocks:** Keep the last reply's code blocks open after you send a message
* **Crack - Spending statistics:** Fix the statistics page going empty after you open it with a quick double tap
* **Crack - Quality of life:** Keep the feed when some posts fail to load, and show likes you gave elsewhere
* **Crack - Hyperthymesia:** Show memory chips in forked chats too
* **Crack - Fill cut-off footers:** Fix the rest of a footer being added twice after `이어서 생성`
* **Crack - Quality of life:** Fix comments being posted several times on a slow connection
* **Crack:** Fix text that plugins add to a message flashing in the chat

## [2026.12.8](https://github.com/hexain99/morphe-patches/compare/v2026.12.7...v2026.12.8) (2026-12-26)

### ✨ New Features

* **Crack - Spending statistics:** Add a `평균 · 중앙값` row that shows what a turn cost on average and at the median in the chosen period, leaving out 페이블챗 turns
* **Crack - Quality of life:** Add a `밀어서 탭 넘기기` setting that opens the next tab when you swipe sideways over a redesigned story or character page, on by default
* **Crack - Hyperthymesia:** Rewrite a character's memory when the story changes them, keeping its links and search words, and restore the former text when the message that changed them is deleted
* **Crack - Hyperthymesia:** Send characters who changed and promises still open with every message, and add `늘 붙이기` and `목록에서 빼기` to put a learned memory on this list or take it off

### 🔧 Improvements

* **Crack - Hyperthymesia:** Take a relationship's new sentence when its feeling stays the same, so recall no longer sends an outdated description

### 🐛 Bug Fixes

* **Crack - Hyperthymesia:** Keep memory chips on screen while recall runs for a newer draft, so they no longer blink on each pause in typing or when the chat's memories change
* **Crack:** Fix timers and fetch stopping while the screen is off or the app is in the background on phones that send no frames, so a model's answer reaches its caller at once
* **Crack - Hyperthymesia:** Encode every memory a chat learned, even when its screen was not open, and encode any memory still missing a vector when you return to the chat or the app
* **Crack - Hyperthymesia:** Fix semantic search staying at "working" after a run that found nothing to encode, which left later memories unencoded
* **Crack - Lore injector:** Fix the end of a lore extraction reading the wrong variable
* **Crack - Show reply details:** Show turn numbers in chats of more than 20,000 messages
* **Crack:** Show the slider on the thinking level pickers after a fresh start instead of a dropdown

## [2026.12.7](https://github.com/hexain99/morphe-patches/compare/v2026.12.6...v2026.12.7) (2026-12-25)

### ✨ New Features

* **Crack:** Add 파일로 내보내기 to open agent runs in the AI settings, which saves the run's transcript as an unencrypted JSON file in the Download folder
* **Crack:** Add 이 시점으로 초기화 to 기억 변경 기록 in Hyperthymesia, which moves a chat's memories back to an earlier change so learning can run again from there
* **Crack:** Sell crackers through the web shop's Toss Pay checkout inside the app with the Quality of life patch, including the Christmas santa pack, with no setting to turn it off
* **Crack:** Add 지금 상태 to Hyperthymesia's memory page, which shows the possessions, places, relationships, and open promises that still hold in a chat, and keep an open memory page up to date after a rewind
* **Crack:** Send App Check tokens with Firebase AI Logic requests, using a debug token issued in the connection's settings
* **Crack:** Add 기억에 대해 묻기 under 기억 관리 in Hyperthymesia, a read-only conversation with a model about a chat's memories, and let the memory page open kept or dropped promises

### 🔧 Improvements

* **Crack:** Number the lines of Hyperthymesia learning requests so a miscopied ID no longer gets the whole answer refused, and name the first wrong line when an answer is refused

### 🐛 Bug Fixes

* **Crack:** Measure messages with blocks in UTF-16 units, so a message with many emoji can no longer be sent with blocks that an edit cannot take out
* **Crack:** Take the blocks out of messages when a reply is stopped, fails, or finishes while the player is away, and count a turn once instead of every piece of a reply
* **Crack:** Make a reroll, autoPlay, or continuation wait until the server has answered a held message, so Crack no longer refuses the message
* **Crack:** Take out of a branch made in the app the blocks it copied, such as lore that should leave after some turns
* **Crack:** Fix the spending breakdown showing as failed after changing the period while it was still reading the chat list

## [2026.12.6](https://github.com/hexain99/morphe-patches/compare/v2026.12.5...v2026.12.6) (2026-12-24)

### ✨ New Features

* **Crack:** Show each chat mode's model status from IGX Radiosonde in both mode pickers, with a switch under 편의 기능 in the Quality of life patch
* **Crack:** Add a dialog that edits the parameters of a chat's SVG images on a long press, with a switch under 편의 기능 in the Quality of life patch
* **Crack:** Add Chat mode prompts patch, which sends a prompt you write for each chat mode under 대화 모드별 프롬프트 in the app's settings before or after your message in chats on that mode
* **Crack:** Add a 덧붙일 지시 box to AI로 템플릿 만들기 in the External image gallery, whose text goes with every draft of every story
* **Crack:** Add a 세 번째 탭 dropdown under 편의 기능 in the Quality of life patch to choose 쿠지, 내 작품, or a new 피드 tab that merges the posts of every creator you follow
* **Crack:** Add Disable native memory patch, which adds a switch to a story chat's 요약 메모리 screen that turns Crack's own summary memory off
* **Crack:** Add 기억 그래프 under 기억 관리 in Hyperthymesia, which draws a card for every person and thing of a chat and lists the memories linked to each
* **Crack:** Show Hyperthymesia's memory changes such as edits, deletions, restores, and rewinds under the message they followed in a story chat

### 🔧 Improvements

* **Crack:** Speed up Hyperthymesia's memory changelog with a loading spinner, rows that stay while more load, and a retry that reloads the failed page
* **Crack:** Fill the icon of the 내 작품 tab like the other tabs' icons
* **Crack:** Tell in User note AI when a result or review was cut off by the model's length limit, since replacing the note may lose its end
* **Crack:** Refuse wrtn.ai addresses in External image gallery templates, and tell the drafting model to leave them out

### 🐛 Bug Fixes

* **Crack:** Fix Hyperthymesia not reading the memories of a story chat opened from Recents or a link, which kept them out of semantic search
* **Crack:** Fix Hyperthymesia never encoding a chat for semantic search when a request for the chat you left failed after you opened another
* **Crack:** Fix Hyperthymesia not encoding a story chat first when you go back to it from another chat's screen
* **Crack:** Fix the app freezing when a fifth message of a chat goes out unanswered
* **Crack:** Fix Hyperthymesia storing only the first of several different memories that quote the same excerpt
* **Crack:** Fix Hyperthymesia pausing learning in a chat when an answer reused the name of a memory it already held
* **Crack:** Fix AI calls asking you to sign in again when another call had already renewed the sign-in
* **Crack:** Fix AI calls taking an answer that a model refused, a filter stopped, or a ChatGPT or Antigravity stream broke off as a finished answer
* **Crack:** Fix Hide adult story chats in Recents showing the app for an adult chat's image viewer, image library, collected endings, and custom ending card screen
* **Crack:** Fix saving the 기억 수정 page in Hyperthymesia writing over a memory that changed while the page was open, and refuse the save or delete with a notice instead
* **Crack:** Fix an OpenAI-compatible connection with no URL sending its API key to api.openai.com for decisions
* **Crack:** Fix embeddings and decisions for some OpenAI-compatible URLs going to the wrong address
* **Crack:** Fix AI connections and custom models being replaced and losing their API keys when the stored ones could not be read at launch
* **Crack:** Fix Fill cut-off footers replacing every stored chat, model, and threshold with one switch when its settings could not be read at launch
* **Crack:** Fix Show reply details showing labels in every chat and replacing its stored chat list when its settings could not be read at launch
* **Crack:** Fix External image gallery storing the other settings at their defaults when one setting changed before the stored ones were read
* **Crack:** Fix an early switch of Hide adult story chats in Recents being undone by the stored setting until the next launch
* **Crack:** Fix the lore injector dropping updates to a pack's entries when you rename the pack during an extraction
* **Crack:** Fix User note AI replacing a blank OpenRouter review model with Gemini Helium
* **Crack:** Fix the 작품, 시리즈, and 피드 tabs of a creator's page ignoring taps after scrolling, with a switch 스크롤한 뒤에도 탭 눌리게 하기 in the Quality of life patch
* **Crack:** Fix plugin buttons, header buttons, and badges drawing empty with Crack's redesigned interface

### 🚀 Updated App Support

* **Crack:** Pin Crack 2.2.13's latest update, bundle 01a2a6e4, in Pin last-known-good bundle

## [2026.12.5](https://github.com/hexain99/morphe-patches/compare/v2026.12.4...v2026.12.5) (2026-12-23)

### ✨ New Features

* **Crack:** Add 자동 출석체크 switch under 편의 기능 that claims the daily attendance crackers once per Korean day, off by default

### 🔧 Improvements

* **Crack:** Compress the lore injector's saved entry and pack history to take up less storage
* **Crack:** Sign in to Antigravity by pasting the authorization code that Google's page shows, instead of copying a localhost address from an error page

### 🐛 Bug Fixes

* **Crack:** Read story event scenes in Hyperthymesia, the lore injector and the gallery, so scenes are learned, matched and no longer counted as unseen images

## [2026.12.4](https://github.com/hexain99/morphe-patches/compare/v2026.12.3...v2026.12.4) (2026-12-23)

### ⚠ BREAKING CHANGES

* **NewX:** Remove the Example patch, which only logged a message when the app started
* **Crack:** Move the Image cache size choice from the patch option diskCacheMb to an 이미지 캐시 row in the app's settings, offering 512 MB to 32 GB and defaulting to 2 GB instead of 4 GB

### ✨ New Features

* **Crack:** Add an 예전 스토리 페이지로 보기 switch under 편의 기능 in Quality of life that opens story and character pages in the layout from before the redesign, off by default
* **Crack:** Add an 외부 이미지 item to the "…" menu of a story's page that opens the story's gallery, or the template editor while the story has no setup
* **Crack:** Add 채팅별 기억 관리 under 기기 공통 관리 in Hyperthymesia, listing every chat with memories and letting you delete the memories of chats Crack can no longer find
* **Crack:** Add a 좋아요 알림 대신 신작 알림 switch under 편의 기능 in Quality of life that shows a 신작 tab in place of 좋아요 in notifications, off by default
* **Crack:** Add a 프롬프트 row to the settings every chat shares in Hyperthymesia, where you can replace or add to the learning, link check, continuity check and 기억 안내 문구 prompts and restore each default
* **Crack:** Block the forced Google Play update screen in Disable hot updates, while the dialog that only recommends an update still shows

### 🔧 Improvements

* **Crack:** Leave out external images whose host answers 404 from covers, lists, the viewer and counts until the app starts again
* **Crack:** Make Gemini Helium the default model for Gemini, Firebase AI Logic and OpenRouter calls that name no model
* **Crack:** Take one URL template per line for a story's external images, with long parameter cards folded to their name, role and start of values
* **Crack:** Let the external images AI draft probe image hosts named by the story to check its addresses exist, and keep its templates to at most five
* **Crack:** Mark the memory block Hyperthymesia attaches to a message as [OOC 기억: …] … [/OOC 기억] so Crack's model can tell it from what you wrote

### 🐛 Bug Fixes

* **Crack:** Fix the 내 작품 tab showing a back button and a centered title instead of a tab title after Crack's hot update
* **Crack:** Fix patches treating a missing wiki, message or chat (HTTP 404) as an ordinary failed request
* **Crack:** Fix User note AI compressing a note with the wrong Gemini connection or saving default settings over yours before its settings are read, and show a loading line and 다시 읽기 when the read fails
* **Crack:** Fix a switch flipped under 편의 기능 in Quality of life before its stored settings load erasing your other choices or being flipped back
* **Crack:** Fix Spending statistics missing a charge in the usage history when a new charge arrives while its pages are being read
* **Crack:** Fix Spending statistics swapping the chat modes of two replies sent in quick succession
* **Crack:** Fix a plugin you reinstalled being deleted and not running at the next launch when an older update check finished
* **Crack:** Fix one malformed entry in the plugin list stopping every later plugin from running at launch and a plugin marked "enabled": "true" running although the manager shows it as off
* **Crack:** Fix the undo of a lore merge in Lore injector writing old entries over restored ones or bringing deleted lore back after the lore had changed
* **Crack:** Fix 스포일러 방지 in External image gallery keeping an edited message's old image sharp and its new one blurred
* **Crack:** Fix Fill cut-off footers overwriting an edit you made to a reply while the footer was being filled
* **Crack:** Fix Lore injector's reply correction overwriting an edit you made while the model checked the reply or you were asked about the correction
* **Crack:** Fix Hyperthymesia bringing back a message you deleted, or keeping what only it supported, when you deleted or edited it while the chat was being read
* **Crack:** Fix Hyperthymesia still ranking memories with the cloud encoder or storing what it learned after you turned learning off
* **Crack:** Fix Hyperthymesia putting a fork's memories back when you removed them during its first read of the fork's history
* **Crack:** Fix an edit to a message in a branch also appearing in the chat the branch was made from, and the other way around
* **Crack:** Fix a reroll in a branch replacing or dropping the blocks of the chat the message was copied from
* **Crack:** Fix Show reply details showing no cost on a reply, or the earlier reply's cost on the next one, when the next reply started in the second the last one was charged
* **Crack:** Fix Hyperthymesia and the other patches taking the entry and direction messages of Crack 2.2.13's story events for a reply or your message

### 🚀 Updated App Support

* **Crack:** Support Crack 2.2.13 instead of 2.2.12, including its story events and first hot update

## [2026.12.3](https://github.com/hexain99/morphe-patches/compare/v2026.12.2...v2026.12.3) (2026-12-23)

### ⚠ BREAKING CHANGES

* **Crack:** Remove footer fill from character chats so only story chats can use it
* **Crack:** Remove secret entries from Hyperthymesia so every entry may reach the AI
* **Crack:** Rename Number chat turns patch to Show reply details, so a saved selection of patches must use the new name
* **Crack:** Replace the patches for opening the Cracker shop on the web, the 내 작품 tab, and the default app icon with Quality of life, so a saved selection of patches must use the new name and the shop's shopUrl option is gone

### ✨ New Features

* **Crack:** Add External image gallery patch that browses a story's externally hosted images from chat settings on a black page with a thumbnail strip to seek through them, with a template that an AI model can draft from the author's comment and replies, or at once from a preview link in them
* **Crack:** Add 스포일러 방지 switch to the external images settings that blurs images a chat has not shown yet
* **Crack:** Add 기억 붙여 다시 생성 to the continuity check's flag dialog to regenerate a flagged reply with the memory attached
* **Crack:** Add 에이전트 학습 switch to Hyperthymesia so the learner can use a model that calls tools
* **Crack:** Add 에이전트 실행 기록 row to the AI settings that shows each tool run as a timeline and updates it live while a run goes on
* **Crack:** Offer GPT-6 Luna, Microsoft Decision 1.1, and Clef 2 as OpenRouter decision models
* **Crack:** Add a thinking level slider under every AI model picker, including cut-off reply filling, image template drafting, memory learning, the user note AI, and each lore injector feature
* **Crack:** Add 스토리 위키에서 가져오기 to a chat's Hyperthymesia 규칙 모음 page, shown when the story has a wiki with text outside spoilers, to import its wiki pages as rules in one collection per story
* **Crack:** Add 붙일 내용과 순서 row to a chat's 채팅방 설정 that opens 메시지에 붙이는 내용, where each plugin that adds to messages has a switch for the chat and a handle to set its order
* **Crack:** Show chips above the chat input for what the switched-on plugins would add to a draft, with the exact text, its size, and when it is taken out, and hold Send until the draft is ready
* **Crack:** Add 규칙 모음 삭제 to the end of a Hyperthymesia rule collection's page to delete the collection with its rules and every pin of it after one confirmation
* **Crack:** Add 위키 문서 골라 변환 to 지식 변환 in the lore injector to convert the pages you pick from the chat story's wiki into lore, leaving out what the author hid as spoilers, and keep the step and last result of a conversion when you leave the screen and come back
* **Crack:** Add Show reply details patch that shows each story reply's turn number, length, time, and cracker cost under it, with an 이 채팅에서 답변 정보 보기 switch in the chat's settings to turn it off for that chat
* **Crack:** Add Quality of life patch with switches on the 편의 기능 screen in the app's settings to stop a tap on the 홈 tab from switching homes, show the unsafety badge on story pages, and open story thumbnails at full size
* **Crack:** Add Image cache size patch that raises Crack's disk image cache to 4096 MB and its memory cache to 256 MB, with diskCacheMb and memoryCacheMb options to set other sizes
* **Crack:** Add Spending statistics patch with a 통계 보기 row under 활동 in MY that charts the crackers and money an account spent and lists the stories, chat modes, and extras they went to, and keeps working them out with a progress notification after the page is closed
* **Crack:** Add an OpenAI API connection that takes only a key and calls OpenAI's own API with GPT-6 Luna as the default model, apart from the OpenAI-compatible connection

### 🔧 Improvements

* **Crack:** Speed up encrypted exports by running their cryptography natively instead of in JavaScript
* **Crack:** Ask before removing an AI connection and list which features move to another connection and which stop
* **Crack:** Fill footers only in replies Crack marks as cut off
* **Crack:** Put plugins' settings rows in their own section between 테마 and 서비스 이용약관
* **Crack:** Leave out of automatic recall the memories that only the six newest messages taught
* **Crack:** Search the story's last reply by semantic search in Hyperthymesia chats that find by semantic search alone, including with a cloud model
* **Crack:** Pair a reply's sentences with memories by semantic search in the reply check of Hyperthymesia
* **Crack:** Never fall back to keyword matching in Hyperthymesia recall while semantic search is on
* **Crack:** Show each chat's semantic search index state in Hyperthymesia
* **Crack:** Share Hyperthymesia's settings across chats on one Hyperthymesia 설정 screen with per-chat overrides
* **Crack:** Enable External image gallery and Fill cut-off footers by default
* **Crack:** Group the developer patches apart from the user-facing patches in Morphe's patch list
* **Crack:** List OpenRouter's Gemini, Claude, and GPT models from the providers' own lists
* **Crack:** Tell the Hyperthymesia learner the 120 memories its batch is most about in long stories
* **Crack:** Keep the lines that establish a memory as its sources instead of storing copies of it
* **Crack:** Discard a learning answer with an invalid observation and ask the model once more
* **Crack:** Draft external image templates with a model that calls tools and checks its draft, and tell a connection of the custom format, which cannot call tools, which format to use instead
* **Crack:** Send AI requests with the AI plugin's own Gemini, Anthropic, and OpenAI request formats, and try Antigravity's production host right after the daily one fails
* **Crack:** Let the learning model read in full the messages a memory was learned from
* **Crack:** Offer the free Decider Flash on OpenRouter in place of the retiring paid one
* **Crack:** Move connection management to its own 연결 관리 screen, opened from the first row of the AI connection settings menu
* **Crack:** Open 연결 관리 directly from the plugin connection picker link and name it in the messages that say where to add a connection
* **Crack:** Retry AI tool runs with another reasoning form, then none, when a server refuses how the first request states the thinking level
* **Crack:** Show a dropdown instead of the thinking level slider when Crack has no slider available
* **Crack:** Index Hyperthymesia memories with a cloud model four requests at a time, and retry after a provider's rate limit instead of stopping with an error
* **Crack:** Let Hyperthymesia and the lore injector work in the same chat, and remove the note that Hyperthymesia stops the lore injector

### 🐛 Bug Fixes

* **Crack:** Recall memories for a suggested reply the player chooses so it is sent with reminders
* **Crack:** Encode the chat the player opens first after the semantic search model changes so it recalls memories sooner
* **Crack:** Hide adult stories' external image galleries in Recents
* **Crack:** Tell an empty @ search in a toast instead of drawing it over the chat
* **Crack:** Refuse invalid Hyperthymesia memory files before the player is asked to confirm the import
* **Crack:** Accept learning quotes whose line breaks the model escaped twice
* **Crack:** Drop the Gemini models Google has retired from the model lists
* **Crack:** Stop the app from crashing at every launch when the patch's bundle URL answers with a sign-in web page
* **Crack:** Stop two Hyperthymesia learning runs started at once in one chat from failing, so the second joins the first and both report the same counts
* **Crack:** Ignore a late answer of the lore injector's AI 응답 교정 check after it timed out or its chat was cancelled
* **Crack:** Keep a cancelled automatic lore extraction waiting until resume instead of starting it again after the delay

### 🚀 Updated App Support

* **NewX:** Support 12.53.0-prod.01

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
