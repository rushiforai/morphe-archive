# Recall, Composer, and Delivery

This page covers how Hyperthymesia searches memories with `@`, recalls reminders automatically, builds message previews, edits outgoing messages and rerolls, and cleans up after the reply starts.

## Search and `@` mentions

Entries are found by the words of their titles, bodies, and cues:

- Hangul words are compared by their first two syllables, which survive Korean particles (`열쇠를` and `열쇠로만` both yield `열쇠`).
- Latin words and digits are compared whole from three characters on.

Typing `@` at the start of a word searches the room, titles first, by the words of a title or its cues that start with what was typed. Hangul is compared by jamo, so `ㅎ`, `하`, and `하느` all find `하늘`, including while a Korean IME is still composing a syllable. Picking a result replaces the token with a chip.

When an `@` search finds nothing, the bar above the input shows no empty-state text over the chat; a toast reports `@<query>에 맞는 기억이 없습니다.` (or `이 채팅에 켜 둔 규칙이 없습니다.` when the query is empty and the chat has no rules).

The `@` button sits next to Crack's shortcuts `(/)` button in an opted-in story chat. The result list shows every match and scrolls past about four items. Chips show only in a chat that sends reminders: one that allowed them and has the plugin switched on. Tapping a chip opens the entry's details as the memory page shows them, the exact sentence it adds, and why it is there: an `@` pick, the draft's words it matched, the reply's words it matched, or the recalled entry the graph links it to.

## Automatic recall

Automatic recall runs 150 ms after the last edit to the draft.

### Word matching (when semantic search is off)

- An entry needs at least two of the draft's words, not counting relative time words (such as `오늘`, `내일도`, `아까는`) or everyday generic words (such as `있는`, `확인하자`, `무슨`).
- Among entries that answer to the same words, only the best-ranked entry wins. A tie recalls none so the player can pick with `@`.

### Semantic search (when a model is chosen)

When a semantic search model is turned on in the shared settings, semantic search replaces word matching in automatic recall and never falls back to it. Only the nearest entry above the model's cutoff among those that have a vector is recalled through the same checks, with what the graph links to it, and nothing is recalled by the draft's words. An entry without a vector yet is not recalled, and a draft or reroll message that cannot be encoded recalls nothing. `@` search stays by words. See [Semantic search](semantic-search.md).

### While recall is pending

- A reminder that already shows stays in place while semantic search or the link check works on the newer draft, and goes once the answer says it no longer applies or the check fails. No other reminder joins it before its own answer.
- A reminder found by words does not stay while semantic search runs, and none stays into the next message, into the edit of another message, or past a change to a recall setting.
- A message takes only what was worked out for its exact text. If Send's 2 s run out first, it goes out without the reminders that still wait, although their chips showed.

### Coverage and freshness checks

Every automatically recalled entry passes these checks:

- An entry whose statement the draft, the last exchange, the reply recall searched, or a Crack `shortTerm`, `relationship`, or `goal` memory already holds is left out. Long-term memory does not count as already said.
- A learned entry whose every cited message is among the chat's six newest is left out because Crack's model still reads those messages with the reply.
- A promise that was kept or dropped is left out.
- An entry that later turns can change is withheld while a message not learned from yet speaks of it.

### Graph links

What a draft recalls also brings what the room's graph links to it:

- An entry the draft speaks of brings the states, open promises, scenes, and reports one role away from it in either direction (for example, a draft about a key brings who holds it and what was promised about it).
- An entity also counts as spoken of when an entry linked to it answered the draft's words.
- Links are followed one step only, never to an entity (who takes part in something does not make their description relevant).
- A link to what an entry said at the time (what a report is about, the reason for a relationship) is followed only while that entry still says it.
- A draft gets at most three linked reminders, after the ones directly recalled: states and promises first, then scenes and reports, and within each those that share more with the draft, then the ones written later.
- Each linked reminder passes the same checks as every automatic reminder and takes its place in the same preview.
- An entry that is a pick, was removed, or was just said still brings its links; one waiting for unlearned turns does not.

### Link check with a decision model

Because a link is followed regardless of whether the draft touches its target, the shared setting "연결된 기억은 판단 모델로 확인" lets a decision model filter linked reminders. It is enabled when a connection with a Decisions API (a Gemini or OpenAI API key, an OpenAI-compatible server, or OpenRouter) can answer: the shared "판단 모델 연결", or when that is left as "AI 학습 연결과 같음", the learning connection for chats that learn.

