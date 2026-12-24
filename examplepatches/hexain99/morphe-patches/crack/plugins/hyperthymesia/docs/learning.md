# Learning and Alternate Histories

Hyperthymesia can ask an AI model to read completed turns in the background, store structured observations as immutable checkpoints, and keep alternate histories (edits, deletions, rerolls, and forks) separate.

## Switches and shared settings

Learning configuration lives in `src/room/learning.ts` and on the shared settings screen:

- **"대화에서 배우기"**: shared switch with a per-chat override under "이 채팅만 따로". It turns on immediately with no dialog. The first time it turns on (from either screen), it starts with the first AI connection and its default model.
- **Shared AI connection, model, and thinking level**: every chat that learns uses the same connection and model, at the level "추론 강도" sets for both ways of learning. Changing any of them on the shared screen restarts any requests under way.
- **"자동으로 배우기"**: shared switch (default on).
- **"몇 턴마다 배울지(턴)"**: shared batch size for automatic learning (1 to 20, default 4).
- **"지금 배우기에서 최근 제외(턴)"**: shared count of newest turns that a manual "지금 배우기" run holds back (0 to 50, default 0).
- **"에이전트 학습"**: shared switch (default off). See [Agentic learning](#agentic-learning).

## Reading and selecting history

- `src/platform/history.ts` reads a story chat's stored messages with their turn fields: all of them once per app start, then the newest twelve on subsequent wakes.
- `src/learn/history.ts` selects the chat's history: the newest listed reply of each turn, without placeholders, and without what plugins added: a message the `chat` plugin recorded with blocks, this plugin's or another's, is read as what the player typed, and otherwise the text an earlier version's `delivery` record holds for the message is taken off.
- A **turn** is a reply with a `parentTurnId` and the messages before it. The opening message is not a turn.
- A turn is **settled** once a later message follows it, so a reroll of the newest reply is never learned automatically.

## Triggers, batching, and progress UI

`src/learn/learner.ts` wakes at room entry and after each reply:

- **Automatic learning:** asks once the shared turn count ("몇 턴마다 배울지(턴)") of settled turns is waiting, unless "자동으로 배우기" is off.
- **Manual learning ("지금 배우기"):** learns everything waiting, including the newest turn, minus the newest turns held back by "지금 배우기에서 최근 제외(턴)". When finished, it reports how many requests it made and how much it stored.
- **Batch size cap:** a manual batch asks about 4 turns; an automatic batch asks about the shared turn count. Either shrinks when the batch exceeds 12,000 code points. A single turn over 12,000 code points blocks the room and says so.
- **Draining:** a wake keeps asking one batch after another while a full batch waits, so turns that settle while the model answers are caught up without waiting for another reply. It stops at the second unusable answer in a row (see [Unusable answers](#unusable-answers)), or when the chat's settings, the model, or an import restarts the room.
- **In-chat pill (`busy` in `src/index.tsx`):** while the open chat learns (automatically or manually), Hyperthymesia gives the `chat` plugin the label "기억 배우는 중". The `chat` plugin draws it as an outline pill with a pulsing dot at the right end of its chips row above the composer (`crack/plugins/chat/src/composer.tsx`), even when no chip shows or the chat has reminders switched off. It takes no touches and never holds typing or Send. It disappears when the request finishes or fails, and stays hidden while learning is paused after two unusable answers in a row.
- **Learning page progress:** while a run is active (automatic from its first request), a progress bar fills with learned turns out of total turns to learn (what "지금 배우기" found waiting, or whole batches for an automatic run, marked "자동으로 배우는 중입니다."). The button switches to "멈추기", which cancels the in-flight request, drops its answer, keeps batches already stored, and ends the run.
- **Android notification (`src/learn/learner.ts`, `src/platform/crack.ts`):** shows "기억 배우는 중" from the tap on "지금 배우기" (before reading history, while the app is in the foreground) or from an automatic run's first request until the last active run ends. It holds the Inject extension's background service so multi-batch runs continue after leaving the chat or app. It names the first chat (and how many others are learning), fills with learned turns out of total turns, and opens the first chat on tap. A wake that asks nothing shows no notification.

## Request and observation contract

Each request (`src/learn/contract.ts`, `src/learn/request.hbs`, `src/learn/prompt.ts`) contains:

- The instructions, with the player's edit of them ([Prompts](settings.md#prompts)).
- What the room already knows (up to 120 rows with their IDs; see [Which known rows a request holds](#which-known-rows-a-request-holds)).
- The turn before the batch (as context).
- The batch itself.

The draft, Crack's summaries, and cues are never sent.

### Which known rows a request holds

A room that knows up to 120 rows sends them all. A room that knows more sends the 120 its batch is most about (`knownRows` in `src/learn/contract.ts`, `src/learn/relevance.ts`), listed in the order the room holds them:

1. **Ranked rows, best first.** The room's rows are ranked against the batch and the context turn. With semantic search off, by BM25 over each row's title and body (`src/store/search.ts`). With semantic search on, by the chosen encoder alone, on the device or at the cloud pack's connection: the lines are split into passages of whole sentences of about 400 code points, and each row ranks by the cosine of its stored vector to the passage it is nearest to (`ranked` in `src/embed/semantic.ts`). This ranking has no cutoff and no limit and reads vectors as stored, so the chat need not be open; the composer's own queries keep their cutoff and their eight hits.
2. **What each ranked row links to directly**, right after it: the rows its roles name, such as who took part in a scene or whom a promise binds, and a promise together with its phase.
3. **The rows the story changed last**, for the slots left.

A promise and its recorded phase take their slots together, whichever of the two ranks, is linked to (such as the promise a report is about), or is newer, and before the other rows the same ranked row links to. Only the one not told yet is counted. When the slots left do not hold both, neither is told and the next row is tried, so a request never tells a promise without whether it was kept, or a phase without its promise. A promise with no recorded phase is told alone. The composer's own limits are separate and unchanged.

Rows that compete for the same words all stay: which of them a line means is the model's to read, and nothing is decided locally. Each row is listed once.

A room with semantic search on never ranks by words. Rows without a vector (those not encoded yet, and the rows that are no entries, such as a promise's phase or a promise that was kept) come only by a link or as the newest. While the encoder cannot encode (paused, failed, or a failed cloud request), nothing is ranked, the request holds the newest rows, and no other connection stands in for the encoder. Ranking only orders rows the room's view already shows, so other chats' rows are never ranked or sent, and the answer is still checked against everything the room knows, not only the rows sent. A batch still makes one generative request.

The model returns observations per line plus a short Korean summary (one or two sentences) for the change history. Before storing, Hyperthymesia checks every observation. One that fails any check makes the whole answer unusable. Standard one-shot learning then asks once more (see [Unusable answers](#unusable-answers)); agentic learning refuses the submission with the reasons, so the model fixes it in the same run (see [Agentic learning](#agentic-learning)):

- Every line of the batch is accounted for.
- Each excerpt appears in its line (matched tolerantly in `locate` for whitespace/line breaks and quote marks). When an excerpt is not in its line as written, a `\n` or `\r` the model spelled out as a backslash and a letter is read as a line break.
- Links reference only nodes known at that line and of the kind the role takes.
- Hyperthymesia assigns IDs itself, finds a state's slot, and moves a promise's phase only forward. A state needs its value, and a move a promise may not make fails the check.
- These checks run before repeats are ignored. An observation that exactly repeats an earlier one of the answer, a state that says what its slot already holds, and a line with an empty list of observations are all valid and store nothing.
- A `match` (`{"id": "...", "relation": "restatement"}`) on an `entity`, `scene`, `promise`, or `report` says the line establishes a known row again by its own words. Only the model judges that, and it is told to leave out a line that merely mentions the row. Hyperthymesia checks that the ID is a row this request told, of the observation's kind, that the observation gives no role the row lacks, and that the excerpt is in the line. A match that passes adds the excerpt to the row as one more source and changes nothing the row says; later observations that use its `ref` link to the known row. A match that fails (an ID the request did not tell, another kind, another relation, an added role, or a state, which is found by its slot) is logged and its observation is stored as new, so a second event or an added detail is never folded into an old row.

The model may report `entity`, `scene`, `promise`, `state` (`held_by`, `located_in`, `relationship`, `phase`), and `report`; `rule` stays the player's. The design's seventh kind, `knowledge` (who knows which fact), is not learned, and the design's secret entries are not kept: every learned row is an ordinary entry the AI may be reminded of.

### Unusable answers

In standard one-shot learning, an answer is unusable when it is not the requested JSON, skips a line, or holds an observation that fails a check, however many of its other observations pass. It stores no change and no summary, and the batch stays waiting at the last checkpoint.

- The wake then asks about the batch once more, as if for the first time: it reads the chat and the settings again, so an edit, a stop, or learning turned off in between is respected, and the request is the ordinary one, with nothing of the answer before or of why it failed. With the chat and the settings unchanged it is the same request. This costs one more generative request and may give different observations; a batch whose first answer passes still makes one.
- A usable second answer commits its own result as one checkpoint.
- After two unusable answers in a row, the room pauses until the player runs "지금 배우기" (the learning page explains the pause). Nothing of a failed answer is kept for repair.

## Agentic learning

With "에이전트 학습" on, each batch is one run of a model that calls tools (`src/learn/agent.ts`) on the same learning connection and model, in place of the one request. Batch selection, context, known rows, observation checks, and checkpoint storage stay as above. A submission with an observation that fails a check is refused whole, as a standard answer is, but the model is told which observations failed and why and submits a fixed answer in the same run. A run that ends without an accepted submission does not automatically retry the batch.

The run's prompt is the standard request, whose instructions say to hand in the answer through `submit` and when to search (`src/learn/request.hbs`). The model gets four tools, whose calls run one after another, so a `submit` counts the rows that a `search` or `read` before it in the same answer told:

- **`search`** (`query`): up to 10 known rows nearest the query, best first, ranked exactly as rows are ranked for a request: by the chosen encoder alone with semantic search on, with no word matching in its place while the encoder cannot encode, and by BM25 otherwise. A row it finds is a known ID the answer may name, and counts as told, so a `match` may name it too.
- **`read`** (`ids`, up to 10): those rows with the rows their roles name and the rows whose roles name them, such as a key with its holder state and the promise about it, and the IDs the room does not know. These rows count as told as well.
- **`messages`** (`ids`, up to 10): the earlier messages those rows were learned from, in full and oldest first, each with its number, role, and the excerpts that support the rows (the memory page's "근거"). The texts are the learned part of the chat as the learner last read it, without `[OOC 기억]` additions. One call gives at most 6 messages and 12,000 code points, and says how many it omitted; a message that no longer holds the excerpt is omitted. Observations are still taken only for the batch's lines.
- **`submit`** (the answer object): runs the same checks as a one-shot answer (`readObservations` in `src/learn/contract.ts`) against everything the room knows and stores nothing. An answer that skips a line or holds an observation that fails a check is refused: the tool call fails with every failed observation and its reason, nothing of that answer is accepted, and a submission accepted earlier in the run stands. For an accepted answer it returns how many changes it would store, how many lines it would add as sources of stored rows, and why a match was not used.

When the run succeeds, the learner commits the last answer `submit` accepted as one checkpoint, under the same stale-history and ticket checks. A run that fails or hands in no accepted answer commits nothing and counts as an unusable answer, and a run the player stops commits nothing. Tools only read and check, so nothing a failed run did remains. A run has no request-count limit: it continues until the model finishes, a request fails, or the run is cancelled. The per-request timeout still applies. The plugin log records how many requests it made and how many tool calls ran. The batch key includes the mode, so an attempt started in one mode never commits after a switch to the other.

## Committing checkpoints

`src/store/facts.ts` commits each batch as one checkpoint with its revisions, roles, excerpts, and cues, only while the room's head, `history_rev`, and attempt ticket match what the request started with. An answer arriving after a rewrite commits nothing.

A further source is an `evidence` row on the revision the room already holds, with its excerpt (`span`) in the checkpoint of the batch that found it. A room reads an excerpt only when the revision's own checkpoint or a checkpoint of the room's chain wrote it (`supports` in `src/store/facts.ts`). So the revision is never rewritten, what pins it stays pinned, a fork made earlier never reads the source, and a rewind to before that batch takes it back. The memory page lists every source under "근거" in the order of their messages.

## Alternate histories

Before learning, a wake compares the chat's selected history with the batches along the room's chain, oldest first. Each batch's `input_hash` chains the hash before it with its messages' IDs, roles, and clean texts, so the first differing batch marks where the chat was rewritten.

### Rewinds and edits

- When a learned batch no longer matches (a message was edited, deleted, or replaced by a reroll), the room's head moves back to the last matching checkpoint (or a new root) with a new `history_rev` and no ticket. The rewind checkpoint records the head it left (`rewound_from`), keeps the releases the room used pinned when the earlier checkpoint differs, and appears in "기억 변경 기록" as "대화 되감기" with the undone batches, edits, and changed entries.
- Abandoned checkpoints stay while a room's chain or change history reads them (see [Storage and backups](storage-and-backups.md#what-is-deleted)).
- A reply still being written hides messages after it. That is not treated as a rewrite; the wake waits.
- Learned turns after a rewind are asked about again in one wake (every full batch of them), which costs requests.
- Confirming an edit in Crack, of either a reply or the player's own message, wakes the room with the edited text even for a message older than the 12-message re-read window (`src/hook/edit.ts`). The room waits until edits and deletions in the chat pause for 5 seconds so a run of them asks the model once after the last.

### Deleting learned messages

Following the player's deletion (`삭제`) of a learned message (reply or player message) does not ask the model (`src/learn/learner.ts`, `src/hook/edit.ts`, `src/store/facts.ts`, `src/learn/history.ts`). Once Crack's server confirms the deletion and edits/deletions pause for 5 seconds:

- If the chat reads as before without the deleted messages, one checkpoint (`지운 메시지 반영`) removes each entry whose newest version cites only messages the chat no longer holds, or restores its newest version that still cites a message it holds (for example, deleting a reply that kept a promise reopens the promise), and covers the chat as it now reads. An entry that cites some deleted messages and some the chat still holds stays, as a new version that cites only the latter, so a memory outlives its first source while another remains and goes with its last. A line that only mentions the memory was never a source and keeps nothing.
- A link that pins what its target said, such as what a report is about, holds through versions that only cite fewer messages: every version of the target after the pinned one, along the room's chain, was written by `지운 메시지 반영` and has the pinned version's title, body, value, and roles (`attached` in `src/store/facts.ts`). Any other version ends the link for good, as before: a player's edit, also of cues alone or back to the same text, a learned change, and a state a deletion puts back to what it said earlier. The change history lists no change for an entry that only lost sources.
- An entry that something staying links to stays.
- If anything else about the chat changed at the same time, the room rewinds as above.

### Forks

A fork is detected from its messages alone because Crack's room data names no parent:

- Copied messages are the prefix at the chat's start whose `chatId` is another chat's. A copied message after one written in the fork shares nothing.
- Copied messages are read without any addition recorded by their original chat, so a block left by a failed cleanup in the original hashes the same in the fork.
- Among the chats those messages came from, the fork takes the newest checkpoint whose batches match by ID, role, and clean text and end at or before the last copied message. It adds one `room` row and copies no rows.
- A fork that learned nothing and has no head inherits the collections the shared checkpoint had on. One that already changed collections keeps its own. Collections the original turned on after that checkpoint are not on in the fork.
- A fork starts with the plugin, reminders, and learning following defaults as any new chat. It checks for a shared checkpoint the first time it is entered with the plugin on, whether learning is on or off: a room without a head that does not learn has its whole history read once to detect a fork and asks no model. Until then, its memory holds no learned entry.
- When no checkpoint matches, the fork learns its own history from the start.

## Not in steps 4 and 5

- Observing edits older than the newest twelve messages without an app restart (outside live confirmed edits).
- Identity links, player corrections across rebuilds, unresolved references kept for review, and splitting a turn too long for one request (such a turn blocks the room).
- A usage log the player can read (each request's token counts go to the plugin's log).
- Cancelling on an account switch (switching plugins or revoking permission cancels the request).
- Watching Crack's branch request for parent and cutoff (messages give the cutoff; parent is never assumed).
- `restore_point` is not created yet.
- A room without learning permission is not rewound, keeping what it learned until permission returns.
