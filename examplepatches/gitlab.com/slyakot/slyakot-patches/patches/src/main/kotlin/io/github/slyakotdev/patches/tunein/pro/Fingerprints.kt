package io.github.slyakotdev.patches.tunein.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * The app's central `isSubscribed` check in 40.0 (`Lft/K;->isSubscribed()Z`, the class
 * whose source is `SubscriptionSettings.java`; jadx shows it under a synthetic package).
 *
 * 40.0 is the last pre-PairIP release (PairIP first appears in 41.0) and the only
 * supported TuneIn version: it has identical logic to newer builds — platform
 * subscription flag or a non-empty `value_subscription_token` preference, logging
 * "isSubscribed - platform: ". Forcing this method to return true unlocks Premium
 * without touching billing or storage. Newer versions are not supported because
 * their native PairIP check prevents re-signed builds from starting at all.
 */
object IsSubscribedFingerprint : Fingerprint(
    definingClass = "Lft/K;",
    name = "isSubscribed",
    isStatic = true,
    parameters = listOf(),
    returnType = "Z",
    filters = listOf(
        string("isSubscribed - platform: "),
    ),
)

/**
 * `SubscriptionSettings.canSubscribe(ZLlt/a;)Z` in 40.0.
 *
 * The bottom-navigation controller (`Ler/c;->onCreate(ZLandroid/os/Bundle;)V`) removes the
 * PREMIUM tab item when this returns false. Forcing it to false therefore hides the tab
 * using the app's own logic, and likewise suppresses the other premium entry points that
 * gate on it.
 */
object CanSubscribeFingerprint : Fingerprint(
    definingClass = "Lft/K;",
    name = "canSubscribe",
    isStatic = true,
    parameters = listOf("Z", "Llt/a;"),
    returnType = "Z",
)

/**
 * `CompactPromptCellViewHolder.onBind(...)` in 40.0 (`Lys/f;`).
 *
 * The Home premium banner is a server-driven compact prompt cell. Hiding its layout root
 * is not enough: the style processor re-shows the root on bind, leaving a blank gap the
 * height of the banner. Collapsing the item view to zero height and returning early in
 * onBind removes the cell (and its space) entirely.
 */
object CompactPromptOnBindFingerprint : Fingerprint(
    definingClass = "Lys/f;",
    name = "onBind",
    parameters = listOf("Los/f;", "Los/A;"),
    returnType = "V",
)

/**
 * The browse-feed mapper `toUiData(Lnj/g;)LRr/d;` in 40.0 (`LRr/b;`), which converts a
 * server browse response into titled containers of items. Premium-only items are
 * identified by their server `Play` action: in browse responses they carry
 * `canPlay=false` and/or `subscriptionRequired=true` (the latter field is set on the
 * tune response), while free playable items carry `canPlay=true`, and items without a
 * Play action are navigation tiles that must be kept.
 */
object BrowseContainersFingerprint : Fingerprint(
    definingClass = "LRr/b;",
    name = "toUiData",
    isStatic = true,
    parameters = listOf("Lnj/g;"),
    returnType = "LRr/d;",
)

/**
 * `ViewModelAdapter.updateVisibleItems()` in 40.0 (`LUo/c;`), which builds the visible
 * item list from all feed items (`List<Los/f;>`), skipping items whose `isVisible()`
 * is false. The patch additionally skips premium-only entries here: containers
 * (`Los/C;`) whose cells are all premium, and premium tiles (`Los/u;`) — premium is
 * `ContentInfo.isPremium()` (`Los/b;`, from the server `IsPremium` flag), which is the
 * flag the browse pipeline does not reliably surface as `subscriptionRequired`.
 */
object UpdateVisibleItemsFingerprint : Fingerprint(
    definingClass = "LUo/c;",
    name = "updateVisibleItems",
    parameters = listOf(),
    returnType = "V",
)

/**
 * `RegWallActivity.onCreate(Bundle)` in 40.0. The QoL patch forwards straight to
 * HomeActivity from here so the sign-in wall is skipped however it was launched.
 */
