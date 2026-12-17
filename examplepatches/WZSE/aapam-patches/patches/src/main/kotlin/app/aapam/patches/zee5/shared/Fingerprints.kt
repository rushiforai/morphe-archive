package app.aapam.patches.zee5.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

private object AnalyticEventToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(
        string("AnalyticEvent(event=", StringComparisonType.STARTS_WITH),
    ),
)

private object AnalyticsInitMixpanelFingerprint : Fingerprint(
    name = "initMixpanel",
    isStatic = false,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(name = "initMixpanelApi"),
    ),
)

// Matches both unobfuscated (5.83.2: DefaultAnalytics.trackEvent) and
// R8-obfuscated (5.92.4: Lxj4;->a(Loq;)V) builds by resolving AnalyticEvent
// dynamically via AnalyticEventToStringFingerprint.
internal object AnalyticsTrackEventFingerprint : Fingerprint(
    classFingerprint = AnalyticsInitMixpanelFingerprint,
    isStatic = false,
    returnType = "V",
    parameters = { listOf(AnalyticEventToStringFingerprint.originalClassDef.type) },
)

private object CleverTapEventsClassFingerprint : Fingerprint(
    filters = listOf(
        string("CleverTapEvents"),
        string("CleverTap AccountId: "),
    ),
)

// Matches both unobfuscated (5.83.2: DefaultCleverTapAnalytics.initCleverTap)
// and R8-obfuscated (5.92.4: Lop4;->initCleverTap) builds.
internal object CleverTapInitFingerprint : Fingerprint(
    classFingerprint = CleverTapEventsClassFingerprint,
    name = "initCleverTap",
    isStatic = false,
    returnType = "V",
    parameters = listOf(),
)

private object FirebaseEventsClassFingerprint : Fingerprint(
    filters = listOf(
        string("FirebaseEvents"),
        string("Skipping event as it's in the ignored list", StringComparisonType.STARTS_WITH),
    ),
)

// Matches both unobfuscated (5.83.2: DefaultFirebaseAnalytics.<init>) and
// R8-obfuscated (5.92.4: Ldw4;-><init>) builds.
internal object FirebaseInitFingerprint : Fingerprint(
    classFingerprint = FirebaseEventsClassFingerprint,
    name = "<init>",
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.size == 4 &&
            method.parameterTypes[0].toString() == "Lcom/google/firebase/analytics/FirebaseAnalytics;"
    },
)

// PlayerUtilsKt.mediaSourceFactory(...) builds the MediaSource.Factory used by
// the ZEE5 player and wires in BOTH local (client-side) and server-side (DAI)
// IMA ad insertion. Because the player calls
// ZMediaPlayerImpl.getServerSideAdLoader().setPlayer(...) unconditionally, the
// old "return null" approach would NPE and crash playback. Instead we hook this
// factory and hand back the DRM-configured factory with ad-insertion components
// never attached.
// Matches both unobfuscated (5.83.2: PlayerUtilsKt.mediaSourceFactory) and
// R8-obfuscated (5.92.4: Loxe;->mediaSourceFactory) builds.
internal object MediaSourceFactoryFingerprint : Fingerprint(
    name = "mediaSourceFactory",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    filters = listOf(
        methodCall(name = "setLocalAdInsertionComponents"),
        methodCall(name = "setServerSideAdInsertionMediaSourceFactory"),
    ),
)

// PlayerViewModel.access$checkMarker(this, positionMs, durationMs) evaluates
// PlayerTimelineActions markers (including end-credits / Up Next triggers).
internal object CheckMarkerFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        string("Zee5PlayBackCM"),
        methodCall(name = "isEndCredits"),
        string("markerFound:", StringComparisonType.STARTS_WITH),
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 3 &&
            method.parameterTypes[1].toString() == "J" &&
            method.parameterTypes[2].toString() == "J"
    },
)
