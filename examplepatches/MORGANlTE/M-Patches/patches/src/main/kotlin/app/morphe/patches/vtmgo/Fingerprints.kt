package app.morphe.patches.vtmgo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * The player asks this factory whether the current video carries ad configuration.
 * Returning false makes ExoPlayerPlayer install no AdsProvider at all, which disables
 * FreeWheel client-side ads, MediaTailor SSAI and the ad tracking URL follow-up.
 */
internal object AdsProviderFactoryCanProvideForFingerprint : Fingerprint(
    definingClass = "Lnet/persgroep/popcorn/ads/AdsProviderFactoryImpl;",
    name = "canProvideFor",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(
        "Lnet/persgroep/popcorn/player/Player\$Video;",
        "Lnet/persgroep/popcorn/player/Player\$Video\$Stream;"
    )
)

/** DPG Snowplow tracking SDK entry point for every tracked event. */
internal object TrackingSdkTrackFingerprint : Fingerprint(
    definingClass = "Lbe/persgroep/tracking/TrackingSDK;",
    name = "track",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Lbe/persgroep/tracking/base/model/TrackingEvent;")
)

/** Mux core static dispatcher; all video analytics beacons leave through here. */
internal object MuxDispatchDataEventFingerprint : Fingerprint(
    definingClass = "Lcom/mux/stats/sdk/core/Core;",
    name = "dispatchDataEvent",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Lcom/mux/stats/sdk/core/events/data/DataEvent;")
)

/** Gemius audience / netpanel measurement events. */
internal object GemiusBaseEventSendEventFingerprint : Fingerprint(
    definingClass = "Lcom/gemius/sdk/audience/BaseEvent;",
    name = "sendEvent",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf()
)

/** Gemius in-stream measurement sender. */
internal object GemiusAudienceEventSenderFingerprint : Fingerprint(
    definingClass = "Lcom/gemius/sdk/stream/internal/AudienceEventSenderImpl;",
    name = "sendEvent",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Lcom/gemius/sdk/audience/AudienceEvent;")
)

/**
 * Compares the backend's minimum required version against the installed version and
 * raises LfvpError.ForcedUpdate when the backend version wins, which the startup
 * sequence turns into the blocking "update your app" screen.
 */
internal object ShouldForceUpdateShouldUpdateFingerprint : Fingerprint(
    definingClass =
        "Lbe/persgroep/lfvp/common/presentation/ShouldForceUpdateInteractorKt\$shouldForceUpdateInteractor\$1;",
    name = "shouldUpdate",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkotlin/coroutines/jvm/internal/ContinuationImpl;")
)

/**
 * DPG PrivacyGate SDK: called on every app start/resume. When the cached consent info
 * has no valid consent it opens the consent WebView modal and suspends until the user
 * answers. Returning immediately (Unit) skips the modal; the Privacy settings screen
 * still works because it goes through resurface() instead.
 */
internal object ConsentServiceCollectConsentFingerprint : Fingerprint(
    definingClass = "Lbe/dpgmedia/privacy/privacygatesdk/ConsentService;",
    name = "collectConsent",
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(
        "Landroid/app/Activity;",
        "Ljava/lang/String;",
        "Lbe/dpgmedia/privacy/privacygatesdk/OpenModalOptions;",
        "Ljava/lang/String;",
        "Lkotlin/coroutines/Continuation;"
    )
)

/** App-owned Firebase Analytics event logger; every tracked app event passes here. */
internal object FirebaseAnalyticsEventTrackerLogEventFingerprint : Fingerprint(
    definingClass = "Lbe/persgroep/lfvp/analytics/FirebaseAnalyticsEventTracker;",
    name = "logEvent",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ldpgmedia/lfvp/analytics/AnalyticsEvent;")
)

