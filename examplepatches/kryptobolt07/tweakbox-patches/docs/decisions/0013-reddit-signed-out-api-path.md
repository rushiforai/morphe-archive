# 0013. Use Reddit's own anonymous OAuth token and GraphQL endpoints for signed-out reads

- **Status:** `proposed`
- **Date:** `2026-12-13`
- **Scope:** `reddit`
- **Summary:** Perform signed-out reads in Reddit Android by reusing the app's own anonymous logged-out token flow and native GraphQL persisted queries, carrying zero signed-in session credentials.
- **Related:** [reddit-signed-out-view](../specs/reddit-signed-out-view.md), [reddit-removal-detection](../specs/reddit-removal-detection.md), [ADR 0003](0003-reddit-tweaks-is-a-behaviour-reference.md), `T-014`, `T-017`

## Context

Both on-demand signed-out viewing ([reddit-signed-out-view](../specs/reddit-signed-out-view.md)) and future silent-removal detection ([reddit-removal-detection](../specs/reddit-removal-detection.md), shared infrastructure `S4`) need a reliable, read-only way to fetch Reddit's public view of a post, comment, or profile while the user remains signed in.

In Reddit `2026.49.0` (`[note:signed-out-view]`), the app acquires anonymous logged-out OAuth JWTs via `POST https://www.reddit.com/auth/v2/oauth/access-token/loid` (Basic auth with `R.string.oauth_client_id`, `{"scopes":["*","email","pii","adsread","adsedit"]}`) and sends all Apollo/REST API traffic through OkHttp clients finalized by a shared builder helper. Post Detail renders inside `PostDetailPagerScreen` backed by `RedditLinkRepository` (`LinkRequestStrategy.ONLY_NETWORK` + `updateCachedLink`). Unlike the browser extension — which relies on an ephemeral `credentialless` iframe hitting web HTML fragments — Android can drive Reddit's own native Post Detail screen and Apollo/OkHttp stack directly with a swapped anonymous `Bearer` token.

## Options

### A. Acquire a fresh `loid` Bearer token and route native Post Detail through an OkHttp interceptor

Acquire a cookie-free anonymous `loid` Bearer token from `POST https://www.reddit.com/auth/v2/oauth/access-token/loid` using Reddit's own `R.string.oauth_client_id`, then open Reddit's own `PostDetailPagerScreen` while an OkHttp interceptor swaps `Authorization: Bearer <anonymousToken>` (and strips signed-in cookies/identity headers) on read-only post/comment API calls, forces `LinkRequestStrategy.ONLY_NETWORK`, skips `updateCachedLink` writes, and blocks write mutations.

**Pros:** 100% native Reddit Post Detail UI (galleries, videos, markdown, flair, collapsible comments, sort picker, themes) and Reddit's own Apollo/OkHttp stack; zero persisted-query hash maintenance for viewing; zero third-party services; zero user-session or Room cache leakage; the token fetcher is directly reusable by `T-014` (`S4`). **Cons:** Requires scoping the OkHttp interceptor carefully to read-only post/comment traffic so background signed-in requests (chat, inbox, notifications) stay untouched; anonymous responses still obey server-side restrictions. **Cost:** Low (small token/interceptor helper + `PostDetailPagerScreen` lifecycle hooks).

### B. Load public web pages or `.json` endpoints directly over OkHttp / WebView

Fetch `www.reddit.com/...` HTML partials or legacy `.json` URLs without auth, or load them inside an off-screen Android `WebView`.

**Pros:** Avoids persisted query hashes. **Cons:** `.json` endpoints are heavily rate-limited/403-blocked without browser cookies; `WebView` is slow, heavy on memory, shares app WebView cookie jars unless painstakingly isolated, and does not use the app's own API stack. **Cost:** Medium–high and fragile.

### C. Toggle Reddit's native Anonymous Browsing mode temporarily

Switch the active app session into Reddit's built-in Anonymous Browsing mode and navigate to the post.

**Pros:** Zero custom viewer code. **Cons:** Disrupts the signed-in session and navigation stack, loses scroll/draft state, triggers stock incognito NSFW login walls (`AuthNsfwBottomSheetViewModel` / `PostLoadedNsfwIncognitoVerifyEventHandler`), and cannot back background checks (`T-014`). **Cost:** High UX regression.

## Decision

Recommend **Option A**, applied to the reply instead of the screen: a shared anonymous `loid` token helper (`S4`) in `extensions/reddit/`, and an OkHttp interceptor that replaces a withheld post's reply with the public one before Reddit reads it. Post Detail stays Reddit's own. The first version opened a second `PostDetailPagerScreen` and was replaced ([journal](../journal/2026-12-13-reddit-signed-out-screen-swap.md)).

To accept this ADR, verify on a signed-in emulator (`2026.49.0`):
1. The anonymous token request succeeds without modifying or leaking the signed-in session.
2. Post Detail renders a withheld 18+ post and its comments from the public replies without polluting the signed-in feed cache.
3. No signed-in cookies, `Authorization` headers, or write mutations are ever sent on the signed-out path, and pressing Back immediately restores signed-in networking.

## Consequences

- Provides one shared signed-out transport (`S4`) for both on-demand **View signed out** (`T-017`) and future **Removal detection** (`T-014`).
- Keeps signed-in sessions, drafts, and scroll positions completely untouched.
- Requires re-checking the persisted query IDs and token bridge anchors on every Reddit version bump (automated via `npm run anchors:check`).
- Must honour server-side HTTP/GraphQL restrictions honestly (never replace a reply that marks the account as underage, and never bypass private or quarantined access controls).
- Write mutations stay blocked while signed out. A signed-in comment on an 18+ post cannot work even when the request is replayed with the signed-in credentials: the account has no mature access, so Reddit answers `THING_NOT_FOUND` for the post (see the spec's Dead ends).

## Revisit when

- Reddit changes or removes the `v2/oauth/access-token/loid` endpoint or requires interactive attestation for anonymous tokens.
- A live probe shows that `gql-fed.reddit.com` blocks anonymous `PostsByIds` / `PostComments` queries in favour of another native app endpoint.
