# Reddit — Signed-Out View

- **Status:** `in-progress`
- **Updated:** `2026-12-21`
- **Verified:** `2026.50.0`
- **App:** `com.reddit.frontpage`
- **Summary:** Use public read-only replies for eligible withheld posts, communities and profiles inside their native screens.
- **Patch(es):** `View posts signed out` (`patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/`, `patches/src/main/kotlin/app/tweakbox/patches/reddit/network/`)
- **Extension:** `extensions/reddit/src/main/java/app/tweakbox/extension/reddit/`
- **Compatibility:** `COMPATIBILITY_REDDIT`
- **Decisions:** [ADR 0009](../decisions/0009-reddit-screens-as-themed-views.md), [ADR 0013](../decisions/0013-reddit-signed-out-api-path.md)

---

# Part A — Product

## Summary

Reddit answers some signed-in requests for a mature post with "unavailable". When enabled, this feature asks for that post again without the account and gives Reddit the public reply instead. Post Detail loads it as any other post, so its error never appears.

An eligible community or profile can use the same option. Reddit must return a readable public version of the same object. The app keeps its signed-in session everywhere else.

## Behaviour

### When it acts on a post

- **Must:** Act only with *Open mature posts, communities and profiles signed out* enabled, the account signed in, and Post Detail open.
- **Must:** Replace a reply only when Reddit withheld the requested post for `UNAVAILABLE_AGE`, `UNVERIFIED_AGE` or `UNAVAILABLE_UNVERIFIED_AGE`, and the public reply contains it.
- **Must not:** Replace `UNDERAGE` or `UNDER_VERIFIED_AGE`, where Reddit has decided that the account belongs to a minor, or any reason unrelated to age.
- **Must:** Keep Reddit's own error when the public view withholds the post too, or the anonymous request fails.
- **Must:** Leave a post the account can open signed in and fully usable. Only its mature banner is hidden. Promoted posts keep the banner.

### While a post is shown signed out

- **Must:** Send later reads of that post with the anonymous token and without `Cookie`, `x-reddit-loid`, `x-reddit-session` and `x-reddit-user-id`. Comment reads count while its screen is in front.
- **Must:** Stop writes to that post and its comments, and joins, follows, blocks and awards from its screen, with *"Signed-out view is read-only"*.
- **Must:** Disable its "Join the conversation" bar: greyed out, no tap, no media buttons, labelled *"Signed-out view is read-only"*. Every other post keeps its bar.
- **Must not:** Change any other request. A batch that names several posts stays signed in.
- **Must:** Show the **"Signed-out view"** status indicator tucked into the top-end corner of the app bar (never centered over feed, media or search content, and never intercepting taps on nearby toolbar buttons). It leaves with the screen and returns with it.
- **Must:** Keep the public reply out of the stored feed, until shortly after the screen closes.
- **Must:** Ship as a default-on patch (`default = true`) pinned to `COMPATIBILITY_REDDIT`. It was opt-in until 2026-12-21.

The shared session bridge limits personal Search tabs and History visits to the active, signed-in owner. A public read never grants access to an account’s local lists. See [Saved and lists](reddit-saved-search/README.md).

## Interaction contract

