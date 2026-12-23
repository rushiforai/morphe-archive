# Semantic Search

Hyperthymesia can find memories by semantic search (`의미 검색`) using one shared encoder model chosen on the shared settings screen, either running on the device or through a cloud provider.

## Choosing and downloading models

- The **"의미 검색 모델·연결"** page on the shared screen lists available encoder packs (`src/embed/packs.ts`).
- Each on-device pack is downloaded from `<encoderPacksUrl>/<pack>/<file>`, where the patch option `encoderPacksUrl` defaults to `https://assets.hyperthymesia.cc/models`. Downloads are verified against the sizes and SHA-256 digests in `src/embed/packs.ts`. With the patch option empty, the page offers no download.
- Under **"의미 검색"** on the shared screen, the player picks one model for every chat (stored in `setting` row `encoder`). Without one, chats find memories by words only.
- Deleting the on-device model currently in use turns semantic search off.
- The native runtime holds that one model at a time.

## How semantic search changes recall and checking

While a model is turned on, semantic search replaces word matching in automatic recall and **never falls back to word matching** (`src/embed/semantic.ts`, `src/compose/recall.ts`):

- Only the nearest entry above the model's cutoff among entries that have a vector is recalled, through the same coverage/freshness checks and with what the graph links to it. Nothing is recalled by the draft's words.
- Entries without a vector yet are not recalled.
- A draft or reroll message that cannot be encoded (because the model is paused, failed, or a cloud request failed) recalls nothing; the 의미 검색 row shows why.
- `@` search stays by words.
- Rerolls search their message the same way, including on a cloud model.
- With **"AI 답변으로도 기억 찾기"** on, the reply is searched by semantic search the same way (cloud model included), bringing the nearest entry above the cutoff that the draft did not recall, with nothing linked, and nothing when it cannot be encoded.
- **"답변을 기억과 대조"** pairs every sentence of a finished reply by semantic search the same way (cloud model included; see [Continuity check](continuity-check.md)).
- **"대화에서 배우기"** in a chat that knows more than 120 rows ranks every entry that has a vector against the batch it reads, without the cutoff or the limit of eight (cloud model included; see [Learning](learning.md#which-known-rows-a-request-holds)). It encodes only the batch's lines, never a memory.

## Indexing, caching, and status

- Only entries of a room's view are encoded (title and body). Anything the view omits has no vector and cannot be found.
- Vectors are stored in `shared_vector` by model `space` and text digest, and `vector_ref` links each revision to its vector (`src/schema.ts`, `src/embed/semantic.ts`).
  - Entries with identical text share one vector.
  - Editing creates a new revision, encoded only if no revision on the device already has that text.
  - A removed or rewound entry leaves the view and is never compared.
  - Forks share the vectors of shared revisions.
  - Importing links imported revisions to existing vectors on the device with the same title and body inside the import transaction, so replaced chains can be swept without re-encoding.
  - Vectors stay as long as their revision is retained and their pack's `space` still exists, for cloud and on-device models alike. Indexes survive switching models, turning semantic search off, and removing an on-device model's files, avoiding re-encoding costs.
- The chat the player opens goes first: after the model changes, the chats opened before it pause after the text in hand, or a cloud model's requests on their way, keeping the vectors they have, until the opened chat's entries have theirs.
- While a room's entries are being encoded in the background, the composer shows a pill such as `"의미 검색 준비 12/80"`.
- The room page's **"의미 검색"** row, and under the chosen model on the shared screen the line `"이 채팅:"` (when opened from a chat), show one state after the model's name:
  - Off: `"꺼짐 · 낱말로 찾음"`
  - Building: `"준비 중 12/80 · 준비된 기억만 찾음"`
  - Ready: `"준비 완료 · 기억 80개를 의미 검색"`
  - Stale: `"기억 3개 준비 전 · 준비된 기억만 찾음"`
  - Changed model: `"모델이 바뀌어 다시 준비해야 함 · 채팅을 열면 준비"`
  - Unknown (not opened since app start): `"채팅을 열면 준비 상태를 확인"`
  - Error (red, with `"다시 시도"` button): `"오류 · <error>"`
  - Paused (red, such as a cloud model whose AI connection is gone, missing model files, or unavailable runtime; stays chosen meanwhile): `"멈춤 · <why>"`
- The shared screen also counts other chats currently being encoded. A model that fails to encode retries when the player taps "다시 시도", and also at the room's next view or choice.
- One chat is encoded at a time. An on-device model encodes one text at a time, and a cloud model is sent up to four requests at once (`CLOUD_PARALLEL`). Crack's OkHttp client runs at most five requests to a host at a time, so one stays free for a draft.
- When a cloud provider answers HTTP 429, the refused memories wait 5 seconds and are sent again. Refusals in a row wait 10, 20, and then 40 seconds (`RATE_WAITS_MS`), 75 seconds in all, which outlasts a quota counted by the minute. From the first refusal on, one request is sent at a time until nothing is left to encode. The status stays "준비 중" meanwhile, and a fifth refusal in a row shows as the model's error. A draft that is refused is not sent again.
- Typing and Send never block on encoding (Send waits at most 2 s for a pending recall; see [Recall](recall.md)). Only the newest draft waiting is encoded.
- Cutoffs round the highest filler score on the test set up to the next hundredth.

## Background notification

While a room's entries are encoded, Hyperthymesia shows an Android notification titled **"의미 검색 준비 중"** and holds the Inject extension's background service so indexing continues after leaving the chat or app (`src/embed/semantic.ts`, `src/platform/crack.ts`):

- Names the chat being encoded and shows progress (entries with vectors out of total). Tapping opens that chat.
- Dismisses once nothing remains to encode (last room finishes, model fails, or model/entries change with nothing else waiting).
- Entries already cached show no notification.
- When learning runs at the same time, each shows its own notification.
- Android allows starting the hold only while the app is in the foreground (unless learning or another task already holds the service), and from Android 15 stops the service after six hours per day.

## On-device runtime and pack format

On-device encoders run in `libpalace_embed.so`, a Rust library in the Inject extension (`crack/morphe-patches/extensions/inject/src/main/rust/embed`) using Hugging Face's `tokenizers` and Sonos Tract (NNEF format). The Hyperthymesia patch bundles it for arm64 only (about 12 MB).

- `tract-core` and `tract-nnef` are built from `patched/`, generated by `patch-tract` from the published crates and `patches/`. Those patches drop registrations for operators no pack uses (convolution, pooling, FFT, scan, LSTM/GRU, resize), so a pack needing one fails to load. To bump Tract, update versions and checksums in `patch-tract`, rename and refresh the patches, and verify the `embed` example gives matching vectors with and without them.
- `EmbedMethods.kt` backs `palace.native`'s `embed*` methods (called via `src/platform/encoder.ts`) and downloads packs to `files/crack-inject/embed/<pack>/`.

To build a pack:

1. Run `scripts/build-pack.py` with the Hugging Face source below (`cls` for ALBERT, `mean` otherwise; EmbeddingGemma 2 exports without its vision and audio encoders and needs a Transformers release that recognizes it).
2. Run `uv run --with numpy python scripts/quantize.py <float-dir> <pack-dir>` with Python 3.11 or newer.

Tract's Q8_0 format stores 32 signed weights with one half-precision scale. The converter transposes linear weights to group input channels, keeps embedding rows in lookup order, leaves biases, normalization, and activations in floating point, and copies `tokenizer.json` unchanged. The source float packs are kept at `models/float/<pack>/`.

## Cloud encoder packs

Cloud packs send data off the device instead of downloading files (see [Data sent to cloud models](data-sent.md)):

- **Gemini Embedding 2 (`gemini-embedding-2`, 768 dimensions, cutoff 0.80):** sends entries' titles and bodies (32 per call, up to four calls at once), drafts rested 800 ms, (when enabled) replies or reply sentences, and the completed turns a learning chat with more than 120 known rows reads, through the Gemini connection picked for the pack.
- **OpenAI `text-embedding-3-small` (768 dimensions, cutoff 0.39):** sent the same way through the OpenAI API or OpenAI-compatible connection picked for it. `text-embedding-3-large` is not offered.

Until a connection is picked for a cloud pack, or after it is removed, nothing is sent; no other connection stands in.

Evaluation scripts and test sets live in `scripts/eval` ([how to use them](../scripts/eval/README.md)).

## Not done yet

- Using the nearest eight entries for role and graph checks (only the nearest one is used for drafts; reply recall walks the nearest eight for the first passing non-duplicate entry).
- Waiting 500 ms and skipping bare names before encoding a draft on the device.
- Cache row/size limits with eviction of vectors still compared.
- Releasing the runtime under memory pressure.
- A signed pack manifest with reference probes.
- Library notices for the Rust crates in "Palace 정보".
- Neither ALBERT nor Ko-SRoBERTa states a license on its model page.
