# Settings and Room Sharing

Hyperthymesia puts what every chat shares on one screen in Crack's settings and keeps only each chat's opt-in, overrides, memory, and manual learning trigger on the chat's own page.

## Where to open settings

Two rows open the screens (`src/ui/entry.tsx`, `src/ui/screens.tsx`):

- **Chat settings:** "Hyperthymesia 설정" appears in a solo story chat's settings (character chats and party chats do not show it).
- **Shared settings:** "Hyperthymesia 설정" also appears in Crack's own settings, directly under "AI 연결 설정". The chat page links to the same screen through "모든 채팅 공통 설정".

## Chat settings screen

The chat page shows what belongs to that chat alone:

- **Opt-in switch** ("이 채팅에서 Hyperthymesia 사용"): turns Hyperthymesia on or off for this chat in place of the lore injector. Without the lore injector in the app, every story chat uses Hyperthymesia and this switch is hidden.
- **"이 채팅만 따로"**: per-chat overrides for two switches, "메시지에 기억 붙여 보내기" and "대화에서 배우기". Each follows the shared screen ("모든 채팅 공통 설정을 따릅니다 (켬)") until flipped, then keeps the chat's own value ("이 채팅만 끔 · 공통 설정은 켬") until the player taps "공통 설정 따르기" or flips it back to match the shared value.
- **"기억 관리"**:
  - **"이 채팅이 기억하는 것"**: searchable with the same search as `@` mentions. Each entry opens to its kind, how it was learned, what it links to, the excerpt it cites, its cues, and its revision, with "수정" and "삭제". Editing a learned entry changes its text, cues, privacy, and a promise's phase or a state's holder or place (whose name the sentence then follows) as one checkpoint of the room's chain, so a rewind to before it takes the edit back. A rule opens the rule editor.
  - **"기억 변경 기록"**: the chat's change history (see [Memory changelog](#memory-changelog)).
  - **"규칙 모음"**: the collections pinned by this chat, each switched on or off and moved to its newest release.
  - **"의미 검색"**: the shared encoder model and this chat's indexing status, which opens the shared screen.
  - **"이 채팅의 기억 초기화"**: confirms once and resets only this chat's chain (see [Storage and backups](storage-and-backups.md#resetting-a-chat)).
- **"AI 학습" → "지금 배우기"**: opens the manual learning page with progress and "멈추기" (see [Learning](learning.md)).
- **"모든 채팅 공통 설정"**: opens the shared settings screen with this chat's context, so the shared screen also shows this chat's semantic search index status line.

## Shared settings screen

The shared screen manages everything chats have in common:

- **"데이터 전송 대상"**: lists which AI connection and model receive completed turns, drafts, memories, and replies, grouped by feature (see [Data sent to cloud models](data-sent.md)).
- **"새 채팅" → "새 채팅에서 Hyperthymesia 사용"**: sets which memory plugin chats nobody explicitly switched use. Hidden in an app without the lore injector.
- **"메시지에 기억 사용"**: four shared switches:
  - "메시지에 기억 붙여 보내기" (chats may override under "이 채팅만 따로")
  - "다시 생성에도 기억 붙이기"
  - "연결된 기억은 판단 모델로 확인"
  - "AI 답변으로도 기억 찾기"
