# Data Sent to Cloud Models

By default, drafting, `@` search, word-based recall, and on-device semantic search stay on the device. The **"데이터 전송 대상"** section at the top of the shared "Hyperthymesia 설정" screen shows which AI connection and model receive each kind of data.

## What each category sends

| Category | UI label | Features that send it |
| --- | --- | --- |
| Completed turns | 끝난 대화 턴 | **대화에서 배우기** (`learn`): sends the context turn and the batch of completed player messages and story replies to the shared learning connection and model. With "에이전트 학습", also the earlier messages of the same chat that stored rows were learned from, in full, when the model asks for them ([Agentic learning](learning.md#agentic-learning)), also during a review. **기억에 대해 묻기** (`ask`): sends the messages a memory was learned from, in full, to the learning connection when the model asks for them. **의미 검색** (`semantic`): when a cloud encoder pack is chosen and a chat that learns knows more than 120 rows, sends the same context turn and batch, as passages of whole sentences (32 per call), to that pack's connection, to rank the chat's memories for the learning request. |
| Drafts | 쓰던 메시지 | **연결된 기억 확인** (`links`): sends the rested draft (after 750 ms) to the decision connection. **의미 검색** (`semantic`): when a cloud encoder pack is chosen, sends the newest rested draft (after 800 ms) to that pack's connection. |
| Memories | 기억 | **대화에서 배우기** (`learn`): sends up to 120 known rows with their IDs: all of them, or in a chat that knows more the ones its batch is most about ([Learning](learning.md#which-known-rows-a-request-holds)). With "에이전트 학습", also the rows the model's searches and reads return, from the same chat ([Agentic learning](learning.md#agentic-learning)). When the player presses "기존 기억 다시 살펴보기", every learned row of that chat ([Reviewing the stored memories](learning.md#reviewing-the-stored-memories)). **기억에 대해 묻기** (`ask`): sends up to 120 rows with their IDs, and what the model's lookups return: other rows, their earlier versions, and the change history, which holds the text of deleted memories. **판단 모델 확인** (`checks`): the link check and continuity check send the candidate memory statements. **의미 검색** (`semantic`): when a cloud encoder pack is chosen, sends each room entry's title and body (32 per call). |
| Replies | 답변 | **답변을 기억과 대조** (`replies`): sends the checked reply's sentences (with surrounding sentences and the player's last message) to the decision connection. **의미 검색** (`semantic`): when a cloud encoder pack is chosen **and** either shared switch "AI 답변으로도 기억 찾기" or "답변을 기억과 대조" is on, sends the reply (once per reply for reply recall) or its sentences (for continuity check) to that pack's connection. |
| Questions about the memories | 기억에 대한 질문 | **기억에 대해 묻기** (`ask`): sends the question and the last six answered ones with their answers to the learning connection, only when the player asks ([Asking about the memories](settings.md#asking-about-the-memories)). **의미 검색** (`semantic`): when a cloud encoder pack is chosen and the chat has more than 120 memories, sends the question, the one before it, and the model's searches to that pack's connection. |

A prompt the player edited goes with the requests it belongs to, on the same connection. The note of the `[OOC 기억]` block goes to Crack with the message ([Prompts](settings.md#prompts)).

## Routing and fallback rules

- **Learning (`대화에서 배우기`):** sends only from chats where learning is on (shared setting or per-chat override). If the chosen connection was removed, nothing is learned and the shared screen displays an error note.
- **Questions (`기억에 대해 묻기`):** use the learning connection and model, also from chats where learning is off, and only when the player asks. If that connection was removed, nothing can be asked and no other stands in.
- **Decision checks (`연결된 기억 확인` and `답변을 기억과 대조`):** use the shared "판단 모델 연결" and "판단 모델" (defaulting to the connection's default decision model). When "판단 모델 연결" is left as "AI 학습 연결과 같음", checks inherit the learning connection and run only for chats that learn. If an explicitly chosen decision connection cannot answer, nothing is checked and the shared screen displays an error note.
- **Cloud encoder packs (`Gemini Embedding 2`, `OpenAI text-embedding-3-small`):** send only while that pack is selected under "의미 검색" on the shared screen, and only through the specific AI connection picked for that pack under "의미 검색 모델·연결". Until a connection is picked, or after it is removed, nothing is sent; no other connection stands in.
- **Session usage:** each model call names its feature for the `ai` plugin's session usage accounting.

## What never leaves the device

- Cues and Crack's own summaries are never sent to the learning model.
- Drafts and memories stay on the device when using word-based recall, `@` search, or an on-device semantic search pack (with link check off).
- Every feature sends only from chats that enabled it (shared switch or per-chat override), except questions, which any chat sends when the player asks one.