| ID | Action | Expected result | Resets | Keeps | Budget | Check |
|---|---|---|---|---|---|---|
| I01 | Open a withheld mature post (option on) | Post Detail shows the post and comments with the indicator tucked in the top-end corner of the app bar (not centered over content and not blocking toolbar taps). No error frame first | — | Feed scroll and the signed-in account | Reddit's own load plus one request | X2 |
| I02 | Tap reply, vote, join or award on that post | Nothing is sent. A short notice says *"Signed-out view is read-only"* | — | The post as shown | Notice within one frame | X5 |
| I03 | Press Back from that post | The feed returns signed in. The next post opens signed in | Signed-out routing for that post | Feed scroll | Reddit's own Back | X3, X5 |
| I04 | Open a post the account can open | It stays signed in and fully usable, only the mature banner hidden | — | Everything | No extra request | X4 |
| I05 | Turn *Open mature posts, communities and profiles signed out* off in Reddit's Settings › Extra features › Signed-out view | Withheld posts show Reddit's own error again. No request goes signed out | Saved choice | Every other setting | Applies to the next post opened | X6, X7 |
| I06 | Reopen Extra features after a restart | The toggle shows the saved choice | — | The choice | — | X7 |
| I07 | Open an eligible withheld community with the option on | Only an explicit eligible age reason and a readable matching public reply allow a read-only community. Keep NSFW display preferences | Prior scope | Account | One fallback request per withheld lookup | Fixture + emulator |
| I08 | Open an ordinary, private, banned, underage, quarantined, blocked or unknown case | Keep the live reply, no fallback. A failed public read also preserves the original error | Prior scope | Native restrictions | No retries | Reason fixtures |
| I09 | Use a public community then leave | Its feed stays isolated. Mutations blocked while active. Back restores signed-in navigation | Community routing | Post detail scopes | Native Back | Emulator + route tests |
| I10 | Open a public fallback community with Reddit’s Show mature content enabled | Skip the community first-visit confirmation for that pager only. Keep the signed-out pill, mature labels, media blur and separate access checks | Nothing written to visits | Account settings | No new request | CommunityRouteTest + device |
| I11 | Show mature content off, unrelated community or no public reply | Reddit chooses its native settings or warning UI. Never accept a prompt or alter a preference | — | Native decision | No new request | CommunityRouteTest |
| I12 | Choose Best of or New in on a public community, switch Posts, Media and Comments or page down | Native scoped Search carries over the public read, pill and write guard for this community. The badge leaves the pane labels tappable. Background history sync stays silent. Back restores the feed without another notice. Use Reddit’s options and cursor. Do not send two searches | Search view | Scope and safety options | One request per page | Community search tests + emulator |
| I13 | Search a normal community, a profile, multiple scopes, or with typed text | Leave Reddit’s normal search and profile recovery alone. Never carry public routing across an account change | Public authorization at account change | Search settings | No extra request | Fixtures + normal community control |
| I14 | Open a profile from a link, user card or bottom-bar You tab | Only another user's matching Redditor with a nested eligible UnavailableProfile may use the public header. Require the same account id, username and a readable Profile. Show the badge and use read-only Posts and Comments on that screen. The signed-in user's own profile (whether from the You tab, top-right drawer or a post) is never routed through signed-out isolation, never converts `CacheOnly` probes into network calls, and never queues live headers behind recovery workers | Previous screen route | Signed-in session, Apollo cache for own profile, media settings | One public retry only when withheld; own profile hits Apollo cache without hanging on tab switch/re-tap | ProfileRouteTest, TweakboxNetworkTest and device |
| I15 | Leave, switch account, disable the feature, or receive a late reply | Discard obsolete authorization. Ordinary profiles, other tabs and searches keep their signed-in results. Keep Reddit's own response on errors, account blocks, legal restrictions or a minor decision | Active route | Native Back stack | No extra lookups | Negative fixtures and navigation |
| I16 | Read the Signed-out view setting | Explain that only content Reddit offers signed-out visitors without age verification can open this way. The public view is read-only and the account stays signed in. | — | Existing choice | On open | Check the visible summary and unchanged toggle |
| I17 | Turn on **Search signed out** (starts off) and search Reddit, a community or another profile | Results come from Reddit's signed-out search, on every tab, sort and page. The account stays signed in: opening, voting and saving a result work as usual. Results carry no vote or saved marks of the account | Search results cached before the change | Search history, suggestions while typing, the query and the account | Same number of requests | SignedOutSearchTest + device |
| I18 | Search the own profile with I17 on | It stays signed in, since its private lists belong to the account | — | Saved, History and the other list tabs | No extra request | SignedOutSearchTest + device |
| I19 | Search with I17 on when no signed-out token is available, or inside a private community | Reddit's own error with Retry, or no results. The account is never used in its place | — | The query | — | SignedOutSearchTest (route), not reproduced on device |

