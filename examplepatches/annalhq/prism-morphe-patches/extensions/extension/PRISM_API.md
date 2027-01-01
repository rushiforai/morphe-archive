# Prism API integration

The Android client uses Prism’s existing extension API. This reference describes the contract inspected at Prism commit `505d850`. [Prism source](https://github.com/annalhq/prism/tree/505d8501c232f1c556cb21438247be58f74377be)

## Endpoints

Requests with a JSON body use `Content-Type: application/json`. Authenticated requests use `Authorization: Bearer <extension token>`.

| Method and path | Authentication | Purpose |
| --- | --- | --- |
| `POST /api/v1/extension/pair` | One-time code in the body | Pair the device and receive its token and connection ID. |
| `PATCH /api/v1/extension/connection` | Extension token | Rename the paired device. |
| `GET /api/v1/extension/catalog` | Extension token | Check the connection and load existing tags when requested. |
| `POST /api/v1/extension/bookmarks` | Extension token | Save a post. |

## Pairing and credentials

Generate a one-time pairing code under **Account** in Prism. The client decodes the origin from `prism1.<encoded origin>.<secret>` to show the destination before sending anything. It posts `code` and `name` to that origin. The name defaults to **Prism for NewX**. Prism returns `token` and `connectionId`. Expired or previously redeemed codes return HTTP 410. [Pairing route](https://github.com/annalhq/prism/blob/505d8501c232f1c556cb21438247be58f74377be/frontend/src/routes/api/v1/extension/pair/%2Bserver.ts)

Renaming sends a JSON body containing `name`. Prism normalizes whitespace and accepts names from 1 to 60 Unicode code points. The client updates the stored name after HTTP 200 confirms it. **Test connection** verifies that the authenticated catalog response can be read. [Rename route](https://github.com/annalhq/prism/blob/505d8501c232f1c556cb21438247be58f74377be/frontend/src/routes/api/v1/extension/connection/%2Bserver.ts) · [Catalog route](https://github.com/annalhq/prism/blob/505d8501c232f1c556cb21438247be58f74377be/frontend/src/routes/api/v1/extension/catalog/%2Bserver.ts)

The token has catalog-read and bookmark-create scopes and no scheduled expiry. **Disconnect** clears credentials and pending saves on Android. Revoke the connection in Prism’s **Account** panel to invalidate the server token. Invalid or revoked credentials return HTTP 401. [Token lifecycle](https://github.com/annalhq/prism/blob/505d8501c232f1c556cb21438247be58f74377be/frontend/src/lib/server/extension-auth.ts)

Android saves the origin, connection ID, token, and device name in an encrypted record outside backups, using a dedicated Android Keystore AES-GCM key. HTTP requests use the paired origin and platform TLS validation. HTTP loopback is subject to Android’s cleartext policy. The client disables cookies, authentication fallback, and redirects.

## Save a post

The create request accepts up to 1 MiB. A quick save sends the expanded title, canonical post URL, and an empty `tagIds` array.

```json
{
  "protocolVersion": 1,
  "operationId": "b07f8208-23c2-480f-aba5-09cbbbdbb604",
  "command": {
    "type": "extension.bookmark.create",
    "id": "4e80024d-393b-4899-8c45-c6b88c9945e3",
    "kind": "social",
    "title": "A title for the post",
    "url": "https://x.com/example/status/20",
    "tagIds": []
  }
}
```

`operationId` and `command.id` are distinct UUIDs. `title` is required and limited to 500 characters. The client expands the saved template before queuing the request. `{username}` is the author’s `@handle`, and `{display_name}` is the profile name from the loaded post, with the handle as a fallback. The default title is `Post by @handle on X`, or `Post on X` if the handle is missing. The inline action uses `https://x.com/{handle}/status/{id}` when the handle is available and `https://x.com/i/status/{id}` otherwise. [Bookmark route](https://github.com/annalhq/prism/blob/505d8501c232f1c556cb21438247be58f74377be/frontend/src/routes/api/v1/extension/bookmarks/%2Bserver.ts) · [Command validation](https://github.com/annalhq/prism/blob/505d8501c232f1c556cb21438247be58f74377be/frontend/src/lib/domain/validation.ts)

A long press lets the user edit the expanded title and optionally choose one existing tag for the new save. **Add tag** loads IDs and names from the paired instance’s catalog on demand. The selected ID goes into `tagIds` and is accepted by the capture worker only for the connection that supplied it. An already queued save keeps its original title and tags. [Extension catalog route](https://github.com/annalhq/prism/blob/505d8501c232f1c556cb21438247be58f74377be/frontend/src/routes/api/v1/extension/catalog/%2Bserver.ts)

| HTTP | Result | Body |
| --- | --- | --- |
| `200` | `accepted` | `protocolVersion`, `operationId`, `status`, and a `frame` containing `protocolVersion`, `operationId`, decimal-string `seq`, and `changes` |
| `200` | `already_exists` | `protocolVersion`, `operationId`, `status`, and the existing `bookmark` projection |
| `409` | `rejected` | `protocolVersion`, `operationId`, `status`, and `error` with `code`, `message`, and optional `id`, `existingId`, or `currentRevision` |
| Route error | HTTP status such as `400`, `401`, `403`, `413`, or `415` | Prism errors provide `code`, `message`, and `requestId`. A gateway can return a body in a different format. |

After authenticating the owner, Prism validates the command, locks the vault, and executes the write in a transaction. It stores the entity, bookmark, and any associated changes, then stores a receipt under the operation ID. Replaying the same payload returns that receipt. Reusing the operation ID with another payload yields `operation_id_reused`. Duplicate detection compares normalized URLs for active bookmarks. Different permalink forms for the same numeric post ID can therefore produce separate bookmarks. A duplicate extension save that includes a description or a highlight can append to the existing bookmark and return `accepted`. The basic Android request omits those fields and surfaces duplicates as `already_exists`. [Command transaction](https://github.com/annalhq/prism/blob/505d8501c232f1c556cb21438247be58f74377be/frontend/src/lib/server/vault/commands.ts) · [Operation receipts](https://github.com/annalhq/prism/blob/505d8501c232f1c556cb21438247be58f74377be/frontend/src/lib/server/vault/receipts.ts) · [URL normalization](https://github.com/annalhq/prism/blob/505d8501c232f1c556cb21438247be58f74377be/frontend/src/lib/domain/urls.ts)

The command also accepts `newTags` entries with a UUID and name, a `person` reference with an existing ID, a description of up to 10,000 characters, and a selected-text `highlight` with optional surrounding context. Prism applies the selected tags, adds a manual person association when supplied, and automatically adds the `tweets` tag for a recognized post URL. Space assignment and Markdown notes are separate from this capture command. The server fetches post text, media, and author details separately when an authenticated reader requests `GET /api/v1/tweets/{id}` for a rich preview. [Command schema](https://github.com/annalhq/prism/blob/505d8501c232f1c556cb21438247be58f74377be/frontend/src/lib/domain/contracts.ts) · [Automatic tweet tagging](https://github.com/annalhq/prism/blob/505d8501c232f1c556cb21438247be58f74377be/frontend/src/lib/server/vault/tweets.ts) · [Tweet preview route](https://github.com/annalhq/prism/blob/505d8501c232f1c556cb21438247be58f74377be/frontend/src/routes/api/v1/tweets/%5Bid%5D/%2Bserver.ts)

## Android background delivery

The save action writes pending saves to an app-private outbox outside Android backups. Each entry keeps the prepared request and its original IDs and is bound to the Prism instance origin and pairing ID. Credentials are read from the paired connection at delivery time. Repeated taps on the same post share one pending save, and disconnecting discards pending saves. The outbox holds up to 32 saves.

Android JobScheduler runs delivery when a network is available and persists scheduled jobs across device reboots. Only an operation ID is passed in the scheduler extras. A transient network error, timeout, rate limit, or server failure retries with the original payload and operation ID, for up to five delivery attempts. The job requests exponential backoff starting at 15 seconds. Android controls actual delivery timing. An authentication, certificate, or protocol error ends delivery and shows feedback. If a job disappears from the scheduler, a later save tap reschedules pending entries for that connection. [Android JobScheduler](https://developer.android.com/reference/android/app/job/JobScheduler) · [Android job persistence](https://developer.android.com/reference/android/app/job/JobInfo.Builder#setPersisted(boolean))

An accepted or duplicate response fills the inline Prism icon with NewX’s active tint. A confirmation pill can appear when the active NewX window has focus. The icon tracks recent confirmations in the current app process and resets when the connection is cleared.

Run the mock tests with `./gradlew :extensions:extension:testDebugUnitTest`.
