# Continuity Check

When the shared setting "답변을 기억과 대조" is on, Hyperthymesia checks each finished story reply for contradictions against what the room remembers.

## Availability

The switch is on the shared settings screen under "판단 모델", off at first. It is disabled, and nothing is checked regardless of stored state, while there is no decision connection:

- None of the player's AI connections has decision models. A note then says which providers do.
- "판단 모델 연결" is "AI 학습 연결과 같음", and no learning connection is chosen or the chosen one has no decision models. A note then says that another connection may be chosen.

An app without the `ai` plugin does not show the section.

## Finding the memories to check

Hyperthymesia looks for memories the reply may contradict with these texts:

1. each sentence of the finished reply
2. the player's message it answers, as Crack stores it, also after a reroll or a restart
3. the two replies before the finished one, which are those [recall searched](recall.md#recalling-by-the-ais-last-replies) for that message; replies a reroll replaced do not count

These texts bring what [automatic recall](recall.md#automatic-recall) brings, by its rules and with no limit on how many:

- **With semantic search off:** each sentence and the message recall by their words as a draft does, and the earlier replies as they do for a draft.
- **With semantic search on:** every entry above the model's cutoff among those that have a vector, with the shared encoder model (on the device or in the cloud) and no fallback to word matching. When the texts cannot be encoded, or the model is paused, nothing is checked. A cloud model is therefore sent all of these texts (see [Data sent to cloud models](data-sent.md)).
- **Links:** what a sentence or the message recalls also brings [what the graph links to it](recall.md#graph-links). Earlier replies bring nothing linked.

Three things differ from recall:

- **Recent messages leave no entry out:** the check keeps entries that the last messages already hold or that were learned from them, since the reply can contradict those too. An entry that an earlier, still unlearned message changed can therefore be flagged. "무시" dismisses it.
- How one character speaks to another is never checked, since it is about every line they say.
- A reply that already holds an entry's statement as written agrees with it, so that entry is skipped.

A reply for which nothing is found asks nothing.

When the chat's messages cannot be read, or do not hold the reply, the message as the player sent it is used, and no earlier replies.

## Decision request and flag

All of these memories go in one request (15 s timeout) to the shared decision connection ("판단 모델 연결", or the learning connection when left as "AI 학습 연결과 같음"), using the chosen model or the connection's default decision model. Each becomes one yes-or-no question, and the player's message goes with them:

- An entry a sentence found is checked against that sentence, or the closest of several, sent with the ones around it (two before, one after).
- An entry only the message or an earlier reply found is checked against the whole reply, which the request then holds once. Earlier replies are not sent to the decision model.

Nothing limits how many one request asks, so in a chat with many memories one can run into the connection's rate limit.

The player may change the criteria ([Prompts](settings.md#prompts)).

The surest answer of at least **0.9** places a **"연속성 확인 · 1"** pill under the reply (or under its bubble in the bubble layout).

- Tapping the pill opens a dialog showing the flagged sentence, unless the whole reply was checked, the memory it contradicts, and **"무시"**.
- In a chat that sends reminders, the dialog also offers **"기억 붙여 다시 생성"**. This triggers Crack's own reroll with the flagged memory attached as an automatic reminder ahead of what the reroll recalls. The message's pill then reads "자동" and its dialog notes that the continuity check's repair attached it; a later reroll recalls afresh. Past Crack's five replies per message, it shows Crack's toast (`리롤 횟수를 초과했습니다`) instead.

## Lifecycle

- Flags exist in memory only and clear on a new send, a reroll, an edit of the reply, or an app restart.
- The continuity check never edits a reply itself.
- A failed or timed-out check shows nothing.