A signal belongs to the requested object. Check each supported union at its defined path before retrying. Never scan arbitrary nested content or replay an unknown operation. The public response must be independently readable and tied to the original target.

## Native integration

| Concern | Decision |
|---|---|
| Entry point | The GraphQL call factory. `SignedOutScope` reads the post id from the operation's printed variables and adds a route header. Navigation is untouched. |
| Reply swap | `SignedOutInterceptor` sits after Reddit's auth and before Cronet. It acts only on routed calls and removes the header. `SignedOutReply` reads the type and reason at the start of the reply. |
| Profile | ProfileDetailsScreen supplies args_username before attach. UserProfileDetails returns redditorInfoByName.profileInfo. Only a matching readable Profile authorizes SubmittedPostsFeedSdui and SubmittedComments for this screen. Reattachment issues a fresh route. Account changes and disabling clear the grants. |
| Comments | A withheld comment reply has no reason. It waits up to 3 s for the post's own reply to settle it. Ordinary replies never wait. |
| Lifecycle | Post Detail creation, attach and detach bound the state. A screen that never attaches stops counting after 10 s. |
| Reply bar | `SignedOutSession.replyBarNotice` runs where Reddit builds the bar's state. It sets the disabled flag Reddit uses for promoted posts and the label, matched by post id. |
| Cache | Isolated calls rewrite non-`CacheOnly` fetch policies to `NetworkOnly` before Apollo's in-flight deduplication (`controlGetOrCreateCall$1`) and set `doNotStore`, while preserving `CacheOnly` probes locally and leaving the signed-in user's own `UserProfileDetails` on Reddit's native Apollo cache. `updateCachedLink` is skipped for signed-out posts. |
| Theming & accessibility | Reddit renders the post. The pill and toggle use Reddit's own Compose components through `RedditComposeView`. The toggle lives in Reddit's Settings › *Extra features*, a row of Reddit's own settings list shared with the chat features. |
| Morphe coexistence | Morphe's 84 Reddit patches do not route Post Detail through anonymous tokens (S7). Morphe's *Remove subreddit dialog* may rewrite the community visit flag before the branch; the visit-notice fingerprint tolerates that graft in either patch order. |

## Data, protocol & privacy

- **Anonymous token (`S4`):** `SignedOutToken` posts to `https://www.reddit.com/auth/v2/oauth/access-token/loid` with Reddit's own `R.string.oauth_client_id` on a separate cookie-free client and keeps the token in memory until a minute before expiry ([ADR 0013](../decisions/0013-reddit-signed-out-api-path.md)).
- **Cost:** At most one public fallback per eligible lookup. An identical profile payload within four seconds may reuse the validated public reply after checking the live reason and identity again. The cache is in memory and cleared on detach. A post the account can open costs nothing extra.
- **Isolation:** Signed-in credentials are never sent in place of a missing anonymous token. State lives only in memory.

## Out of scope / later

- Automatic background removal polling and profile Removed tab ([reddit-removal-detection.md](reddit-removal-detection.md), `T-014` — can reuse `SignedOutToken` `S4`).
- External archive recovery for hard-deleted/purged content ([reddit-restore-deleted/README.md](reddit-restore-deleted/README.md), `T-014`).

---

# Part B — Implementation

## Target

| App | Package | APK type | Pinned versions | Device targets |
|---|---|---|---|---|
| Reddit | `com.reddit.frontpage` | APKMirror APKM | `2026.50.0` (2650001), `2026.49.0` (2649050), min SDK 32 | Universal input for x86_64, arm64-v8a input for the phone |

## Fingerprints & hooks

<!-- code-ref:start (generated by `npm run docs:index`; do not edit) -->
### Fingerprints (from Kotlin)