object RegWallOnCreateFingerprint : Fingerprint(
    definingClass = "Ltunein/ui/activities/signup/RegWallActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

/**
 * `ExperimentSettings.inAppUpdatesEnabled()` in 40.0 (`Lft/s;`). HomeActivity starts
 * the Play Core in-app update check only when this returns true (remote-config driven,
 * `app.updates.enabled`).
 */
object InAppUpdatesEnabledFingerprint : Fingerprint(
    definingClass = "Lft/s;",
    name = "inAppUpdatesEnabled",
    isStatic = true,
    parameters = listOf(),
    returnType = "Ljava/lang/Boolean;",
)

/**
 * `RatingSettings.isNeverShowPrompt()` in 40.0 (`Lct/d;`). The ratings prompt gate
 * (`Ltunein/prompts/c;->a()Z`) requires this to be false (and the remote config flag
 * below to be true) before showing the rate-this-app prompt.
 */
object RatingsNeverShowFingerprint : Fingerprint(
    definingClass = "Lct/d;",
    name = "isNeverShowPrompt",
    isStatic = true,
    parameters = listOf(),
    returnType = "Z",
    filters = listOf(
        string("neverShowPrompt"),
    ),
)

/**
 * `RatingSettings.getRatingsPromptConfigEnabled()` in 40.0 (`Lct/d;`), the remote-config
 * master switch for the ratings prompt (see [RatingsNeverShowFingerprint]).
 */
object RatingsConfigEnabledFingerprint : Fingerprint(
    definingClass = "Lct/d;",
    name = "getRatingsPromptConfigEnabled",
    isStatic = true,
    parameters = listOf(),
    returnType = "Z",
)

/**
 * `SplashScreenFragment.startAnimation()` in 40.0. It staggers several image
 * animations (start delays 150–900ms, durations 300–400ms); the last animation's end
 * action signals the startup flow (`splashAnimationFinished()`), so these values gate
 * leaving the splash. The QoL patch zeroes every duration/start-delay constant here.
 */
object SplashFragmentStartAnimationFingerprint : Fingerprint(
    definingClass = "Ltunein/ui/activities/splash/SplashScreenFragment;",
    name = "startAnimation",
    parameters = listOf(),
    returnType = "V",
)

/**
 * `PlayerSettingsWrapper.isAutoPlayEnabled()` in 40.0 (`LCk/b;`). Reads the persisted
 * `player.autoplay.flow.setting` preference with fallback to `player.autoplay.defaultvalue`
 * (which defaults to false until remote config writes it). The QoL patch reads
 * `player.autoplay.flow.setting` with default `true`, so autoplay is enabled out of the
 * box while the Settings toggle (`setAutoPlayEnabled`) remains fully functional.
 */
object AutoPlayEnabledFingerprint : Fingerprint(
    definingClass = "LCk/b;",
    name = "isAutoPlayEnabled",
    parameters = listOf(),
    returnType = "Z",
)

/**
 * `AutoplayCardViewModel.access$displayUi(AutoplayCardViewModel, ViewModelCell)` in 40.0
 * (`LDq/l;`), called when the autoplay state becomes `Ready`. Normally launches the
 * `LDq/s` countdown coroutine that emits `Displaying` (the "Continue listening" card),
 * waits, and then calls `access$play`. The QoL patch short-circuits it straight to
 * `access$play(viewModel, playAction)` so the card is never emitted or shown.
 */
object AutoplayDisplayUiFingerprint : Fingerprint(
    definingClass = "LDq/l;",
    name = "access\$displayUi",
    isStatic = true,
    parameters = listOf("LDq/l;", "Los/u;"),
    returnType = "V",
)

/**
 * `HomeActivity`'s `AutoplayCardViewModel` LiveData observer (`Lnt/n;->onChanged`),
 * which normally opens `AutoPlayBottomSheetFragment` / `AutoPlayDialogFragment` on
 * `Ready` (`LDq/l$b$h`) and leaves `AwaitingRouting` (`LDq/l$b$a`) to that fragment.
 * The QoL patch handles both states directly inside `HomeActivity` without ever
 * creating or showing the dialog/bottom-sheet fragment.
 */
object HomeAutoplayObserverFingerprint : Fingerprint(
    definingClass = "Lnt/n;",
    name = "onChanged",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "V",
    filters = listOf(
        string("AutoPlayDialogTag"),
    ),
)

/**
 * The autoplay card's foreground-play lambda (`LDq/k;`, synthetic `nm.p<Context, ps.t, K>`),
 * which calls `playItem(context, guideId, itemToken, showPlayer=true, isSwitch=false)`.
 * The QoL patch flips showPlayer to false so resuming the last station plays in the
 * background (mini-player) instead of opening the Now Playing screen.
 */
object AutoplayPlayLambdaFingerprint : Fingerprint(
    definingClass = "LDq/k;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(definingClass = "LUj/w0;", name = "playItem"),
    ),
)

/**
 * `NowPlayingMenuController.showPopup(Lt/M;ZLpr/e;)V` in 40.0 (`LUs/D;`), which inflates
 * the Now Playing overflow menu and shows the popup. The shortcut patch adds its menu
 * entry just before the popup's `show()` call.
 */