/** GTM custom tag provider; forwards GTM-container tags into the DPG tracking SDK. */
internal object GtmTrackingEventsTransmitterExecuteFingerprint : Fingerprint(
    definingClass = "Lbe/persgroep/tracking/googletagmanager/TrackingEventsTransmitter;",
    name = "execute",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Ljava/util/Map;")
)

/**
 * Pauses ExoPlayer when the host activity pauses and destroys the player on resume
 * when it stayed in the background longer than maxPlayerInBackgroundTimeMs.
 */
internal object ExoPlayerPlayerSetActivityStateFingerprint : Fingerprint(
    definingClass = "Lnet/persgroep/popcorn/player/exoplayer/ExoPlayerPlayer;",
    name = "setActivityState",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Lnet/persgroep/popcorn/state/ActivityState;")
)

/**
 * Lifecycle listener registered by VideoPlayerActivity and LfvpVideoPlayerFragment;
 * fires the "player too long in background" callback (activity finish / player reload)
 * on resume. The LifecycleOwner parameter is obfuscated in release builds, so it is
 * deliberately not part of the fingerprint.
 */
internal object PlayerInBackgroundOnResumeFingerprint : Fingerprint(
    definingClass = "Lnet/persgroep/popcorn/listener/PlayerInBackgroundLifecycleListener;",
    name = "onResume",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/**
 * Start-up sequence step that shows the push-notification onboarding screen
 * ("Mis niks van je favoriete programma's" / "Dit doe ik later") before the
 * privacy gate. The first parameter (the ShouldEnrollUserForPushesInteractor
 * lambda) and the ContinuationImpl are version-specific synthetic types; they
 * are pinned here because the class holds several top-level functions.
 */
internal object EnsureRequestPushNotificationPermissionFingerprint : Fingerprint(
    definingClass = "Lcoil3/util/BitmapsKt;",
    name = "ensureRequestPushNotificationPermission",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lkotlinx/coroutines/flow/FlowCollector;",
        "Lbe/persgroep/lfvp/common/presentation/b;",
        "Lbe/persgroep/lfvp/components/push/PushOnboardingAwaiter;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

/**
 * Flow collector of the player screen's "pause when hidden" effect: on lifecycle
 * stop it pauses PlayerImpl and remembers it, on start it plays again. This is
 * the mechanism that pauses playback when the user leaves the app. The first
 * parameter (Lifecycle.Event) is obfuscated in release builds.
 */
internal object PauseWhenHiddenEmitFingerprint : Fingerprint(
    definingClass = "Lbe/persgroep/lfvp/libs/player/presentation/PauseWhenHiddenKt\$enforcePauseWhenHidden\$2;",
    name = "emit",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ldx2;",
        "Lkotlin/coroutines/Continuation;"
    )
)

/**
 * Mobile navigation entry point for backend-configured marketing overlays
 * (pop-up screens pushed by the storefront config). The NavHostController
 * parameter is obfuscated in release builds.
 */
internal object MobileNavigateToMarketingPopUpFingerprint : Fingerprint(
    definingClass = "Lbe/persgroep/vtmgo/components/navigation/MobileVtmGoNavigator;",
    name = "navigateToMarketingPopUp",
    returnType = "V",
    parameters = listOf(
        "Leq3;",
        "Lbe/persgroep/lfvp/marketingmodels/domain/MarketingOverlay\$PopUp;",
        "Lbe/persgroep/lfvp/marketingmodels/domain/MarketingTrackingMetaData;"
    )
)

/**
 * The mobile player screen fragment; its onStop pauses the video player view
 * whenever the activity is not merely changing configuration — this is what
 * pauses playback when the user leaves the app. onPause/onStop take no
 * parameters, so accessFlags are deliberately omitted (the matcher rejects
 * some flag combinations even for provably-existing methods).
 */
internal object LfvpVideoPlayerFragmentOnStopFingerprint : Fingerprint(
    definingClass = "Lbe/persgroep/lfvp/videoplayer/presentation/LfvpVideoPlayerFragment;",
    name = "onStop",
    returnType = "V"
)

/**
 * The popcorn fullscreen player fragment (VideoPlayerActivity host); same
 * pause-on-stop behavior for that player path.
 */
internal object PopcornVideoPlayerFragmentOnStopFingerprint : Fingerprint(
    definingClass = "Lnet/persgroep/popcorn/VideoPlayerFragment;",
    name = "onStop",
    returnType = "V"
)

/**
 * Popcorn BasePlayer play/pause: the concrete implementations every player flow
 * goes through (no subclass overrides them). Used to maintain a static
 * 'is playing' flag for the PiP entry condition. Both methods have free
 * registers at entry (v0 is written before it is read).
 */
internal object BasePlayerPlayFingerprint : Fingerprint(
    definingClass = "Lnet/persgroep/popcorn/player/BasePlayer;",
    name = "play",
    returnType = "V"
)

internal object BasePlayerPauseFingerprint : Fingerprint(
    definingClass = "Lnet/persgroep/popcorn/player/BasePlayer;",
    name = "pause",
    returnType = "V"
)

/**
 * The mobile player screen fragment's onResume/onPause: maintains the static
 * 'player screen is visible' flag so PiP is only entered from the player screen
 * (preview players on other screens also call BasePlayer.play).
 */
internal object LfvpVideoPlayerFragmentOnResumeFingerprint : Fingerprint(
    definingClass = "Lbe/persgroep/lfvp/videoplayer/presentation/LfvpVideoPlayerFragment;",
    name = "onResume",
    returnType = "V"
)

internal object LfvpVideoPlayerFragmentOnPauseFingerprint : Fingerprint(
    definingClass = "Lbe/persgroep/lfvp/videoplayer/presentation/LfvpVideoPlayerFragment;",
    name = "onPause",
    returnType = "V"
)

// -----------------------------------------------------------------------------
// New M-Patches fingerprints (Settings, Player, UI, Theme, Rotation)
// -----------------------------------------------------------------------------

internal object VtmGoMainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lbe/persgroep/vtmgo/VtmGoMainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

internal object SettingsFragmentOnCreateViewFingerprint : Fingerprint(
    definingClass = "Lbe/persgroep/lfvp/settings/SettingsFragment;",
    name = "onCreateView",
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;")
)

internal object ProfileFragmentOnCreateViewFingerprint : Fingerprint(
    definingClass = "Lbe/persgroep/lfvp/profile/presentation/ProfileFragment;",
    name = "onCreateView",
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;")
)

internal object ExoPlayerPlayerActualPlayFingerprint : Fingerprint(
    definingClass = "Lnet/persgroep/popcorn/player/exoplayer/ExoPlayerPlayer;",
    name = "actualPlay",
    returnType = "V",
    parameters = listOf()
)

internal object ExoPlayerPlayerUpdateTrackSelectionFingerprint : Fingerprint(
    definingClass = "Lnet/persgroep/popcorn/player/exoplayer/ExoPlayerPlayer;",
    name = "updateTrackSelection",
    returnType = "V",
    parameters = listOf()
)

internal object ExoPlayerPlayerSetupTrackSelectorParametersFingerprint : Fingerprint(
    definingClass = "Lnet/persgroep/popcorn/player/exoplayer/ExoPlayerPlayer;",
    name = "setupTrackSelectorParameters",
    parameters = listOf("Lnet/persgroep/popcorn/player/Player\$Video\$Stream\$URL;")
)

internal object BaseVideoPlayerViewOnAttachedToWindowFingerprint : Fingerprint(
    definingClass = "Lnet/persgroep/popcorn/BaseVideoPlayerView;",
    name = "onAttachedToWindow",
    returnType = "V",
    parameters = listOf()
)

internal object BaseVideoPlayerViewSeekForwardFingerprint : Fingerprint(
    definingClass = "Lnet/persgroep/popcorn/BaseVideoPlayerView;",
    name = "seekForward",
    returnType = "V",
    parameters = listOf()
)

internal object BaseVideoPlayerViewSeekBackwardFingerprint : Fingerprint(
    definingClass = "Lnet/persgroep/popcorn/BaseVideoPlayerView;",
    name = "seekBackward",
    returnType = "V",
    parameters = listOf()
)

internal object BaseVideoPlayerViewOnVideoResolutionChangedFingerprint : Fingerprint(
    definingClass = "Lnet/persgroep/popcorn/BaseVideoPlayerView;",
    name = "onVideoResolutionChanged",
    returnType = "V",
    parameters = listOf("Lnet/persgroep/popcorn/player/Player\$Resolution;")
)

internal object BaseVideoPlayerViewSetSelectedSubtitlesFingerprint : Fingerprint(
    definingClass = "Lnet/persgroep/popcorn/BaseVideoPlayerView;",
    name = "setSelectedSubtitles",
    returnType = "V",
    parameters = listOf("Lnet/persgroep/popcorn/player/Player\$Video\$Subtitle;")
)

internal object BaseVideoPlayerViewOnVideoLoadedFingerprint : Fingerprint(
    definingClass = "Lnet/persgroep/popcorn/BaseVideoPlayerView;",
    name = "onVideoLoaded",
    returnType = "V",
    parameters = listOf("Lnet/persgroep/popcorn/player/Player\$Video;", "Lnet/persgroep/popcorn/player/Player;")
)

internal object SubtitlesTextViewUpdateCaptionScaleFingerprint : Fingerprint(
    definingClass = "Lnet/persgroep/popcorn/subtitles/SubtitlesTextView;",
    name = "updateCaptionScale",
    returnType = "V",
    parameters = listOf("F")
)

internal object SubtitlesTextViewUpdateCaptionStyleFingerprint : Fingerprint(
    definingClass = "Lnet/persgroep/popcorn/subtitles/SubtitlesTextView;",
    name = "updateCaptionStyle",
    returnType = "V",
    parameters = listOf("Landroid/view/accessibility/CaptioningManager\$CaptionStyle;")
)

internal object StorefrontViewStateInitFingerprint : Fingerprint(
    definingClass = "Lbe/persgroep/lfvp/storefront/presentation/domain/StorefrontViewState;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z",
        "Lbe/persgroep/lfvp/storefront/presentation/domain/StorefrontViewState\$Editing;",
        "Lbe/persgroep/lfvp/storefront/presentation/domain/HeroContent;",
        "Ljava/util/List;",
        "Lbe/persgroep/lfvp/storefront/domain/TopOfScreen;"
    )
)