- **"답변 확인" → "답변을 기억과 대조"**: shared switch for the continuity check (see [Continuity check](continuity-check.md)).
- **"AI 학습"**: "대화에서 배우기" (chats may override under "이 채팅만 따로"), the shared AI connection and model, "에이전트 학습" (see [Agentic learning](learning.md#agentic-learning)), "자동으로 배우기", "몇 턴마다 배울지(턴)" (1 to 20, default 4), and "지금 배우기에서 최근 제외(턴)" (0 to 50, default 0).
- **"의미 검색"**: chooses one encoder model for every chat (see [Semantic search](semantic-search.md)).
- **"판단 모델"**: chooses "판단 모델 연결" (default "AI 학습 연결과 같음") and "판단 모델" (default the connection's default decision model) used by both the link check and the continuity check.
- **"기기 공통 관리"**:
  - **"의미 검색 모델·연결"**: downloads or removes on-device encoder packs and chooses each cloud model's AI connection.
  - **"규칙 모음 관리"**: creates collections and edits their rules. Editing a collection from a chat's page moves that chat to the new release when it was on the release edited; editing it from Crack's settings moves no chat.
  - **"기억 내보내기·가져오기"**: exports and imports every chat's memory as one file (see [Storage and backups](storage-and-backups.md#export-and-import)).

## Memory changelog

"기억 변경 기록" under "기억 관리" shows one row per checkpoint of the room's chain, newest first (`src/store/changelog.ts`, `src/ui/screens.tsx`). Each row shows:

- When it happened.
- What caused it: 자동 학습 or 지금 배우기 (with the messages read), 직접 고침, 삭제, 되돌리기, 규칙 모음 (a collection turned on, off, or to a new version), 대화 되감기, 지운 메시지 반영, or 기억 초기화.
- How many entries it added, changed, and removed.
- For a learned batch that stored something, the learning model's short Korean summary (one or two sentences written in the same answer as its observations).

Opening a row lists those entries with a changed entry's former text. An entry the chat still remembers opens alone and expanded on the memory page. Changes are computed as the difference between the room's view before and after the checkpoint, so the history shows only what the memory page could show: an entry hidden now appears in no row, and a player step that changed only hidden entries has no row.

## AI plugin feature registration

Hyperthymesia registers its AI-using features with the `ai` plugin (`src/room/destinations.ts`, `src/ui/screens.tsx`, `src/index.tsx`), which lists them under the connections they use in "AI 연결 설정" > "연결 관리":

- Learning (`대화에서 배우기`)
- Link check (`연결된 기억 확인`)
- Continuity check (`답변을 기억과 대조`)
- Each installed cloud encoder pack (`의미 검색 · <pack title>`)

Both that list and "데이터 전송 대상" come from `destinationsOf` in `src/room/destinations.ts`, so the two agree. A check that inherits the learning connection says so ("AI 학습 연결과 같음"), and each row opens the shared settings page without needing a chat. Each model call names its feature for the `ai` plugin's session usage.

## How Hyperthymesia and Lore injector share a room

Hyperthymesia keeps which chats the player switched on or off by chat ID in memory (`src/room/choice.ts`) and exposes a `RoomChoice` interface (`src/api.ts`) through `palace.plugins.use`. A chat nobody switched follows "새 채팅에서 Hyperthymesia 사용" on the shared screen (off unless the player turned it on), and every chat uses the lore injector while the choices cannot be read. In an app without the lore injector, every chat uses Hyperthymesia and none can switch; only story chats get its composer.

The lore injector takes `RoomChoice` in its `init` and treats every chat as its own when Hyperthymesia is not in the app:

- `owner(chatId)` answers from memory. Until stored choices have loaded it returns `undefined`, and the lore injector sends the message as typed without waiting.
- `claim(chatId, plugin)` is taken when work on a chat starts and returns `false` once the chat switched, even after it switched back, so late results write nothing.
- A message the lore injector already holds when the chat switches goes out under the choice it was sent with.

## Stored settings

Settings persistence lives in `src/room/consent.ts`, `src/room/choice.ts`, `src/room/learning.ts`, and `src/room/decider.ts`:

- `opt_in`: per-room opt-in/opt-out for rooms the player explicitly switched.
- `setting`: values shared by every room (`opt_in.default`, `inline`, `rerolls`, `recall_check`, `reply_recall`, `reply_check`, `learn`, `learn.auto`, `learn.turns`, `learn.hold_back`, `learn.agent`, `learn.credential`, `learn.model`, `learn.reasoning`, `learn.reasoning_budget`, `decide.credential`, `decide.model`, `encoder`, and `embed.credential.<pack>`).
- `chat_override`: a room's own `inline` or `learn` value where it differs from the shared setting.
