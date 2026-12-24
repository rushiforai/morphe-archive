# Continuity Check

When the shared setting "답변을 기억과 대조" is on, Hyperthymesia checks each finished story reply for contradictions against what the room remembers (`src/check/continuity.ts`, `src/check/candidates.ts`, `src/check/question.hbs`).

## Availability

The switch lives on the shared settings screen under "답변 확인". It is disabled, with a note saying why, and nothing is checked regardless of stored state when:

- The app does not include the `ai` plugin (`AI 플러그인이 없는 앱이라 쓸 수 없습니다.`).
- No decision connection with an API key is available (`API 키가 있는 판단 모델 연결이 없습니다. 아래 판단 모델에서 고르면 켤 수 있습니다.`).

## Candidate pairing

On the device, `src/check/candidates.ts` splits each finished reply into sentences and pairs each sentence with entries that can still be contradicted (`rule`, `state`, open `promise`, `entity`):

- **With semantic search off:** each sentence is paired with entries that hold two of its words, and with the states and open promises one link from those.
- **With semantic search on:** every sentence is paired by semantic search instead using the shared encoder model (on the device or in the cloud), with no fallback to word matching. Each sentence pairs with the nearest entry above the model's cutoff among those that have a vector, plus the states and open promises one link from it. A reply that cannot be encoded, or a paused model, gets no pairs. A cloud model is therefore sent the reply's sentences, and the switch's note says so (see [Data sent to cloud models](data-sent.md)).
- Entries that later turns can change (`mutable`) are left out while an unlearned message speaks of them.
- A reply that already holds an entry's statement as written agrees with it and is skipped.
- Pairs are deduplicated per entry (keeping the highest-scoring sentence) and ranked by kind (`rule`, `state`, `promise`, `entity`) then score. At most three pairs are sent. A reply with no pairs asks nothing.

## Decision request and flag

The best three pairs go in one request (15 s timeout) to the shared decision connection ("판단 모델 연결", or the learning connection when left as "AI 학습 연결과 같음"), using the chosen "판단 모델" or the connection's default decision model. Each pair becomes one yes-or-no question accompanied by the player's last message and the surrounding sentences (two before, one after). The player may change its criteria ([Prompts](settings.md#prompts)).

The surest answer of at least **0.9** (`CONTRADICTS`) places a **"연속성 확인 · 1"** pill under the reply (or under its bubble in the bubble layout, `src/ui/message.tsx`).

- Tapping the pill opens a dialog showing the flagged sentence, the memory it contradicts, and **"무시"**.
- In a chat that allowed reminders ("메시지에 기억 붙여 보내기"), the dialog also offers **"기억 붙여 다시 생성"**. This triggers Crack's own reroll with the flagged memory attached as an automatic reminder ahead of what the reroll recalls, even while "다시 생성에도 기억 붙이기" is off. The message's pill then reads "자동" and its dialog notes that the continuity check's repair attached it; a later reroll recalls afresh. Past Crack's five replies per message, it shows Crack's toast (`리롤 횟수를 초과했습니다`) instead.

## Lifecycle

- Flags exist in memory only and clear on a new send, a reroll, an edit of the reply, or an app restart.
- The continuity check never edits a reply itself.
- A failed or timed-out check shows nothing.
