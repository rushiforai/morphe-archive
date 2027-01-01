# Recall, Composer, and Delivery

This page covers how Hyperthymesia searches memories with `@`, recalls reminders automatically, builds message previews, edits outgoing messages and rerolls, and cleans up after the reply starts.

## Search and `@` mentions

Entries are found by the words of their titles, bodies, and cues:

- Hangul words are compared by their first two syllables, which survive Korean particles (`열쇠를` and `열쇠로만` both yield `열쇠`).
- Latin words and digits are compared whole from three characters on.

Typing `@` at the start of a word searches the room, titles first, by the words of a title or its cues that start with what was typed. Hangul is compared by jamo, so `ㅎ`, `하`, and `하느` all find `하늘`, including while a Korean IME is still composing a syllable. Picking a result replaces the token with a chip.

When an `@` search finds nothing, the bar above the input shows no empty-state text over the chat; a toast reports `@<query>에 맞는 기억이 없습니다.` (or `이 채팅에 켜 둔 규칙이 없습니다.` when the query is empty and the chat has no rules).

The `@` button sits next to Crack's shortcuts `(/)` button in an opted-in story chat. The result list shows every match and scrolls past about four items. Chips show only in a chat that sends reminders: one that uses Hyperthymesia and has it switched on under "붙일 내용과 순서" in its settings, as it is at first. A chat that used Hyperthymesia without attaching anything, from when that was a switch of its own, has it off there until the player turns it on, or turns "이 채팅에서 사용" off and on. Tapping a chip opens the entry's details as the memory page shows them, the exact sentence it adds, and why it is there: an `@` pick, the draft's words it matched, the reply's words it matched, or the recalled entry the graph links it to.

## Automatic recall

Automatic recall runs 150 ms after the last edit to the draft.

### Word matching (when semantic search is off)

- An entry needs at least two of the draft's words, not counting relative time words (such as `오늘`, `내일도`, `아까는`) or everyday generic words (such as `있는`, `확인하자`, `무슨`).
- Among entries that answer to the same words, only the best-ranked entry wins. A tie recalls none so the player can pick with `@`.

### Semantic search (when a model is chosen)

