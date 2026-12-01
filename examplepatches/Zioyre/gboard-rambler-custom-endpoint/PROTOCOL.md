# Rambler Custom Endpoint Protocol (v1)

Shared wire protocol between:
- **Gboard Patch Pack:** `gboard-rambler-custom-endpoint` (Android Morphe extension inside Gboard)
- **Self-Hosted Gateway:** `rambler-voice-gateway` (local streaming STT + streaming LLM / Voxtral server)

Both backend pipelines (`stt_llm` and `voxtral`) are served behind this exact same endpoint so the Android client never changes when switching backends or models.

---

## 1. Health & Capability Check

`GET /v1/rambler/health`

Headers:
- `Authorization: Bearer <token>` (optional unless `GATEWAY_AUTH_TOKEN` is set)

Response `200 OK`:
```json
{
  "status": "ok",
  "protocol_version": 1,
  "active_mode": "stt_llm",
  "available_modes": ["stt_llm", "voxtral"],
  "stt_backend": "parakeet",
  "llm_backend": "openai_compatible",
  "voxtral_backend": "llama_cpp"
}
```

---

## 2. Streaming Dictation WebSocket

`WS /v1/rambler/stream` (or `WSS /v1/rambler/stream`)

Auth:
- `Authorization: Bearer <token>` HTTP upgrade header (preferred)
- Fallback query parameter: `?token=<token>`

### Lifecycle

1. **Client connects** and immediately sends a `start` JSON text frame.
2. **Server replies** with `ready` JSON text frame.
3. **Client streams audio** as WebSocket **binary frames** (`pcm_s16le`, 16,000 Hz, mono, 80–100 ms chunks = 2,560–3,200 bytes per frame) while the user speaks.
4. **Server optionally emits `partial` JSON text frames** during speech (`stage: "stt"`) and during LLM/Voxtral generation (`stage: "llm"` or `stage: "voxtral"`).
5. **Client sends `stop`** (user tapped stop / silence auto-stop triggered) or **`cancel`** (abort without committing).
6. **Server emits `processing`** (signals the keyboard UI / waveform to enter its processing animation), finalizes STT tail + LLM cleanup (or Voxtral pass), and emits **`final`**.
7. On any error, server emits **`error`** and closes cleanly if fatal.

### Client → Server Frames

#### `start` (JSON text)
```json
{
  "type": "start",
  "protocol_version": 1,
  "session_id": "550e8400-e29b-41d4-a716-446655440000",
  "audio": {
    "encoding": "pcm_s16le",
    "sample_rate": 16000,
    "channels": 1
  },
  "mode": "auto",
  "language": "en",
  "context": {
    "custom_instruction": "Keep it concise and natural.",
    "dictionary_words": ["GboardWu", "Rambler", "Voxtral"],
    "app_context": {
      "package_name": "com.Slack",
      "app_name": "Slack",
      "input_type": "text_multi_line",
      "hint": "Message #general"
    },
    "append_only": true,
    "surrounding_text": {
      "before_cursor": "",
      "selected_text": "",
      "after_cursor": ""
    }
  },
  "options": {
    "streaming_partials": true,
    "cleanup": true
  }
}
```
Field rules:
- `mode`: `"auto"` (use server default), `"stt_llm"`, or `"voxtral"`.
- `language`: BCP-47 / ISO-639-1 tag (e.g. `"en"`, `"zh-TW"`) or `"auto"` / `null`.
- Privacy enforcement:
  - When `app_context` is disabled on the client, omit it or send `null`.
  - When `append_only` is `true`, `surrounding_text.before_cursor` and `after_cursor` are empty strings (selected text may still be sent if selected-text-only editing is active).
  - `dictionary_words` is omitted or `[]` if disabled.

#### Audio chunks (Binary)
- Raw little-endian 16-bit signed mono PCM at 16,000 Hz (`pcm_s16le`).

#### `stop` (JSON text)
```json
{
  "type": "stop",
  "session_id": "550e8400-e29b-41d4-a716-446655440000"
}
```

#### `cancel` (JSON text)
```json
{
  "type": "cancel",
  "session_id": "550e8400-e29b-41d4-a716-446655440000"
}
```

### Server → Client Frames

#### `ready` (JSON text)
```json
{
  "type": "ready",
  "session_id": "550e8400-e29b-41d4-a716-446655440000",
  "mode": "stt_llm"
}
```

#### `partial` (JSON text)
```json
{
  "type": "partial",
  "session_id": "550e8400-e29b-41d4-a716-446655440000",
  "stage": "stt",
  "text": "I was thinking we should",
  "delta": "we should",
  "is_stable": false
}
```
- `stage`: `"stt"` | `"llm"` | `"voxtral"`.
- `text`: full accumulated text for that stage so far.
- `delta`: optional newly appended fragment.

#### `processing` (JSON text)
```json
{
  "type": "processing",
  "session_id": "550e8400-e29b-41d4-a716-446655440000",
  "mode": "stt_llm"
}
```

#### `final` (JSON text)
```json
{
  "type": "final",
  "session_id": "550e8400-e29b-41d4-a716-446655440000",
  "mode": "stt_llm",
  "raw_transcript": "uh I was thinking we should ship it tomorrow",
  "text": "I was thinking we should ship it tomorrow.",
  "metrics": {
    "audio_duration_ms": 4200,
    "stt_tail_ms": 115,
    "llm_ms": 310,
    "total_post_stop_ms": 430
  }
}
```

#### `error` (JSON text)
```json
{
  "type": "error",
  "session_id": "550e8400-e29b-41d4-a716-446655440000",
  "code": "backend_error",
  "message": "Description of failure",
  "retryable": true
}
```

---

## 3. Non-Streaming HTTP Fallback

`POST /v1/rambler/transcribe`

`multipart/form-data`:
- `file`: WAV or raw PCM audio file
- `metadata`: optional JSON string matching the `start` payload's `{ mode, language, context, options }`

Response `200 OK`: Same JSON body as the `final` WebSocket frame.