| Fingerprint | Source | Anchors |
|---|---|---|
| `OkHttpClientBuildFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/network/Fingerprints.kt:10` | `class(Lokhttp3/OkHttpClient$Builder;)`, `name(build)`; returns `Lokhttp3/OkHttpClient;` |
| `CronetProviderInterceptorFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/network/Fingerprints.kt:18` | `string("CronetProviderInterceptor")`; returns `Ljava/lang/String;` |
| `OkHttpClientFinalizeFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/network/Fingerprints.kt:25` | `call(okhttp3.OkHttpClient$Builder.interceptors)`, `call(java.util.List.removeAll)`, `call(okhttp3.OkHttpClient$Builder.addInterceptor)`; returns `V` |
| `OAuthHeaderHelperFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/network/Fingerprints.kt:40` | `string("Bearer ")`, `string("Authorization")`; returns `Lokhttp3/Request;` |
| `ApolloCreateCallFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/network/Fingerprints.kt:48` | `string("android_trace_seq_network_sample_rate")`, `string("memory-cache-only")`, `string("__REQUEST_TAG_")`; returns `Lcom/apollographql/apollo/a;` |
| `ApolloControlGetOrCreateCallFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/network/Fingerprints.kt:55` | `class(Lcom/reddit/graphql/ApolloGraphQlCallFactory$controlGetOrCreateCall$1;)`, `name(<init>)`, `field(Lcom/reddit/graphql/FetchPolicy;)`; returns `V` |
| `RequestBodyWriteToFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/network/Fingerprints.kt:68` | `class(Lokhttp3/RequestBody;)`, `name(writeTo)`; returns `V` |
| `ResponseBodyCreateStringFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/network/Fingerprints.kt:76` | `class(Lokhttp3/ResponseBody$Companion;)`, `name(create)`, `call(okhttp3.ResponseBody$Companion.create)`; returns `Lokhttp3/ResponseBody;` |
| `CommunityPagerFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/CommunityScreen.kt:19` | `class(Lcom/reddit/screens/pager/v2/SubredditPagerV2Screen;)`, `name(<init>)` |
| `CommunityNameFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/CommunityScreen.kt:23` | `class(Lcom/reddit/screens/pager/v2/SubredditPagerV2Screen;)`, `string("subreddit_name")`; returns `Ljava/lang/String;` |
| `CommunityVisitWarningFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/CommunityScreen.kt:28` | `class(Lcom/reddit/screens/pager/v2/SubredditPagerViewModel;)`, `string("nsfwAlertDelegate")`, `call(com.reddit.domain.model.Subreddit.getOver18)`, `call(com.reddit.domain.model.Subreddit.getHasBeenVisited)` |
| `ResultsQueryFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/CommunitySearch.kt:13` | `class(Lcom/reddit/search/combined/ui/CombinedSearchResultsScreen;)`; returns `Lcom/reddit/domain/model/search/Query;` |
| `CommunitySearchFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/CommunitySearch.kt:17` | `name(toString)`, `string("DynamicSearchQuery(includeRepostInnerPostType=")`, `string(", filters=")`, `string(", options=")`, `field(Ljava/lang/String;)`, `field(Ljava/util/List;)` |
| `SearchFilterInputFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/CommunitySearch.kt:28` | `name(toString)`, `string("FilterInput(key=")`, `string(", value=")` |
| `unwrap` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/CommunitySearch.kt:92` | returns `Ljava/lang/Object;` |
| `UpdateCachedLinkFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/Fingerprints.kt:19` | `op(NEW_INSTANCE)`; returns `Ljava/lang/Object;` |
| `ProfileDetailsInitFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/Fingerprints.kt:29` | `class(Lcom/reddit/profile/ui/screens/detail/ProfileDetailsScreen;)`, `name(<init>)`; returns `V` |
| `PostDetailPagerInitFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/Fingerprints.kt:35` | `class(Lcom/reddit/frontpage/presentation/listing/linkpager/refactor/PostDetailPagerScreen;)`, `name(<init>)`; returns `V` |
| `PostDetailPagerAttachFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/Fingerprints.kt:43` | `class(Lcom/reddit/frontpage/presentation/listing/linkpager/refactor/PostDetailPagerScreen;)`, `string("achievementsNotificationsProxy")`, `call(android.view.View.setTag)`; returns `V` |
| `PostDetailPagerDetachFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/Fingerprints.kt:54` | `class(Lcom/reddit/frontpage/presentation/listing/linkpager/refactor/PostDetailPagerScreen;)`, `string("achievementsNotificationsProxy")`; returns `V` |
| `PostDetailMatureInputFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/Fingerprints.kt:65` | `call(com.reddit.domain.model.Link.getOver18)`, `field(Lcom/reddit/agegating/domain/model/v2/MatureContentClassification;:MATURE)` |
| `PostDetailScreenArgumentsFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/Fingerprints.kt:78` | `name(toString)`, `string("PostDetailScreenArguments(analyticsScreenData=")`, `string(", linkKindWithId=")` |
| `CommentComposerUiStateFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/Fingerprints.kt:84` | `name(toString)`, `string("CommentComposerElementUiState(isLocked=")`, `string(", promotedComposerDisabled=")` |
| `CommentComposerParamsFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/Fingerprints.kt:90` | `name(toString)`, `string("CommentComposerParams(subredditId=")`, `string(", postId=")` |
| `paramsField` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/SignedOutPatch.kt:169` | `class(Lcom/reddit/comments/elements/composer/CommentComposerElementViewModel;)`, `name(<init>)` |
| `build` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/SignedOutPatch.kt:180` | `call(<init>)` |
| `match` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/SignedOutPatch.kt:216` | — |

