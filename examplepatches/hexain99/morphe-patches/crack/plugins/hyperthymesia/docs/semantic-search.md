# Semantic Search

Hyperthymesia can find memories by semantic search (`의미 검색`) using one encoder model for every chat, either running on the device or through a cloud provider.

## Choosing and downloading models

- **"의미 검색"** on the shared settings screen opens the page with the encoder packs: "사용 안 함", those under "이 기기에서 찾기", and those under "클라우드에서 찾기". The player picks one for every chat. Without one, chats find memories by words only.
- Each on-device pack is downloaded from `<encoderPacksUrl>/<pack>/<file>`, where the patch option `encoderPacksUrl` defaults to `https://assets.hyperthymesia.cc/models`. Downloads are verified by size and SHA-256. With the patch option empty, the page offers no download.
- Choosing a model that is not on the device downloads it and then switches to it. The one in use stays until then. Cancelling the download, or choosing another, keeps the one in use.
- Choosing a cloud model without a connection asks for one below it, and switches once it is picked.
- Deleting the on-device model currently in use turns semantic search off.

## How close a memory must be

Once a model is chosen, **"기억을 떠올리는 기준"** at the end of the page sets how close a memory must be to be recalled, for every chat. It has five steps: "아주 느슨", "느슨", "기본" (the default), "엄격", and "아주 엄격". Looser recalls more often and brings unrelated memories more often. Stricter recalls only what is clearly close and misses more.