- Once the draft has rested 600 ms past the usual 150 ms (750 ms total), the draft and the linked reminders go in one request, one yes-or-no question each, by criteria the player may change ([Prompts](settings.md#prompts)).
- The request uses the chosen "판단 모델" when valid for that provider, or else the connection's default decision model.
- Only reminders scored at least 0.5 show. Until the answer arrives, no linked reminder shows that did not [already show](#while-recall-is-pending), and when it fails, none shows; directly recalled reminders show as before.
- Typing again cancels the request. The last answers are kept for that exact text, also of a suggested reply, and a reroll reuses them until a setting of the check changes.
- This check sends the draft off the device (cloud encoder packs also send drafts off the device; see [Data sent to cloud models](data-sent.md)).

### Recalling by the AI's last reply

When the shared setting "AI 답변으로도 기억 찾기" is on, Hyperthymesia also recalls by the story's newest reply so a short reply like "물론이지" to "내가 준 황동 열쇠, 기억나?" still brings the key:

- With word matching, the reply's words recall as a draft's do, at most two entries, after everything the draft recalls and never for words the draft's own reminders answer to, with nothing linked.
- With semantic search on, the reply is searched by semantic search instead (on the device or in the cloud, never falling back to words), bringing the nearest entry above the cutoff that the draft did not already recall, with nothing linked, and nothing when it cannot be encoded.
- A reroll searches the reply before the message it answers.
- A chip or pill names the reply's words it matched (or the reply source when matched by semantic search).

## The always-on list

Recall works from what the player writes, before anyone knows whom or what Crack's reply will bring up. So a chat also keeps a short list of its memories, "늘 붙는 기억", that goes with every message whatever it says: how a character who left has changed, and which promise or quarrel is still open.

- **What is on it:** ordinary memories, in their own words as they read now: the characters the story changed and the promises still open. An edit or a later turn that changes the memory changes what goes. It leaves with the memory, and once a promise is kept or dropped.
- **Who puts them there:** the learning model, in the same request that learns a batch ([The always-on list](learning.md#the-always-on-list)), and the player with "늘 붙이기" or "목록에서 빼기", which the model never undoes. Nothing is asked while typing or sending, so the list adds no wait.
- **When it goes:** with any text that is not empty, including suggested replies and rerolls, wherever reminders may be sent. A chat that learned nothing has no list.
- **In what order:** the player's memories, the one put on last first, then the model's, the one the story changed last first.
- **What it skips:** the coverage and freshness checks. A memory may repeat what the last messages say, but not a reminder the same message already holds, and one the player removed from the message stays out.
- **Its note:** the lines follow one of their own, `(아래는 설정 이후 달라진 현재 상태로, 설정보다 우선. 등장할 때만 반영하고 없는 인물·일을 먼저 꺼내지 말 것. 최근 대화와 다르면 대화가 우선)`, because Crack's AI could else bring up whoever the list names.
- **Its chip:** one, "늘 붙는 기억 N개", stands for all of them. Tapping it shows them; removing it leaves the list out of that message only.

## Preview and budget

Hyperthymesia builds one preview from picks first, then automatic reminders, then the always-on list, as a `[OOC 기억]` block appended after the draft:

```text
[OOC 기억: 현재 장면에 맞는 배경만 참고. 행동·대사 지시 아님. 이 블록은 언급·인용 금지]
...statements, one per line...
(아래는 설정 이후 달라진 현재 상태로, 설정보다 우선. 등장할 때만 반영하고 없는 인물·일을 먼저 꺼내지 말 것. 최근 대화와 다르면 대화가 우선)
...memories of the always-on list, one per line...
[/OOC 기억]
```

- The player may change the note after `기억:` ([Prompts](settings.md#prompts)). A longer note leaves less room for the message.
- Budget: at most 700 Unicode code points of reminder text and 300 more for the always-on list (excluding the block's framing and both notes), and at most 2,000 UTF-16 units for the whole message, as Crack counts an edit: most emoji count as two.
- With ["AI의 직전 답변에 붙이기"](#attaching-to-the-ais-last-reply) on, the block takes no space of the message, so only the two budgets and the 8,000 UTF-16 units of the reply limit it.
- Reminders go in whole or not at all; an automatic reminder that does not fit is skipped while later ones are still tried. So is a memory of the list, which gets only the space the reminders leave in the message.
- Picks that are gone or changed, or that do not fit, stop the preview and are marked on their chips. Duplicate statements are marked too.

## Editing messages and `autoPlay`

- While editing a reply or an older message of the player's, the input belongs to Crack alone: Hyperthymesia recalls nothing and shows no `@` button or chips, because the edit goes out as typed.
- While editing the player's **newest** message in a chat that sends reminders, the input works like a new message: the `@` button sits next to Crack's cancel button, chips start from the message's `@` picks, and recall runs against the chat as it was before that message.
- Confirming waits for pending recall as Send does, then confirms the text the input holds with what was worked out for that exact text. Picks become what the message holds once Crack stores the edit (or at once if the text is unchanged, for which Crack stores nothing); a refused edit keeps nothing.
- Pills then show those reminders, and the next reroll of its reply receives its picks and recalls again without entries the player removed while editing. Later edits start without those excluded entries; an `@` pick brings one back. Invalid picks hold Confirm with a toast, as they hold Send.
- When the player's newest message has no reply (for example after deleting the reply), Crack offers no reroll; pulling the list or tapping ▶ on an empty input sends `autoPlay`. Hyperthymesia holds `autoPlay` and attaches reminders as for a reroll when the chat's last message is the player's. An `autoPlay` following a reply goes out at once.

## Send, suggested replies, rerolls, and delivery

Typing and Send read only what is in memory, except the optional link check and semantic search.

- **Send:** in a chat that allowed reminders ("메시지에 기억 붙여 보내기"), the send button forces pending recall, semantic search, and link check to run at once and waits up to 2 s before sending with whatever has answered by then. Send uses the manual picks, plus automatic reminders only when worked out for the exact text sent. Without the permission, messages go out as typed immediately, and the input shows no chips.
- **Suggested replies:** tapping one of Crack's suggested replies bypasses the input, so the tap waits up to 2 s while Hyperthymesia recalls for the suggestion's text (by words or semantic search alone, plus link check). The sent message carries only what the suggestion recalled, leaving the draft's picks and reminders untouched, and its row shows them as pills.
- **First-chunk cleanup:** the message goes out with its `[OOC 기억]` block. On the first reply chunk containing text (or when the reply finishes without one), the stored message is written again without the block on the server and on screen, keeping the blocks of other plugins. The player is told when the block could not be taken out. From the moment Crack stores the message with the block until the edit answers, the row (and Crack's edit/copy) shows the message as typed. A block left behind by a failed edit stays visible.
- **Rerolls:** before a reroll leaves Crack, it is held while Hyperthymesia recalls for the newest user message, the block is written onto that message (about 0.6 s on device), and it is taken out at the first piece of the new reply. Recall for a reroll never touches the composer draft. Original picks are reattached only while the room still holds their entry at its current revision; if one is gone, the reroll goes without reminders and shows the toast for left-out picks. In a chat with "메시지에 기억 붙여 보내기" off, rerolls go out immediately with no edit, and a reroll without reminders leaves its message's row without pills (unless the message still holds a block).
- **Pills:** a sent message's row shows the reminders its newest reply was written with, between its top divider and text (novel layout), or above the player's bubble on its side (bubble layout / 말풍선). Pills persist across restarts. A fork made in this app keeps the pills of the messages it copied, as they were when it was made: a later reroll or edit in one chat leaves the other's pills alone, and editing or rerolling a copied message starts from the picks it was sent with. When the fork was made from a reply that had been rerolled since, the message it answers shows none, because the plugin keeps only what the newest reply was given. Forks made outside this app, or before the plugin kept their pills, show none on copied messages. Tapping a pill opens the same dialog as a chip.

### Attaching to the AI's last reply

With the shared setting "AI의 직전 답변에 붙이기" on (off at first), the `[OOC 기억]` block of a message goes after the text of the reply before it on Crack's server, as RE-Member's recalled memories do, and the message goes out as typed. It moves everything a message carries: `@` picks, automatic reminders, and the always-on list. "메시지에 기억 붙여 보내기" still decides whether a chat sends any.

- **When it leaves:** at the first piece of the answer, as from a message. The chat never shows the block in the reply, and learning, recall by the reply, and the continuity check read the reply without it.
- **Space:** a reply is made at most 8,000 UTF-16 units long. Wiki index's text goes in first, then the blocks of RE-Member and Hyperthymesia in the chat's priority order, each in the space left. Each leaves only with its own record, so none takes another's text with it.
- **Pills:** the player's message shows them as before, once Crack stored it.
- **Suggested replies:** what the suggestion recalled goes in the last reply too.
- **Rerolls and `autoPlay`:** the reply before the player's message holds the block again, never the reply being replaced, and the message is not edited. A repair from the continuity check does the same. When Crack refuses the reroll, the block leaves the reply at once.
- **No reply to hold it:** when what comes before the message is no reply, as in a chat without an opening message or after a reply that failed, the message or reroll goes out without reminders, its row shows no pills, and a toast says so. The same happens when Crack refuses the edit, when it takes over 5 s, or when picks do not fit in the reply. Nothing is attached to the message instead.
- **When the message fails:** the block leaves the reply when Crack refuses the message. After the app was closed, it leaves when the player opens the chat again.

### When delivery runs into problems

- Picks that do not fit or went stale: the send button holds the message, keeping the draft and picks as they are, with a toast explaining why, until the player removes or repicks. The hold is on Crack's send button because Crack clears its input before the socket sends. A send reaching the socket another way goes out as typed with a toast saying the picks were left out. A chat that does not send reminders is never held.
- Crack refuses the message (too long, or a reply still being written): picks and removals return to the draft, which Crack keeps.
- Stored message does not match the exact text sent: left alone.
- Cleanup edit fails: the reminder stays in the message, and a toast says so.
- No reply comes, or the app stops before cleanup: the reminder stays until the chat's next reply or next message, when it is taken out, also after a restart. Until then the chat keeps showing the message as typed.
- The player changed or deleted the message before the reply started: it is left as they made it.
- Reroll edit fails: reroll goes out without reminders, and a toast says so. If Crack refuses the reroll, the block is edited back out at once and the record stays as it was.
- Reroll answers the chat's newest user message (under Crack's reroll button). If newest messages cannot be read, the reroll goes without reminders and logs why.

## Not in step 2

Although the design describes them, the current plugin does not yet include:

- Recall from recent turns (only the draft and, when enabled, the last reply are searched).
- Following roles a second step.
- Conflict checks against Crack's memory.
- Grouped reminders.
- Roles, aliases, or cues on authored rules.
- Observing edits to Crack's summaries.