### Hooks & extension bridges (from Kotlin)

| Fingerprint | Source | Extension calls |
|---|---|---|
| `ApolloControlGetOrCreateCallFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/network/NetworkPatch.kt:164` | `TweakboxNetwork.effectiveFetchPolicy(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object` |
| `CommunityVisitWarningFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/CommunityScreen.kt:47` | `SignedOutCommunity.created(Ljava/lang/Object;Landroid/os/Bundle;)V` |
| `CommunityVisitWarningFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/CommunityScreen.kt:71` | — |
| `CommunityVisitWarningFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/CommunityScreen.kt:72` | `SignedOutCommunity.skipVisitNotice(Ljava/lang/Object;Ljava/lang/Object;Z)Z` |
| `match` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/SignedOutPatch.kt:58` | `SignedOutProfile.created(Ljava/lang/Object;Landroid/os/Bundle;)V` |
| `UpdateCachedLinkFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/SignedOutPatch.kt:74` | `SignedOutSession.skipsCache(Ljava/lang/Object;)Z` |
| `match` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/SignedOutPatch.kt:100` | `SignedOutSession.onScreenAttached(Ljava/lang/Object;Landroid/view/View;)V` |
| `match` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/SignedOutPatch.kt:105` | `SignedOutSession.onScreenDetached(Ljava/lang/Object;Landroid/view/View;)V` |
| `PostDetailMatureInputFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/SignedOutPatch.kt:152` | `SignedOutSession.hidesMatureBanner(Ljava/lang/Object;)Z` |
| `build` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/signedout/SignedOutPatch.kt:194` | `SignedOutSession.replyBarNotice(Ljava/lang/Object;)Ljava/lang/String` |
<!-- code-ref:end -->

## Expectations

| ID | Must be true | Level | Evidence | Result |
|---|---|---|---|---|
| X1 | Default-on (`default = true`, opt-in until 2026-12-21) pinned to `COMPATIBILITY_REDDIT` | L1–L2 | `--validate` build `20261213-235111-6bmgRc` (opt-in); default-on not yet re-validated | Pending |
| X2 | A withheld mature post opens with its comments and no Oops frame | L3 | Check the rendered post, badge and comments. Historical logs retired | Pass (`20261214-032701-Tvrp3R`) |
| X3 | Feed, inbox, ordinary profiles and other posts stay signed in, also right after Back | L3 | No `Signed-out API` line for them | Pending |
| X4 | A mature post the account can open stays signed in, without the banner | L3 | Vote state and reply box present | Pending |
| X5 | Writes on a signed-out post are stopped. Back restores them elsewhere | L3 | Use interceptor fixtures without sending a real write | Pending |
| X6 | A post the public view also withholds keeps Reddit's own error. Option off changes nothing | L3 | Device pass | Pending |
| X7 | Settings › Extra features opens, and the toggle works and persists | L3 | Device pass | Pending |
| X8 | The reply bar is disabled on a signed-out post only, and works again elsewhere | L3 | Device pass | Pending |

