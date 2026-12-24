# Storage, Backups, and Sweeping

Hyperthymesia stores authored rules, learned facts, settings, and cached vectors in its own SQLite database (`files/crack-inject/hyperthymesia/data.db`, schema in `src/schema.ts`).

## Immutable graph model

- **Collections and rules (`src/store/graph.ts`):** authored rules live in collections. Each save or delete adds a release (a checkpoint with one new revision), and importing a story's wiki adds one release with a revision for each rule. Deleting a collection removes its row and pins (see [Deleting a collection](#deleting-a-collection)). Nothing stored is updated except a collection's head and a room's head (and `rewound_from` when a rewind becomes unreachable).
- **Room heads:** each chat has one head checkpoint. Turning a collection on, off, or to a newer release adds a checkpoint with a pin and moves the head only if it still equals the head that was read.
- **Foreign keys:** `src/store/open.ts` enables `PRAGMA foreign_keys = ON`, reads the setting back, and refuses to store anything if it is off.

## Export and import

**"기억 내보내기·가져오기"** on the shared screen (`src/store/backup.ts`, `../../lib/age.ts`, `src/ui/screens.tsx`) saves every chat's memory to one file in the Download folder and imports such a file on this device or another.

- **Format:** a first line naming the format (`hyperthymesia-memories`), followed by gzipped JSON as base64 (because Crack saves and opens files as text; roughly a third the size of plain JSON on the test room). The schema version (`1`) is checked and mismatched versions are refused.
- **Optional password encryption:** typing a password writes the gzipped JSON as an ASCII-armored [age](https://age-encryption.org/v1) passphrase file that `age -d` also opens. `scrypt` and `ChaCha20-Poly1305` run in Java through the bridge. Because `scrypt` fills 128 × N × 8 bytes of the Java heap, files are written at N = 2^15 (32 MiB) instead of `age`'s default 2^18, and files asking more than 2^16 (64 MiB) are refused (so files written by `age -p` itself do not import). Reading an encrypted file without the password, or with the wrong one, reports an error.
- **Included tables:** `checkpoint` (with causes and times), `node`, `collection`, `revision`, `role`, `span`, `evidence`, `cue`, `pin`, and `room`.
- **Excluded data:** chat names, chat opt-in/switches, shared settings, AI connections, chosen encoder, cached vectors, `extractionWork`, and delivery records.
- **Import semantics:** after a confirmation dialog listing how many chats and collections the file holds, import replaces each chat and collection in the file with the file's chain in one transaction while leaving everything else untouched. Imported checkpoints, revisions, and excerpts receive new IDs past every ID this device has used, so cached vectors and anything else remembering an ID never collide with new rows under old IDs. Replaced chains are deleted on the next app start unless another chat still reads them.
- A chat imported with matching messages continues learning where the file left off; one with different messages rewinds on its next wake once it learns.

## What is deleted

Each time the app starts, once the database is open, `sweep` (`src/store/sweep.ts`) deletes unreachable data in one transaction and logs the counts removed.

### Checkpoint retention

A checkpoint stays while any of these holds; otherwise it is deleted along with its revisions, links, excerpts (also those it added as further sources to revisions that stay), cues, vectors, pins, and any nodes left without a revision or incoming link:

- A chat's head reaches it (a fork's head counts like any other, preserving checkpoints shared with its original).
- A rewind on a chat's chain left it (`rewound_from`), because "기억 변경 기록" reads it to show what that rewind took back.
- It is a release of an existing collection, or a release pinned by a checkpoint above.

Abandoned rewind checkpoints are deleted only when the rewind itself leaves every chat's chain (for example, after a second rewind to at or before the same checkpoint, or an import replacing the chat). A rewind kept only because a later rewind left it has its `rewound_from` set to `NULL` (the only stored value besides heads that is ever updated).

### Vector retention

A revision's link to a vector (`vector_ref`) stays while the revision is retained and the vector's model `space` still matches one of the plugin's packs in `src/embed/packs.ts`; the `shared_vector` row goes with its last link. This keeps vectors for packs no chat currently selects (after switching models, turning semantic search off, or removing model files or an AI connection). Authored collection history counts as retained history. An upgrade that changes a pack's weights changes its `space`, so the old weights' vectors are swept on the next start.

### Resetting a chat

