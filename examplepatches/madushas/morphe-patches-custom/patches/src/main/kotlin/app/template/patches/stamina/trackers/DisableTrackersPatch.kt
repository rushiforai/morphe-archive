package app.template.patches.stamina.trackers

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.STAMINA_COMPATIBILITY
import app.template.patches.shared.clearBody
import app.template.patches.shared.ensureRegisters
import app.template.patches.shared.patchLog
import app.template.patches.stamina.disableComponents
import app.template.patches.stamina.removePermissions
import app.template.patches.stamina.setMetaData

private const val MANIFEST = "AndroidManifest.xml"

private const val PROMISE = "Lcom/facebook/react/bridge/Promise;"
private const val READABLE_MAP = "Lcom/facebook/react/bridge/ReadableMap;"
private const val STRING = "Ljava/lang/String;"

private const val FB_SETTINGS = "Lcom/facebook/reactnative/androidsdk/FBSettingsModule;"
private const val FB_EVENTS = "Lcom/facebook/reactnative/androidsdk/FBAppEventsLoggerModule;"
private const val POSTHOG_REPLAY =
    "Lcom/posthogreactnativesessionreplay/PosthogReactNativeSessionReplayModule;"

/**
 * Facebook collection switches forced off at SDK initialisation. `AutoInitEnabled`
 * is already false in the shipping manifest; it is pinned here so a future build
 * cannot turn the init provider back on.
 */
private val FACEBOOK_METADATA = mapOf(
    "com.facebook.sdk.AutoInitEnabled" to "false",
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
)

/**
 * Facebook components disabled: the two token-bookkeeping receivers and the three
 * login/share activities. The app authenticates with Clerk and never calls
 * `LoginManager` / `ShareDialog`, so no working flow uses them. The
 * `FacebookInitProvider` is deliberately left enabled: the JS root calls
 * `Settings.initializeSDK()` on startup and removing the SDK init has hung other
 * RN apps at the splash (see docs/runna.md).
 */
private val FACEBOOK_COMPONENTS = listOf(
    "com.facebook.FacebookActivity",
    "com.facebook.CustomTabActivity",
    "com.facebook.CustomTabMainActivity",
    "com.facebook.CurrentAccessTokenExpirationBroadcastReceiver",
    "com.facebook.AuthenticationTokenManager\$CurrentAuthenticationTokenChangedBroadcastReceiver",
)

/** Advertising-identifier, AdServices and install-referrer permissions. */
private val TRACKER_PERMISSIONS = listOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

/**
 * Expo OTA updates are frozen: a production EAS update would replace the embedded
 * JS bundle (and can replace the `assets/app.config` this patch edits) on the next
 * launch. No code-signing certificate is configured in the app, so the client
 * cannot tell a patched bundle from an official one.
 */
private val EXPO_UPDATES_METADATA = mapOf(
    "expo.modules.updates.ENABLED" to "false",
    "expo.modules.updates.EXPO_UPDATES_CHECK_ON_LAUNCH" to "NEVER",
)

internal val staminaTrackerManifestPatch = resourcePatch {
    compatibleWith(STAMINA_COMPATIBILITY)

    execute {
        document(MANIFEST).use { doc ->
            FACEBOOK_METADATA.forEach { (name, value) -> doc.setMetaData(name, value) }
            EXPO_UPDATES_METADATA.forEach { (name, value) -> doc.setMetaData(name, value) }
            doc.disableComponents(FACEBOOK_COMPONENTS)
            doc.removePermissions(TRACKER_PERMISSIONS)
        }
    }
}

internal const val STAMINA_APP_CONFIG = "assets/app.config"
internal const val STAMINA_POSTHOG_HOST_ANCHOR = "\"posthogHost\":\"https://eu.i.posthog.com\""
internal const val STAMINA_POSTHOG_HOST_REPLACEMENT = "\"posthogHost\":\"http://127.0.0.1:9\""

