# Learning and Alternate Histories

Hyperthymesia can ask an AI model to read completed turns in the background, store structured observations on the device, and keep alternate histories (edits, deletions, rerolls, and forks) separate.

## Switches and shared settings

Learning configuration lives on the shared settings screen:

- **"대화에서 배우기"**: shared switch with a per-chat override under "이 채팅만 따로". It turns on immediately with no dialog. The first time it turns on (from either screen), it starts with the first AI connection and its default model.
- **Shared AI connection, model, and thinking level**: every chat that learns uses the same connection and model, at the level "추론 강도" sets for both ways of learning. Changing any of them on the shared screen restarts any requests under way.
- **"자동으로 배우기"**: shared switch (default on).
- **"몇 턴마다 배울지(턴)"**: shared batch size for automatic learning (1 to 20, default 4).
- **"지금 배우기에서 최근 제외(턴)"**: shared count of newest turns that a manual "지금 배우기" run holds back (0 to 50, default 0).
- **"에이전트 학습"**: shared switch (default off). See [Agentic learning](#agentic-learning).

## Reading and selecting history

- Learning reads a story chat's stored messages: all of them once per app start, then the newest twelve on subsequent wakes.
- Of each turn it takes the newest listed reply. It leaves out what plugins added: a message with blocks, this plugin's or another's, is read as what the player typed.
- A **turn** is a reply with a `parentTurnId` and the messages before it. The opening message is not a turn.
- A turn is **settled** once a later message follows it, so a reroll of the newest reply is never learned automatically.

## Triggers, batching, and progress UI

Learning wakes at room entry and after each reply:

- **Automatic learning:** asks once the shared turn count ("몇 턴마다 배울지(턴)") of settled turns is waiting, unless "자동으로 배우기" is off.
- **Manual learning ("지금 배우기"):** learns everything waiting, including the newest turn, minus the newest turns held back by "지금 배우기에서 최근 제외(턴)". When finished, it reports how many requests it made and how much it stored.
- **Batch size cap:** a manual batch asks about 4 turns; an automatic batch asks about the shared turn count. Either shrinks when the batch exceeds 12,000 code points. A single turn over 12,000 code points blocks the room and says so.
- **Draining:** a wake keeps asking one batch after another while a full batch waits, so turns that settle while the model answers are caught up without waiting for another reply. It stops at the second unusable answer in a row (see [Unusable answers](#unusable-answers)), or when the chat's settings, the model, or an import restarts the room.
- **In-chat pill:** while the open chat learns (automatically or manually), an outline pill "기억 배우는 중" with a pulsing dot shows at the right end of the chips row above the composer, even when no chip shows or the chat has reminders switched off. It takes no touches and never holds typing or Send. It disappears when the request finishes or fails, and stays hidden while learning is paused after two unusable answers in a row.
- **Learning page progress:** while a run is active (automatic from its first request), a progress bar fills with learned turns out of total turns to learn (what "지금 배우기" found waiting, or whole batches for an automatic run, marked "자동으로 배우는 중입니다."). The button switches to "멈추기", which cancels the in-flight request, drops its answer, keeps batches already stored, and ends the run.
- **Android notification:** shows "기억 배우는 중" from the tap on "지금 배우기" (before reading history, while the app is in the foreground) or from an automatic run's first request until the last active run ends. Multi-batch runs continue after leaving the chat or app. It names the first chat (and how many others are learning), fills with learned turns out of total turns, and opens the first chat on tap. A wake that asks nothing shows no notification.

## What a request holds and how its answer is checked

Each request contains:

- The instructions, with the player's edit of them ([Prompts](settings.md#prompts)).
- What the room already knows (up to 120 rows with their IDs, and how the characters among them speak to each other; see [Which known rows a request holds](#which-known-rows-a-request-holds)).
- The turn before the batch (as context).
- The batch itself, its lines numbered from 1. The answer refers to a line by that number, and Hyperthymesia maps it back to the message. Message IDs are not sent, since a model can miscopy one.

The draft, Crack's summaries, and cues are never sent.

### Which known rows a request holds

A room that knows up to 120 rows sends them all. A room that knows more sends 120:

1. **The always-on list.** Every memory on it, so the model can take off what no longer matters, then the 5 oldest relationships that neither the model nor the player decided about, whatever the batch is about. A character who left long ago is whom the list is for, and no batch would bring them up. This also fills the list of a chat that learned before it existed, a few characters a batch. Old promises have no such place; a [review](#reviewing-the-stored-memories) reads them all at once.
2. **The 3 newest scenes**, because a time the batch gives, such as "사흘 뒤", may count from them.
3. **Ranked rows, best first.** The room's rows are ranked against the batch and the context turn. With semantic search off, by the words of each row's title and body. With semantic search on, by the chosen encoder alone, on the device or at the cloud pack's connection, without the composer's cutoff.
4. **What each of these rows links to directly**, right after it: the rows its roles name, such as who took part in a scene or whom a promise binds, and a promise together with its phase.
5. **The rows the story changed last**, for the slots left.
6. **How the characters among these speak to each other**, beyond the 120, since the model would report it anew if it did not see it.

A promise and its recorded phase go together or not at all, so a request never tells a promise without whether it was kept, or a phase without its promise. A promise with no recorded phase is told alone.

A room with semantic search on never ranks by words. Rows without a vector (those not encoded yet, and the rows that are no entries, such as a promise's phase or a promise that was kept) come only by a link or as the newest. While the encoder cannot encode (paused, failed, or a failed cloud request), nothing is ranked, the request holds the newest rows, and no other connection stands in for the encoder. Other chats' rows are never ranked or sent. A batch still makes one generative request.

The model returns observations per line plus a short Korean summary (one or two sentences) for the change history. Before storing, Hyperthymesia checks every observation. One that fails any check makes the whole answer unusable. Standard one-shot learning then asks once more and tells the model why (see [Unusable answers](#unusable-answers)); agentic learning refuses the submission with the reasons, so the model fixes it in the same run (see [Agentic learning](#agentic-learning)):

- Every line of the batch is listed once, in order, by its number.
- Each excerpt appears in its line, allowing for differences in whitespace, line breaks, and quote marks.
- Links reference only nodes known at that line and of the kind the role takes.
- A state has its value, and a promise's phase only moves forward.

An observation that exactly repeats an earlier one of the answer, a state that says what is already held (for a relationship or how one speaks to another, in the same sentence), and a line with an empty list of observations are all valid and store nothing.

When the model says a line establishes a known row again by its own words, the excerpt is added to the row as one more source and nothing the row says changes. A line that merely mentions the row adds nothing. A second event or an added detail is stored as new, never folded into an old row; only a state and [a character who changed](#characters-who-change) are written again. The memory page lists every source under "근거" in the order of their messages.

The model may report `entity`, `scene`, `promise`, `state` (`held_by`, `located_in`, `relationship`, `address`, `phase`), and `report`; `rule` stays the player's. There are no secret entries: every learned row is an ordinary entry the AI may be reminded of.

### When something happened

A memory is read long after the lines it is from, so the request tells the model to write times that stay right. All of it is the model's reading of the text; the code checks no wording. The rule belongs to the part of the request that is always sent, so it also holds with the player's own prompt.

- **Dates first:** where the story dates its scenes, such as in a header, a scene is stored with its date, and "내일" on "3월 8일" as "3월 9일". No year or date is added that the story does not settle.
- **Else counted from an event:** "내일 등대에서 만나자", said at the festival, is stored as "진은 축제 다음 날 등대에서 윤과 만나기로 했다". Once time has passed since the event, the memory says how much, as in "결혼식 열흘 뒤 시장에서 약속한 다음 날".
- **Carried on:** a time holds for the scenes after it until the story moves to another. A move that no other scene tells is stored as a scene, such as "축제가 끝나고 사흘이 지났다".
- **Uncertain:** without an event to count from, the memory says no more than the story does. The model is told to make up no date, and the phone's clock is never sent.
- **Flashbacks:** what a flashback, a memory, or a dream shows has its own time.
- **Earlier memories** keep their text. One learned as "내일" stays so until the player edits it or the chat is learned again.

### Characters who change

An entity is who someone is, so a story that changes them changes it. When the model says a line changed a known entity for good, such as whom they now trust and why, the entity gets a new version with the sentence the model wrote, at most about 60 characters, that starts with their name and names the cause.

- **Same memory:** its links, its place on the always-on list, and the words it is found by stay. "기억 변경 기록" shows it as "바뀜" with the former text.
- **Deleted messages:** the new version cites the line that changed them, so deleting that message gives the former version back. A later version keeps what it repeats of an earlier change, even once the message of that change is deleted, until the next change.
- **When Crack forgets:** the request tells the model that a character who acts as if past events never happened, without a reason in the story, has not changed. Only the model judges that.

### How characters speak to each other

Crack's AI forgets how a character spoke once they leave the story for a while. So the model also reports, as `address`, what one character calls another and whether in 반말 or 존댓말.

- **One memory for each direction:** how 윤 speaks to 진 is apart from how 진 speaks to 윤, and from what either feels (`relationship`).
- **From the first time:** the model reports it when a line first shows it, also when it never changed.
- **Conditions and changes:** one sentence holds every way that still holds, such as 존댓말 at work and 반말 alone. A lasting change writes it again, and "기억 변경 기록" keeps the former one.
- **What changes nothing:** a name used once in anger, as a joke, or while playing a part, one someone only asks for, and what others call them. Only the model judges that.
- **When it goes with a message:** [while recall finds both characters in the draft or the AI's last replies](recall.md#how-the-characters-of-the-scene-speak), in a space apart from the always-on list, where the model cannot put it.
- **Chats that learned before:** new turns fill it in as they show it, and a [review](#reviewing-the-stored-memories) reads the older messages for it.

### The always-on list

The same answer marks the memories that go with every message ([Recall](recall.md#the-always-on-list)). It costs no request of its own, only the tokens of its rules and marks.

- **The model decides** which memories: the characters the story changed, the promises still open, and any other fact that would make the story go wrong if it were forgotten, such as a lasting injury, fear, secret, or rule. It leaves out what happened once and changed nothing. It gives only what goes on or comes off. A chat that learned before the list existed gets it too, from the relationships it knows.
- **How much it holds:** the list has no size limit, and each request, a review's too, says so. Which of its memories go with a message is decided [when one is sent](recall.md#choosing-by-the-scene). A list made under the former limit of 300 or 600 characters grows as new facts are learned. For the older facts it left out, run a [review](#reviewing-the-stored-memories): a batch rarely marks a fact its lines are not about.
- **The code checks** that the memory is known and that the player did not decide about it. A mark that fails is left out with a log entry, and the rest of the answer is stored. In agentic learning, `submit` says which were left out and why.
- **The player's own.** What the player put on with "늘 붙이기" or took off with "목록에서 빼기" stays so. The request tells the model which those are (`list=player` and `list=removed`).
- **One mark each.** A mark (`pinned:<memory>`) holds through every change of its memory and goes with it. Marks are part of the room's chain, so a rewind takes them back and a fork inherits them.

### Reviewing the stored memories

A batch rewrites a character only on a line it reads, and a chat that knows more than 120 rows shows it only some of them. So a chat with a long history keeps old characters as they first were, and its list lacks old promises. "기존 기억 다시 살펴보기" on the learning page brings one chat up to date when the player presses it.

- **What it reads:** every learned row once, in the order of the story, 100 a request, besides the rows those link to and the ones on the always-on list. A promise comes with its phase. Each row, also one a tool gives, comes with the number of the newest message it rests on, also one that only confirmed it, so the model can tell which of two is later. Turns that wait go on waiting.
- **How characters speak:** after the rows, it reads again the messages the chat learned before Hyperthymesia kept [how characters speak to each other](#how-characters-speak-to-each-other), about 40,000 code points a request, for that alone. What later turns taught stays as it is, and a character without an entity is left out. A model without tools is asked once more to correct the entries that fail a check, and those that pass are kept either way. Once a review has finished, those messages count as read, also when they showed nothing, and no later review sends them. That is kept with each checkpoint, so a fork, a rewind, and deleted messages follow it. A chat whose checkpoints are from before it was kept has its messages read once more. Nothing else is learned from messages again, so whatever else the learner never stored stays missing.
- **What the model decides:** the new sentence of each character the stored facts show changed, naming the facts it rests on, and what goes on the always-on list or off it. When facts disagree, the one from the later message holds, unless it tells of the past, as a flashback does. The code keeps no time within the story, so only a fact's own words, with a date if they give one, tell the model that it is a flashback. With tools it may look at facts from after its part. What it decided in one request shows in the rows of the next, and the last leaves everything as it should stay. Of the rows, it adds no memory and changes no promise's phase.
- **Times:** a new sentence gives a time as the facts do: by its date when they give one, else counted from an event it names ([When something happened](#when-something-happened)).
- **What the code checks:** a character is a known entity whose sentence the player did not write (직접 고침), and the facts it rests on are ones the model was told. Marks are checked as a batch's are. An entry that fails is left out by itself, with a log entry.
- **Evidence:** the new sentence takes the excerpts of the facts it rests on, for a character the same review rewrote those of the new sentence, and counts as recent as the newest of them or of the former sentence, so it goes back to the former one once all of their messages are deleted.
- **How it is stored:** all at once after the last request, as one checkpoint that covers the same messages as the learned batch before it. A rewind of turns learned later goes back to it and keeps it; an edit of a message learned before it takes it back, and the player may review again. A fork that copied all the messages learned by then starts with it. Existing forks stay as they are. When nothing changed, "기억 변경 기록" shows no step.
- **When it stores nothing:** the player pressed "멈추기", an answer could not be used twice in a row (once with "에이전트 학습", whose run fixes its own answer), or the chat or its memories changed while it ran. None of this pauses learning.
- **Ways of learning:** it needs "대화에서 배우기" on and asks the learning connection and model, whether the chat learns by itself or only by "지금 배우기". With "에이전트 학습", each request is a run with `read`, `search`, `messages`, and `submit`, without a limit on requests. The player's edit of the learning prompt goes along.
- **Progress:** the page counts the requests, the notification reads "기억 다시 살펴보기 1/6", and a learning wake waits until it ends.

### Unusable answers

In standard one-shot learning, an answer is unusable when it is not the requested JSON, skips a line, or holds an observation that fails a check, however many of its other observations pass. It stores no change and no summary, and the batch stays waiting at the last checkpoint.

- The wake then asks about the batch once more, respecting an edit, a stop, or learning turned off in between. This costs one more generative request; a batch whose first answer passes still makes one.
- That request is the same one with the refused answer and the reasons at its end, and asks for the whole corrected answer. The reasons name each failed observation by its line and place. An answer that is not JSON goes along in the same way.
- The batch is asked about afresh, without the refused answer, when the chat, the memories, the prompt, or the model changed in between, so that the request is no longer the same. So it is when the answer was empty, or when it and the reasons exceed 30,000 code points, since a cut answer would be one the model never gave.
- The corrected answer passes the same checks as any other, whole or not at all. The code does not judge whether it kept the observations that passed.
- After two unusable answers in a row, the room pauses until the player runs "지금 배우기" (the learning page explains the pause). A refused answer is held in memory only, for the request that corrects it, and is never stored.

### Changes while the model answers

- When the player changes a memory or a rule collection while a request is out, its answer is dropped, since it was asked for with the memories as they were. The wake asks again at once, which costs one more request per change and counts as no unusable answer.
- When a message of the chat changes instead, "지금 배우기" asks again at once and still learns everything waiting. An automatic wake leaves the turns to the wake that the change brings.

## Agentic learning

With "에이전트 학습" on, each batch is one run of a model that calls tools on the same learning connection and model, in place of the one request. Batch selection, context, known rows, observation checks, and checkpoint storage stay as above. A submission with an observation that fails a check is refused whole, as a standard answer is, but the model is told which observations failed and why and submits a fixed answer in the same run. A run that ends without an accepted submission does not automatically retry the batch.

The model gets four tools:

- **`search`** (`query`): up to 10 known rows nearest the query, best first, ranked as rows are ranked for a request.
- **`read`** (`ids`, up to 10): those rows with the rows linked to them, such as a key with its holder state and the promise about it.
- **`messages`** (`ids`, up to 10): the earlier messages those rows were learned from, in full and oldest first, without `[OOC 기억]` additions. One call gives at most 6 messages and 12,000 code points, and says how many it omitted. Observations are still taken only for the batch's lines.
- **`submit`** (the answer object): runs the same checks as a one-shot answer and stores nothing. An answer that does not list the batch's lines in order is refused with the first place it goes wrong, such as "expected line 3, received line 4". One that holds an observation that fails a check is refused with every failed observation, by its line and place in that line's list, and its reason. A submission accepted earlier in the run stands.

When the run succeeds, the last accepted answer is stored. A run that fails or hands in no accepted answer stores nothing and counts as an unusable answer, and a run the player stops stores nothing. A run has no request-count limit: it continues until the model finishes, a request fails, or the run is cancelled. The per-request timeout still applies. The plugin log records how many requests it made and how many tool calls ran.

## Alternate histories

Before learning, a wake compares the chat's messages with what was learned from them to find where the chat was rewritten.

### Rewinds and edits

- When a learned batch no longer matches (a message was edited, deleted, or replaced by a reroll), the room goes back to the last checkpoint that still matches and learns again from there. "기억 변경 기록" shows this as "대화 되감기" with the undone batches, edits, and changed entries. An answer that arrives after a rewrite stores nothing.
- Abandoned checkpoints stay while a room's chain or change history reads them (see [Storage and backups](storage-and-backups.md#what-is-deleted)).
- A reply still being written hides messages after it. That is not treated as a rewrite; the wake waits.
- Learned turns after a rewind are asked about again in one wake (every full batch of them), which costs requests.
- Confirming an edit in Crack, of either a reply or the player's own message, wakes the room with the edited text even for a message older than the 12-message re-read window. The room waits until edits and deletions in the chat pause for 5 seconds so a run of them asks the model once after the last.

### Deleting learned messages

Following the player's deletion (`삭제`) of a learned message (reply or player message) does not ask the model, and happens also while the room is paused or its AI connection is gone. Once Crack's server confirms the deletion and edits/deletions pause for 5 seconds:

- If the chat reads as before without the deleted messages, one checkpoint (`지운 메시지 반영`) removes each entry whose newest version cites only messages the chat no longer holds, or restores its newest version that still cites a message it holds (for example, deleting a reply that kept a promise reopens the promise), and covers the chat as it now reads. An entry that cites some deleted messages and some the chat still holds stays, as a new version that cites only the latter, so a memory outlives its first source while another remains and goes with its last. A line that only mentions the memory was never a source and keeps nothing.
- The checkpoint also keeps where the deleted messages were, so every memory learned before counts from its message as the chat is numbered now: in the order of the always-on list, in what learning and a review take as recent, in "메시지 N", and when a tool reads the message. A fork that still holds the messages keeps its own numbers. Messages deleted before this was kept still leave the older numbers as they were; learning the chat again after "이 채팅의 기억 초기화" sets them right.
- A link that pins what its target said, such as what a report is about, holds while the target only loses sources. Any other change to the target ends the link for good, also an edit back to the same text. The change history lists no change for an entry that only lost sources.
- An entry that something staying links to stays.
- If anything else about the chat changed at the same time, the room rewinds as above.

### Forks

A fork is detected from its messages alone because Crack's room data names no parent:

- Copied messages are the prefix at the chat's start whose `chatId` is another chat's. A copied message after one written in the fork shares nothing.
- Among the chats those messages came from, the fork takes the newest checkpoint whose batches match by ID, role, and clean text and end at or before the last copied message.
- A fork that learned nothing inherits the collections the shared checkpoint had on. One that already changed collections keeps its own. Collections the original turned on after that checkpoint are not on in the fork.
- A fork starts with the plugin, reminders, and learning following defaults as any new chat. It checks for a shared checkpoint the first time it is entered with the plugin on, whether learning is on or off, and asks no model for it. Until then, its memory holds no learned entry.
- When no checkpoint matches, the fork learns its own history from the start.

## Not in steps 4 and 5

- Observing edits older than the newest twelve messages without an app restart (outside live confirmed edits).
- Identity links, player corrections across rebuilds, unresolved references kept for review, and splitting a turn too long for one request (such a turn blocks the room).
- A usage log the player can read (each request's token counts go to the plugin's log).
- Cancelling on an account switch (switching plugins or revoking permission cancels the request).
- Watching Crack's branch request for parent and cutoff (messages give the cutoff; parent is never assumed).
- A room without learning permission is not rewound, keeping what it learned until permission returns.
