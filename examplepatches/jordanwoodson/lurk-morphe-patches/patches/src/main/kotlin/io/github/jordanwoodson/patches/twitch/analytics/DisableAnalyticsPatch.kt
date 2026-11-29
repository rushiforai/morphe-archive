package io.github.jordanwoodson.patches.twitch.analytics

import io.github.jordanwoodson.patches.shared.Locators
import app.morphe.patcher.Fingerprint
import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.jordanwoodson.patches.shared.argumentRegister
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.shared.addInstructionsIfEnabled
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.hex
import io.github.jordanwoodson.patches.twitch.shared.twitchHermes
import io.github.jordanwoodson.patches.twitch.shared.twitchHermesPatch
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.localCount
import io.github.jordanwoodson.patches.shared.parameterRegister
import io.github.jordanwoodson.patches.twitch.portals.PORTALS
import io.github.jordanwoodson.patches.twitch.portals.portalClients

private const val KEY = "disable_analytics"
private const val PRIVACY = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchPrivacy;"
private const val PORTAL_TRACKER =
    "$PORTALS->trackerResponse(Landroid/webkit/WebResourceRequest;)Landroid/webkit/WebResourceResponse;"

@Suppress("unused")
val disableAnalyticsPatch = bytecodePatch(
    name = "Disable analytics",
    description = "Stops Twitch's native and React Native Spade event uploads, denies local analytics SDK " +
        "consent, enables Branch's limited tracking mode, blocks Crashlytics uploads, Nielsen audience pings and Sprig surveys, " +
        "and prevents Sentry initialization. Twitch's in-app web pages (Create Clip, Report, Sign up) get an empty " +
        "local answer for their requests to Sentry, Sprig, comScore and Nielsen; their Spade events go through " +
        "Twitch's GraphQL API like the page's other requests and still go out. Keep watch time (on by default) " +
        "still sends the minute-watched event that earns channel points and watch streaks and progresses Drops; " +
        "with it off, those stop unless Auto-claim channel points or Auto-claim Drops is on. Restart Twitch after " +
        "changing this setting. Playback requests still run.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchHermesPatch)

    execute {
        val event = SpadeEventFingerprint.twitchMatch("Spade event dispatcher").method
        val callbackType = event.parameterTypes[2].toString()
        val success = classDefBy(callbackType).methods.singleOrNull {
            AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == "V" &&
                it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/Object;")
        } ?: throw PatchException("Twitch: Spade callback has no unique success completion")
        Locators.record("twitch.disable_analytics.spade_success", success)
        // Coroutine callers await this callback. Complete success exactly once, including when no
        // network request is made; queued events pass null and need no completion. Minute-watched still goes
        // while Auto-claim channel points or Auto-claim Drops is on: channel points, bonus chests and Drops depend on it
        // (issue 69).
        // (name, properties, callback, flush)
        val eventName = event.argumentRegister(0, "Ljava/lang/String;")
        val eventCallback = event.argumentRegister(2)
        event.addInstructionsIfEnabled(KEY, """
            move-object/from16 v1, v$eventName
            invoke-static { v1 }, $PRIVACY->keepSpadeEvent(Ljava/lang/String;)Z
            move-result v0
            if-nez v0, :lurk_off
            move-object/from16 v1, v$eventCallback
            if-eqz v1, :done
            const/4 v0, 0x0
            invoke-virtual { v1, v0 }, $callbackType->${success.name}(Ljava/lang/Object;)V
            :done
            return-void
        """, locals = 2)
        // Queued events upload in batches; minute-watched flushes the queue at once. Only kept events stay in it.
        SpadeBatchFingerprint.twitchMatch("Spade batch transport").method.apply {
            val batch = argumentRegister(0, "Ljava/util/ArrayList;")
            addInstructionsIfEnabled(KEY, """
                invoke-static/range { v$batch .. v$batch }, $PRIVACY->keepSpadeBatch(Ljava/util/ArrayList;)Z
                move-result v0
                if-nez v0, :lurk_off
                return-void
            """)
        }
        BranchEventFingerprint.twitchMatch("Branch analytics event").method.addInstructionsIfEnabled(KEY, "return-void")

        // Use Branch's own tracking-disabled state. Its queue completes denied operations with
        // error -117; allowed attribution-free link requests retain their existing completion.
        val branch = BranchInitializationFingerprint.twitchMatch("Branch tracking state initialization").method
        val branchInstructions = branch.implementation!!.instructions.toList()
        val trackingKey = branchInstructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "bnc_tracking_state"
        }
        val stateResult = (trackingKey + 1 until branchInstructions.size).firstOrNull {
            branchInstructions[it].opcode == Opcode.MOVE_RESULT
        } ?: throw PatchException("Twitch: Branch tracking-state preference read changed")
        if (branchInstructions.getOrNull(stateResult + 1)?.opcode != Opcode.IPUT_BOOLEAN) {
            throw PatchException("Twitch: Branch tracking-state field initialization changed")
        }
        val register = (branchInstructions[stateResult] as OneRegisterInstruction).registerA
        branch.addInstructions(stateResult + 1, """
            invoke-static/range { v$register .. v$register }, $PRIVACY->disableBranchTracking(Z)Z
            move-result v$register
        """)
        BranchTrackingSetterFingerprint.twitchMatch("Branch tracking state setter").method.apply {
            // (context, disabled)
            val disabled = argumentRegister(1, "Z")
            addInstructions(0, """
                invoke-static/range { v$disabled .. v$disabled }, $PRIVACY->disableBranchTracking(Z)Z
                move-result v$disabled
            """)
        }

        val consent = UserDataConsentFingerprint.twitchMatch("local user data consent").classDef
        val comscore = consent.methods.singleOrNull {
            it.parameterTypes.isEmpty() && it.returnType == "Z"
        } ?: throw PatchException("Twitch: no unique ComScore permission")
        comscore.addInstructionsIfEnabled(KEY, "const/4 v0, 0x0\nreturn v0")
        val vendor = VendorConsentFingerprint.twitchMatch("SDK vendor consent lookup").method
        if (vendor.parameterTypes[0].toString() != consent.type) {
            throw PatchException("Twitch: vendor consent lookup uses an unexpected data model")
        }
        val denied = vendor.implementation!!.instructions.mapNotNull {
            if (it.opcode == Opcode.SGET_OBJECT) (it as ReferenceInstruction).reference as? FieldReference else null
        }.singleOrNull { it.name == "Denied" && it.type == vendor.returnType }
            ?: throw PatchException("Twitch: vendor lookup has no unique denied fallback")
        // This changes SDK decisions locally. The stored/server vendor preferences remain intact.
        vendor.addInstructionsIfEnabled(KEY, "sget-object v0, $denied\nreturn-object v0")

        val sentry = SentryInitializationFingerprint.twitchMatch("Sentry initialization").method
        sentry.addInstructionsIfEnabled(KEY, "return-void")
        sentry.addInstructions(0, "invoke-static/range { p0 .. p0 }, $PRIVACY->initSettingsOnce(Landroid/content/Context;)V")
        // Providers run before Application.onCreate. Initialize settings from the provider context
        // explicitly, so both saved off values and patch defaults apply at this early boundary.
        listOf("Lio/sentry/android/core/SentryInitProvider;",
            "Lio/sentry/android/core/SentryPerformanceProvider;", "Lio/sentry/ndk/SentryNdkPreloadProvider;").forEach { type ->
            val provider = Fingerprint(definingClass = type, name = "onCreate", returnType = "Z", parameters = emptyList())
                .twitchMatch("Sentry startup provider $type").method
            provider.addInstructionsIfEnabled(KEY, "const/4 v0, 0x1\nreturn v0")
            provider.addInstructions(0, """
                invoke-virtual/range { p0 .. p0 }, Landroid/content/ContentProvider;->getContext()Landroid/content/Context;
                move-result-object v0
                invoke-static { v0 }, $PRIVACY->initSettingsOnce(Landroid/content/Context;)V
            """)
        }

        // Firebase initializes before Application.onCreate, and Twitch then explicitly enables
        // Crashlytics. Keep Firebase/Messaging alive while overriding the crash upload permission.
        val firebaseProviderType = classDefBy("Ltv/twitch/android/app/consumer/TwitchFirebaseProvider;").superclass
            ?: throw PatchException("Twitch: Firebase provider has no superclass")
        val firebaseProvider = Fingerprint(definingClass = firebaseProviderType,
            name = "onCreate", returnType = "Z", parameters = emptyList()).twitchMatch("Firebase initialization provider").method
        firebaseProvider.addInstructions(0, """
            invoke-virtual/range { p0 .. p0 }, Landroid/content/ContentProvider;->getContext()Landroid/content/Context;
            move-result-object v0
            invoke-static { v0 }, $PRIVACY->initSettingsOnce(Landroid/content/Context;)V
        """)
        val arbiter = CrashlyticsArbiterFingerprint.twitchMatch("Crashlytics automatic collection arbiter").classDef
        val permission = arbiter.methods.singleOrNull { it.parameterTypes.isEmpty() && it.returnType == "Z" }
            ?: throw PatchException("Twitch: Crashlytics collection permission changed")
        Locators.record("twitch.disable_analytics.crashlytics_permission", permission)
        permission.addInstructionsIfEnabled(KEY, "const/4 v0, 0x0\nreturn v0")
        val crashlytics = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"
        Fingerprint(definingClass = crashlytics, name = "setCrashlyticsCollectionEnabled", returnType = "V", parameters = listOf("Z"))
            .twitchMatch("Crashlytics primitive collection setter").method.apply {
                val enabled = argumentRegister(0, "Z")
                addInstructions(0, """
                    invoke-static/range { v$enabled .. v$enabled }, $PRIVACY->allowAnalyticsCollection(Z)Z
                    move-result v$enabled
                """)
            }
        Fingerprint(definingClass = crashlytics, name = "setCrashlyticsCollectionEnabled", returnType = "V", parameters = listOf("Ljava/lang/Boolean;"))
            .twitchMatch("Crashlytics nullable collection setter").method.apply {
                val enabled = argumentRegister(0, "Ljava/lang/Boolean;")
                addInstructions(0, """
                    invoke-static/range { v$enabled .. v$enabled }, $PRIVACY->allowAnalyticsCollectionBoxed(Ljava/lang/Boolean;)Ljava/lang/Boolean;
                    move-result-object v$enabled
                """)
            }
        val stringPair = listOf("Ljava/lang/String;", "Ljava/lang/String;")
        val setCustomKey = mutableClassDefBy(crashlytics).methods.single {
            it.name == "setCustomKey" && it.parameterTypes.map { type -> type.toString() } == stringPair
        }
        val storeKey = setCustomKey.implementation!!.instructions.mapNotNull {
            (it as? ReferenceInstruction)?.reference as? MethodReference
        }.singleOrNull { it.returnType == "V" && it.parameterTypes.map { type -> type.toString() } == stringPair }
            ?: throw PatchException("Twitch: Crashlytics custom key storage changed")
        Locators.record("twitch.disable_analytics.crashlytics_key_storage", storeKey)
        // These are fire-and-forget APIs; no Task or callback is left unresolved. The arbiter also
        // prevents stored reports being sent during startup before these public setters run.
        // An overload R8 left without a local register can't ask the switch. That is fine only while it
        // can't report anything by itself: it calls nothing (setCustomKeys only throws), or nothing but
        // java.lang conversions and the key storage guarded below (every setCustomKey overload). Any other
        // overload without a local fails the patch, and so does a reporting method without a hooked overload.
        val reporting = setOf("sendUnsentReports", "log", "recordException", "setUserId")
        val hooked = mutableSetOf<String>()
        mutableClassDefBy(crashlytics).methods.filter { it.returnType == "V" &&
            it.name in reporting + setOf("setCustomKey", "setCustomKeys") && it.implementation != null }.forEach { method ->
            if (method.localCount() >= 1) {
                method.addInstructionsIfEnabled(KEY, "return-void")
                hooked += method.name
                return@forEach
            }
            val unguarded = method.implementation!!.instructions.mapNotNull {
                (it as? ReferenceInstruction)?.reference as? MethodReference
            }.filterNot { it.definingClass.startsWith("Ljava/lang/") || it.toString() == storeKey.toString() }
            if (unguarded.isNotEmpty()) {
                throw PatchException(
                    "Twitch: Crashlytics ${method.name}(${method.parameterTypes.joinToString("")}) has no local " +
                        "register for the switch and calls ${unguarded.joinToString()}",
                )
            }
        }
        (reporting - hooked).takeIf { it.isNotEmpty() }?.let {
            throw PatchException("Twitch: Crashlytics ${it.joinToString()} left without a hook")
        }
        mutableClassDefBy(storeKey.definingClass).methods.single {
            it.name == storeKey.name && it.returnType == "V" && it.parameterTypes.map { type -> type.toString() } == stringPair
        }.addInstructionsIfEnabled(KEY, "return-void")

        // Synchronous reporter methods return undefined; the reporter object and its page/session
        // APIs stay available. Identify anonymous/shared names by unique actual instruction anchors.
        // Each anchor stops before the environment slot its last instruction reads: the slot numbers move whenever
        // the module gains a variable (10 to 11 and 33 to 36 between two releases), the rest doesn't.
        val enqueue = twitchHermes.matchingFunction(hex("34 05 00 89 08 01 34 06 01 3b 09 06"))
        if (enqueue.name != "enqueue") throw PatchException("Twitch: unexpected Spade enqueue function")
        twitchHermes.returnUndefined(enqueue, KEY)
        val flush = twitchHermes.matchingFunction(hex("34 03 00 93 00 93 0c 93 05 3b 01 03"))
        if (flush.name != "flush") throw PatchException("Twitch: unexpected Spade flush function")
        twitchHermes.returnUndefined(flush, KEY)

        // Nielsen audience measurement and Sprig surveys report outside Spade and the consent model.
        NielsenPingFingerprint.twitchMatch("Nielsen ping").method.addInstructionsIfEnabled(KEY, "return-void")
        SprigConfigureFingerprint.twitchMatch("Sprig configuration").method.addInstructionsIfEnabled(KEY, "return-void")

        // Twitch's in-app web pages (Create Clip, Report, Sign up) run its web client, which reports errors to Sentry,
        // loads Sprig and, in the mod view's player, comScore and Nielsen pixels. Both portal WebViewClients answer
        // those requests with an empty 204. The pages' Spade events are a GraphQL mutation to gql.twitch.tv, which
        // shouldInterceptRequest can't tell apart (it has no request body).
        portalClients().forEach { client ->
            val intercept = client.intercept
            intercept.addInstructionsIfEnabled(KEY, """
                ${invokeStatic(PORTAL_TRACKER, intercept.parameterRegister(2))}
                move-result-object v0
                if-eqz v0, :lurk_off
                return-object v0
            """)
        }

        twitchSettings.add(SwitchSetting(KEY, "Disable analytics",
            "Stops Spade, Nielsen and Sprig, limits Branch tracking, denies SDK consent, disables Crashlytics uploads and Sentry, and keeps the in-app web pages' Sentry, Sprig, comScore and Nielsen requests on the device.",
            Section.PRIVACY, restart = true))
        twitchSettings.add(SwitchSetting("disable_analytics_watch_time", "Keep watch time",
            "Still sends the minute-watched event, so channel points, watch streaks and Drops count your watch time. Every other analytics event stays blocked. Off: none of them count, unless an Auto-claim switch is on.",
            Section.PRIVACY, default = true, parent = KEY))
    }
}