object NowPlayingMenuShowPopupFingerprint : Fingerprint(
    definingClass = "LUs/D;",
    name = "showPopup",
    parameters = listOf("Lt/M;", "Z", "Lpr/e;"),
    returnType = "V",
)

/**
 * `NowPlayingMenuController.onMenuItemClick(I)Z` in 40.0 (`LUs/D;`), which dispatches
 * overflow menu selections by item id. The shortcut patch handles its own item id at
 * the top of this method.
 */
object NowPlayingMenuClickFingerprint : Fingerprint(
    definingClass = "LUs/D;",
    name = "onMenuItemClick",
    parameters = listOf("I"),
    returnType = "Z",
)

/**
 * `UpsellForwardActivity.onCreate(Bundle)` — the forwarder that redirects every premium
 * upsell (first-play splash, premium station taps, GO PREMIUM buttons) to the WebView
 * upsell page. The patch makes it finish immediately instead of forwarding.
 */
object UpsellForwardActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Ltunein/ui/activities/upsell/UpsellForwardActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

/**
 * `UpsellWebViewActivity.onCreate(Bundle)` — the WebView premium upsell page itself.
 * The patch makes it finish immediately so direct launches are suppressed too.
 */
object UpsellWebViewActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Ltunein/ui/activities/upsell/UpsellWebViewActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

/**
 * `AudioPlayerTuner`'s `Tune.ashx` response callback (`LUj/p$a;->onResponseSuccess`),
 * which delivers `LUj/U0$b;->mPlaylistItems: List<Lvk/g>` to `onTuneComplete`.
 * For non-subscribed accounts, TuneIn's backend prepends server-side audio pre-roll
 * items marked `is_preroll = true` (`Lvk/g;->isPreroll()`). Stripping those items here
 * prevents `TuneCommand`, Cast, and ExoPlayer from ever seeing server-side pre-rolls.
 */
object TuneResponseSuccessFingerprint : Fingerprint(
    definingClass = "LUj/p\$a;",
    name = "onResponseSuccess",
    parameters = listOf("Lfq/b;"),
    returnType = "V",
)

/**
 * GraphQL `PodcastStreams` preload fetcher (`LBk/b;->a`), which appends
 * `adStreams.preroll` (`LFs/c$h;->d`) items with `isPreroll = true` ahead of episode
 * streams. Nulling that field skips GraphQL podcast pre-rolls at the source.
 */
object GraphQlPodcastStreamsFingerprint : Fingerprint(
    definingClass = "LBk/b;",
    name = "a",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;", "Lcm/f;"),
    returnType = "Ljava/lang/Object;",
)

/**
 * GraphQL `StationStreams` preload fetcher (`LBk/b;->b`), which appends
 * `adStreams.preroll` (`LFs/d$f;->b`) items with `isPreroll = true` ahead of station
 * streams. Nulling that field skips GraphQL station pre-rolls at the source.
 */
object GraphQlStationStreamsFingerprint : Fingerprint(
    definingClass = "LBk/b;",
    name = "b",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;", "Lcm/f;"),
    returnType = "Ljava/lang/Object;",
)

/**
 * `ExoPlaylistItemController.createPlaylist(List<TuneResponseItem>)` in 40.0 (`Lkk/b;`),
 * which builds ExoPlayer's playlist from tune items (filtering blacklisted URLs).
 * Skipping `isPreroll()` items here acts as defense-in-depth for all ExoPlayer paths.
 */
object ExoCreatePlaylistFingerprint : Fingerprint(
    definingClass = "Lkk/b;",
    name = "createPlaylist",
    parameters = listOf("Ljava/util/List;"),
    returnType = "V",
)

/**
 * `ExoPlaylistItemController.createBumperPlaylist(String, List<TuneResponseItem>)` in
 * 40.0 (`Lkk/b;`), the boost/bumper variant of [ExoCreatePlaylistFingerprint].
 */
object ExoCreateBumperPlaylistFingerprint : Fingerprint(
    definingClass = "Lkk/b;",
    name = "createBumperPlaylist",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
    returnType = "V",
)

/**
 * Media3 `OkHttpDataSource.open(DataSpec)` in 40.0 (`LG3/b;`), used by ExoPlayer for all
 * HLS and HTTP/ICY audio stream requests. The patch rewrites the `User-Agent` header on
 * broadcaster SSAI/AdSwizz AIS hosts so they serve the live stream directly without
 * server-stitched audio pre-roll ads.
 */
object OkHttpDataSourceOpenFingerprint : Fingerprint(
    definingClass = "LG3/b;",
    name = "open",
    parameters = listOf("LE3/k;"),
    returnType = "J",
    filters = listOf(
        string("User-Agent"),
    ),
)