/**
 * Points the PostHog host at a closed local port so every analytics/flags/replay
 * upload fails immediately instead of reaching `eu.i.posthog.com`.
 *
 * The API key is deliberately left in place: `usePostHog()` returns the client and
 * several call sites call `.capture` on it, so blanking the key (client → null) is
 * riskier than making the client's network calls fail. `expo-constants` reads this
 * asset at runtime (`ConstantsService` opens `assets/app.config`), and the
 * `PostHogProvider` wrapper reads `Constants.expoConfig.extra.posthogHost`.
 */
internal fun applyStaminaPostHogHost(source: String): String {
    val matches = source.split(STAMINA_POSTHOG_HOST_ANCHOR).size - 1
    if (matches != 1) {
        throw PatchException(
            "Disable trackers: expected exactly one PostHog host anchor in " +
                "$STAMINA_APP_CONFIG, found $matches",
        )
    }
    return source.replace(STAMINA_POSTHOG_HOST_ANCHOR, STAMINA_POSTHOG_HOST_REPLACEMENT)
}

internal val staminaAppConfigPatch = rawResourcePatch {
    compatibleWith(STAMINA_COMPATIBILITY)

    execute {
        val config = get(STAMINA_APP_CONFIG, true)
        if (!config.exists() || !config.isFile) {
            throw PatchException("Disable trackers: $STAMINA_APP_CONFIG not found")
        }
        config.writeText(applyStaminaPostHogHost(config.readText()))
    }
}

/** A `@ReactMethod` that receives a [Promise] and must be completed when neutralised. */
internal data class PromiseNoOp(
    val name: String,
    val params: List<String>,
    /** Index of the promise parameter in the smali `pN` frame (p0 is `this`). */
    val promiseRegister: Int,
    val resolvesFalse: Boolean = false,
)

/**
 * Session-replay `@ReactMethod`s no-oped. The JS wrapper enables replay with
 * `maskAllImages:false`; resolving each promise keeps JS from awaiting forever.
 */
internal val STAMINA_POSTHOG_REPLAY_NO_OPS = listOf(
    PromiseNoOp("endSession", listOf(PROMISE), 1),
    PromiseNoOp("identify", listOf(STRING, STRING, PROMISE), 3),
    PromiseNoOp("isEnabled", listOf(PROMISE), 1, resolvesFalse = true),
    PromiseNoOp("start", listOf(STRING, READABLE_MAP, READABLE_MAP, READABLE_MAP, PROMISE), 5),
    PromiseNoOp("startRecording", listOf("Z", PROMISE), 2),
    PromiseNoOp("startSession", listOf(STRING, PROMISE), 2),
    PromiseNoOp("stopRecording", listOf(PROMISE), 1),
)

/** Body injected into a promise-taking ReactMethod: resolve once, then return. */
internal fun promiseNoOpInstructions(promiseRegister: Int, resolvesFalse: Boolean): String {
    val load = if (resolvesFalse) {
        "sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"
    } else {
        "const/4 v0, 0x0"
    }
    return """
        $load
        invoke-virtual {p$promiseRegister, v0}, $PROMISE->resolve(Ljava/lang/Object;)V
        return-void
    """.trimIndent()
}

private fun MutableMethod.resolvePromise(promiseRegister: Int, resolvesFalse: Boolean = false) {
    val impl = implementation ?: throw PatchException("Cannot rewrite bodyless method: $this")
    // Free v0 for the resolved value; growing the frame keeps pN references valid.
    ensureRegisters(impl.registerCount + 1)
    clearBody()
    addInstructions(0, promiseNoOpInstructions(promiseRegister, resolvesFalse))
}

