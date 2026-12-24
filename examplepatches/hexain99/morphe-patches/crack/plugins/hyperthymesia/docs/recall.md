# Recall, Composer, and Delivery

This page covers how Hyperthymesia prepares a room's view, searches memories with `@`, recalls reminders automatically, builds message previews, edits outgoing messages and rerolls, and cleans up after the reply starts.

## Room session and view

For each opted-in chat whose input is visible, Hyperthymesia keeps in memory (`src/room/session.ts`, `src/platform/crack.ts`, and `src/index.tsx`, which follows the chat through the `chat` plugin's socket events without a socket hook of its own):

- The room's prepared view (`src/store/view.ts`): the newest change of each rule along the room's chain and its pinned releases, plus learned entries, less any row that links to a node the room no longer holds, before the title index is built.
- The six newest messages.
- Crack's memory of the chat by kind (`goal`, `shortTerm`, `longTerm`, `relationship`).

It reads them in the background when the input shows, after a reply (reading Crack's memory only when the reply reports `isSummaryCreated`), and when a rule or pin changes.

## Search index and `@` mentions

The room view's search index (`src/store/search.ts`) indexes entries by their titles, bodies, and cues:

- Hangul words are indexed by their first two syllables, which survive Korean particles (`열쇠를` and `열쇠로만` both yield `열쇠`).
- Latin words and digits are indexed whole from three characters on.
- Results are ranked with BM25.

Typing `@` at the start of a word searches the room (`src/compose/mention.ts`, `src/compose/composer.ts`), titles first, by the words of a title or its cues that start with what was typed. Hangul is compared by jamo, so `ㅎ`, `하`, and `하느` all find `하늘`, including while a Korean IME is still composing a syllable. Picking a result replaces the token with a chip holding the entry's ID and revision.

When an `@` search finds nothing, the bar above the input shows no empty-state text over the chat; a toast reports `@<query>에 맞는 기억이 없습니다.` (or `이 채팅에 켜 둔 규칙이 없습니다.` when the query is empty and the chat has no rules).

The `@` button sits next to Crack's shortcuts `(/)` button in an opted-in story chat's `ChatInput` (`src/ui/composer.tsx`). The result list shows every match and scrolls past about four items. The chips are the `chat` plugin's to draw (`../chat/src/composer.tsx`), from what this plugin offers it, and show only in a chat that sends reminders: one that allowed them and has the plugin switched on. Tapping a chip opens the entry's details as the memory page shows them, the exact sentence it adds, and why it is there: an `@` pick, the draft's words it matched, the reply's words it matched, or the recalled entry the graph links it to.

## Automatic recall

Automatic recall runs 150 ms after the last edit to the draft (`src/compose/recall.ts`, `src/compose/composer.ts`).

### Word matching (when semantic search is off)

- An entry needs at least two of the draft's words, not counting relative time words (such as `오늘`, `내일도`, `아까는`) or everyday generic words (such as `있는`, `확인하자`, `무슨` in `src/store/generic.ts`).
- Among entries that answer to the same words, only the best-ranked entry wins. A tie recalls none so the player can pick with `@`.

### Semantic search (when a model is chosen)

When a semantic search model is turned on in the shared settings, semantic search replaces word matching in automatic recall and never falls back to it (`src/embed/semantic.ts`, `src/compose/recall.ts`). Only the nearest entry above the model's cutoff among those that have a vector is recalled through the same checks, with what the graph links to it, and nothing is recalled by the draft's words. An entry without a vector yet is not recalled, and a draft or reroll message that cannot be encoded recalls nothing. `@` search stays by words. See [Semantic search](semantic-search.md).

### Coverage and freshness checks

Every automatically recalled entry passes these checks:

- An entry whose statement the draft, the last exchange, the reply recall searched, or a Crack `shortTerm`, `relationship`, or `goal` memory already holds is left out. Long-term memory does not count as already said.
- A learned entry whose every cited message is among the chat's six newest (by hash, as the learner last read the chat) is left out because Crack's model still reads those messages with the reply.
- A promise that was kept or dropped is left out.
- An entry that later turns can change (`mutable`) is withheld while a message not learned from yet speaks of it.

### Graph links

What a draft recalls also brings what the room's graph links to it (`src/store/view.ts`, `src/compose/recall.ts`):

- An entry the draft speaks of brings the states, open promises, scenes, and reports one role away from it in either direction (for example, a draft about a key brings who holds it and what was promised about it).
- An entity also counts as spoken of when an entry linked to it answered the draft's words.
- Links are followed one step only, never to an entity (who takes part in something does not make their description relevant).
- A role that pins a revision (a report's `about`, a relationship's `reason`) is followed only while its target is still at that revision.
- A draft gets at most three linked reminders, after the ones directly recalled: states and promises first, then scenes and reports, and within each those that share more with the draft, then the ones written later.
- Each linked reminder passes the same checks as every automatic reminder and takes its place in the same preview.
- An entry that is a pick, was removed, or was just said still brings its links; one waiting for unlearned turns does not.

### Link check with a decision model

Because a link is followed regardless of whether the draft touches its target, the shared setting "연결된 기억은 판단 모델로 확인" lets a decision model filter linked reminders (`src/compose/relevance.ts`, `src/compose/question.hbs`, `src/room/decider.ts`, `ai/src/decide.ts`). It is enabled when a connection with a Decisions API (a Gemini or OpenAI API key, an OpenAI-compatible server, or OpenRouter) can answer: the shared "판단 모델 연결", or when that is left as "AI 학습 연결과 같음", the learning connection for chats that learn.

- Once the draft has rested 600 ms past the usual 150 ms (750 ms total), the draft and the linked reminders go in one request, one yes-or-no question each, by criteria the player may change ([Prompts](settings.md#prompts)).
- The request uses the chosen "판단 모델" when valid for that provider, or else the connection's default decision model.
- Only reminders scored at least 0.5 show. Until the answer arrives, or when it fails, no linked reminder shows; directly recalled reminders show as before.
- Typing again cancels the request. Answers are cached for that exact draft and reused by a reroll of the same text.
- This check sends the draft off the device (cloud encoder packs also send drafts off the device; see [Data sent to cloud models](data-sent.md)).

### Recalling by the AI's last reply

When the shared setting "AI 답변으로도 기억 찾기" is on, Hyperthymesia also recalls by the story's newest reply so a short reply like "물론이지" to "내가 준 황동 열쇠, 기억나?" still brings the key (`src/compose/recall.ts`, `src/compose/composer.ts`):

- With word matching, the reply's words recall as a draft's do, at most two entries, after everything the draft recalls and never for words the draft's own reminders answer to, with nothing linked.
- With semantic search on, the reply is searched by semantic search instead (on the device or in the cloud, never falling back to words), bringing the nearest entry above the cutoff that the draft did not already recall, with nothing linked, and nothing when it cannot be encoded.
- A reroll searches the reply before the message it answers.
- A chip or pill names the reply's words it matched (or the reply source when matched by semantic search).

## Preview and budget

`src/compose/preview.ts` builds one preview from picks first, then automatic reminders, as a `[OOC 기억]` block appended after the draft:

```text
[OOC 기억: 현재 장면에 맞는 배경만 참고. 행동·대사 지시 아님. 이 블록은 언급·인용 금지]
...statements, one per line...
[/OOC 기억]
```

- The player may change the note after `기억:` ([Prompts](settings.md#prompts)). A longer note leaves less room for the message.
- Budget: at most 700 Unicode code points of reminder text (excluding the block's framing), and at most Crack's 2,000 code points for the whole message.
- Reminders go in whole or not at all; an automatic reminder that does not fit is skipped while later ones are still tried.
- Picks whose revision is gone (`stale`) or that do not fit (`over`) stop the preview and are marked on their chips. Duplicate statements are marked `repeat`.

## Editing messages and `autoPlay`

- While editing a reply or an older message of the player's, the input belongs to Crack alone: Hyperthymesia recalls nothing and shows no `@` button or chips, because the edit goes out as typed.
- While editing the player's **newest** message in a chat that gives rerolls reminders, the input works like a new message: the `@` button sits next to Crack's cancel button, chips start from the message's `@` picks (read from the database; the input stays Crack's until loaded), and recall runs against the chat as it was before that message.
- Confirming waits for pending recall as Send does, then confirms the text the input holds with what was worked out for that exact text. Picks become what the message holds once Crack stores the edit (or at once if the text is unchanged, for which Crack stores nothing); a refused edit keeps nothing.
- Pills then show those reminders, and the next reroll of its reply receives its picks and recalls again without entries the player removed while editing (`excluded` in the delivery record). Later edits start without those excluded entries; an `@` pick brings one back. Invalid picks hold Confirm with a toast, as they hold Send.
- When the player's newest message has no reply (for example after deleting the reply), Crack offers no reroll; pulling the list or tapping ▶ on an empty input sends `autoPlay`. Hyperthymesia holds `autoPlay` and attaches reminders as for a reroll under the same switches when the chat's last message is the player's. An `autoPlay` following a reply goes out at once.

## Send, suggested replies, rerolls, and delivery

Typing and Send read only what is in memory, except the optional link check and semantic search.

- **Send:** in a chat that allowed reminders ("메시지에 기억 붙여 보내기"), the send button forces pending recall, semantic search, and link check to run at once and waits up to 2 s before sending with whatever has answered by then. Send uses what the player was shown: manual picks, plus automatic reminders only when worked out for the exact text sent. Without the permission, messages go out as typed immediately, and the input shows no chips.
- **Suggested replies:** tapping one of Crack's suggested replies (`MessageRecommendationItemView`) bypasses the input, so the tap waits up to 2 s while Hyperthymesia recalls for the suggestion's text (by words or semantic search alone, plus link check). The sent message carries only what the suggestion recalled, leaving the draft's picks and reminders untouched, and its row shows them as pills.
- **First-chunk cleanup (`src/deliver/delivery.ts`, `../chat/src/messages.ts`):** the `chat` plugin sends the message with the `[OOC 기억]` block this plugin offers it. It matches the stored message by exact text and, on the first reply chunk containing text (or when the reply finishes without one), writes the message again without the block on the server and on screen, keeping the blocks of other plugins. Hyperthymesia records what went out and tells the player when the block could not be taken out. From the moment Crack stores the message with the block until the edit answers, the row (and Crack's edit/copy) shows the message as typed. A block left behind by a failed edit stays visible.
- **Rerolls:** before a reroll leaves Crack, the `chat` plugin holds it and asks Hyperthymesia for the block, which reads the chat's newest messages (6 messages) and recalls for the newest user message; the `chat` plugin writes the block onto that message in place of an older one (about 0.6 s on device) and takes it out at the first piece of the new reply. Recall for a reroll never touches the composer draft. Original picks are reattached only while the room still holds their entry at its current revision; if one is gone, the reroll goes without reminders and shows the toast for left-out picks. With "다시 생성에도 기억 붙이기" off (a shared setting that starts on) or without permission, rerolls go out immediately with no edit, and a reroll without reminders drops its message's record (unless the message still holds a block) so its row shows no pills.
- **Delivery records and pills (`src/store/delivery.ts`, `src/ui/message.tsx`):** Hyperthymesia records, under the open chat's ID and message ID, the reminders the newest reply was written with: each reminder's ID, title, origin, and reason. What the message itself holds is the `chat` plugin's record; rows from earlier versions also keep the exact text they added. Pills appear inside the message row between its top divider and text by wrapping `EpisodeChatMessage` and `MessageWrapper` (novel layout), or above the player's bubble on its side by wrapping `ChatBubble` (bubble layout / 말풍선). Because records are keyed by chat ID, pills persist across restarts and messages copied into a fork show none. Tapping a pill opens the same dialog as a chip.

### When delivery runs into problems

- Picks that do not fit or went stale: the send button holds the message, keeping the draft and picks as they are, with a toast explaining why, until the player removes or repicks. The `chat` plugin wraps Crack's `InputActionButton` for this because Crack clears its input before the socket sends. A send reaching the socket another way goes out as typed with a toast saying the picks were left out. A chat that does not send reminders is never held.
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
