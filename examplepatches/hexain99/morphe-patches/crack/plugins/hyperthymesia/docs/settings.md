# Settings and Room Sharing

Hyperthymesia has one switch a chat and one screen for what every chat shares. A chat's page holds that switch, how far the chat was learned, and its memories. Models, connections, and everything else apply to every chat.

## Where to open settings

Two rows, both named "Hyperthymesia 설정", open the screens:

- **Chat settings:** in a solo story chat's settings (character chats and party chats do not show it). It opens the chat's page.
- **Shared settings:** in Crack's own settings, in the group it shares with "RE-Member" below the other plugins' rows. The chat's page links to the same screen through "모든 채팅 설정".

## Chat settings screen

- **"이 채팅에서 사용"**: turns Hyperthymesia on or off for this chat. On, the chat learns, recalls, and attaches memories to its messages. It says nothing about the lore injector, which works in the chat either way. A chat nobody switched follows "모든 채팅에서 사용" on the shared screen.
  - A chat that used Hyperthymesia without attaching memories, from when that was a switch of its own, stays without them. A note under the switch then points to "붙일 내용과 순서" in the chat's settings, where attaching can be turned on. Turning "이 채팅에서 사용" off and on does so too.
- **"배우기"**: while no AI connection is chosen to learn with, or the chosen one is gone, a row to choose one, which applies to every chat. Afterwards how far the chat was learned, and "지금 배우기", which becomes "멈추기" with a progress bar while it runs ([Learning](learning.md)). A chat with the switch off does not show this section.
- **"기억"**:
  - **"이 채팅의 기억"**: [the chat's memories](#the-chats-memories) as a list or a graph, and how they changed.
  - **"기억에 대해 묻기"**: questions about the chat's memories, answered by an AI model (see [Asking about the memories](#asking-about-the-memories)). An app without the `ai` plugin does not show it.
  - **"규칙 모음"**: the [collections of rules](#collections-of-rules), each with this chat's switch.
  - **"의미 검색"**: only while something is wrong with it in this chat, with the reason. It opens the [semantic search](semantic-search.md) page.
- **"모든 채팅 설정"**: opens the shared settings screen.
- **"더 보기"**, the ⋯ button of the header:
  - **"기존 기억 다시 살펴보기"**: has the learning model read everything the chat already remembers and bring its characters and always-on list up to date, and fills in how characters speak to each other from older messages ([Reviewing the stored memories](learning.md#reviewing-the-stored-memories)). When it cannot run, a toast says why.
  - **"이 채팅의 기억 초기화"**: confirms once and resets only this chat's chain (see [Storage and backups](storage-and-backups.md#resetting-a-chat)).

  A Crack without the bottom sheet these open in shows both as rows at the end of the page.

## The chat's memories

"이 채팅의 기억" has three tabs: "목록", "그래프" ([Memory graph](#memory-graph)), and "변경 기록" ([Memory changelog](#memory-changelog)).

"목록" is searchable with the same search as `@` mentions: the search button at the right of the title bar puts a search box in place of the title, and the back button, Android's back, or another tab closes it and shows the whole list again. A chat without memories shows no button. Each entry opens to its kind, how it was learned, what it links to, the excerpt it cites, its cues, and its revision, with "수정" and "삭제". Editing a learned entry changes its text, cues, and a promise's phase or a state's holder or place (whose name the sentence then follows, without adjusting Korean particles) as one checkpoint of the room's chain, so a rewind to before it takes the edit back. When learning, a rewind, or a deleted message changed the entry after the page read it, "저장" and "삭제" store nothing and say that the memory changed; a change to other entries does not stop them. A rule opens the rule editor, or a note when its collection no longer has it.

"전체" lists everything and "지금 상태" only [what still holds](#what-still-holds).

"늘 붙는 기억" on top holds the memories the story must not forget, which go with every message as far as they fit ([The always-on list](recall.md#the-always-on-list)), in the order they get space before the scene is weighed, each with who put it there: "직접 붙임" or "AI가 붙임". They are not repeated below. "목록에서 빼기" on one of them and "늘 붙이기" on any other learned memory move it, and the learning model leaves what the player decided alone. Rules have neither button. "변경 기록" tells every change of the list, and the chat those the player made ([Memory changelog](#memory-changelog)).

## What still holds

"지금 상태" on the memory page keeps the memories that say how things stand, in four groups: "가진 물건", "있는 곳", "관계" (from the one who feels it to the one it is about, and what each calls the other in which tone), and "남은 약속" (open or due). A search finds only among them, and each opens to the same details, "수정", and "삭제" as in the whole list. The page always opens with "전체".

- **Stored facts only:** a row's first line is made of the roles, value, and promise phase the learning model stored. No text is interpreted and no model is asked. A scene that recalls an earlier handover, or a report of one, is not listed and changes no row. Rules are not listed either.
- **How far it goes:** the top says up to which message the chat was learned, how many finished turns wait, and why the memories stand still: Hyperthymesia is off in the chat, no AI connection is chosen, the chosen one is gone, or learning is paused. Looking never learns, rewinds, or repairs anything.
- **This chat's history:** a fork shows what held where it left the original. After a rewind the open page follows, and an edit made after that point goes with it.
- **Same name twice:** people or things that share a name show their revision, such as "윤 (r12)", with what is known of each underneath, because the store tells them apart by ID.

## Asking about the memories

"기억에 대해 묻기" on a chat's page is a conversation about one chat's memories. The player asks in their own words, such as "열쇠는 언제 누구에게 넘어갔어?", and a model looks the answer up and says which memories it rests on. Follow-up questions work: the last six answered questions go with a new one.

- **Read only:** the model can look up, never change. Nothing asked or answered goes into the story or is learned.
- **What it looks at:** up to 120 of the chat's memories go with the question, as they do when learning. The model can also read memories with what they link to, the messages they were learned from, every version of a memory, and the change history. In a chat with more than 120 memories it can also search and go through all titles. When "의미 검색" is on but cannot run, a search says so and does not match words in its place.
- **Connection:** the connection, model, and reasoning every chat learns with, also in a chat that does not use Hyperthymesia. When none is chosen, or it cannot answer, the screen says why in place of the box, with "모든 채팅 설정 열기". None is picked for the player.
- **Limits:** nothing limits how many requests a question makes or how much the model looks up. It goes on until the model answers, a request fails, or the player presses "멈추기", as with [agentic learning](learning.md#agentic-learning). A question is up to 1,000 characters long, and a chat answers one at a time.
- **While it works:** the screen names what the model is doing, such as "변경 기록을 보는 중", and "멈추기" cancels it. Leaving the screen does not. A stopped or failed question offers "다시 묻기".
- **"근거로 든 기억"**: the memories the answer names, numbered as in its text. Pressing one opens it, also a promise that was kept or dropped. The first five show, and "N개 더 보기" shows the rest. The model chooses them; the code only leaves out IDs the chat does not have, so it does not prove an answer right.
- **How long it is kept:** until the app closes, "대화 지우기", or a reset, removal, or import of the chat's memories. It is never stored.

## Memory graph

The "그래프" tab of "이 채팅의 기억" draws a card for every person and thing of the chat on one canvas. Pressing a card opens it in place to list all the memories that link to it, newest first; pressing its name closes it. One card is open at a time. "그래프에서 보기" on an open memory switches to the tab with the card that lists it open and the memory marked, so the memory search also finds a place in the graph. The tab has no search of its own.

- **Links:** only the roles the learning model stored and the chat still holds. A memory in an open card names its role, such as "장면 한 사람" under a person who acts in that scene. Nothing is worked out from the text. A memory that links to no person or thing, such as most rules, is only in the memory list.
- **Lines:** each card is joined to the one it shares the most memories with, outwards from the card with the most memories. All pairs at once would be a tangle. While a card is open, the cards that share no memory with it are gray.
- **Memories:** pressing one opens its details, and "자세히" opens those of the person or thing. A long list scrolls inside its card.
- **Moving:** drag and pinch, or the buttons "확대", "축소", and "처음 위치로". Nothing moves by itself: when new memories change the layout, the card nearest to the middle of the screen stays where it is, the others keep their order, and new cards go below the ones joined to the same card.
- **Crack's libraries:** the layout is by the dagre library of Crack's event map, and Crack's Reanimated and gesture handler move it. A Crack without one of them shows a note in place of the graph.

Memories are not cards of their own: in Hermes on an x86 machine, dagre 1.1.8 took 18 seconds for a made-up graph of 1,000 memories. The 250 people and things of that chat take about 0.12 seconds, again each time a card opens or closes.

## Shared settings screen

"Hyperthymesia 설정" in Crack's settings holds what every chat has in common:

- **"모든 채팅에서 사용"**: whether chats nobody switched use Hyperthymesia. A chat the player switched keeps its own choice. It is off at first, also in an app without the lore injector.
- **"배우기"**: "AI 연결" and "모델" that every chat learns with, and below them, once a connection is chosen, "자동으로 배우기" (on at first). Choosing a connection is what turns learning on. No connection is chosen for the player.
- **"의미 검색"**: names the chosen model and opens the page that chooses it and [how close a memory must be](semantic-search.md#how-close-a-memory-must-be) (see [Semantic search](semantic-search.md)).
- **"판단 모델"**: "판단 모델 연결" (default "AI 학습 연결과 같음") and "모델" (default the connection's default decision model), for the features that ask a decision model. A provider without decision models can thus do the learning while another connection does this. When the learning connection has none and no other is chosen, a note says so.
  - It puts first the memories the scene needs on [the always-on list](recall.md#choosing-by-the-scene) and, unless AI search queries replace this step, among [what a draft recalls](recall.md#ordering-what-was-found-by-the-draft).
  - **"답변을 기억과 대조"** (off at first): the [continuity check](continuity-check.md). It cannot be switched without a decision connection.
- **"관리"**:
  - **"규칙 모음"**: every [collection of rules](#collections-of-rules).
  - **"저장된 기억"**: every chat with memories on this device, and the file that carries them (see [Stored memories](#stored-memories)).
  - **"고급 설정"**: what has a good default, below.

"고급 설정" holds:

- **"배우기"**: "추론 강도", "몇 턴마다 배울지(턴)" (1 to 20, default 4, shown while "자동으로 배우기" is on), and "에이전트 학습" (see [Agentic learning](learning.md#agentic-learning)).
- **"의미 검색 → AI로 검색문 만들기"** (off by default): appears once there is an AI connection that can write, even without a decision connection. During semantic search, a model turns the draft and up to six recent messages into [additional searches](recall.md#ai-search-queries). The switch names the model that receives the text. Each pause in typing can incur a charge.
  - **"검색문 AI 연결"** and **"검색문 모델"** show while the switch is on. Both start as "학습 모델과 같음", which asks the learning model with its reasoning setting. Another choice applies to the search queries of every chat and leaves learning alone. A model picked while the connection is still "학습 모델과 같음" stays on the connection learning used then, also when learning moves to another. "학습 모델과 같음" under "검색문 AI 연결" goes back to the learning model.
  - A model chosen here needs no learning model, since a chat can find rules and memories it already has. **"검색문 추론 강도"** below it sets [how hard it thinks](recall.md#ai-search-queries), apart from learning, and goes back to its low start whenever another model is picked. "학습 모델과 같음" shows no slider, since the learning model's setting applies.
  - While nobody can write the queries, because no model is chosen or the connection is gone, a note says so, and ordinary semantic search goes on.
- **"프롬프트"**: edits what the AI models are told (see [Prompts](#prompts)).
- **"데이터 전송 대상"**: one card for each AI connection and model that receives something, with what it receives and for which features (see [Data sent to cloud models](data-sent.md)).

## Collections of rules

"규칙 모음" lists the collections on this device. Opened from a chat, each has a switch for that chat, and its name opens its rules. Opened from the shared screen, each only opens its rules.

- **Editing:** a change of a rule reaches every chat that uses the collection, at once.
- **"규칙 모음 만들기"** makes one and opens it.
- **"규칙 모음 삭제"** on a collection's page confirms once and takes it out of every chat (see [Storage and backups](storage-and-backups.md#deleting-a-collection)).
- **"스토리 위키에서 가져오기"** shows in a chat whose story has a wiki ([Importing a story's wiki](#importing-a-storys-wiki)).

## Prompts

"프롬프트" under "고급 설정" lists the prompts Hyperthymesia uses. For each, the player may write a text in place of the default ("문구"), add instructions after it ("덧붙일 지시"), or both. They apply to every chat. An app without the `ai` plugin lists only the note.

| Row | What the player may replace | What is always sent |
| --- | --- | --- |
| "학습 프롬프트" | What to report and when a line restates a known fact, for standard and agentic learning alike | How the input reads, the answer's format, the types and roles, the use of the tools, and for an edited prompt the lengths the checks take |
| "장면에 맞는 기억 프롬프트" | When the scene needs a memory, of the always-on list or among those a draft recalls | A yes-or-no question about the memory, and the newest messages, with the draft when ordering what it recalls |
| "답변 대조 프롬프트" | The criteria of the continuity check | A yes-or-no question about the memory, with the sentence and what is around it or the whole reply, and the player's message |
| "기억 안내 문구" | The note a message's `[OOC 기억]` block starts with, up to 300 code points with what is added, on one line | The marks `[OOC 기억: ` … `]` and `[/OOC 기억]`, and the notes above how the characters speak and above the always-on list |

- **Unedited:** each request is the plugin's own, and an app update may change it. A text the player wrote stays as written through updates.
- **Back to the default:** "기본 문구로 되돌리기" puts the default in the field, and "저장" stores it. An empty text, or one equal to the default, is stored as no text. What was added stays until it is cleared.
- **No judgment:** the code checks only the note's length. It never judges what the player wrote. An answer in a wrong format is refused by the same checks as always, so it stores nothing.
- **When it applies:** saving the learning prompt cancels requests under way and asks again with the new one, also in a chat paused after unusable answers. What was learned stays. Saving another prompt drops its answers and flags and works out open drafts again.

Not offered: the descriptions of the agentic tools and the texts of their errors, which say how the code works, and the prefixes of the semantic search models, which each model was trained with and which every stored vector was made with.

## Stored memories

**"저장된 기억"** on the shared screen starts with "파일로 내보내기" and "파일에서 가져오기" (see [Export and import](storage-and-backups.md#export-and-import)). Below them it lists the chats whose chain holds a learned memory or a change to one, last changed first. A chat that only uses rules is not listed: rules belong to their collections.

- **Row:** the chat's name, how many learned memories it holds, when they last changed, and the titles of its three newest ones, which tell chats of one story apart. A chat whose memories are all gone but whose change history is not says so.
- **Actions:** pressing a row opens the chat's memories, or its change history when that is all it has left. The trash icon beside it does what "이 채팅의 기억 초기화" does, and confirms once.
- **No learning starts here:** the list reads only this device and asks Crack only for names. After a reset here, a chat that learns starts from its first message when it is opened again, not before.
- **Names:** the list shows at once with the names kept on the device, then asks Crack for each chat (`GET /v3/chats/<chatId>`), four at a time. A name is kept when the list shows and whenever the learner changes a chat's memories, because Crack cannot name a deleted chat. A chat never named says "이름을 모르는 채팅".
- **Gone or not loaded:** only HTTP 404 means Crack does not have the chat, which then moves to "크랙에서 찾을 수 없는 채팅". That also covers a chat of another account, so the screen does not claim it was deleted. Any other error or an unreadable answer leaves the chat in the main list, counts it in a note, and offers "다시 확인".
- **Removing a gone chat:** there the trash icon removes the chat's memories for good, "이 채팅의 기억 삭제" (see [Removing a chat Crack no longer has](storage-and-backups.md#removing-a-chat-crack-no-longer-has)).

## Importing a story's wiki

**"스토리 위키에서 가져오기"** on a chat's "규칙 모음" page adds pages of the story's wiki (오리지널 위키) as rules. It asks no model and sends nothing but the requests for the pages to Crack.

- **When it shows:** opening "규칙 모음" asks Crack for the wiki's main page. The row shows once that page has something to read outside spoilers. It stays hidden when the story has no wiki, and also when Crack cannot be asked; opening the page again asks again.
- **Where rules go:** each story has one collection for its wiki, made on the first import with the story's name. Every chat of the story imports into the same one, also after a rename. Importing turns it on in the chat.
- **Pages:** nothing lists a wiki's pages, so the screen reads the main page and every page reached from it by links, four at a time, and lists each with a switch and how many rules it makes. A linked page that cannot be read is counted in a note. The wiki read is the newest one, also in a chat that still plays an older version of the story.
- **Spoilers:** text between `<SPOILER>` and `</SPOILER>`, pages marked `isSpoilerPage`, and pages that only spoilers link to are left out, because Crack keeps them from the story's AI. Only Crack's marks count: a spoiler the author did not mark comes in.
- **Rules:** each section, the text between two headings, is one rule in the author's words. A section over 300 code points is split between its lines, and each part of a table repeats its first row. A single longer line stays whole; over 700 it is stored but never fits a message, only the AI's last reply up to 1,400. Pictures, embeds, and markup are dropped.
- **Titles:** a rule is titled by its page and headings, such as `세 섬 › 세 섬의 결계`, and its text starts with them too, because a reminder sends only the text. The main page's title, which is the story's name, is left out.
- **Importing again:** a rule whose title the collection already has is skipped, so the player's edits stay. To take a page's newer text, delete its rules and import it again. After the whole collection is deleted, an import makes a new one with the story's name, on only in the chat that imported it.

One import is one release. Other chats that use the collection have the new rules too; the rest stay without it.

## Memory changelog

The "변경 기록" tab of "이 채팅의 기억" shows the newest 20 changes, and "이전 기록 더 보기" loads 20 more. If a read fails, "다시 시도" retries the same page.

Each row, newest first, shows:

- When it happened.
- What caused it: 자동 학습 or 지금 배우기 (with the messages read), 기존 기억 다시 살펴보기, 직접 고침, 삭제, 되돌리기, 규칙 모음 (a collection turned on or off, and in older rows moved to a new version), 대화 되감기, 지운 메시지 반영, or 기억 초기화.
- How many entries it added, changed, and removed, and how many it put on the always-on list or took off it. A step of the player's that changed the list alone is named "늘 붙이기" or "목록에서 빼기".
- For a learned batch or a review that stored something, the learning model's short Korean summary (one or two sentences written in the same answer as its observations).

Opening a row lists those entries with a changed entry's former text, and under "늘 붙는 기억" those that came onto the list or were taken off it. A memory on the list that changed or was deleted is told as that change alone. An entry the chat still remembers opens alone and expanded in the list. The history shows only what the memory page could show: an entry hidden now appears in no row, and a player step that changed neither an entry nor the list has no row.

### Resetting to a change

An open row other than the newest ends with a red "이 시점으로 초기화". It confirms once, then puts the chat's memories back to how they were right after that change, so the player can learn again from there. It cannot be undone.

- **Forgotten:** everything learned and every edit and delete since, with their rows in the history and their lines in the chat. The reset adds no row of its own. The chat's messages are untouched.
- **Learned again:** the turns after that change count as not learned. With "자동으로 배우기" on, the chat learns them again at once, from "저장된 기억" when the chat is opened again; otherwise they wait for "지금 배우기". A learning run under way is cancelled first.
- **Collections:** the chat keeps the ones it uses now, as after a rewind. When they differ from those of that time, a "규칙 모음" row on top says so. A change from before the chat first learned anything held only collections, so going back to it does what "기억 초기화" does.
- **Forks:** keep what they share with the chat.
- **Rewritten messages:** a memory whose message was deleted since comes back with the rest. When learning next checks the chat, the history no longer matches there, so it rewinds to before the deleted message and learns again from that point ([Alternate histories](learning.md#alternate-histories)).

### Changes in the chat

A chat that uses Hyperthymesia also shows each change under the message it followed, in the novel and the bubble layout: 직접 고침, 삭제, 되돌리기, 규칙 모음, 대화 되감기, 지운 메시지 반영, and 기억 초기화. Learning runs, 자동 학습 and 지금 배우기 alike, and reviews show only in "변경 기록".

- **Line:** one small line per change, such as "기억 · 직접 고침 · 첫눈", with the counts when it changed more than one entry. A change of the list reads "기억 · 늘 붙이기 · 서연". The model's changes of the list come from learning runs and reviews, so they show only in "변경 기록". More than three after one message fold into "기억 변경 N번", which a tap unfolds.
- **Tap:** opens "변경 기록" at that change alone, already open. "모든 변경 기록 보기" shows the rest.
- **Place:** most changes are about no message, so each goes after the newest message there was when it happened, by the phone's clock. A rewind shows where the chat was when it happened, not at the message it goes back to. A change after a message deleted since moves to the message before it.
- **Taken back:** the changes a rewind or a reset took back leave the chat as they leave the history. The line of the rewind or "기억 초기화" stays; "이 시점으로 초기화" leaves none.

## AI plugin feature registration

Hyperthymesia registers its AI-using features with the `ai` plugin, which lists them under the connections they use in "AI 연결 설정" > "연결 관리":

- Learning (`대화에서 배우기`)
- Questions about the memories (`기억에 대해 묻기`)
- Ordering memories by what the scene needs (`필요한 기억 고르기`)
- Continuity check (`답변을 기억과 대조`)
- Search queries (`AI로 검색문 만들기`), while the switch and semantic search are on
- Each installed cloud encoder pack (`의미 검색 · <pack title>`)

That list and "데이터 전송 대상" agree, but for "답변을 기억과 대조" while it is off: the list says that it is off, and "데이터 전송 대상" leaves it out. A check that inherits the learning connection says so ("AI 학습 연결과 같음"), and each row opens the shared settings page without needing a chat, or "고급 설정" for the search queries, whose model is chosen there.

## How Hyperthymesia and Lore injector share a room

A chat nobody switched follows "모든 채팅에서 사용" on the shared screen (off unless the player turned it on), and no chat uses Hyperthymesia while the choices cannot be read. The choice says nothing about the lore injector, which works in the chat either way: the `chat` plugin puts what both add into one message. An app without the lore injector works the same: no chat uses Hyperthymesia until the player turns it on.
