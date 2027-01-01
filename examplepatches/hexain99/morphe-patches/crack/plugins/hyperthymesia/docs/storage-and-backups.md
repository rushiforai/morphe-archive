# Storage, Backups, and Sweeping

Hyperthymesia stores authored rules, learned facts, settings, and cached vectors in its own SQLite database (`files/crack-inject/hyperthymesia/data.db`, schema in `src/schema.ts`).

Each chat's memory is a chain of checkpoints, and each collection of rules is a chain of releases: every save or delete of a rule adds one, and importing a story's wiki adds one for all its rules. What a checkpoint or release holds never changes. A chat pins each collection it turned on and always reads its newest release.

What the player asks under "기억에 대해 묻기" and the answers are kept in memory only, never in the database or an export.

## Export and import

**"파일로 내보내기"** and **"파일에서 가져오기"** under "저장된 기억" on the shared screen save every chat's memory to one file in the Download folder and import such a file on this device or another.

- **Format:** a first line naming the format (`hyperthymesia-memories`), followed by gzipped JSON as base64 (because Crack saves and opens files as text; roughly a third the size of plain JSON on the test room). The schema version (`1`) is checked and mismatched versions are refused.
- **Optional password encryption:** the export asks for a password in a dialog. Typing one writes the gzipped JSON as an ASCII-armored [age](https://age-encryption.org/v1) passphrase file that `age -d` also opens. To fit the app's Java heap, files are written at N = 2^15 (32 MiB) instead of `age`'s default 2^18, and files asking more than 2^16 (64 MiB) are refused (so files written by `age -p` itself do not import). The import asks for the password only when the file is encrypted, and reports an error without it or with the wrong one.
- **Included tables:** `checkpoint` (with causes and times), `node`, `collection`, `revision`, `role`, `span`, `evidence`, `cue`, `pin`, and `room`.
- **Excluded data:** chat names, each chat's switch, shared settings, AI connections, chosen encoder, cached vectors, learning under way, and delivery records.
- **Import semantics:** after a confirmation dialog listing how many chats and collections the file holds, import replaces each chat and collection in the file with the file's chain in one transaction while leaving everything else untouched. Replaced chains are deleted on the next app start unless another chat still reads them.
- A chat imported with matching messages continues learning where the file left off; one with different messages rewinds on its next wake once it learns.
- **Entries once marked `비밀`:** the plugin keeps no secret entries. The ones an earlier version stored or exported become ordinary entries, which the story's AI may be reminded of. That version's records of who knows which fact are deleted.

## What is deleted

Each time the app starts, Hyperthymesia deletes data nothing can reach any more and logs the counts removed.

### Checkpoint retention

A checkpoint stays while any of these holds; otherwise it is deleted along with its revisions, links, excerpts (also those it added as further sources to revisions that stay), cues, vectors, pins, and any nodes left without a revision or incoming link:

- A chat's head reaches it (a fork's head counts like any other, preserving checkpoints shared with its original).
- A rewind on a chat's chain left it, because "변경 기록" reads it to show what that rewind took back.
- It is a release of an existing collection, or a release pinned by a checkpoint above.

Abandoned rewind checkpoints are deleted only when the rewind itself leaves every chat's chain (for example, after a second rewind to at or before the same checkpoint, or an import replacing the chat).

### Vector retention

A vector stays while a retained memory has its text and its model is still one of the plugin's packs. This keeps vectors for packs no chat currently selects (after switching models, turning semantic search off, or removing model files or an AI connection). Authored collection history counts as retained history. An upgrade that changes a pack's weights deletes the old weights' vectors on the next start.

### Resetting a chat

**"이 채팅의 기억 초기화"** behind the ⋯ button of a chat's page confirms once and gives that chat a new root checkpoint that pins the collections the chat used. It counts as learned through no message, so the chat learns its history again from the first message if it learns, and a fork never picks up checkpoints after the reset. The chat's switch, learning settings, the encoder, and delivery records stay. Nothing is deleted immediately: the old chain is removed on the next start unless a fork's head or a rewind it shows still reaches it, and the change history starts at the reset. A fork that has not yet adopted its original's checkpoints finds only the reset after the original resets.

The trash icon of the chat under "저장된 기억" resets the chat the same way but wakes no learning.

**"이 시점으로 초기화"** in "변경 기록" ([Resetting to a change](settings.md#resetting-to-a-change)) moves the chat's head back to that checkpoint. The checkpoints after it go at the next start unless a fork still reads them.

### Removing a chat Crack no longer has

For a chat Crack answers 404 for, the trash icon under "저장된 기억" is **"이 채팅의 기억 삭제"**. It confirms once, then deletes the chat's entry with its learning under way, its delivery records, which hold the text of the memories its messages were sent with, and its kept name. A fork made from it keeps its own copy of those records. Its chain goes at the next start unless a fork still reads it. Its switch stays: it holds no memory, and the chat may belong to another account.

### Deleting a collection

**"규칙 모음 삭제"** on a collection's page confirms once, then deletes the collection and every chat's pin of it.

- **Chats:** no chat uses its rules from then on. A picked rule still in a draft goes stale, as when a single rule is deleted.
- **Forks and rewinds:** pins go from old checkpoints too, so a chat that rewinds to one or forks from one does not get the rules back.
- **Change history:** the rows that turned the collection on or off go, and its rules no longer show as added or removed.
- **Sent messages:** delivery records hold each reminder's title, sentence, and reason, so a pill still opens, without the details read from the room's view. A reroll recalls from what the chat still holds. If the message was sent with a picked rule of the collection, the reroll goes without any memories and says so.
- **Releases and vectors:** the next sweep deletes the releases with their rules and the vectors no other revision uses. An export made before that still carries the unread rows, but no collection or pin leads to them.
- **Import:** a file exported before the deletion brings the collection back, on in the chats that used it in the file.

### Not deleted

Nothing belonging to a chat deleted inside Crack is deleted by itself (the plugin is not notified when a chat is deleted): the player removes it under "저장된 기억". Each chat's switch stays. Nothing limits the database's size.