**"이 채팅의 기억 초기화"** under "기억 관리" on a chat's page confirms once and gives that chat a new root checkpoint (`cause = 'reset'`) that pins the releases the chat used. It counts as learned through no message, so the chat learns its history again from the first message if learning is on, and a fork never picks up checkpoints after the reset. Switches, learning settings, the encoder, and delivery records stay. Nothing is deleted immediately: the old chain is removed on the next start unless a fork's head or a rewind it shows still reaches it, and the change history starts at the reset. A fork that has not yet adopted its original's checkpoints finds only the reset after the original resets.

The same action under "채팅별 기억 관리" (`clear` in `src/app.ts`) resets the chat the same way but wakes no learning.

### Removing a chat Crack no longer has

**"기억 삭제"** in a chat's ⋮ menu under "채팅별 기억 관리" shows for a chat Crack answers 404 for. It confirms once, then deletes the chat's `room` row with its learning under way, its delivery records, which hold the text of the memories its messages were sent with, and its kept name. Its chain goes at the next start unless a fork still reads it. Its switches stay: they hold no memory, and the chat may belong to another account.

### Deleting a collection

**"규칙 모음 삭제"** on a collection's page under "규칙 모음 관리" confirms once, then deletes the `collection` row and every pin of it in one transaction (`deleteCollection` in `src/store/graph.ts`).

- **Chats:** no chat uses its rules from then on, whichever release it pinned. A picked rule still in a draft goes stale, as when a single rule is deleted.
- **Forks and rewinds:** pins go from old checkpoints too, so a chat that rewinds to one or forks from one does not get the rules back. A write that read the chat's pins before the deletion drops them (`collectionIds`).
- **Change history:** the rows that turned the collection on or off go, and its rules no longer show as added or removed.
- **Sent messages:** delivery records hold each reminder's title, sentence, and reason, so a pill still opens, without the details read from the room's view. A reroll recalls from what the chat still holds. If the message was sent with a picked rule of the collection, the reroll goes without any memories and says so.
- **Releases and vectors:** the next sweep deletes the releases with their rules and the vectors no other revision uses. An export made before that still carries the unread rows, but no collection or pin leads to them.
- **Import:** a file exported before the deletion brings the collection back, on in the chats that used it in the file.
- **Same ID again:** a wiki import after the deletion makes a new collection with the same ID (`wiki:<story ID>`). No old pin is left to turn it on in another chat.

### Not deleted

Nothing belonging to a chat deleted inside Crack is deleted by itself (the plugin is not notified when a chat is deleted): the player removes it under "채팅별 기억 관리". Per-chat switches stay. Nothing limits the database's size.

## Differences from the SQLite reference

- `chat_name` holds the name Crack last gave a room's chat.
- `opt_in` holds the per-room choice for rooms the player switched, separate from the graph.
- `collection` holds a collection's title and newest release (left open by the reference).
- Saving a rule from a chat moves that chat's pin to the new release when it was on the release edited. Every other chat stays on the release it pinned and is offered "새 버전 쓰기".
- Every rule is `kind = 'rule'`, `origin = 'authored'`.
- Every revision is `audience = 'public'`, and no node is `kind = 'knowledge'`. Migration `0004` made the rows stored as `restricted` (rules and learned entries once marked `비밀`) public and deleted every `knowledge` row with its links, excerpts, and cues. The column and the check still allow the old values because SQLite changes them only by rebuilding the table, which foreign keys refuse inside a migration's transaction. Importing an older file does the same to its rows.
- `setting` holds values shared across rooms by name: `opt_in.default`, the switches (`inline`, `rerolls`, `recall_check`, `reply_recall`, `reply_check`, `learn`), how rooms learn (`learn.auto`, `learn.turns`, `learn.hold_back`), the encoder (`encoder`), and the AI connections and models they use (`learn.credential`, `learn.model`, `learn.reasoning`, `learn.reasoning_budget`, `decide.credential`, `decide.model`, `embed.credential.<pack>`). `chat_override` holds a room's own `inline` or `learn` where it differs, and `opt_in.on` holds rooms the player switched.
- A learned row is `origin = 'scene'`. A promise's phase is its own `state` node with the promise as `subject`, so the promise's terms are written once.
- `checkpoint` also stores `created_at`, `cause`, and (for a rewind) `rewound_from`, all set once on insert so the change history is read from the chain.
- `checkpoint.input_hash` of a learned batch chains the previous hash with its messages' IDs, roles, and clean texts to detect history edits.