## Dead ends

- @v2026.49.0 Looking only at unavailable post or community types missed the nested profile signal. Checking the whole response for a reason would also match unrelated items. Bind each path to its own operation, target and active screen.

- @v2026.49.0 Limiting reads to the attached pager lost the public route when Search replaced it. Bind blank DynamicSearch requests to the originating pager by exact single-community filter and a session-local generation. Keep the same query, cursor, sort, range and safe-search options. The result screen uses the same read-only guard.

- @v2026.49.0 The native community alert checks both the current mature-content preference and visit history. A public reply does not reliably carry the account’s visits. Consult Reddit’s live preference at the entry decision, without changing the community classification or recording a visit.

- @v2026.49.0 Post-only routing left an eligible community on a connection error. Scope the public header, style and feed by pager generation and name, isolate Apollo reads and keep the native maturity prompt.

- **Second signed-out Post Detail screen (`@v2026.49.0`)** — Needed a cover, shimmer, timers and request routing by screen. The outgoing screen kept drawing its error for up to 1.3 s. Findings: [journal](../journal/2026-12-13-reddit-signed-out-screen-swap.md).
- **One active-screen flag for all traffic (`@v2026.49.0`)** — Anonymized and blocked unrelated requests, including the next screen's. Decide per operation and post id.
- **Reading a private app field from a bridge (`@v2026.49.0`)** — Patches and validates, then fails with `IllegalAccessError` when it runs. Check the field's access in the patch.
- **Java lambdas as Compose callbacks without a keep rule (`@v2026.49.0`)** — R8 dropped `invoke`, and Settings crashed with `AbstractMethodError`. The rule is in `extensions/proguard-rules.pro`.
- **Signed-in write passthrough (`@v2026.49.0`)** returned `THING_NOT_FOUND` for restricted posts. Keep the feature read-only.
- **Hand-rolled Java `ListView` overlay (`@v2026.49.0`):** Re-implementing post cards, media, markdown, and comment trees in custom views looked non-native and duplicated Reddit's own Post Detail UI. Replaced by launching Reddit's native `PostDetailPagerScreen` with an OkHttp auth-swapping interceptor and `ONLY_NETWORK` cache isolation.
- **Calling `RedditAccessTokenOrchestrator.getLoIdAccessToken` via custom `ContinuationImpl` (`@v2026.49.0`):** Hooking `RedditAccessTokenOrchestrator.<init>` at `lastIndex` hit R8's `p0` reuse (`const/4 p0, 0x1`) causing ART `VerifyError` app-wide; even after fixing the hook and extending `ContinuationImpl`, invoking the orchestrator from a raw Java thread timed out after 15s waiting on coroutine/attestation machinery. Calling Reddit's own `POST https://www.reddit.com/auth/v2/oauth/access-token/loid` directly with `R.string.oauth_client_id` returns a fresh 24-hour `loid` JWT in ~180ms with zero session or coroutine side effects.

## Verification record

- **2026-12-21** `2026.50.0` (`20261221-175217-p69ZSf`, `emulator-5554`) and `2026.49.0-2649001` (`20261221-175234-FQ7ovZ`). Moved the signed-out status dot (`SignedOutEntry.attachBadge` / `SignedOutCompose.badge`) from top-center below the app bar to the top-end corner of the app bar (`6 dp` end, `statusBarHeight + 6 dp` top, non-clickable `WRAP_CONTENT`) so it no longer floats over feed/media/search content or steals taps from toolbar actions. Visually verified on `r/IdiotsNearTrain` on `emulator-5554`.

