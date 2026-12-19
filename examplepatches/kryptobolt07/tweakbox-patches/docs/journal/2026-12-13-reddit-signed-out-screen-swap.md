# Signed-out view: what the screen-swap approach taught us

- **Date:** `2026-12-13`
- **Scope:** `reddit/signed-out-view`
- **Summary:** Opening withheld mature posts in a second signed-out screen needed a cover, timers and wide request routing. Replacing the withheld reply before Reddit reads it needs none of them.
- **App version:** `2026.49.0` (`2649050`)
- **Related:** [Signed-Out View](../specs/reddit-signed-out-view.md), [ADR 0013](../decisions/0013-reddit-signed-out-api-path.md)

## The approach that was replaced

Post Detail loaded the post signed in. When it classified the post as mature or failed with an age reason, the patch built a second `PostDetailPagerScreen` from the same arguments and replaced the first through the app's own replace call. While the second screen was attached, an interceptor sent its traffic with the anonymous token. An opaque cover with native shimmer hid the first screen's error during the swap.

The last version is kept locally in `artifacts/diagnostics/signed-out-screen-swap-20261214/` (tracked diff plus new files).

## Findings that stay useful

**Post Detail**
- The pager takes its post from the `selectedLinkId` argument. Without `listingType` it holds one post, as it does for deep links.
- The pager saves its visible page as `visible_link_id`. Its page list has no current index until layout, so early reads must fall back to the argument.
- The age error is announced twice. The load-failure event can arrive on a worker, and the error text is resolved during composition on the main thread. Only the second is early enough to cover the same frame.
- Both the mature classifier and `PostDetailLoadFailedEventHandler` hold `PostDetailScreenArguments`, which names the post. The handler keeps it in a private field, so another class reading it fails with `IllegalAccessError` at run time, not at patch time. That made one build look like the unpatched app.
- A classifier also runs for pages the pager only preloads. Acting on it without the post id replaced the wrong post.

**Transitions**
- The incoming screen attached 16 to 39 ms after the swap started, and the outgoing one detached about 0.8 to 1.3 s later. Both drew in between. Layout and alpha did not tell when the new one was ready.
- A cover in the activity content overlay stayed above both layers. One on the outgoing view did not.

**Compose reuse**
- `RedditComposeView` hosts native components from Java callbacks when the window has the Activity's tree owners. A dialog needs them copied.
- Reddit's shimmer modifier on sized boxes is enough for a skeleton. There is no standalone post skeleton to reuse.
- Java lambdas passed to Compose need a keep rule for `Function1` and `Function2`. R8 otherwise drops `invoke`, and the app crashes with `AbstractMethodError`.

**Requests**
- GraphQL operations print their name and variables, so one can be tied to a post without reading its body.
- Deciding by "a signed-out screen is attached" was too wide. It also covered the next screen during the transition, and blocked its writes.

## Why the reply swap is possible

- A withheld post is a normal HTTP 200 reply. Its root has the type `UnavailablePost`, which the post, comment and detail queries all request first.
- The post query also carries `unavailableReason`. Five values concern age.
- The network strategies hand the fetched post straight to the screen. They do not read it back from the stored feed, so the cache write can be skipped.
- These calls default to network-only, so an earlier withheld reply is not served from the GraphQL cache.

## Evidence

- Settings crash: `AbstractMethodError` on `Function2.invoke`, reproduced on `emulator-5554` with build `20261214-030357-MafpEo`.
- Private field failure: `onAgeLoadFailed failed (IllegalAccessError)` with build `20261214-031829-jy8U2N`.
