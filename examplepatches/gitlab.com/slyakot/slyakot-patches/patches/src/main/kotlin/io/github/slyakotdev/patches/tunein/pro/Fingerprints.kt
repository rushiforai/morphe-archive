package io.github.slyakotdev.patches.tunein.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * The app's central `isSubscribed` check (`Lch;->k0()Z` in 43.0.1, class logged as
 * "SubscriptionSettings").
 *
 * It returns true when the platform subscription flag is set or a local subscription token
 * is present (`value_subscription_token`). Every entitlement gate in the app goes through
 * this method: the premium/ad flows call it directly (36 call sites in 43.0.1), and the
 * reactive subscription flow maps its preference streams to `Boolean.valueOf(k0())`.
 * The TuneInSubscriptionController only writes the underlying preferences, so forcing
 * this method to return true unlocks Premium without touching billing or storage.
 */
object IsSubscribedFingerprint : Fingerprint(
    definingClass = "Lch;",
    name = "k0",
    isStatic = true,
    parameters = listOf(),
    returnType = "Z",
    filters = listOf(
        string("value_subscription_token"),
    ),
)

/**
 * The same central `isSubscribed` check in 40.0 (`Lft/K;->isSubscribed()Z`, the class
 * whose source is `SubscriptionSettings.java`; jadx shows it under a synthetic package).
 *
 * 40.0 predates TuneIn's PairIP wrapping (first present in 41.0) and kept this class's
 * method names, with identical logic: platform subscription flag or a non-empty
 * `value_subscription_token` preference, logging "isSubscribed - platform: ". Forcing
 * this method to return true unlocks Premium without touching billing or storage.
 */