internal object StorefrontContainerOnViewCreatedFingerprint : Fingerprint(
    definingClass = "Lbe/persgroep/lfvp/storefront/StorefrontContainerFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;")
)

internal object DefaultOrientationHelperSetRequestedOrientationFingerprint : Fingerprint(
    definingClass = "Lbe/persgroep/lfvp/common/DefaultOrientationHelper;",
    name = "setRequestedOrientation",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Lbe/persgroep/lfvp/common/OrientationMode;"
    )
)

internal object LfvpVideoPlayerViewModelOnPlaybackEndedFingerprint : Fingerprint(
    definingClass = "Lbe/persgroep/lfvp/videoplayer/viewmodel/LfvpVideoPlayerFragmentViewModel;",
    name = "onPlaybackEnded",
    returnType = "V",
    parameters = listOf("Lbe/persgroep/lfvp/libs/videoplayerview/domain/LfvpVideo;")
)

/**
 * Matches RecoAutoAdvanceController.startCountdownIfApplicable(IIZZ)V regardless of
 * the R8-obfuscated defining class name.
 */
internal object AutoAdvanceStartCountdownFingerprint : Fingerprint(
    name = "startCountdownIfApplicable",
    returnType = "V",
    parameters = listOf("I", "I", "Z", "Z")
)
