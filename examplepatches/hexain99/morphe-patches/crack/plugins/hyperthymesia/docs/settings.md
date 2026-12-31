# Settings and Room Sharing

Hyperthymesia puts what every chat shares on one screen in Crack's settings and keeps only each chat's opt-in, overrides, memory, and manual learning trigger on the chat's own page.

## Where to open settings

Two rows open the screens:

- **Chat settings:** "Hyperthymesia 설정" appears in a solo story chat's settings (character chats and party chats do not show it).
- **Shared settings:** "Hyperthymesia 설정" also appears in Crack's own settings, in the group it shares with "RE-Member" below the other plugins' rows. The chat page links to the same screen through "모든 채팅 공통 설정".

## Chat settings screen

The chat page shows what belongs to that chat alone:

- **Opt-in switch** ("이 채팅에서 Hyperthymesia 사용"): turns Hyperthymesia on or off for this chat. It says nothing about the lore injector, which works in the chat either way. Without the lore injector in the app, every story chat uses Hyperthymesia and this switch is hidden.
- **"이 채팅만 따로"**: per-chat overrides for two switches, "메시지에 기억 붙여 보내기" and "대화에서 배우기". Each follows the shared screen ("모든 채팅 공통 설정을 따릅니다 (켬)") until flipped, then keeps the chat's own value ("이 채팅만 끔 · 공통 설정은 켬") until the player taps "공통 설정 따르기" or flips it back to match the shared value.
- **"기억 관리"**:
  - **"이 채팅이 기억하는 것"**: searchable with the same search as `@` mentions. Each entry opens to its kind, how it was learned, what it links to, the excerpt it cites, its cues, and its revision, with "수정" and "삭제". Editing a learned entry changes its text, cues, and a promise's phase or a state's holder or place (whose name the sentence then follows, without adjusting Korean particles) as one checkpoint of the room's chain, so a rewind to before it takes the edit back. When learning, a rewind, or a deleted message changed the entry after the page read it, "저장" and "삭제" store nothing and say that the memory changed; a change to other entries does not stop them. A rule opens the rule editor, or a note when its collection's newest version no longer has it.
    "전체" lists everything and "지금 상태" only [what still holds](#what-still-holds).
    "늘 붙는 기억" on top holds the memories the story must not forget, which go with every message as far as they fit ([The always-on list](recall.md#the-always-on-list)), in the order they get space before the scene is weighed, each with who put it there: "직접 붙임" or "AI가 붙임". They are not repeated below. "목록에서 빼기" on one of them and "늘 붙이기" on any other learned memory move it, and the learning model leaves what the player decided alone. Rules have neither button. "기억 변경 기록" tells every change of the list, and the chat those the player made ([Memory changelog](#memory-changelog)).
  - **"기억에 대해 묻기"**: questions about the chat's memories, answered by an AI model (see [Asking about the memories](#asking-about-the-memories)). An app without the `ai` plugin does not show it.
  - **"기억 그래프"**: the chat's people and things, each of which expands to its memories (see [Memory graph](#memory-graph)).
  - **"기억 변경 기록"**: the chat's change history (see [Memory changelog](#memory-changelog)).
  - **"규칙 모음"**: the collections pinned by this chat, each switched on or off and moved to its newest release. Next to the link to "규칙 모음 관리", a chat whose story has a wiki can [import it](#importing-a-storys-wiki).
  - **"의미 검색"**: the shared encoder model and this chat's indexing status, which opens the shared screen.
  - **"이 채팅의 기억 초기화"**: confirms once and resets only this chat's chain (see [Storage and backups](storage-and-backups.md#resetting-a-chat)).
- **"AI 학습" → "지금 배우기"**: opens the manual learning page with progress and "멈추기" (see [Learning](learning.md)). "기존 기억 다시 살펴보기" there has the learning model read everything the chat already remembers and bring its characters and always-on list up to date, and fills in how characters speak to each other from older messages ([Reviewing the stored memories](learning.md#reviewing-the-stored-memories)).
- **"모든 채팅 공통 설정"**: opens the shared settings screen with this chat's context, so the shared screen also shows this chat's semantic search index status line.

## What still holds

"지금 상태" on the memory page keeps the memories that say how things stand, in four groups: "가진 물건", "있는 곳", "관계" (from the one who feels it to the one it is about, and what each calls the other in which tone), and "남은 약속" (open or due). The search box searches within them, and each opens to the same details, "수정", and "삭제" as in the whole list. The page always opens with "전체".

- **Stored facts only:** a row's first line is made of the roles, value, and promise phase the learning model stored. No text is interpreted and no model is asked. A scene that recalls an earlier handover, or a report of one, is not listed and changes no row. Rules are not listed either.
- **How far it goes:** the top says up to which message the chat was learned, how many finished turns wait, and why the memories stand still: Hyperthymesia or "대화에서 배우기" is off, the chosen AI connection is gone, or learning is paused. Looking never learns, rewinds, or repairs anything.
- **This chat's history:** a fork shows what held where it left the original. After a rewind the open page follows, and an edit made after that point goes with it.
- **Same name twice:** people or things that share a name show their revision, such as "윤 (r12)", with what is known of each underneath, because the store tells them apart by ID.

## Asking about the memories

"기억에 대해 묻기" under "기억 관리" is a conversation about one chat's memories. The player asks in their own words, such as "열쇠는 언제 누구에게 넘어갔어?", and a model looks the answer up and says which memories it rests on. Follow-up questions work: the last six answered questions go with a new one.

- **Read only:** the model can look up, never change. Nothing asked or answered goes into the story or is learned.
- **What it looks at:** up to 120 of the chat's memories go with the question, as they do when learning. The model can also read memories with what they link to, the messages they were learned from, every version of a memory, and the change history. In a chat with more than 120 memories it can also search and go through all titles. When "의미 검색" is on but cannot run, a search says so and does not match words in its place.
- **Connection:** the shared "AI 학습" connection, model, and reasoning, also in a chat that does not learn. When none is chosen, or it cannot answer, the screen says why in place of the box and links to the shared settings. None is picked for the player.
- **Limits:** nothing limits how many requests a question makes or how much the model looks up. It goes on until the model answers, a request fails, or the player presses "멈추기", as with [agentic learning](learning.md#agentic-learning). A question is up to 1,000 characters long, and a chat answers one at a time.
- **While it works:** the screen names what the model is doing, such as "변경 기록을 보는 중", and "멈추기" cancels it. Leaving the screen does not. A stopped or failed question offers "다시 묻기".
- **"근거로 든 기억"**: the memories the answer names, numbered as in its text. Pressing one opens it, also a promise that was kept or dropped. The first five show, and "N개 더 보기" shows the rest. The model chooses them; the code only leaves out IDs the chat does not have, so it does not prove an answer right.
- **How long it is kept:** until the app closes, "대화 지우기", or a reset, removal, or import of the chat's memories. It is never stored.

## Memory graph

"기억 그래프" under "기억 관리" draws a card for every person and thing of the chat on one canvas. Pressing a card opens it in place to list all the memories that link to it, newest first; pressing its name closes it. One card is open at a time. "그래프에서 보기" on an open memory starts with the card that lists it open and the memory marked, so the memory search also finds a place in the graph.

- **Links:** only the roles the learning model stored and the chat still holds. A memory in an open card names its role, such as "장면 한 사람" under a person who acts in that scene. Nothing is worked out from the text. A memory that links to no person or thing, such as most rules, is only in the memory list.
- **Lines:** each card is joined to the one it shares the most memories with, outwards from the card with the most memories. All pairs at once would be a tangle. While a card is open, the cards that share no memory with it are gray.
- **Memories:** pressing one opens its details, and "자세히" opens those of the person or thing. A long list scrolls inside its card.
- **Moving:** drag and pinch, or the buttons "확대", "축소", and "처음 위치로". Nothing moves by itself: when new memories change the layout, the card nearest to the middle of the screen stays where it is, the others keep their order, and new cards go below the ones joined to the same card.
- **Crack's libraries:** the layout is by the dagre library of Crack's event map, and Crack's Reanimated and gesture handler move it. A Crack without one of them shows a note in place of the graph.

Memories are not cards of their own: in Hermes on an x86 machine, dagre 1.1.8 took 18 seconds for a made-up graph of 1,000 memories. The 250 people and things of that chat take about 0.12 seconds, again each time a card opens or closes.

## Shared settings screen

The shared screen manages everything chats have in common:

- **"데이터 전송 대상"**: lists which AI connection and model receive completed turns, drafts, memories, and replies, grouped by feature (see [Data sent to cloud models](data-sent.md)).
- **"새 채팅" → "새 채팅에서 Hyperthymesia 사용"**: sets whether chats nobody explicitly switched use Hyperthymesia. Hidden in an app without the lore injector.
- **"메시지에 기억 사용"**: four shared switches:
  - "메시지에 기억 붙여 보내기" (chats may override under "이 채팅만 따로")
  - "AI의 직전 답변에 붙이기" ([Attaching to the AI's last reply](recall.md#attaching-to-the-ais-last-reply))
  - "판단 모델로 필요한 기억부터 붙이기" (on until the player turns it off): puts first the memories the scene needs, both of [what a draft recalls](recall.md#ordering-what-was-found-by-the-draft) and of [the always-on list](recall.md#choosing-by-the-scene)
  - "AI 답변으로도 기억 찾기" (on until the player turns it off; an update turned it on once for everyone, also where it was off)
- **"답변 확인" → "답변을 기억과 대조"**: shared switch for the continuity check (see [Continuity check](continuity-check.md)).
- **"AI 학습"**: "대화에서 배우기" (chats may override under "이 채팅만 따로"), the shared AI connection and model, "에이전트 학습" (see [Agentic learning](learning.md#agentic-learning)), "자동으로 배우기", "몇 턴마다 배울지(턴)" (1 to 20, default 4), and "지금 배우기에서 최근 제외(턴)" (0 to 50, default 0).
- **"의미 검색"**: chooses one encoder model for every chat, and with "기억을 떠올리는 기준" [how close a memory must be](semantic-search.md#how-close-a-memory-must-be) to be recalled (see [Semantic search](semantic-search.md)).
- **"판단 모델"**: chooses "판단 모델 연결" (default "AI 학습 연결과 같음") and "판단 모델" (default the connection's default decision model) used by the ordering of what a draft recalls, the choice of listed memories by the scene, and the continuity check.
- **"프롬프트"**: edits what the AI models are told (see [Prompts](#prompts)).
- **"기기 공통 관리"**:
  - **"채팅별 기억 관리"**: lists every chat with memories on this device (see [Every chat's memories](#every-chats-memories)).
  - **"의미 검색 모델·연결"**: downloads or removes on-device encoder packs and chooses each cloud model's AI connection.
  - **"규칙 모음 관리"**: creates and deletes collections and edits their rules. Deleting one confirms once and takes it out of every chat (see [Storage and backups](storage-and-backups.md#deleting-a-collection)). Editing a collection from a chat's page moves that chat to the new release when it was on the release edited; editing it from Crack's settings moves no chat.
  - **"기억 내보내기·가져오기"**: exports and imports every chat's memory as one file (see [Storage and backups](storage-and-backups.md#export-and-import)).

## Prompts

"프롬프트" on the shared screen lists the prompts Hyperthymesia uses. For each, the player may write a text in place of the default ("문구"), add instructions after it ("덧붙일 지시"), or both. They apply to every chat. An app without the `ai` plugin lists only the note.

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

## Every chat's memories

**"채팅별 기억 관리"** on the shared screen lists the chats whose chain holds a learned memory or a change to one, last changed first. A chat that only uses rules is not listed: rules belong to their collections.

- **Row:** the chat's name, how many learned memories it holds, when they last changed, and the titles of its three newest ones, which tell chats of one story apart. A chat whose memories are all gone but whose change history is not says so.
- **Actions:** pressing a row opens the chat's memories, or its change history when that is all it has left. Under the row are "변경 기록 보기" and a red "이 채팅의 기억 초기화", which confirms once.
- **No learning starts here:** the list reads only this device and asks Crack only for names. After a reset here, a chat that learns starts from its first message when it is opened again, not before.
- **Names:** the list shows at once with the names kept on the device, then asks Crack for each chat (`GET /v3/chats/<chatId>`), four at a time. A name is kept when the list shows and whenever the learner changes a chat's memories, because Crack cannot name a deleted chat. A chat never named says "이름을 모르는 채팅".
- **Gone or not loaded:** only HTTP 404 means Crack does not have the chat, which then moves to "크랙에서 찾을 수 없는 채팅". That also covers a chat of another account, so the screen does not claim it was deleted. Any other error or an unreadable answer leaves the chat in the main list, counts it in a note, and offers "다시 확인".
- **Removing a gone chat:** "이 채팅의 기억 삭제" takes the place of the reset (see [Removing a chat Crack no longer has](storage-and-backups.md#removing-a-chat-crack-no-longer-has)).

## Importing a story's wiki

**"스토리 위키에서 가져오기"** on a chat's "규칙 모음" page adds pages of the story's wiki (오리지널 위키) as rules. It asks no model and sends nothing but the requests for the pages to Crack.

- **When it shows:** opening "규칙 모음" asks Crack for the wiki's main page. The row shows once that page has something to read outside spoilers. It stays hidden when the story has no wiki, and also when Crack cannot be asked; opening the page again asks again.
- **Where rules go:** each story has one collection for its wiki, made on the first import with the story's name. Every chat of the story imports into the same one, also after a rename. Importing turns it on in the chat, at its new release.
- **Pages:** nothing lists a wiki's pages, so the screen reads the main page and every page reached from it by links, four at a time, and lists each with a switch and how many rules it makes. A linked page that cannot be read is counted in a note. The wiki read is the newest one, also in a chat that still plays an older version of the story.
- **Spoilers:** text between `<SPOILER>` and `</SPOILER>`, pages marked `isSpoilerPage`, and pages that only spoilers link to are left out, because Crack keeps them from the story's AI. Only Crack's marks count: a spoiler the author did not mark comes in.
- **Rules:** each section, the text between two headings, is one rule in the author's words. A section over 300 code points is split between its lines, and each part of a table repeats its first row. A single longer line stays whole; over 700 it is stored but never fits a message, only the AI's last reply up to 1,400. Pictures, embeds, and markup are dropped.
- **Titles:** a rule is titled by its page and headings, such as `세 섬 › 세 섬의 결계`, and its text starts with them too, because a reminder sends only the text. The main page's title, which is the story's name, is left out.
- **Importing again:** a rule whose title the collection already has is skipped, so the player's edits stay. To take a page's newer text, delete its rules and import it again. After the whole collection is deleted, an import makes a new one with the story's name, on only in the chat that imported it.

One import is one release. Other chats stay on the release they pinned, or without the collection.

## Memory changelog

"기억 변경 기록" under "기억 관리" shows the newest 20 changes, and "이전 기록 더 보기" loads 20 more. If a read fails, "다시 시도" retries the same page.

Each row, newest first, shows:

- When it happened.
- What caused it: 자동 학습 or 지금 배우기 (with the messages read), 기존 기억 다시 살펴보기, 직접 고침, 삭제, 되돌리기, 규칙 모음 (a collection turned on, off, or to a new version), 대화 되감기, 지운 메시지 반영, or 기억 초기화.
- How many entries it added, changed, and removed, and how many it put on the always-on list or took off it. A step of the player's that changed the list alone is named "늘 붙이기" or "목록에서 빼기".
- For a learned batch or a review that stored something, the learning model's short Korean summary (one or two sentences written in the same answer as its observations).

Opening a row lists those entries with a changed entry's former text, and under "늘 붙는 기억" those that came onto the list or were taken off it. A memory on the list that changed or was deleted is told as that change alone. An entry the chat still remembers opens alone and expanded on the memory page. The history shows only what the memory page could show: an entry hidden now appears in no row, and a player step that changed neither an entry nor the list has no row.

### Resetting to a change

An open row other than the newest ends with a red "이 시점으로 초기화". It confirms once, then puts the chat's memories back to how they were right after that change, so the player can learn again from there. It cannot be undone.

- **Forgotten:** everything learned and every edit and delete since, with their rows in the history and their lines in the chat. The reset adds no row of its own. The chat's messages are untouched.
- **Learned again:** the turns after that change count as not learned. With "자동으로 배우기" on, the chat learns them again at once, from "채팅별 기억 관리" when the chat is opened again; otherwise they wait for "지금 배우기". A learning run under way is cancelled first.
- **Collections:** the chat keeps the ones it uses now, as after a rewind. When they differ from those of that time, a "규칙 모음" row on top says so. A change from before the chat first learned anything held only collections, so going back to it does what "기억 초기화" does.
- **Forks:** keep what they share with the chat.
- **Rewritten messages:** a memory whose message was deleted since comes back with the rest. When learning next checks the chat, the history no longer matches there, so it rewinds to before the deleted message and learns again from that point ([Alternate histories](learning.md#alternate-histories)).

### Changes in the chat

A chat that uses Hyperthymesia also shows each change under the message it followed, in the novel and the bubble layout: 직접 고침, 삭제, 되돌리기, 규칙 모음, 대화 되감기, 지운 메시지 반영, and 기억 초기화. Learning runs, 자동 학습 and 지금 배우기 alike, and reviews show only in "기억 변경 기록".

- **Line:** one small line per change, such as "기억 · 직접 고침 · 첫눈", with the counts when it changed more than one entry. A change of the list reads "기억 · 늘 붙이기 · 서연". The model's changes of the list come from learning runs and reviews, so they show only in "기억 변경 기록". More than three after one message fold into "기억 변경 N번", which a tap unfolds.
- **Tap:** opens "기억 변경 기록" at that change alone, already open. "모든 변경 기록 보기" shows the rest.
- **Place:** most changes are about no message, so each goes after the newest message there was when it happened, by the phone's clock. A rewind shows where the chat was when it happened, not at the message it goes back to. A change after a message deleted since moves to the message before it.
- **Taken back:** the changes a rewind or a reset took back leave the chat as they leave the history. The line of the rewind or "기억 초기화" stays; "이 시점으로 초기화" leaves none.

## AI plugin feature registration

Hyperthymesia registers its AI-using features with the `ai` plugin, which lists them under the connections they use in "AI 연결 설정" > "연결 관리":

- Learning (`대화에서 배우기`)
- Questions about the memories (`기억에 대해 묻기`)
- Ordering memories by what the scene needs (`판단 모델로 필요한 기억부터 붙이기`)
- Continuity check (`답변을 기억과 대조`)
- Each installed cloud encoder pack (`의미 검색 · <pack title>`)

That list and "데이터 전송 대상" always agree. A check that inherits the learning connection says so ("AI 학습 연결과 같음"), and each row opens the shared settings page without needing a chat.

## How Hyperthymesia and Lore injector share a room

A chat nobody switched follows "새 채팅에서 Hyperthymesia 사용" on the shared screen (off unless the player turned it on), and no chat uses Hyperthymesia while the choices cannot be read. The choice says nothing about the lore injector, which works in the chat either way: the `chat` plugin puts what both add into one message. In an app without the lore injector, every chat uses Hyperthymesia and none can switch; only story chats get its composer.