- **Per model:** models spread their scores differently, so a step is not one number. Each model has its own cutoff for each step, chosen for a like effect on the [test set](../scripts/eval/README.md#the-test-set). The step stays when the model changes.

  | Model | 아주 느슨 | 느슨 | 기본 | 엄격 | 아주 엄격 |
  | --- | ---: | ---: | ---: | ---: | ---: |
  | Ko-SRoBERTa | 0.20 | 0.24 | 0.27 | 0.45 | 0.53 |
  | Korean E5 small | 0.31 | 0.34 | 0.37 | 0.51 | 0.57 |
  | ALBERT small | 0.28 | 0.33 | 0.38 | 0.63 | 0.69 |
  | EmbeddingGemma 2 | 0.79 | 0.80 | 0.81 | 0.86 | 0.87 |
  | Gemini Embedding 2 | 0.78 | 0.79 | 0.80 | 0.85 | 0.87 |
  | OpenAI text-embedding-3-small | 0.35 | 0.37 | 0.39 | 0.44 | 0.52 |

- **What "기본" favors:** missing a memory is worse than recalling one that does not matter. On an on-device model it lets about 2.5 irrelevant memories through a draft in a room of 28, and more in a larger one, also for some everyday lines ([numbers](../../../../docs/hyperthymesia-testing.md#every-match-above-the-cutoff)).
- **What follows it:** recall from the draft, from the message of a reroll, and from the AI's last replies, and the memories "답변을 기억과 대조" checks a reply against.
- **What does not:** the ranking for "대화에서 배우기" and "기억에 대해 묻기", which has no cutoff, `@` search, the always-on list, what the graph links to a recalled memory, and [who is in the scene](recall.md#how-the-characters-of-the-scene-speak).
- **When it applies:** at once. A draft on screen is searched again, and nothing recalled under the old step stays meanwhile. No memory is encoded again.

## How semantic search changes recall and checking

While a model is turned on, semantic search replaces word matching in automatic recall and **never falls back to word matching**. The one exception is [how the characters of the scene speak](recall.md#how-the-characters-of-the-scene-speak), which goes by the names in the text and never by meaning:

- Every entry above the [cutoff](#how-close-a-memory-must-be) among entries that have a vector is recalled, nearest first, through the same coverage/freshness checks and with what the graph links to them. Only the [budget](recall.md#preview-and-budget) limits how many go along. Nothing else is recalled by the draft's words.
- Entries without a vector yet are not recalled.
- A draft or reroll message that cannot be encoded (because the model is paused, failed, or a cloud request failed) recalls nothing else; the chat's page then has a 의미 검색 row that says why.
- `@` search stays by words.
- Rerolls search their message the same way, including on a cloud model.
- The two newest replies are searched by semantic search the same way (cloud model included), bringing every entry above the cutoff that the draft did not recall, with nothing linked, and nothing when they cannot be encoded.
- **"답변을 기억과 대조"** finds the memories to check by semantic search the same way (cloud model included), from each sentence of the finished reply, the message it answers, and the two replies before that (see [Continuity check](continuity-check.md#finding-the-memories-to-check)).
- **"대화에서 배우기"** in a chat that knows more than 120 rows ranks every entry that has a vector against the batch it reads, without the cutoff (cloud model included; see [Learning](learning.md#which-known-rows-a-request-holds)). It encodes only the batch's lines, never a memory.

## Indexing, caching, and status

- What a chat learned is encoded as soon as it is stored, whichever way the chat learned (standard, "에이전트 학습", or "지금 배우기") and whether or not its screen was opened. Learning only tells that the chat's memories changed; semantic search reads them and encodes those without a vector.
- Only entries of a room's view are encoded (title and body). Anything the view omits has no vector and cannot be found.
- Vectors are cached on the device:
  - Entries with identical text share one vector.
  - An edited entry is encoded only if no entry on the device already has its new text.
  - Forks share the vectors of what they share with the original.
  - Imported memories use the vectors already on the device for the same title and body.
  - The cache survives switching models, turning semantic search off, and removing an on-device model's files, avoiding re-encoding costs. [Storage and backups](storage-and-backups.md#vector-retention) says when vectors are deleted.
- The chat the player opens goes first: after the model changes, the chats opened before it pause after the text in hand, or a cloud model's requests on their way, keeping the vectors they have, until the opened chat's entries have theirs. Going back to a chat that stayed open under another screen opens it again.
- While a room's entries are being encoded in the background, the composer shows a pill such as `"의미 검색 준비 12/80"`.
- The "의미 검색" page, opened from a chat, shows one of these states after "이 채팅:" under the chosen model. Opened from Crack's settings it says "사용 중" instead, or the paused state. The chat's page has a **"의미 검색"** row only for the paused and error states, and the shared screen's row names the model and where it runs, or the state "꺼짐 · 낱말로 찾음" or paused:
  - Off: `"꺼짐 · 낱말로 찾음"`
  - Building: `"준비 중 12/80 · 준비된 기억만 찾음"`
  - Ready: `"준비 완료 · 기억 80개를 의미 검색"`
  - Stale: `"기억 3개 준비 전 · 준비된 기억만 찾음"`
  - Changed model: `"모델이 바뀌어 다시 준비해야 함 · 채팅을 열면 준비"`
  - Unknown (not opened since app start): `"채팅을 열면 준비 상태를 확인"`
  - Error (red): `"오류 · <error>"`. On the page, the error alone with `"다시 시도"`
  - Paused (red, such as a cloud model whose AI connection is gone, missing model files, or unavailable runtime; stays chosen meanwhile): `"멈춤 · <why>"`
- A model that fails to encode retries when the player taps "다시 시도", opens the chat, comes back to it or to the app with the chat on screen, when the chat's memories change or a reply finishes, and when another model is chosen. When one of these happens while a request that then fails is still out, the chat is tried once more without an error shown. When it fails for a chat the player has left, the chat they opened meanwhile still gets a try of its own.
- Turning Hyperthymesia off in a chat stops encoding its memories. A cloud model's requests already on their way still finish.
- One chat is encoded at a time. An on-device model encodes one text at a time, and a cloud model is sent up to four requests at once. Crack's OkHttp client runs at most five requests to a host at a time, so one stays free for a draft.
- When a cloud provider answers HTTP 429, the refused memories wait 5 seconds and are sent again. Refusals in a row wait 10, 20, and then 40 seconds, 75 seconds in all, which outlasts a quota counted by the minute. From the first refusal on, one request is sent at a time until nothing is left to encode. The status stays "준비 중" meanwhile, and a fifth refusal in a row shows as the model's error. A draft that is refused is not sent again.
- Typing and Send never block on encoding (Send waits at most 2 s for a pending recall; see [Recall](recall.md)). Only the newest draft waiting is encoded.

## Background notification

While a room's entries are encoded, Hyperthymesia shows an Android notification titled **"의미 검색 준비 중"**, and indexing continues after leaving the chat or app:

- Names the chat being encoded and shows progress (entries with vectors out of total). Tapping opens that chat.
- Dismisses once nothing remains to encode (last room finishes, model fails, or model/entries change with nothing else waiting).
- Learning's end and encoding's start overlap: the notification shows from the moment learning stores a batch, as `"준비할 기억 확인 중"` until the chat's memories are read, so Android never sees the app without a task between the two. It goes away at once when every memory has its vector.
- Otherwise entries already cached show no notification.
- When learning runs at the same time, each shows its own notification.
- Android allows starting the background service that keeps the app running only while the app is in the foreground (unless learning or another task already holds the service), and from Android 15 stops the service after six hours per day.

## On-device runtime and pack format

On-device encoders run in `libpalace_embed.so`, a Rust library in the Inject extension (`crack/morphe-patches/extensions/inject/src/main/rust/embed`) using Hugging Face's `tokenizers` and Sonos Tract (NNEF format). The Hyperthymesia patch bundles it for arm64 only (about 12 MB).

- `tract-core` and `tract-nnef` are built from `patched/`, generated by `patch-tract` from the published crates and `patches/`. Those patches drop registrations for operators no pack uses (convolution, pooling, FFT, scan, LSTM/GRU, resize), so a pack needing one fails to load. To bump Tract, update versions and checksums in `patch-tract`, rename and refresh the patches, and verify the `embed` example gives matching vectors with and without them.
- Packs are downloaded to `files/crack-inject/embed/<pack>/`.

To build a pack:

1. Run `scripts/build-pack.py` with the pack's Hugging Face model (`cls` for ALBERT, `mean` otherwise; EmbeddingGemma 2 exports without its vision and audio encoders and needs a Transformers release that recognizes it).
2. Run `uv run --with numpy python scripts/quantize.py <float-dir> <pack-dir>` with Python 3.11 or newer.

The source float packs are kept at `models/float/<pack>/`.

## Cloud encoder packs

Cloud packs send data off the device instead of downloading files (see [Data sent to cloud models](data-sent.md)):

- **Gemini Embedding 2 (`gemini-embedding-2`, 768 dimensions):** sends entries' titles and bodies (32 per call, up to four calls at once), drafts rested 800 ms, (when enabled) replies or reply sentences, and the completed turns a learning chat with more than 120 known rows reads, through the Gemini connection picked for the pack.
- **OpenAI `text-embedding-3-small` (768 dimensions):** sent the same way through the OpenAI API or OpenAI-compatible connection picked for it. `text-embedding-3-large` is not offered.

Until a connection is picked for a cloud pack, or after it is removed, nothing is sent; no other connection stands in.

Evaluation scripts and test sets live in `scripts/eval` ([how to use them](../scripts/eval/README.md)).

## Not done yet

- Waiting 500 ms and skipping bare names before encoding a draft on the device.
- Cache row/size limits with eviction of vectors still compared.
- Releasing the runtime under memory pressure.
- A signed pack manifest with reference probes.
- Library notices for the Rust crates in "Palace 정보".
- Neither ALBERT nor Ko-SRoBERTa states a license on its model page.