/** Fire-and-forget `FBAppEventsLoggerModule` methods (all return void). */
private val FACEBOOK_EVENT_NO_OPS = listOf(
    "logEvent" to listOf(STRING, "D", READABLE_MAP),
    "logProductItem" to listOf(
        STRING, STRING, STRING, STRING, STRING, STRING, STRING,
        "D", STRING, STRING, STRING, STRING, READABLE_MAP,
    ),
    "logPurchase" to listOf("D", STRING, READABLE_MAP),
    "logPushNotificationOpen" to listOf(READABLE_MAP),
    "setUserData" to listOf(READABLE_MAP),
    "setUserID" to listOf(STRING),
    "clearUserID" to emptyList(),
    "flush" to emptyList(),
    "setFlushBehavior" to listOf(STRING),
    "setPushNotificationsRegistrationId" to listOf(STRING),
)

/** Promise getters answered with null so JS never awaits a dead promise. */
private val FACEBOOK_PROMISE_GETTERS = listOf("getAdvertiserID", "getAnonymousID", "getAttributionID")

/**
 * Native telemetry shutdown for Stamina's JS-driven SDKs:
 *
 * - **Facebook** (`react-native-fbsdk-next`): app-event logging, user data and
 *   the two runtime collection switches become no-ops; the advertiser/anonymous
 *   ID getters resolve null. Initialisation is kept (see [FACEBOOK_COMPONENTS])
 *   while the manifest meta-data disables auto events and advertiser-ID
 *   collection at SDK level.
 * - **PostHog session replay**: every native replay method is no-oped, so no
 *   screen recording, snapshot upload or session start can happen even though the
 *   JS wrapper still asks for it. PostHog uploads are additionally blackholed by
 *   [staminaAppConfigPatch].
 */
@Suppress("unused")
val staminaDisableTrackersPatch = bytecodePatch(
    name = "Disable trackers",
    description = "Disables Facebook auto app events, manual event logging and advertiser-ID " +
        "collection, neutralises PostHog session replay and points PostHog at a closed host, " +
        "removes advertising-ID/AdServices/install-referrer permissions, and freezes Expo OTA " +
        "updates so a later EAS update cannot replace the patched bundle or config.",
    default = true,
) {
    compatibleWith(STAMINA_COMPATIBILITY)

    dependsOn(staminaTrackerManifestPatch, staminaAppConfigPatch)

    execute {
        val events = mutableClassDefBy(FB_EVENTS)
        FACEBOOK_EVENT_NO_OPS.forEach { (name, params) ->
            val method = events.methods.singleOrNull {
                it.name == name && it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == params
            } ?: throw PatchException("Disable trackers: $FB_EVENTS->$name$params not found")
            method.clearBody()
            method.addInstructions(0, "return-void")
        }
        FACEBOOK_PROMISE_GETTERS.forEach { name ->
            val method = events.methods.singleOrNull {
                it.name == name && it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf(PROMISE)
            } ?: throw PatchException("Disable trackers: $FB_EVENTS->$name($PROMISE)V not found")
            method.resolvePromise(1)
        }

        val settings = mutableClassDefBy(FB_SETTINGS)
        listOf("setAdvertiserIDCollectionEnabled", "setAutoLogAppEventsEnabled").forEach { name ->
            val method = settings.methods.singleOrNull {
                it.name == name && it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/Boolean;")
            } ?: throw PatchException(
                "Disable trackers: $FB_SETTINGS->$name(Ljava/lang/Boolean;)V not found",
            )
            method.clearBody()
            method.addInstructions(0, "return-void")
        }

        val replay = mutableClassDefBy(POSTHOG_REPLAY)
        STAMINA_POSTHOG_REPLAY_NO_OPS.forEach { spec ->
            val method = replay.methods.singleOrNull {
                it.name == spec.name && it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == spec.params
            } ?: throw PatchException(
                "Disable trackers: $POSTHOG_REPLAY->${spec.name}${spec.params} not found",
            )
            method.resolvePromise(spec.promiseRegister, spec.resolvesFalse)
        }

        patchLog(
            "[stamina] trackers disabled: facebook events=${FACEBOOK_EVENT_NO_OPS.size}, " +
                "facebook getters=${FACEBOOK_PROMISE_GETTERS.size}, " +
                "posthog replay=${STAMINA_POSTHOG_REPLAY_NO_OPS.size}",
        )
    }
}