object LegacyIsSubscribedFingerprint : Fingerprint(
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
 * `RegWallActivity.onCreate(Bundle)` in 40.0. The QoL patch forwards unprompted
 * regwall launches straight to HomeActivity while allowing explicit user taps on
 * Profile -> "LOGIN / SIGN UP" (tagged by [UserProfileLoginClickFingerprint]).
 */
object RegWallOnCreateFingerprint : Fingerprint(
    definingClass = "Ltunein/ui/activities/signup/RegWallActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

/**
 * `UserProfileFragment`'s "LOGIN / SIGN UP" button click lambda (`LXt/c;->invoke`) in
 * 40.0, which creates the `RegWallActivity` intent and starts it. Tagging this intent
 * lets [RegWallOnCreateFingerprint] allow explicit account sign-in while still skipping
 * forced onboarding/play/favorite walls.
 */
object UserProfileLoginClickFingerprint : Fingerprint(
    definingClass = "LXt/c;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

/**
 * `RegWallController.shouldShowRegWallPlayAction(String)` in 40.0 (`Lwt/a;`), which
 * triggers an unprompted sign-in wall when tuning certain stations.
 */
object ShouldShowRegWallPlayFingerprint : Fingerprint(
    definingClass = "Lwt/a;",
    name = "shouldShowRegWallPlayAction",
    isStatic = true,
    parameters = listOf("Ljava/lang/String;"),
    returnType = "Z",
)

/**
 * `RegWallControllerWrapper.maybeShowRegWallAfterFavoriteAdd(Context)` in 40.0 (`Lwt/b;`),
 * which pops up an unprompted sign-in wall after favoriting a station.
 */
object MaybeShowRegWallFavoriteFingerprint : Fingerprint(
    definingClass = "Lwt/b;",
    name = "maybeShowRegWallAfterFavoriteAdd",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

/**
 * `AdRanker.getRankings(String, int)` in 40.0 (`LVi/c;`), which resolves the ranked ad
 * networks for a screen. Returning null disables display/interstitial/banner ad requests
 * even when `Unlock Premium` is used without `Block telemetry & tracking`.
 */
object AdRankerGetRankingsFingerprint : Fingerprint(
    definingClass = "LVi/c;",
    name = "getRankings",
    parameters = listOf("Ljava/lang/String;", "I"),
    returnType = "[LOi/b;",
)

/**
 * `AdRanker.getRankings(String, int, AdRankingFilter)` in 40.0 (`LVi/c;`), the filtered
 * overload used by `hasKnownAdProvider` and `getRequestAdInfo` (e.g. Browse banners).
 */
object AdRankerGetFilteredRankingsFingerprint : Fingerprint(
    definingClass = "LVi/c;",
    name = "getRankings",
    parameters = listOf("Ljava/lang/String;", "I", "LVi/o;"),
    returnType = "[LOi/b;",
)

/**
 * `AppThemeSettings.getTheme()` in 40.0 (`Lft/h;`). Reads the persisted `app_theme`
 * preference with fallback `Lft/g;->LIGHT`. The OLED patch changes the fallback to
 * `Lft/g;->USE_SYSTEM` so TuneIn follows Android's system dark mode out of the box
 * while preserving explicit Light/Dark/System choices in Settings.
 */
object AppThemeGetThemeFingerprint : Fingerprint(
    definingClass = "Lft/h;",
    name = "getTheme",
    parameters = listOf(),
    returnType = "Lft/g;",
    filters = listOf(
        string("app_theme"),
    ),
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

// ── Block telemetry & tracking (40.0) ─────────────────────────────────────────

/** `TuneInReportingConfigProvider.isReportingEnabled()` (`Lip/f;`) — unified event bus gate. */
object TuneInReportingEnabledFingerprint : Fingerprint(
    definingClass = "Lip/f;",
    name = "isReportingEnabled",
    parameters = listOf(),
    returnType = "Z",
)

/** `TuneInReportingConfigProvider.isSendingOnStorageFailureEnabled()` (`Lip/f;`). */
object TuneInReportingStorageFailureFingerprint : Fingerprint(
    definingClass = "Lip/f;",
    name = "isSendingOnStorageFailureEnabled",
    parameters = listOf(),
    returnType = "Z",
)

/** `TuneInUnifiedEventReporter.report(Function1)` (`Lwp/a;`) — queues events for `event.platform.tunein.com`. */
object UnifiedEventReporterReportFingerprint : Fingerprint(
    definingClass = "Lwp/a;",
    name = "report",
    parameters = listOf("Lnm/l;"),
    returnType = "V",
)

/** `SendEventsUseCase.sendEvent(Event, Continuation)` (`Lzp/e;`) — direct event POST. */
object SendEventsUseCaseSendEventFingerprint : Fingerprint(
    definingClass = "Lzp/e;",
    name = "sendEvent",
    parameters = listOf("Lup/a;", "Lcm/f;"),
    returnType = "Ljava/lang/Object;",
)

/** `SendEventsUseCase.sendSavedEvents(Continuation)` (`Lzp/e;`) — flushes persisted events. */
object SendEventsUseCaseSendSavedFingerprint : Fingerprint(
    definingClass = "Lzp/e;",
    name = "sendSavedEvents",
    parameters = listOf("Lcm/f;"),
    returnType = "Ljava/lang/Object;",
)

/** `AnalyticsSettings.isMetricsReportingEnabled()` (`Ldp/g;`). */
object MetricsReportingEnabledFingerprint : Fingerprint(
    definingClass = "Ldp/g;",
    name = "isMetricsReportingEnabled",
    isStatic = true,
    parameters = listOf(),
    returnType = "Z",
)

/** `BufferedMetricCollector.collectMetric(...)` (`Lnp/a;`). */
object BufferedMetricCollectFingerprint : Fingerprint(
    definingClass = "Lnp/a;",
    name = "collectMetric",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "J"),
    returnType = "V",
)

/** `MetricConsolidationController.flush(Context)` (`Lnp/e;`). */
object MetricConsolidationFlushFingerprint : Fingerprint(
    definingClass = "Lnp/e;",
    name = "flush",
    isStatic = true,
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

/** `LegacyEventReporter.reportEvent(Event)` (`Ltunein/analytics/c;`) — `Report.ashx`. */
object LegacyEventReportFingerprint : Fingerprint(
    definingClass = "Ltunein/analytics/c;",
    name = "reportEvent",
    parameters = listOf("Lop/a;"),
    returnType = "V",
)

/** `TuneInApiListeningReporter.reportListening(...)` (`Lyk/A;`) — listening time reports. */
object TuneInApiListeningReportFingerprint : Fingerprint(
    definingClass = "Lyk/A;",
    name = "reportListening",
    parameters = listOf("J", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "J", "Ljava/lang/String;", "Lgp/a;"),
    returnType = "V",
)

/** `WorkManagerListeningReporter.reportListening(...)` — durable listening time worker. */
object WorkManagerListeningReportFingerprint : Fingerprint(
    definingClass = "Lcom/tunein/player/reporting/WorkManagerListeningReporter;",
    name = "reportListening",
    parameters = listOf("J", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "J", "Ljava/lang/String;", "Lgp/a;"),
    returnType = "V",
)

/** `StreamReporter.reportBufferEvent(...)` (`Lyk/x$c;`). */
object StreamBufferReportFingerprint : Fingerprint(
    definingClass = "Lyk/x\$c;",
    name = "reportBufferEvent",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "J", "Ljava/lang/String;", "J"),
    returnType = "V",
)

/** `StreamReporter.reportStatusEvent(...)` (`Lyk/x$c;`). */
object StreamStatusReportFingerprint : Fingerprint(
    definingClass = "Lyk/x\$c;",
    name = "reportStatusEvent",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "J", "Ljava/lang/String;", "LUj/N0;", "J", "Ljava/lang/String;"),
    returnType = "V",
)

/** `DurableAttributionReporter.a(String, Referral)` — enqueues GAID and referral attribution jobs. */
object DurableAttributionEnqueueFingerprint : Fingerprint(
    definingClass = "Ltunein/analytics/attribution/DurableAttributionReporter;",
    name = "a",
    parameters = listOf("Ljava/lang/String;", "Lfp/c;"),
    returnType = "V",
)

/** `AnalyticsSettings.isComScoreAllowed()` (`Ldp/g;`). */
object ComScoreAllowedFingerprint : Fingerprint(
    definingClass = "Ldp/g;",
    name = "isComScoreAllowed",
    isStatic = true,
    parameters = listOf(),
    returnType = "Z",
)

/** `ComscoreTracker.init(Context, boolean)` (`Lhp/a;`). */
object ComScoreInitFingerprint : Fingerprint(
    definingClass = "Lhp/a;",
    name = "init",
    parameters = listOf("Landroid/content/Context;", "Z"),
    returnType = "V",
)

/** `CrashReporter.Companion.init(Set, Context, String, boolean)` (`Ltunein/analytics/b$a;`) — Bugsnag + Crashlytics. */
object CrashReporterInitFingerprint : Fingerprint(
    definingClass = "Ltunein/analytics/b\$a;",
    name = "init",
    parameters = listOf("Ljava/util/Set;", "Landroid/content/Context;", "Ljava/lang/String;", "Z"),
    returnType = "V",
)

/** `BrazeUserManager.initializeSDK()` (`Ldp/k;`). */
object BrazeInitSdkFingerprint : Fingerprint(
    definingClass = "Ldp/k;",
    name = "initializeSDK",
    parameters = listOf(),
    returnType = "V",
)

/** `BrazeUserManager.identifyAnonymousUser()` (`Ldp/k;`). */
object BrazeIdentifyAnonymousFingerprint : Fingerprint(
    definingClass = "Ldp/k;",
    name = "identifyAnonymousUser",
    parameters = listOf(),
    returnType = "V",
)

/** `BrazeUserManager.identifyUser(...)` (`Ldp/k;`). */
object BrazeIdentifyUserFingerprint : Fingerprint(
    definingClass = "Ldp/k;",
    name = "identifyUser",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
    returnType = "V",
)

/** `BrazeUserManager.login()` (`Ldp/k;`). */
object BrazeLoginFingerprint : Fingerprint(
    definingClass = "Ldp/k;",
    name = "login",
    parameters = listOf(),
    returnType = "V",
)

/** `BrazeEventLoggerImpl.a(String, Map)` (`Lkj/b;`) — custom Braze event dispatch. */
object BrazeLogCustomEventFingerprint : Fingerprint(
    definingClass = "Lkj/b;",
    name = "a",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
    returnType = "V",
)

/** `BrazeEventLoggerImpl.initLocationAttributes(String)` (`Lkj/b;`). */
object BrazeInitLocationAttributesFingerprint : Fingerprint(
    definingClass = "Lkj/b;",
    name = "initLocationAttributes",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
)

/** `BrazeEventLoggerImpl.setLocationAttributes()` (`Lkj/b;`). */
object BrazeSetLocationAttributesFingerprint : Fingerprint(
    definingClass = "Lkj/b;",
    name = "setLocationAttributes",
    parameters = listOf(),
    returnType = "V",
)

/** `IncreaseEmailsTriggerLoggerImpl.a(String)` (`Llj/b;`) — Braze email-trigger logging. */
object BrazeTriggerLoggerFingerprint : Fingerprint(
    definingClass = "Llj/b;",
    name = "a",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
)

/** `BrazeConsentPropertyWorker.doWork(Continuation)` — WorkManager Braze consent uploader. */
object BrazeConsentWorkerDoWorkFingerprint : Fingerprint(
    definingClass = "Ltunein/features/eula/BrazeConsentPropertyWorker;",
    name = "doWork",
    parameters = listOf("Lcm/f;"),
    returnType = "Ljava/lang/Object;",
)

/** `BranchLoader.doAction(Activity, Action)` (`LVs/c;`) — Branch.io attribution init. */
object BranchLoaderDoActionFingerprint : Fingerprint(
    definingClass = "LVs/c;",
    name = "doAction",
    parameters = listOf("Landroid/app/Activity;", "LVs/a;"),
    returnType = "V",
)

/** `BranchTrackerImpl.trackEvent(String)` (`Ljj/d;`). */
object BranchTrackEventFingerprint : Fingerprint(
    definingClass = "Ljj/d;",
    name = "trackEvent",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
)

/** `BranchTrackerImpl.trackListeningEvent(long)` (`Ljj/d;`). */
object BranchTrackListeningFingerprint : Fingerprint(
    definingClass = "Ljj/d;",
    name = "trackListeningEvent",
    parameters = listOf("J"),
    returnType = "V",
)

/** `LotameManager.sendLotameRequest(Context)` (`LXo/e;`) — `ad.crwdcntrl.net`. */
object LotameSendRequestFingerprint : Fingerprint(
    definingClass = "LXo/e;",
    name = "sendLotameRequest",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

/** `LotameManager.makeRequests(String, String)` (`LXo/e;`). */
object LotameMakeRequestsFingerprint : Fingerprint(
    definingClass = "LXo/e;",
    name = "makeRequests",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
)

/** `LotameManager.requestDataCollection(String, Callback)` (`LXo/e;`). */
object LotameDataCollectionFingerprint : Fingerprint(
    definingClass = "LXo/e;",
    name = "requestDataCollection",
    parameters = listOf("Ljava/lang/String;", "LMp/c;"),
    returnType = "V",
)

/** `AdswizzWrapper.init(Function0)` (`LDp/b;`). */
object AdswizzInitFingerprint : Fingerprint(
    definingClass = "LDp/b;",
    name = "init",
    parameters = listOf("Lnm/a;"),
    returnType = "V",
)

/** `AdswizzWrapper.requestAds(...)` (`LDp/b;`). */
object AdswizzRequestAdsFingerprint : Fingerprint(
    definingClass = "LDp/b;",
    name = "requestAds",
    parameters = listOf("LNp/a;", "Ljava/lang/String;", "Ljava/util/List;", "Ljava/lang/String;", "I", "Ljava/lang/Long;", "Z"),
    returnType = "V",
)

/** `AmazonSdkWrapper.init(Context, boolean, DTBAdNetwork)` (`LDi/d;`). */
object AmazonSdkInitFingerprint : Fingerprint(
    definingClass = "LDi/d;",
    name = "init",
    parameters = listOf("Landroid/content/Context;", "Z", "Lcom/amazon/device/ads/DTBAdNetwork;"),
    returnType = "V",
)

/** `MaxSdkWrapper.start(AdConfig, Continuation)` (`LHi/b;`) — AppLovin MAX. */
object MaxSdkStartFingerprint : Fingerprint(
    definingClass = "LHi/b;",
    name = "start",
    parameters = listOf("Lvj/a;", "Lcm/f;"),
    returnType = "Ljava/lang/Object;",
)

/** `MaxSdkWrapper.update(AdConfig)` (`LHi/b;`). */
object MaxSdkUpdateFingerprint : Fingerprint(
    definingClass = "LHi/b;",
    name = "update",
    parameters = listOf("Lvj/a;"),
    returnType = "V",
)

/** `GamSdk.start(AdConfig, String, Continuation)` (`Lzi/c;`) — Google Mobile Ads. */
object GamSdkStartFingerprint : Fingerprint(
    definingClass = "Lzi/c;",
    name = "start",
    parameters = listOf("Lvj/a;", "Ljava/lang/String;", "Lcm/f;"),
    returnType = "Ljava/lang/Object;",
)

/** `GamSdk.update(AdConfig)` (`Lzi/c;`). */
object GamSdkUpdateFingerprint : Fingerprint(
    definingClass = "Lzi/c;",
    name = "update",
    parameters = listOf("Lvj/a;"),
    returnType = "V",
)

/** `AdsSettings.getAdvertisingId()` (`Lft/b;`) — GAID (`gaid` / `idfa` params). */
object AdsSettingsGetAdIdFingerprint : Fingerprint(
    definingClass = "Lft/b;",
    name = "getAdvertisingId",
    isStatic = true,
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

/** `AdsSettings.isLimitAdTrackingEnabled()` (`Lft/b;`) — `is_lat` param. */
object AdsSettingsLimitAdTrackingFingerprint : Fingerprint(
    definingClass = "Lft/b;",
    name = "isLimitAdTrackingEnabled",
    isStatic = true,
    parameters = listOf(),
    returnType = "Z",
)

/** `AdsSettings.getNonce()` (`Lft/b;`) — Google PAL nonce (`paln` param). */
object AdsSettingsGetNonceFingerprint : Fingerprint(
    definingClass = "Lft/b;",
    name = "getNonce",
    isStatic = true,
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

/** `AdsSettings.getPpid()` (`Lft/b;`) — Publisher-Provided ID (`ppid` param). */
object AdsSettingsGetPpidFingerprint : Fingerprint(
    definingClass = "Lft/b;",
    name = "getPpid",
    isStatic = true,
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

/** `AdsSettings.getAdsTargetingIdl()` (`Lft/b;`) — LiveRamp IDL (`ads.targeting.idl`). */
object AdsSettingsGetTargetingIdlFingerprint : Fingerprint(
    definingClass = "Lft/b;",
    name = "getAdsTargetingIdl",
    isStatic = true,
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

/** `NonceController.fetchNonce(Continuation)` (`Lck/b;`) — skips Google PAL nonce generation. */
object NonceControllerFetchFingerprint : Fingerprint(
    definingClass = "Lck/b;",
    name = "fetchNonce",
    parameters = listOf("Lcm/f;"),
    returnType = "Ljava/lang/Object;",
)

/** `OmSdkWrapper.init()` (`LIq/f;`) — IAB Open Measurement instream ad tracking SDK. */
object OmSdkInitFingerprint : Fingerprint(
    definingClass = "LIq/f;",
    name = "init",
    parameters = listOf(),
    returnType = "V",
)

/** `ExperimentSettings.isOmSdkAdsTrackingEnabled()` (`Lft/s;`). */
object OmSdkEnabledFingerprint : Fingerprint(
    definingClass = "Lft/s;",
    name = "isOmSdkAdsTrackingEnabled",
    isStatic = true,
    parameters = listOf(),
    returnType = "Z",
)

/** `OneTrustCmp.overrideDataSubjectIdentifier(Continuation)` (`Lvj/e;`). */
object OneTrustOverrideSubjectFingerprint : Fingerprint(
    definingClass = "Lvj/e;",
    name = "overrideDataSubjectIdentifier",
    parameters = listOf("Lcm/f;"),
    returnType = "Ljava/lang/Object;",
)

/** `OneTrustCmp.downloadCmpData(Continuation)` (`Lvj/e;`) — skips `cdn.cookielaw.org` startup SDK init. */
object OneTrustDownloadCmpFingerprint : Fingerprint(
    definingClass = "Lvj/e;",
    name = "downloadCmpData",
    parameters = listOf("Lcm/f;"),
    returnType = "Ljava/lang/Object;",
)

/** `OneTrustCmp.shouldShowBanner()` (`Lvj/e;`) — suppresses consent banner popups. */
object OneTrustShouldShowBannerFingerprint : Fingerprint(
    definingClass = "Lvj/e;",
    name = "shouldShowBanner",
    parameters = listOf(),
    returnType = "Z",
)

/**
 * `MeasurementManager.Companion.obtain(Context)` (`Lj5/b$a;`) — Privacy Sandbox AdServices
 * measurement API. Returning null cleanly disables AdServices measurement binding.
 */
object AdServicesMeasurementObtainFingerprint : Fingerprint(
    definingClass = "Lj5/b\$a;",
    name = "obtain",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Lj5/b;",
)

/**
 * `AppEventsLoggerImpl.Companion.activateApp(Application, String)` — called on every
 * `TuneInBaseActivity.onCreate` via `FacebookAuthenticationHelper`; stubbing it prevents
 * Facebook App Events activation and avoids crashing when `FacebookInitProvider` is disabled.
 */
object FacebookActivateAppFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/appevents/AppEventsLoggerImpl\$Companion;",
    name = "activateApp",
    parameters = listOf("Landroid/app/Application;", "Ljava/lang/String;"),
    returnType = "V",
)

// ── Unlock developer settings (40.0) ──────────────────────────────────────────

// ── TuneIn 43.0.1 (PairIP-obfuscated) fingerprints ────────────────────────────
// 43.0.1 ships with PairIP and R8-obfuscated names, so each 43 fingerprint is
// separate from its 40.0 counterpart above. The patches try the 43 fingerprint
// first and fall back to the 40 one, keeping both versions supported.

/** `SubscriptionSettings.canSubscribe` equivalent in 43.0.1 (`Lch;->S(ZLksa;)Z`). */
object SubscribeAvailableFingerprint43 : Fingerprint(
    definingClass = "Lch;",
    name = "S",
    isStatic = true,
    parameters = listOf("Z", "Lksa;"),
    returnType = "Z",
    filters = listOf(
        string("subscription.enabled.false"),
    ),
)

/** `CompactPromptCellViewHolder.onBind` in 43.0.1 (`La02;->f(Lr2c;Lf3c;)V`). */
object CompactPromptOnBindFingerprint43 : Fingerprint(
    definingClass = "La02;",
    name = "f",
    parameters = listOf("Lr2c;", "Lf3c;"),
    returnType = "V",
)

/** `ViewModelAdapter.updateVisibleItems` in 43.0.1 (`Lu2c;->f()V`). */
object UpdateVisibleItemsFingerprint43 : Fingerprint(
    definingClass = "Lu2c;",
    name = "f",
    parameters = listOf(),
    returnType = "V",
)

/** `AdRanker` single-ad lookup in 43.0.1 (`Lae;->b(ILjava/lang/String;)Lcc5;`). */
object AdRankerGetRankingsFingerprint43 : Fingerprint(
    definingClass = "Lae;",
    name = "b",
    parameters = listOf("I", "Ljava/lang/String;"),
    returnType = "Lcc5;",
)

/** `AdRanker` array lookup in 43.0.1 (`Lae;->d(Ljava/lang/String;ILsq;)[Lcc5;`). */
object AdRankerGetFilteredRankingsFingerprint43 : Fingerprint(
    definingClass = "Lae;",
    name = "d",
    parameters = listOf("Ljava/lang/String;", "I", "Lsq;"),
    returnType = "[Lcc5;",
)

/** `Tune.ashx` response callback in 43.0.1 (`Lg90;->a(Lng9;)V`). */
object TuneResponseSuccessFingerprint43 : Fingerprint(
    definingClass = "Lg90;",
    name = "a",
    parameters = listOf("Lng9;"),
    returnType = "V",
)

/** GraphQL `PodcastStreams` preload fetcher in 43.0.1 (`Lc44;->w(...)`). */
object GraphQlPodcastStreamsFingerprint43 : Fingerprint(
    definingClass = "Lc44;",
    name = "w",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;", "Lle2;"),
    returnType = "Ljava/lang/Object;",
)

/** GraphQL `StationStreams` preload fetcher in 43.0.1 (`Lc44;->y(...)`). */
object GraphQlStationStreamsFingerprint43 : Fingerprint(
    definingClass = "Lc44;",
    name = "y",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;", "Lle2;"),
    returnType = "Ljava/lang/Object;",
)

/** `ExoPlaylistItemController.createPlaylist` in 43.0.1 (`Lx14;->b(Ljava/util/List;)V`). */
object ExoCreatePlaylistFingerprint43 : Fingerprint(
    definingClass = "Lx14;",
    name = "b",
    parameters = listOf("Ljava/util/List;"),
    returnType = "V",
)

/** Media3 `OkHttpDataSource.open` in 43.0.1 (`Luz7;->e(Lzs2;)J`). */
object OkHttpDataSourceOpenFingerprint43 : Fingerprint(
    definingClass = "Luz7;",
    name = "e",
    parameters = listOf("Lzs2;"),
    returnType = "J",
    filters = listOf(
        string("User-Agent"),
    ),
)

/** Profile login/signup button click lambda in 43.0.1 (`Lhx1;->onClick(Landroid/view/View;)V`). */
object UserProfileLoginClickFingerprint43 : Fingerprint(
    definingClass = "Lhx1;",
    name = "onClick",
    parameters = listOf("Landroid/view/View;"),
    returnType = "V",
)

/** Inlined regwall play check in 43.0.1 (`Lew7;->G(Lua0;)V`). */
object ShouldShowRegWallPlayFingerprint43 : Fingerprint(
    definingClass = "Lew7;",
    name = "G",
    parameters = listOf("Lua0;"),
    returnType = "V",
    filters = listOf(
        string("user.saw.regwall.play"),
    ),
)

/** Post-favorite regwall prompt in 43.0.1 (`Ly89;->a(Landroid/content/Context;)V`). */
object MaybeShowRegWallFavoriteFingerprint43 : Fingerprint(
    definingClass = "Ly89;",
    name = "a",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    filters = listOf(
        string("regwall.favorites.enabled"),
    ),
)

/** Inlined in-app update preference check in 43.0.1 (`HomeActivity.onCreate`). */
object InAppUpdatesFingerprint43 : Fingerprint(
    definingClass = "Ltunein/ui/activities/HomeActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    filters = listOf(
        string("app.updates.enabled"),
    ),
)

/** Ratings prompt gate in 43.0.1 (`Lu29;->a()Z`). */
object RatingsPromptGateFingerprint43 : Fingerprint(
    definingClass = "Lu29;",
    name = "a",
    parameters = listOf(),
    returnType = "Z",
    filters = listOf(
        string("ratingsPromptEnabled"),
    ),
)

/** Home splash/content fade in 43.0.1 (`HomeActivity;->c0(ZZ)V`). */
object SplashFadeFingerprint43 : Fingerprint(
    definingClass = "Ltunein/ui/activities/HomeActivity;",
    name = "c0",
    parameters = listOf("Z", "Z"),
    returnType = "V",
)

/** Player settings autoplay check in 43.0.1 (`Lvl8;->c()Z`). */
object AutoPlayEnabledFingerprint43 : Fingerprint(
    definingClass = "Lvl8;",
    name = "c",
    isStatic = true,
    parameters = listOf(),
    returnType = "Z",
    filters = listOf(
        string("player.autoplay.flow.setting"),
    ),
)

/** HomeActivity autoplay state observer lambda in 43.0.1 (`Lx35;->invoke(Ljava/lang/Object;)Ljava/lang/Object;`). */
object HomeAutoplayObserverFingerprint43 : Fingerprint(
    definingClass = "Lx35;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("AutoPlayDialogTag"),
    ),
)

/** Autoplay "display UI" coroutine body in 43.0.1 (`Lek0;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;`). */
object AutoplayDisplayUiFingerprint43 : Fingerprint(
    definingClass = "Lek0;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

/** Autoplay foreground play lambda in 43.0.1 (`Lqm0;->invoke(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;`). */
object AutoplayPlayLambdaFingerprint43 : Fingerprint(
    definingClass = "Lqm0;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(definingClass = "Lph8;", name = "f"),
    ),
)

/** Now Playing toolbar clicks, which build the overflow popup, in 43.0.1 (`Lew7;->f(Landroid/view/MenuItem;)Z`). */
object NowPlayingMenuPopupFingerprint43 : Fingerprint(
    definingClass = "Lew7;",
    name = "f",
    parameters = listOf("Landroid/view/MenuItem;"),
    returnType = "Z",
)

/** App display theme lookup in 43.0.1 (`Lh6;->V()Le10;`). */
object AppThemeGetThemeFingerprint43 : Fingerprint(
    definingClass = "Lh6;",
    name = "V",
    isStatic = true,
    parameters = listOf(),
    returnType = "Le10;",
    filters = listOf(
        string("app_theme"),
    ),
)

// ── Block telemetry & tracking (43.0.1) ───────────────────────────────────────

object UnifiedEventReporterStartFingerprint43 : Fingerprint(
    definingClass = "Laib;",
    name = "b",
    parameters = listOf(),
    returnType = "V",
)

object UnifiedEventReporterQueueFingerprint43 : Fingerprint(
    definingClass = "Laib;",
    name = "c",
    parameters = listOf("Lio4;"),
    returnType = "V",
)

object UnifiedEventReporterBatchFingerprint43 : Fingerprint(
    definingClass = "Laib;",
    name = "d",
    parameters = listOf("Lub6;"),
    returnType = "V",
)

object UnifiedEventReporterSendFingerprint43 : Fingerprint(
    definingClass = "Laib;",
    name = "e",
    parameters = listOf("Lyv3;", "Lle2;"),
    returnType = "Ljava/lang/Object;",
)

object LegacyEventReporterFingerprint43 : Fingerprint(
    definingClass = "Li76;",
    name = "a",
    parameters = listOf("Lax3;"),
    returnType = "V",
)

object ListeningReporterFingerprint43 : Fingerprint(
    definingClass = "Lp29;",
    name = "v",
    parameters = listOf(
        "J", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;",
        "Ljava/lang/String;", "J", "Ljava/lang/String;", "Ln5b;",
    ),
    returnType = "V",
)

object WorkManagerListeningReporterFingerprint43 : Fingerprint(
    definingClass = "Lny0;",
    name = "v",
    parameters = listOf(
        "J", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;",
        "Ljava/lang/String;", "J", "Ljava/lang/String;", "Ln5b;",
    ),
    returnType = "V",
)

object StreamBufferReporterFingerprint43 : Fingerprint(
    definingClass = "Lioa;",
    name = "d",
    parameters = listOf("J"),
    returnType = "V",
)

object StreamStatusReporterFingerprint43 : Fingerprint(
    definingClass = "Ll7a;",
    name = "j",
    parameters = listOf(
        "Ljava/lang/String;", "Ljava/lang/String;", "J", "Ljava/lang/String;",
        "Llgb;", "J", "Ljava/lang/String;",
    ),
    returnType = "V",
)

object AttributionReporterFingerprint43 : Fingerprint(
    definingClass = "Lcm3;",
    name = "a",
    parameters = listOf("Ljava/lang/String;", "Lq89;"),
    returnType = "V",
)

object BufferedMetricCollectFingerprint43 : Fingerprint(
    definingClass = "Lx81;",
    name = "a",
    parameters = listOf("J", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
)

object MetricsScheduleFlushFingerprint43 : Fingerprint(
    definingClass = "Lx81;",
    name = "c",
    parameters = listOf("Ljava/lang/Runnable;"),
    returnType = "V",
)

object MetricsWorkerLambdaFingerprint43 : Fingerprint(
    definingClass = "Laz9;",
    name = "run",
    parameters = listOf(),
    returnType = "V",
    filters = listOf(
        string("analytics.metrics.enabled"),
    ),
)

object MetricConsolidationShutdownFingerprint43 : Fingerprint(
    definingClass = "Lp00;",
    name = "a",
    parameters = listOf(),
    returnType = "V",
)

object ComScoreInitFingerprint43 : Fingerprint(
    definingClass = "Lh52;",
    name = "b",
    parameters = listOf("Landroid/content/Context;", "Z"),
    returnType = "V",
)

object ComScoreToggleFingerprint43 : Fingerprint(
    definingClass = "Lh52;",
    name = "a",
    parameters = listOf("Z"),
    returnType = "V",
)

object ComScoreAnalyticsStartFingerprint43 : Fingerprint(
    definingClass = "Lcom/comscore/Analytics;",
    name = "start",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

object CrashReporterBugsnagInitFingerprint43 : Fingerprint(
    definingClass = "Lh91;",
    name = "i",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Z"),
    returnType = "V",
)

object CrashReporterCrashlyticsInitFingerprint43 : Fingerprint(
    definingClass = "Lsh2;",
    name = "i",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Z"),
    returnType = "V",
)

object BrazeSdkDisabledFingerprint43 : Fingerprint(
    definingClass = "Lbo/app/pg;",
    name = "a",
    parameters = listOf(),
    returnType = "Z",
)

object BrazeLoginFingerprint43 : Fingerprint(
    definingClass = "Lx51;",
    name = "a",
    parameters = listOf(),
    returnType = "V",
)

object BrazeConsentWorkerDoWorkFingerprint43 : Fingerprint(
    definingClass = "Ltunein/features/eula/BrazeConsentPropertyWorker;",
    name = "doWork",
    parameters = listOf("Lke2;"),
    returnType = "Ljava/lang/Object;",
)

object BrazeTriggerLoggerBFingerprint43 : Fingerprint(
    definingClass = "Ltg4;",
    name = "b",
    parameters = listOf("Lg21;"),
    returnType = "V",
)

object BrazeTriggerLoggerCFingerprint43 : Fingerprint(
    definingClass = "Ltg4;",
    name = "c",
    parameters = listOf("Ly58;"),
    returnType = "V",
)

object BrazeTriggerLoggerDFingerprint43 : Fingerprint(
    definingClass = "Ltg4;",
    name = "d",
    parameters = listOf("Ly58;"),
    returnType = "V",
)

object BranchLoaderActionFingerprint43 : Fingerprint(
    definingClass = "Lwr;",
    name = "d",
    parameters = listOf("Landroidx/fragment/app/FragmentActivity;", "Ld21;"),
    returnType = "V",
)

object BranchPostDoInBackgroundFingerprint43 : Fingerprint(
    definingClass = "Lxz9;",
    name = "doInBackground",
    parameters = listOf("[Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

object BranchPostOnPostExecuteFingerprint43 : Fingerprint(
    definingClass = "Lxz9;",
    name = "onPostExecute",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "V",
)

object BranchSkipListDoInBackgroundFingerprint43 : Fingerprint(
    definingClass = "Lrpb;",
    name = "doInBackground",
    parameters = listOf("[Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

object BranchSkipListOnPostExecuteFingerprint43 : Fingerprint(
    definingClass = "Lrpb;",
    name = "onPostExecute",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "V",
)

object AdSwizzInitFingerprint43 : Fingerprint(
    definingClass = "Lle4;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

object AdSwizzOmActivateFingerprint43 : Fingerprint(
    definingClass = "Lcom/iab/omid/library/adswizz/Omid;",
    name = "activate",
    isStatic = true,
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

object AdSwizzOmIsActiveFingerprint43 : Fingerprint(
    definingClass = "Lcom/iab/omid/library/adswizz/Omid;",
    name = "isActive",
    isStatic = true,
    parameters = listOf(),
    returnType = "Z",
)

object AdsServicesObtainFingerprint43 : Fingerprint(
    definingClass = "Lvw6;",
    name = "a",
    isStatic = true,
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Lvw6;",
)

object FacebookActivateAppFingerprint43 : Fingerprint(
    definingClass = "Lcom/facebook/appevents/o;",
    name = "y",
    isStatic = true,
    parameters = listOf("Landroid/app/Application;", "Ljava/lang/String;"),
    returnType = "V",
)

object MobileFusePrivacyFingerprint43 : Fingerprint(
    definingClass = "Lcom/mobilefuse/sdk/MobileFuse${'$'}Companion;",
    name = "setPrivacyPreferences",
    parameters = listOf("Lcom/mobilefuse/sdk/privacy/MobileFusePrivacyPreferences;"),
    returnType = "V",
)

object MobileFuseTargetingFingerprint43 : Fingerprint(
    definingClass = "Lcom/mobilefuse/sdk/MobileFuseTargetingData${'$'}Companion;",
    name = "setExtendedUserId",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
)

object AmazonSdkInitFingerprint43 : Fingerprint(
    definingClass = "Ltl;",
    name = "b",
    parameters = listOf("Landroid/content/Context;", "Z", "Lcom/amazon/device/ads/DTBAdNetwork;"),
    returnType = "V",
)

object MaxSdkInitializeFingerprint43 : Fingerprint(
    definingClass = "Lcom/applovin/sdk/AppLovinSdk;",
    name = "initialize",
    parameters = listOf(
        "Lcom/applovin/sdk/AppLovinSdkInitializationConfiguration;",
        "Lcom/applovin/sdk/AppLovinSdk${'$'}SdkInitializationListener;",
    ),
    returnType = "V",
)

object GamMobileAdsInitializeFingerprint43 : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAds;",
    name = "initialize",
    isStatic = true,
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

object GamMobileAdsInitializeListenerFingerprint43 : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAds;",
    name = "initialize",
    isStatic = true,
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/google/android/gms/ads/initialization/OnInitializationCompleteListener;",
    ),
    returnType = "V",
)

object OneTrustDownloadFingerprint43 : Fingerprint(
    definingClass = "Lk38;",
    name = "c",
    parameters = listOf("Lle2;"),
    returnType = "Ljava/lang/Object;",
)

object OneTrustOverrideFingerprint43 : Fingerprint(
    definingClass = "Lk38;",
    name = "k",
    parameters = listOf("Lle2;"),
    returnType = "Ljava/lang/Object;",
)

object OneTrustShouldShowBannerFingerprint43 : Fingerprint(
    definingClass = "Lcom/onetrust/otpublishers/headless/Public/OTPublishersHeadlessSDK;",
    name = "shouldShowBanner",
    parameters = listOf(),
    returnType = "Z",
)

object OneTrustShowBannerUiFingerprint43 : Fingerprint(
    definingClass = "Lcom/onetrust/otpublishers/headless/Public/OTPublishersHeadlessSDK;",
    name = "showBannerUI",
    parameters = listOf(
        "Landroidx/fragment/app/FragmentActivity;",
        "Lcom/onetrust/otpublishers/headless/Public/DataModel/OTConfiguration;",
    ),
    returnType = "V",
)

object AdsSettingsAdIdFingerprint43 : Fingerprint(
    definingClass = "Lch;",
    name = "U",
    isStatic = true,
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

object AdsSettingsLimitTrackingFingerprint43 : Fingerprint(
    definingClass = "Lch;",
    name = "i0",
    isStatic = true,
    parameters = listOf(),
    returnType = "Z",
)

object AdsSettingsPpidFingerprint43 : Fingerprint(
    definingClass = "Ldgb;",
    name = "f",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

object AdsSettingsIdlParamsPFingerprint43 : Fingerprint(
    definingClass = "Lnu5;",
    name = "p",
    isStatic = true,
    parameters = listOf("Ldc5;", "Ljava/util/LinkedHashMap;"),
    returnType = "Ljava/util/ArrayList;",
)

object AdsSettingsIdlParamsQFingerprint43 : Fingerprint(
    definingClass = "Lnu5;",
    name = "q",
    isStatic = true,
    parameters = listOf("Ldc5;"),
    returnType = "Ljava/util/ArrayList;",
)

/** `ViewModelFragment.onLoadFinished` in 40.0: hands the loaded rows to the adapter. */
object HomeRowsLoadedFingerprint : Fingerprint(
    definingClass = "LCt/k;",
    name = "onLoadFinished",
    parameters = listOf("Lu3/b;", "Los/j;"),
    returnType = "V",
)

/** `ViewModelFragment.onLoadFinished` in 43.0.1 (`u(Lq50;Lze5;)V`). */
object HomeRowsLoadedFingerprint43 : Fingerprint(
    definingClass = "Ltunein/ui/fragments/browse/ViewModelFragment;",
    parameters = listOf("Lq50;", "Lze5;"),
    returnType = "V",
)

/** `SettingsSleepTimer.chooseSleepTimerDuration` in 40.0. */
object SleepTimerDialogFingerprint : Fingerprint(
    definingClass = "Lvt/d;",
    name = "chooseSleepTimerDuration",
    returnType = "V",
)

/** `SettingsSleepTimer.chooseSleepTimerDuration` in 43.0.1 (`Lr3a;->a(Landroid/content/Context;Z)V`). */
object SleepTimerDialogFingerprint43 : Fingerprint(
    definingClass = "Lr3a;",
    name = "a",
    parameters = listOf("Landroid/content/Context;", "Z"),
    returnType = "V",
)

/** `SleepTimerManager.disable` in 40.0. */
object SleepTimerDisableFingerprint : Fingerprint(
    definingClass = "Lcp/j;",
    name = "disable",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

/** `SleepTimerManager.disable` in 43.0.1, in a merged class (`Ltu6;->u(Landroid/content/Context;)V`). */
object SleepTimerDisableFingerprint43 : Fingerprint(
    definingClass = "Ltu6;",
    name = "u",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

/** `SleepTimerManager.enable` in 40.0. */
object SleepTimerEnableFingerprint : Fingerprint(
    definingClass = "Lcp/j;",
    name = "enable",
    parameters = listOf("Landroid/content/Context;", "J"),
    returnType = "V",
)

/** `SleepTimerManager.enable` in 43.0.1 (`Ltu6;->v(JLandroid/content/Context;)V`). */
object SleepTimerEnableFingerprint43 : Fingerprint(
    definingClass = "Ltu6;",
    name = "v",
    parameters = listOf("J", "Landroid/content/Context;"),
    returnType = "V",
)