When a semantic search model is turned on in the shared settings, semantic search replaces word matching in automatic recall and never falls back to it, except that [the characters of the scene](#how-the-characters-of-the-scene-speak) are always found by name. Every entry above the model's cutoff among those that have a vector is recalled through the same checks, nearest first, with what the graph links to them, and nothing else is recalled by the draft's words. An entry without a vector yet is not recalled, and a draft or reroll message that cannot be encoded recalls nothing but how the characters it names speak. `@` search stays by words. See [Semantic search](semantic-search.md).

### While recall is pending

- A reminder that already shows stays in place while semantic search works on the newer draft, and goes once the answer says it no longer applies.
- How the characters speak is found by name, so it waits for no semantic search: it shows, and goes with a message, as the newest rested draft has it.
- Any other reminder found by words does not stay while semantic search runs, and none stays into the next message, into the edit of another message, or past a change to a recall setting.
- A message takes only what was worked out for its exact text. If Send's 2 s run out first, it goes out without the reminders that still wait, although their chips showed.

### Coverage and freshness checks

Every automatically recalled entry passes these checks:

- An entry whose statement the draft, the last exchange, a reply recall searched, or a Crack `shortTerm`, `relationship`, or `goal` memory already holds is left out. Long-term memory does not count as already said.
- A learned entry whose every cited message is among the chat's six newest is left out because Crack's model still reads those messages with the reply.
- A promise that was kept or dropped is left out.

A message not learned from yet never holds an entry back, so a scene that only shows what an entry explains still recalls it. An entry such a message changed is recalled as it was until the chat learns the message. The block's note therefore says that the recent chat wins where the two differ.

### Graph links

What a draft recalls also brings what the room's graph links to it:

- An entry the draft speaks of brings the states, open promises, scenes, and reports one role away from it in either direction (for example, a draft about a key brings who holds it and what was promised about it).
- An entity also counts as spoken of when an entry linked to it answered the draft's words.
- Links are followed one step only, never to an entity (who takes part in something does not make their description relevant).
- A link to what an entry said at the time (what a report is about, the reason for a relationship) is followed only while that entry still says it.
- A draft gets every linked reminder, after the ones the draft and [the AI's last replies](#recalling-by-the-ais-last-replies) recall directly, so where space is short a link never takes that of a direct match, unless [the reply needs it more](#ordering-what-was-found-by-the-draft): states and promises first, then scenes and reports, and within each those that share more with the draft, then the ones written later.
- Each linked reminder passes the same checks as every automatic reminder and takes its place in the same preview.
- An entry that is a pick, was removed, or was just said still brings its links.

### AI search queries

With semantic search and "고급 설정 → 의미 검색 → AI로 검색문 만들기" on, a chat that sends reminders asks a model to resolve references and separate the draft's topics. It sends the draft without the active `@` search and up to six preceding messages, even when the original search finds nothing. It waits for the ordinary semantic searches and another 600 ms of rest. A new edit cancels the request.

The learning model writes the queries, with its reasoning setting, until the player picks [another connection or model](settings.md#shared-settings-screen) for them. A picked model has its own "검색문 추론 강도". It starts at the "low" level, so that the queries come soon and cost little. One without that level, such as DeepSeek's, starts without thinking. Nothing limits how long an answer may be, thinking included, but a request that takes more than 15 seconds is given up.

The selected encoder searches the original draft and the additional queries. Each memory keeps its highest score, with the same cutoff and no limit on matches. The two recent replies still contribute their own results. Send never waits for the extra searches. A failed or unusable answer leaves the original results in place, and no other model or connection is asked. The chat keeps its last rewrite in memory for the same draft and context, including a reroll. The switch leaves word matching, the always-on list, reply checks, learning and indexing alone.

### Ordering what was found by the draft

A chat with hundreds of memories can recall far more than fits. Unless AI search queries are active, a decision model puts first what the reply to the draft needs when there is a decision connection. That includes linked memories, since a link is followed whether or not the draft touches its other end:

- **When it asks:** once semantic search has answered and the draft has rested 600 ms past the usual 150 ms (750 ms total), and only in a chat that sends reminders when not all that was found fits. What the player took out of the message counts as gone. Typing again cancels the request, and so does a change after which all of it fits. It needs a connection with a Decisions API (a Gemini or OpenAI API key, an OpenAI-compatible server, or OpenRouter): the shared "판단 모델 연결", or when that is left as "AI 학습 연결과 같음", the learning connection. The request uses the chosen model when valid for that provider, or else the connection's default.
- **What it asks:** one request with the six newest messages and the draft after them, and one yes-or-no question for each memory found, by the same criteria as [the always-on list](#choosing-by-the-scene). Each question takes about 160 input tokens, and nothing limits how many one request asks, so one can run into the connection's rate limit.
- **What the answer does:** everything found is ordered by its score, surest first, whether the draft, a reply, or a link brought it. It drops nothing, so a memory it scores low still goes when there is space. `@` picks and memories asked for from a continuity flag stay ahead.
- **No wait:** the chips show the usual order until the answer is there, and Send never waits for it. A message sent before the answer, about 750 ms plus the model's time after the last key, goes in the usual order. So does one whose request fails (10 s timeout), or that found a memory without a score yet.
- **Suggested replies and rerolls:** a suggested reply goes in the usual order, since nothing was asked about it. A reroll uses the answer about its message when this session still has it, and asks for none.

### Recalling by the AI's last replies

Hyperthymesia also recalls by the story's two newest replies, so a short reply like "물론이지" to "내가 준 황동 열쇠, 기억나?" still brings the key, and so does the message after it. Nothing limits how many they bring. What the newest reply brings goes before what only the one before it does, unless [a decision model orders them](#ordering-what-was-found-by-the-draft):

- With word matching, a reply's words recall as a draft's do, after what the draft recalls directly and before what is linked, never for words that the draft's own reminders or the newer reply's answer to, with nothing linked but [how the characters they name speak](#how-the-characters-of-the-scene-speak).
- With semantic search on, the replies are searched by semantic search instead (on the device or in the cloud, never falling back to words), bringing every entry above the cutoff that nothing before it recalled, nearest first and in the same place, with nothing linked, and nothing when they cannot be encoded. [How the characters they name speak](#how-the-characters-of-the-scene-speak) comes by their words all the same. Both go in one request, sent when a reply finishes, or with the first draft in a chat just opened, so Send rarely waits for it.
- The replies are read from the chat as it is now, so one that was edited, deleted, or rerolled away recalls nothing.
- A reroll searches the two replies before the message it answers.
- A chip or pill names the reply's words it matched (or the reply source when matched by semantic search).

## The always-on list

Recall works from what the player writes, before anyone knows whom or what Crack's reply will bring up. So a chat also keeps a list of its memories, "늘 붙는 기억", that goes with every message whatever it says, as far as it fits: how a character who left has changed, which promise is still open, and any injury, fear, secret, or rule the story must not forget.

- **What is on it:** ordinary memories, in their own words as they read now: the characters the story changed, the promises still open, and other lasting facts. An edit or a later turn that changes the memory changes what goes. It leaves with the memory, and once a promise is kept or dropped.
- **Who puts them there:** the learning model, in the same request that learns a batch ([The always-on list](learning.md#the-always-on-list)), and the player with "늘 붙이기" or "목록에서 빼기", which the model never undoes. Nothing is asked while typing or sending, so the list adds no wait. The list has no size limit; only what fits goes with a message.
- **When it goes:** with any text that is not empty, including suggested replies and rerolls, wherever reminders may be sent. A chat that learned nothing has no list.
- **In what order:** the player's memories, the one put on last first, then those of the model's that [the scene needs](#choosing-by-the-scene), then the rest of the model's, the one the story changed last first.
- **What it skips:** the coverage and freshness checks. A memory may repeat what the last messages say, but not a reminder the same message already holds, and one the player removed from the message stays out.
- **Its note:** the lines follow one of their own, `(아래는 설정 이후 달라진 현재 상태로, 설정보다 우선. 등장할 때만 반영하고 없는 인물·일을 먼저 꺼내지 말 것. 최근 대화와 다르면 대화가 우선)`, because Crack's AI could else bring up whoever the list names.
- **Its chip:** one, "늘 붙는 기억 N개", stands for all of them. Tapping it shows them; removing it leaves the list out of that message only.

### Choosing by the scene

A list too long for a message would leave out the oldest memories, which are the ones a returning character needs. So a decision model puts first what the scene needs:

- **When it asks:** once a reply is there, also in a chat just opened, and only in a chat that sends reminders whose list is longer than 600 code points. It needs a decision connection, found as for [ordering by the draft](#ordering-what-was-found-by-the-draft).
- **What it asks:** one request with the six newest messages and one yes-or-no question for each memory the model put on the list, by criteria the player may change ([Prompts](settings.md#prompts)). Each question takes about 160 input tokens. What the player put on goes first anyway and is not asked about.
- **What the answer does:** memories scored at least 0.5 go first, surest first. The others still fill the space left, because nobody can tell who comes back without warning. It adds no text and takes nothing off the list.
- **No wait:** Send never waits for it. Until the answer is there, when it fails (15 s timeout), or without a decision connection, the list goes in its own order. A failed request is not repeated for the same reply, and no other connection is asked.
- **Which reply it belongs to:** the reply as it reads. An edited or rerolled reply gets a request of its own, and memories learned since are asked about then. A reroll, or an edit of the newest message, goes by the answer about the reply before that message, if this session asked about it.

## How the characters of the scene speak

Crack's AI forgets how a character spoke once they left the story for a while. So [what each calls the other and in which tone](learning.md#how-characters-speak-to-each-other) goes with a message while the characters are in the scene or the draft brings them into it. It has a space of its own, apart from the reminders and from the always-on list.

- **Who counts:** the characters named in the draft and in [the AI's two newest replies](#recalling-by-the-ais-last-replies). Everyone else's lines stay out, also when there is space for them, and are not listed as left out.
- **How they are found:** by the title and cues of the memory of who they are, whether semantic search is on or off. A word of the title is enough, unlike for other memories, and a cue needs all its words, not counting everyday words and those of one syllable. Each word has to be in the text whole, though a particle may follow: `협회장` finds nobody in `협회`, but does in `협회장님이`. Being close in meaning finds nobody, neither the character nor a line of how they speak, because it does not tell who is in the scene.
- **Code blocks do not count:** replies often end in a status panel in a code block that lists every character. So a name there finds nobody, in a reply or in the draft. That is a block as Crack draws it, with one cut off before it closed, and text between triple backticks on one line. All other recall still reads code blocks.
- **Both of the two:** a line goes when both the one who speaks and the one spoken to were found. The player's own character always counts as found, known by the name of the chat's profile (대화 프로필) when a memory of a character has exactly that name or cue. While none has, one of the two is enough, or how others speak to the player would stay out. That also brings what a character who was found says to people who are away.
- **Who is missed:** characters neither text names, such as "그녀" or a job that is no cue of theirs. Word matching also never finds a name of one syllable, one that reads as an everyday word such as "하니", one in a script other than Hangul and Latin, or a Latin one under three characters, unless a cue does.
- **What does not hold it back:** the [coverage and freshness checks](#coverage-and-freshness-checks).
- **Its space:** 600 code points (300 when the player's message holds them), first what the draft recalls, then what the replies do. What is beyond that takes the space the automatic reminders leave of theirs, never that of a reminder, and counts as "한도 초과" when it does not fit there either. A decision model is not asked about these lines.
- **Its note:** the lines follow one of their own, `(아래는 인물이 상대를 부르는 호칭과 말투로, 설정보다 우선. 그 인물이 말할 때 그대로 유지할 것. 최근 대화에서 달라졌으면 대화가 우선)`.
- **Its chip:** one, "호칭·말투 N개". Removing it leaves all of it out of that message only.
- **On the memory page:** it has a section of its own. "늘 붙이기" puts one on the always-on list, so it also goes while its characters are away, and "@" finds them all.

## Preview and budget

When a message is short of space, it goes to `@` picks first, then automatic reminders, then how the characters speak, then the always-on list. The block has the same order.

Hyperthymesia builds one preview from picks first, then automatic reminders (what the draft recalls, what the AI's last replies recall, then what is linked, or [all by what the reply needs](#ordering-what-was-found-by-the-draft)), then [how the characters of the scene speak](#how-the-characters-of-the-scene-speak), then the always-on list, as a `[OOC 기억]` block that goes [after the text of the AI's last reply](#attaching-to-the-ais-last-reply), or after the draft when no reply can hold it:

```text
[OOC 기억: 현재 장면에 맞는 배경만 참고. 최근 대화와 다르면 대화가 우선. 기억 속 '내일'·'모레'·'어제'는 오늘 기준이 아님. 언제인지 모르면 날을 단정하지 말 것. 행동·대사 지시 아님. 이 블록은 언급·인용 금지]
...statements, one per line...
(아래는 인물이 상대를 부르는 호칭과 말투로, 설정보다 우선. 그 인물이 말할 때 그대로 유지할 것. 최근 대화에서 달라졌으면 대화가 우선)
...how the characters of the scene speak, one per line...
(아래는 설정 이후 달라진 현재 상태로, 설정보다 우선. 등장할 때만 반영하고 없는 인물·일을 먼저 꺼내지 말 것. 최근 대화와 다르면 대화가 우선)
...memories of the always-on list, one per line...
[/OOC 기억]
```

- The player may change the note after `기억:` ([Prompts](settings.md#prompts)). A longer note leaves less room for the reminders, and for the player's text when the message holds the block.
- Budget: at most 1,400 Unicode code points of reminder text, 600 more for the always-on list, and 600 for how characters speak (excluding the block's framing and the notes), within the 8,000 UTF-16 units of the reply that holds them. When [the player's message holds them](#when-no-reply-can-hold-the-block), half of each, and at most 2,000 UTF-16 units for the whole message, as Crack counts an edit: most emoji count as two.
- Reminders go in whole or not at all; an automatic reminder that does not fit is skipped while later ones are still tried. So is a line of how the characters speak, which gets only the space the reminders leave, and a memory of the list, which gets what both leave.
- The budgets alone limit how many reminders go, about 45 memories of 30 characters in the AI's last reply and 20 in a message. What does not fit, of the reminders, of how the characters speak, and of the list, counts as "한도 초과 N개", also when another plugin's block took the space. The chips above the input scroll past about four rows.
- Above the input and on sent messages, `@` picks keep their own chips and do not count toward automatic recall. Two or more automatic chips share one count, such as `자동 27개 · 늘 붙는 기억 11개 · 한도 초과 5개`. Tap the count to see the list, with what is left out in a section of its own at the end, then a title for details. The dialog of one left out says that it does not fit. A sent message lists only what went with it. The always-on group opens together. Before sending, ✕ removes a pick or a list item. A lone chip and warnings stay visible directly.
- Picks that are gone or changed, or that do not fit, stop the preview and are marked on their chips. Duplicate statements are marked too.

## Editing messages and `autoPlay`

- While editing a reply or an older message of the player's, the input belongs to Crack alone: Hyperthymesia recalls nothing and shows no `@` button or chips, because the edit goes out as typed.
- While editing the player's **newest** message in a chat that sends reminders, the input works like a new message: the `@` button sits next to Crack's cancel button, chips start from the message's `@` picks, and recall runs against the chat as it was before that message.
- Confirming waits for pending recall as Send does, then confirms the text the input holds with what was worked out for that exact text. Picks become what the message holds once Crack stores the edit (or at once if the text is unchanged, for which Crack stores nothing); a refused edit keeps nothing.
- Pills then show those reminders, and the next reroll of its reply receives its picks and recalls again without entries the player removed while editing. Later edits start without those excluded entries; an `@` pick brings one back. Invalid picks hold Confirm with a toast, as they hold Send.
- When the player's newest message has no reply (for example after deleting the reply), Crack offers no reroll; pulling the list or tapping ▶ on an empty input sends `autoPlay`. Hyperthymesia holds `autoPlay` and attaches reminders as for a reroll when the chat's last message is the player's. An `autoPlay` following a reply goes out at once.

## Send, suggested replies, rerolls, and delivery

Typing reads only what is in memory, besides semantic search and the ordering by a decision model. Send also waits for the block to be written to the AI's last reply.

- **Send:** in a chat that sends reminders, the send button forces pending recall and semantic search to run at once and waits up to 2 s before sending with whatever has answered by then. Send uses the manual picks, plus automatic reminders only when worked out for the exact text sent. In any other chat messages go out as typed immediately, and the input shows no chips.
- **Suggested replies:** tapping one of Crack's suggested replies bypasses the input, so the tap waits up to 2 s while Hyperthymesia recalls for the suggestion's text (by words and semantic search alone, without a decision model). The sent message carries only what the suggestion recalled, leaving the draft's picks and reminders untouched, and its row shows them as pills.
- **First-chunk cleanup:** the `[OOC 기억]` block stays on Crack's server until the answer starts. On its first chunk containing text (or when it finishes without one), what holds the block is written again without it, keeping the blocks of other plugins. The player is told when the block could not be taken out. Until then the row (and Crack's edit/copy) shows the reply or message without the block. A block left behind by a failed edit stays visible.
- **Rerolls:** before a reroll leaves Crack, it is held while Hyperthymesia recalls for the newest user message and the block is written where a send's would be (about 0.6 s on device), and it is taken out at the first piece of the new reply. Recall for a reroll never touches the composer draft. Original picks are reattached only while the room still holds their entry at its current revision; if one is gone, the reroll goes without reminders and shows the toast for left-out picks. In a chat that sends no reminders, rerolls go out immediately with no edit, and a reroll without reminders leaves its message's row without pills (unless the message still holds a block).
- **Pills:** a sent message's row shows the reminders its newest reply was written with, between its top divider and text (novel layout), or above the player's bubble on its side (bubble layout / 말풍선). Pills persist across restarts. A fork made in this app keeps the pills of the messages it copied, as they were when it was made: a later reroll or edit in one chat leaves the other's pills alone, and editing or rerolling a copied message starts from the picks it was sent with. When the fork was made from a reply that had been rerolled since, the message it answers shows none, because the plugin keeps only what the newest reply was given. Forks made outside this app, or before the plugin kept their pills, show none on copied messages. Tapping a pill opens the same dialog as a chip.

### Attaching to the AI's last reply

The `[OOC 기억]` block of a message goes after the text of the reply before it on Crack's server, as RE-Member's recalled memories do, and the message goes out as typed. It moves everything a message carries: `@` picks, automatic reminders, how the characters speak, and the always-on list.

- **When it leaves:** at the first piece of the answer. The chat never shows the block in the reply, and learning, recall by the reply, and the continuity check read the reply without it.
- **Limits:** a reply has more space than a message, so it takes twice what the player's message may, for sends and rerolls alike:

  | Limit | In the last reply | On the player's message |
  | --- | --- | --- |
  | Text of picks and automatic reminders, in code points | 1,400 | 700 |
  | Text of how the characters speak, in code points | 600 | 300 |
  | Text of the always-on list, in code points | 600 | 300 |

  What is recalled, and how, is the same in both places.
- **Space:** a reply is made at most 8,000 UTF-16 units long. Wiki index's text goes in first, then the blocks of RE-Member and Hyperthymesia in the chat's priority order (Hyperthymesia first unless the player moved them), each in the space left. When Hyperthymesia's block does not fit, the always-on list gives way first, then how the characters speak, then the automatic reminders from the last one, though a shorter one may still fit. Picks go in all together or the block goes [into the message](#when-no-reply-can-hold-the-block). Each block leaves only with its own record, so none takes another's text with it. How much the reply leaves is known only as the message goes out, so the chips do not show what that leaves out.
- **Pills:** the player's message shows them as before, once Crack stored it.
- **Suggested replies:** what the suggestion recalled goes in the last reply too.
- **Rerolls and `autoPlay`:** the reply before the player's message holds the block again, never the reply being replaced, and the message is not edited. A repair from the continuity check does the same. When Crack refuses the reroll, the block leaves the reply at once.
- **When writing to the reply fails:** when Crack refuses the edit, its answer is lost, or it takes over 5 s, the message or reroll goes out without reminders, its row shows no pills, and a toast says so. Nothing is attached to the message instead, because the reply may hold the block all the same.
- **When the message fails:** the block leaves the reply when Crack refuses the message. After the app was closed, it leaves when the player opens the chat again.

#### When no reply can hold the block

The player's message holds the block when what comes before it is no reply (as in a chat without an opening message, or after a reply that failed), or when the reply has no space for the picks or for any reminder. This goes for sends, suggested replies, rerolls, and `autoPlay` alike.

- **Limits:** those of the player's message: 700 code points of picks and automatic reminders, 300 of how characters speak, 300 of the always-on list, and 2,000 UTF-16 units in all. What goes is chosen anew from what was recalled, without waiting for a decision model.
- **Never in both places:** a block an earlier message left in the reply is taken out first. When that fails, the message goes out without reminders and a toast says so.
- **Pills:** they show what the message held. The chips above the input show what the last reply would take, since the reply is read only as the message leaves.
- **Picks that fit in neither place:** when the picks would not fit in the message, the send button first reads the last reply, for up to 3 s. If that cannot take them either, it holds the message with a toast, keeping the draft and picks. When the reply cannot be read in time, the message is not held.
- **What cannot be held:** a reroll, an `autoPlay`, and a message whose reply lost its space after the button looked, as to Wiki index's text, go out without reminders, and a toast says so. So does a message with no space left for any automatic reminder.

### When delivery runs into problems

- Picks that do not fit or went stale: the send button holds the message, keeping the draft and picks as they are, with a toast explaining why, until the player removes or repicks. The hold is on Crack's send button because Crack clears its input before the socket sends. A send reaching the socket another way goes out as typed with a toast saying the picks were left out. A chat that does not send reminders is never held.
- Crack refuses the message (too long, or a reply still being written): picks and removals return to the draft, which Crack keeps.
- Stored message does not match the exact text sent: left alone.
- Cleanup edit fails: the reminder stays in the message, and a toast says so.
- No reply comes, or the app stops before cleanup: the reminder stays until the chat's next reply or next message, when it is taken out, also after a restart. Until then the chat keeps showing the message as typed.
- The player changed or deleted the message before the reply started: it is left as they made it.
- Writing the block for a reroll fails: reroll goes out without reminders, and a toast says so. If Crack refuses the reroll, the block is edited back out at once and the record stays as it was.
- Reroll answers the chat's newest user message (under Crack's reroll button). If newest messages cannot be read, the reroll goes without reminders and logs why.

## Not in step 2

Although the design describes them, the current plugin does not yet include:

- Recall from recent turns (only the draft and the AI's two newest replies are searched).
- Following roles a second step.
- Conflict checks against Crack's memory.
- Reminders that go only together, such as a lock's rule with who holds its key. Each goes or stays out by itself.
- Roles, aliases, or cues on authored rules.
- Observing edits to Crack's summaries.