- **2026-12-21** Patch coexistence with official Morphe 2.6.0 (default patches) on Reddit 2026.50.0 and 2026.49.0: all 105 patches (92 theirs, 13 ours) applied with `--validate` in either bundle order on Morphe Desktop 2.7.0. On Desktop 2.6.3 Morphe's own *Collapse all comments* fails without our bundle too. Patch-time check only. Other sources were not rerun.
- **2026-12-19** Patch coexistence on Reddit 2026.50.0 with MightyMich's 1.21.1, Nai's Extra 1.2.1, Morphe 2.7.0-dev.6 and Tweakbox 1.3.0-dev.1. Tweakbox 1.2.1 failed at `CommunityVisitWarningFingerprint` when Morphe's *Remove subreddit dialog* ran first. After widening the flag branch match, `--validate` applied all default patches plus *Remove subreddit dialog* and *View posts signed out* in either bundle order (97-patch run and two-patch runs). Patch-time check only; no device pass.

- 2026-12-18 · 2026.50.0 `20261219-010736-61MSr3`. I16 on API 35. The setting displayed the public eligibility, age verification, read-only and signed-in account wording without changing the toggle. All seven patches validated on the new universal input and both previous inputs.

- [2026.50.0 port](../journal/2026-12-18-reddit-2026-50-port.md) · 2026-12-18. Post attach now matches the keyed View tag instead of a numeric ID. The eligible profile loaded Posts and Comments with the badge. Back cleared it and the signed-in profile retained Saved and History.

- **2026-12-18** I14 and navigation part of I15, universal `20261219-004339-vNFwHv`, API 35. Before the fix the supplied profile link showed Confirm your age. With the existing option enabled it rendered its native header, Posts, Comments and badge. The public activity responses were sparse and existing recovery supplied rows. Logs showed one public UserProfileDetails instead of three during opening, plus one public read per tab. Back removed the badge. A normal profile showed no badge or extra public request. ProfileRouteTest checks eligibility, identity, cache matching, queries and mutation classification. No write, preference or account changes attempted. Arm64-only `20261219-004406-5KoZTG` validated without installation.

- **2026-12-18** API 35, build 2649050, run `20261218-012042-5HibvU`. After the temporary rate limit cleared, I10 and I12 passed on the public fallback. Best of and New in returned five visible native post cards each, Media populated the staggered grid, Comments showed native rows, scrolling loaded more, and Back restored the community without another warning. History sync now stays silent and the search badge sits at the end of the tab row. I13 ordinary New in control showed five cards. Account settings were left untouched.

- **2026-12-18** I10 opened directly with the signed-out badge and native NSFW markers when Show mature content was on (2649050, API 35). Back could trigger another notice before attach. Bind the decision to the original pager. I11 covered by fixtures only, with no device preference changes. I12–I13 baseline: New in returned five visible post cards on an ordinary community and an empty state on the public fallback. Subsequent header calls hit HTTP 429.

- **2026-12-18** I07 on API 35 reached the native mature-community prompt. Public header and feed HTTP 200, with feed edges. I08 restriction and I09 routing fixtures passed. No account confirmation, mutation or post-confirmation UI test.

- **2026-12-14 (`20261214-033515-6GnRYL`)** — Adds the disabled reply bar. Built together with "Search chat messages". `--validate` passed and the injected code was read back from the patched app. X8 waits for the device pass.
- **2026-12-14 (`20261214-032701-Tvrp3R`)** — First build with the reply swap. `--validate` passed, all 50 app members the extension calls are present and public, and a throwaway check of the scope and reply rules passed. Installed on `emulator-5554`. The user then opened withheld posts and confirmed X2: three opens logged `Withheld post … reply=AGE` followed by the public post and comments.
- **2026-12-13 (`20261213-235111-6bmgRc`)** — The interceptor moved to `OkHttpClient.Builder.build()`, directly before Cronet on every client except the token client, so GraphQL calls are covered too.
