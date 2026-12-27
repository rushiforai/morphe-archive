# Hook map (X 12.19.1-release.0)

Found by decompiling the APKM with jadx. Obfuscated names are only valid for this version;
fingerprint by the strings/classes noted instead.

## Lookups: `com.x.repositories.profile.u` (DefaultAboutProfileRepository)
- Constructor takes `com.x.repositories.graphql.g` (the app's authenticated GraphQL client).
- `a(UserIdentifier, ContinuationImpl)`: AboutProfileQuery by user id (suspend fun).
- `b(String screenName, ContinuationImpl)`: AboutProfileByScreenNameQuery (suspend fun).
- Returns `com.x.result.b` (`b.C4676b` = success holding `a.C4648a(MinimalUser, ProfileAboutMetadata)`).
- Fingerprint strings: `"Missing GraphqlUser.screen_name for "`, `"mapper on "`;
  continuation classes `s`/`t` carry `@DebugMetadata(c = "com.x.repositories.profile.DefaultAboutProfileRepository")`.
- `com.x.models.profile.ProfileAboutMetadata` holds account_based_in, source, location_accurate, etc.

## Timeline entries (hide mode)
- `JsonTimelineEntry$$JsonObjectMapper.parse` and `JsonTimelineModuleItem$$JsonObjectMapper.parse`
  (unobfuscated). Piko hooks the same spots to drop ads; returning null removes the entry.
- `GraphqlJsonTwitterUser$$JsonObjectMapper` parses every user in a response. Good place to
  prefetch lookups before views bind. It also has an `about_profile` field (`Q0`), but timeline
  queries don't request it.

## Post header (badges)
- `com.twitter.ui.tweet.TweetHeaderView.c(String name, String username, String timestamp, List badges)`
  = setData. Callers: `tweetview/core/ui/tweetheader/c.java` (main timeline), `timeline/itembinder/b.java`,
  `explore/timeline/events/r.java`, `longform/threadreader/implementation/o.java`, `app/profiles/prompt/h.java`.
- MVP badge: decorate `username` with flag and device emoji at the start of `c()`.

## Filters (hide/highlight)
- Quoted posts: the quote's TweetHeaderView sits inside `com.twitter.tweetview.core.QuoteView`.
- Rows: the RecyclerView child above the header (`androidx.recyclerview.widget.RecyclerView`, unobfuscated).
- X resets row visibility/size after binding the header, so verdicts are re-applied in a `post()`.

## Cloud cache (x-posed)
- `GET https://x-posed-cache.xaitax.workers.dev/lookup?users=a,b` (<=100 handles), no auth.
  Result keys: l=location, d=source, a=location accurate, af=affiliation, id, t=timestamp.
- `POST /contribute` with `{"entries": {...}}`.

---

# Hook map (NewX 12.43.0-prod.01 / 12.50.0-prod.01 / 12.53.0-prod.01)

NewX is a ground-up Kotlin + Jetpack Compose rewrite of `com.twitter.android`. Obfuscated names
below are from `12.50.0-prod.01` unless otherwise noted. The patch resolves every target
structurally without hardcoding obfuscated identifiers.

## Changes in 12.53.0-prod.01
- `Affiliate` (`com.x.ui.common.k5`) now takes `(onClickOpenUrl, contentDescription, badgeImageUrl,
  badgeImageDarkUrl)`. Resolve the click URL type from `toString()`, pass null for the click URL
  and use the same sentinel for both images. Earlier builds take `(contentDescription, badgeImageUrl,
  onClickOpenUrl)`.
- `TimelinePostState.Content` (`com.x.urt.items.post.d7.a`) adds a boolean between `Modifier` and
  `Composer`. The modifier stays at `p4` and its change bits stay in the final integer.

## App startup & theme
- `com.x.android.XApplication.onCreate()` (unobfuscated): hooked before `return-void` (Piko hooks
  right after `super.onCreate()`). Registers `ActivityLifecycleCallbacks` for modal sheets and
  watches `<package>_preferences` (`dark_mode_state`, `dark_mode_appearance`) for Light / Dim /
  Lights Out theme changes.

## Lookups (X fallback)
- `com.x.repositories.graphql.p` (`GraphqlApiImpl`): fingerprinted by `"GraphqlApiImpl"` and
  `"GraphqlApiImpl-unresolved-"`; `<init>` passes `this` to `Hooks.onGraphqlApi`.
- `com.x.repositories.profile.s` (`DefaultAboutProfileRepository`): same `"Missing GraphqlUser.screen_name for "`
  + `(String, ContinuationImpl)` fingerprint as legacy X.
- `com.x.models.profile.l` (`ProfileAboutMetadata`) and `com.x.models.profile.g` (`AffiliateData`):
  fields read from `toString()` (`"ProfileAboutMetadata(basedInCountry="`, `", appSource="`,
  `", affiliateData="`, `", isLocationAccurate="` and `"AffiliateData(url="`, `", username="`).

## Post headers & vector badges (Compose)
- Single-line header (timeline posts, replies, quotes): `com.x.ui.common.user.b0.d` (`y.f` in 12.43.0),
  fingerprinted by `"badgeLayoutId"` and `(String, Modifier, ImmutableList, String, ..., Composer, I, I, I)`.
  Entry hook subscribes to Compose `MutableIntState`s (`settingsVersion` + per-handle state),
  injects a sentinel `Affiliate` badge (`o4`, URL `"xposed://<handle>#<key>"`), and clears default bit 2
  on the trailing `$default` mask when modified.
- Two-line focal header (post detail, media viewer, tooltips): `com.x.ui.common.user.b1.b` (`y.r` in 12.43.0),
  same entry-level badge list rewrite (preserves Piko's `DynamicColorPatch` `Text(...)` tint hooks).
- Custom badge renderer: `com.x.ui.common.user.b0.a` (`y.a` in 12.43.0), fingerprinted by
  `(AffiliateBadge, ImageBitmap, Modifier, F, Composer, I)V` calling `coil3.compose.*`. Inside the
  `shouldExecute` branch, sentinel URLs emit a clickable `Box` whose `Modifier.drawWithContent`
  draws `BadgeDrawable` directly onto `LayoutNodeDrawScope`'s native `android.graphics.Canvas`,
  then jump to `endRestartGroup()`.

## Country filters (highlight & hide)
- Timeline posts: `com.x.urt.items.post.r6.a` (`j6.a` in 12.43.0), default method on
  `TimelinePostState` (resolved from `FocalPostState.toString()` `"FocalPostState(timelinePostState="`).
  Entry hook registers author `userId -> handle` from `AvailablePost` (`m6`, `"AvailablePost(entryId="`,
  `", author="`, `", quotePostState="`), also evaluates the quoted post when `quote_scope=post`,
  hides by returning before `startReplaceGroup` (hiding content, divider and autoplay together without
  affecting focal posts), or wraps `Modifier` with `Modifier.drawWithContent` for highlights.
- Quoted posts: `com.x.ui.common.post.replycontext.c.g` (`com.x.signing.e.h` in 12.43.0, R8-merged),
  fingerprinted structurally across `com.x.*` by `(TimelinePostState, Z, Modifier, Composer, I[, I])V`
  reading `com.x.urt.linger.*` and making 2 calls to the inner quote renderer. Wrapping/skipping both
  inner calls highlights quote cards (12dp rounded clipping) or renders a clickable 44dp
  `FilterViews.Placeholder` (`"Quoted post hidden · Show"`) independently of outer posts.

## Passive engagement & posts-seen stats
- `com.x.scribing.i1.k(LogEvent, boolean)` (`c1.j` in 12.43.0): fingerprinted by
  `"Skipping event with empty event name"` and `"android:"`.
- Thrift models `com.x.thrift.clientapp.gen.{LogEvent, Item, ItemType, TweetDetails}` are unobfuscated;
  `Engagement` handles boxed `Long`, inline `ItemType(value = 0)`, and immutable `items` lists.
