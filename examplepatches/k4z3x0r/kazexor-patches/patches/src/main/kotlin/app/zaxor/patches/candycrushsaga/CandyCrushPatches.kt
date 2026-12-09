// patches/src/main/kotlin/app/zaxor/patches/candycrushsaga/CandyCrushPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 12 Non-Root Policy-Clean Patches for Candy Crush Saga X0R
// GPL-3.0 credits (incl. §7(b)): hxreborn/morphe-patches (e898390), MorpheApp

package app.zaxor.patches.candycrushsaga

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.candycrushsaga.shared.CandyCrushConstants.CATEGORY_ADS
import app.zaxor.patches.candycrushsaga.shared.CandyCrushConstants.CATEGORY_SETTINGS
import app.zaxor.patches.candycrushsaga.shared.CandyCrushConstants.CATEGORY_SYSTEM
import app.zaxor.patches.candycrushsaga.shared.CandyCrushConstants.CATEGORY_UI
import app.zaxor.patches.candycrushsaga.shared.CandyCrushConstants.COMPATIBILITY_CANDY_CRUSH
import app.zaxor.patches.candycrushsaga.shared.CandyCrushConstants.CORE_CLASS
import app.zaxor.patches.candycrushsaga.shared.CandyCrushConstants.EXTENSION_FILE
import app.zaxor.patches.candycrushsaga.shared.CandyCrushConstants.SERVER_RESPONSES_CLASS
import app.zaxor.patches.candycrushsaga.shared.CandyCrushConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.candycrushsaga.shared.CandyCrushFeatureId
import app.zaxor.patches.shared.attachVerifiedSettingsHubManifest
import app.zaxor.patches.shared.isParamRegisterClobbered
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Attr
import org.w3c.dom.Element

private val CC_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
private const val CC_SDK_CLASS = "Lcom/king/abm/adprovider/AdProviderSDKAndroid;"
private const val CC_MODULE_CLASS = "Lcom/king/abm/adprovider/AdProviderModuleAndroid;"
private const val CC_ACTIVITY_CLASS = "Lcom/king/candycrushsaga/CandyCrushSagaActivity;"
private const val CC_NO_FILL_ERROR = 0x3

private fun ccLocalRegs(m: Method): Int {
    val impl = m.implementation ?: return 0
    val paramRegs = m.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
    return (impl.registerCount - paramRegs).coerceAtLeast(0)
}

private fun resolveCandyCrushActivityOnCreate(): MutableMethod {
    classDefByOrNull(CC_ACTIVITY_CLASS)?.let {
        val mut = mutableClassDefBy(CC_ACTIVITY_CLASS)
        val m = mut.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/os/Bundle;"
        }
        if (m != null) return m
    }
    var fallback: String? = null
    classDefForEach { cls ->
        if (fallback == null &&
            cls.type.contains("CandyCrush") &&
            cls.methods.any { it.name == "onCreate" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/os/Bundle;" }
        ) {
            fallback = cls.type
        }
    }
    val chosen = fallback ?: throw PatchException("Candy Crush X0R: Could not locate CandyCrushSagaActivity.onCreate().")
    return mutableClassDefBy(chosen).methods.first {
        it.name == "onCreate" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/os/Bundle;"
    }
}

/** Zero-scratch synthetic bootstrap safe for any local register count on CandyCrushSagaActivity.onCreate. */
private fun resolveCandyCrushBootstrap(): MutableMethod {
    val onCreate = resolveCandyCrushActivityOnCreate()
    val mut = mutableClassDefBy(onCreate.definingClass)
    mut.methods.firstOrNull { it.name == "zaxor_bootstrap" }?.let { return it }
    val boot = ImmutableMethod(
        mut.type,
        "zaxor_bootstrap",
        listOf(ImmutableMethodParameter("Landroid/app/Activity;", null, null)),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable().apply {
        addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $CORE_CLASS->onHostActivityCreate(Landroid/app/Activity;)V
                return-void
            """.trimIndent(),
        )
    }
    mut.methods.add(boot)
    onCreate.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, ${mut.type}->zaxor_bootstrap(Landroid/app/Activity;)V",
    )
    return mut.methods.first { it.name == "zaxor_bootstrap" }
}

private fun markCandyCrushFeatureApplied(featureId: String) {
    val boot = resolveCandyCrushBootstrap()
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    boot.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $CORE_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

// ---------------------------------------------------------------------------
// Zero-R8 Structural Fingerprints (Unobfuscated King SDK & Standard Java Anchors)
// ---------------------------------------------------------------------------
internal object CcAdSdkInitFingerprint : Fingerprint(
    definingClass = CC_SDK_CLASS,
    name = "init",
    returnType = "V",
    parameters = listOf("J", "[Ljava/lang/String;"),
)

internal object CcAdSdkCollectBidderTokenFingerprint : Fingerprint(
    definingClass = CC_SDK_CLASS,
    name = "collectBidderToken",
    returnType = "V",
    parameters = listOf("I"),
)

internal object CcAdModuleLoadFingerprint : Fingerprint(
    definingClass = CC_MODULE_CLASS,
    name = "load",
    returnType = "V",
    parameters = listOf("J", "[Ljava/lang/String;", "[Ljava/lang/String;"),
)

internal object CcReadDataFingerprint : Fingerprint(
    strings = listOf("readData interrupted"),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/net/URLConnection;",
            name = "getInputStream",
            returnType = "Ljava/io/InputStream;",
            parameters = emptyList(),
        ),
    ),
)

internal object CcAppsFlyerStartFingerprint : Fingerprint(
    definingClass = "Lcom/king/usdk/appsflyer/AppsFlyerModule;",
    name = "start",
    returnType = "V",
    parameters = emptyList(),
)

internal object CcAppsFlyerUserIdFingerprint : Fingerprint(
    definingClass = "Lcom/king/usdk/appsflyer/AppsFlyerModule;",
    name = "setCustomerUserId",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

internal object CcAdIdLoadTaskFingerprint : Fingerprint(
    definingClass = "Lcom/king/abm/internal/google/GoogleAdvertisingIdSource\$LoadTask;",
    name = "doInBackground",
    returnType = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;",
    parameters = listOf("[Ljava/lang/Void;"),
)

internal object CcEnableNotificationFingerprint : Fingerprint(
    definingClass = "Lcom/king/usdk/notificationtokenprovider/NotificationTokenProviderModule;",
    name = "enableNotification",
    returnType = "V",
    parameters = emptyList(),
)

internal object CcScheduleLocalNotificationFingerprint : Fingerprint(
    definingClass = "Lcom/king/usdk/localnotification/LocalNotificationModule;",
    name = "scheduleLocalNotification",
    returnType = "V",
    parameters = listOf(
        "I", "J", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;",
        "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "I",
    ),
)

// ---------------------------------------------------------------------------
// 1. Candy Crush X0R Settings Hub (Base Extension + RPC Response Filter Base)
// ---------------------------------------------------------------------------
@Suppress("unused")
val candyCrushSettingsMenuPatch = patch(
    name = "Candy Crush X0R Settings Hub",
    description = "Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles, OLED Night Dimmer & hook diagnostics) plus clean King RPC response interception.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CANDY_CRUSH)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        resolveCandyCrushBootstrap()

        classDefByOrNull(CC_ACTIVITY_CLASS)?.let {
            val mutAct = mutableClassDefBy(CC_ACTIVITY_CLASS)
            val onNewIntent = mutAct.methods.firstOrNull {
                it.name == "onNewIntent" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/content/Intent;"
            }
            if (onNewIntent != null) {
                onNewIntent.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p1 }, $CORE_CLASS->onActivityNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
                )
            }
        }

        // Wire King ClientApi RPC response filter (live-toggleable per feature in X0R Hub)
        CcReadDataFingerprint.matchOrNull()?.let { match ->
            val openStream = match.instructionMatches.firstOrNull() ?: return@let
            val readMethod = match.method
            if (AccessFlags.STATIC.isSet(readMethod.accessFlags)) return@let
            if ((readMethod.implementation?.registerCount ?: 99) > 15) return@let
            if (isParamRegisterClobbered(readMethod, 0)) return@let
            val ownerCls = classDefByOrNull(readMethod.definingClass) ?: return@let
            val reqField = ownerCls.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "[B" } ?: return@let
            val call = readMethod.getInstruction(openStream.index) as? FiveRegisterInstruction ?: return@let
            val connReg = call.registerC

            val mutOwner = mutableClassDefBy(reqField.definingClass)
            val getterName = "zaxor_readRequestBody"
            if (mutOwner.methods.none { it.name == getterName }) {
                val getter = ImmutableMethod(
                    mutOwner.type,
                    getterName,
                    emptyList(),
                    "[B",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    MutableMethodImplementation(2),
                ).toMutable().apply {
                    addInstructions(
                        0,
                        """
                            iget-object v0, p0, $reqField
                            return-object v0
                        """.trimIndent(),
                    )
                }
                mutOwner.methods.add(getter)
            }

            val srCls = mutableClassDefBy(SERVER_RESPONSES_CLASS)
            val stub = srCls.methods.firstOrNull { it.name == "requestBody" && it.returnType == "[B" }
            if (stub != null) {
                val body = MutableMethodImplementation(2)
                val repl = ImmutableMethod(
                    stub.definingClass,
                    stub.name,
                    stub.parameters,
                    stub.returnType,
                    stub.accessFlags,
                    stub.annotations,
                    stub.hiddenApiRestrictions,
                    body,
                ).toMutable().apply {
                    addInstructions(
                        0,
                        """
                            check-cast p0, ${reqField.definingClass}
                            invoke-virtual { p0 }, ${reqField.definingClass}->$getterName()[B
                            move-result-object v0
                            return-object v0
                        """.trimIndent(),
                    )
                }
                srCls.methods.remove(stub)
                srCls.methods.add(repl)
            }

            readMethod.replaceInstruction(
                openStream.index,
                "invoke-static { v$connReg, p0 }, $SERVER_RESPONSES_CLASS->open(Ljava/net/URLConnection;Ljava/lang/Object;)Ljava/io/InputStream;",
            )
        }

        document("AndroidManifest.xml").use { doc ->
            attachVerifiedSettingsHubManifest(doc, "zaxor-candycrush", SETTINGS_ACTIVITY_CLASS)
        }
    }
}

// ---------------------------------------------------------------------------
// 2. Hide Ads (King ABM AdProviderSDKAndroid + AdProviderModuleAndroid)
// ---------------------------------------------------------------------------
@Suppress("unused")
val candyCrushHideAdsPatch = patch(
    name = "Hide ads",
    description = "Stops ad networks from starting and cleanly declines interstitial and rewarded ad loads without hanging the game engine. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CANDY_CRUSH)
    category(CATEGORY_ADS)
    dependsOn(candyCrushSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCandyCrushFeatureApplied(CandyCrushFeatureId.HIDE_ADS)

        CcAdSdkInitFingerprint.methodOrNull?.let { m ->
            if (ccLocalRegs(m) >= 1 && (m.implementation?.registerCount ?: 99) <= 15) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isHideAdsActive()Z
                        move-result v0
                        if-eqz v0, :cc_allow_sdk_init
                        iput-wide p1, p0, $CC_SDK_CLASS->mAdProviderAddress:J
                        const-string v0, "ads disabled"
                        invoke-virtual { p0, v0 }, $CC_SDK_CLASS->onSDKInitFailed(Ljava/lang/String;)V
                        return-void
                    """.trimIndent(),
                    ExternalLabel("cc_allow_sdk_init", orig),
                )
            }
        }

        CcAdSdkCollectBidderTokenFingerprint.methodOrNull?.let { m ->
            if (ccLocalRegs(m) >= 4 && (m.implementation?.registerCount ?: 99) <= 15) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isHideAdsActive()Z
                        move-result v0
                        if-eqz v0, :cc_allow_bidder
                        iget-wide v0, p0, $CC_SDK_CLASS->mAdProviderAddress:J
                        const/4 v2, 0x0
                        const-string v3, "ads disabled"
                        invoke-static { v0, v1, p1, v2, v3 }, $CC_SDK_CLASS->collectBidderTokenJNI(JILjava/lang/String;Ljava/lang/String;)V
                        return-void
                    """.trimIndent(),
                    ExternalLabel("cc_allow_bidder", orig),
                )
            }
        }

        CcAdModuleLoadFingerprint.methodOrNull?.let { m ->
            if (ccLocalRegs(m) >= 2 && (m.implementation?.registerCount ?: 99) <= 15) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isHideAdsActive()Z
                        move-result v0
                        if-eqz v0, :cc_allow_ad_load
                        iput-wide p1, p0, $CC_MODULE_CLASS->mAdProviderAddress:J
                        const/16 v0, $CC_NO_FILL_ERROR
                        const-string v1, "ads disabled"
                        invoke-virtual { p0, v0, v1 }, $CC_MODULE_CLASS->onLoadFailed(ILjava/lang/String;)V
                        return-void
                    """.trimIndent(),
                    ExternalLabel("cc_allow_ad_load", orig),
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. Disable Tracking & Telemetry (AppsFlyer, Braze, Firebase, AdID, Referrer)
// ---------------------------------------------------------------------------
@Suppress("unused")
val candyCrushDisableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops AppsFlyer, Braze, Firebase Analytics, and Google measurement from collecting data and removes advertising ID / install referrer permissions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CANDY_CRUSH)
    category(CATEGORY_ADS)
    dependsOn(candyCrushSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCandyCrushFeatureApplied(CandyCrushFeatureId.DISABLE_TRACKING)

        fun guardVoidEarly(m: MutableMethod, label: String) {
            if (ccLocalRegs(m) < 1) return
            val orig = m.getInstruction(0)
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $CORE_CLASS->isDisableTrackingActive()Z
                    move-result v0
                    if-eqz v0, :$label
                    return-void
                """.trimIndent(),
                ExternalLabel(label, orig),
            )
        }

        // Safe entry-only (index 0) AppsFlyer guards — avoids mid-<init> v0 clobber & super.<init>() hazards
        CcAppsFlyerStartFingerprint.methodOrNull?.let { guardVoidEarly(it, "cc_allow_af_start") }
        CcAppsFlyerUserIdFingerprint.methodOrNull?.let { guardVoidEarly(it, "cc_allow_af_uid") }
        if (classDefByOrNull("Lcom/appsflyer/AppsFlyerLib;") != null) {
            val mutAf = mutableClassDefBy("Lcom/appsflyer/AppsFlyerLib;")
            for (m in mutAf.methods) {
                if (m.name in setOf("start", "logEvent") && m.returnType == "V" && !AccessFlags.ABSTRACT.isSet(m.accessFlags)) {
                    guardVoidEarly(m, "cc_allow_aflib_${m.name}")
                }
            }
        }

        CcAdIdLoadTaskFingerprint.methodOrNull?.let { m ->
            if (ccLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isDisableTrackingActive()Z
                        move-result v0
                        if-eqz v0, :cc_allow_adid
                        const/4 v0, 0x0
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("cc_allow_adid", orig),
                )
            }
        }

        val voidTargets = listOf(
            "Lcom/king/firebaseanalytics/FirebaseAnalyticsManager;" to setOf("logEvent", "setUserProperty"),
            "Lcom/king/usdk/adinfo/AdvertisingId\$AdvertisingIdInitializer;" to setOf("run"),
            "Lcom/king/usdk/adinfo/ReferrerProvider;" to setOf("startFetch"),
            "Lcom/king/usdk/braze/BrazeAndroidModule;" to setOf(
                "configure", "requestImmediateDataFlush", "setCustomUserAttribute",
                "setMultipleCustomUserAttributes", "setCustomUserAttributeToNow",
                "setCustomUserAttributeToSecondsFromEpoch", "unsetCustomUserAttribute", "setExternalUserId",
            ),
        )
        for ((clsName, methodNames) in voidTargets) {
            if (classDefByOrNull(clsName) == null) continue
            val mutCls = mutableClassDefBy(clsName)
            for (m in mutCls.methods) {
                if (m.name in methodNames && m.returnType == "V") {
                    guardVoidEarly(m, "cc_trk_${m.name}")
                }
            }
        }

        classDefByOrNull("Lcom/king/usdk/braze/BrazeAndroidModule;")?.let {
            val mutCls = mutableClassDefBy("Lcom/king/usdk/braze/BrazeAndroidModule;")
            val m = mutCls.methods.firstOrNull { it.name == "getBrazeIdFromFeatureFlag" && it.returnType == "Ljava/lang/String;" }
            if (m != null && ccLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isDisableTrackingActive()Z
                        move-result v0
                        if-eqz v0, :cc_allow_braze_id
                        const-string v0, ""
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("cc_allow_braze_id", orig),
                )
            }
        }

        val trackingComponents = setOf(
            "com.king.core.ReferrerReceiver",
            "com.king.usdk.kdid.AnalyticsReceiver",
            "com.king.usdk.braze.BrazeDelayedInitializationProvider",
            "com.king.usdk.braze.pushnotification.BrazeFcmListenerService",
            "com.king.usdk.braze.pushnotification.BrazeNotificationBroadcastReceiver",
            "com.braze.push.BrazePushReceiver",
            "com.braze.BrazeFlushPushDeliveryReceiver",
            "com.google.android.gms.measurement.AppMeasurementReceiver",
            "com.google.android.gms.measurement.AppMeasurementService",
            "com.google.android.gms.measurement.AppMeasurementJobService",
        )
        val trackingPerms = setOf(
            "com.google.android.gms.permission.AD_ID",
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
        )
        val removeMeta = setOf(
            "com.google.firebase.components:com.google.firebase.analytics.connector.internal.AnalyticsConnectorRegistrar",
            "com.appsflyer.security.uuid",
            "com.appsflyer.security.build.ts",
        )
        document("AndroidManifest.xml").use { doc ->
            val perms = doc.getElementsByTagName("uses-permission")
            val dropPerms = mutableListOf<Element>()
            for (i in 0 until perms.length) {
                val el = perms.item(i) as Element
                if (el.getAttribute("android:name") in trackingPerms) dropPerms += el
            }
            dropPerms.forEach { it.parentNode?.removeChild(it) }

            for (tag in listOf("receiver", "service", "provider")) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as Element
                    if (el.getAttribute("android:name") in trackingComponents) {
                        el.setAttribute("android:enabled", "false")
                    }
                }
            }

            val metas = doc.getElementsByTagName("meta-data")
            val dropMetas = mutableListOf<Element>()
            for (i in 0 until metas.length) {
                val el = metas.item(i) as Element
                if (el.getAttribute("android:name") in removeMeta) dropMetas += el
            }
            dropMetas.forEach { it.parentNode?.removeChild(it) }

            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) {
                val appEl = apps.item(0) as Element
                val overrides = mapOf(
                    "firebase_analytics_collection_enabled" to "false",
                    "firebase_analytics_collection_deactivated" to "true",
                    "google_analytics_adid_collection_enabled" to "false",
                    "google_analytics_ssaid_collection_enabled" to "false",
                    "google_analytics_default_allow_ad_user_data" to "false",
                    "google_analytics_default_allow_ad_personalization_signals" to "false",
                    "APPSFLYER_ALLOW_CUSTOM_INSTALL_ID" to "false",
                    "com.appsflyer.security.enable" to "false",
                )
                for ((k, v) in overrides) {
                    var found = false
                    val existing = appEl.getElementsByTagName("meta-data")
                    for (j in 0 until existing.length) {
                        val el = existing.item(j) as Element
                        if (el.getAttribute("android:name") == k) {
                            el.setAttribute("android:value", v)
                            found = true
                        }
                    }
                    if (!found) {
                        appEl.appendChild(doc.createElement("meta-data").apply {
                            setAttribute("android:name", k)
                            setAttribute("android:value", v)
                        })
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 4–7. Clean Gameplay UI Server Response Filters (Ad Offers, Popups, Events, Ratings)
// ---------------------------------------------------------------------------
@Suppress("unused")
val candyCrushRemoveAdOffersPatch = patch(
    name = "Remove ad offers",
    description = "Removes offers to watch an ad for extra moves, lives, or boosters via clean King RPC config filtering. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CANDY_CRUSH)
    category(CATEGORY_ADS)
    dependsOn(candyCrushSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute { markCandyCrushFeatureApplied(CandyCrushFeatureId.REMOVE_AD_OFFERS) }
}

@Suppress("unused")
val candyCrushRemoveOfferPopupsPatch = patch(
    name = "Remove offer pop-ups",
    description = "Removes pop-ups selling bundles, passes, piggy banks, and limited-time offers. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CANDY_CRUSH)
    category(CATEGORY_UI)
    dependsOn(candyCrushSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute { markCandyCrushFeatureApplied(CandyCrushFeatureId.REMOVE_OFFER_POPUPS) }
}

@Suppress("unused")
val candyCrushDisableEventsPatch = patch(
    name = "Disable events",
    description = "Opt-in toggle turning off limited-time events such as races, quests, and leagues. Toggleable live in the X0R Hub.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CANDY_CRUSH)
    category(CATEGORY_UI)
    dependsOn(candyCrushSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute { markCandyCrushFeatureApplied(CandyCrushFeatureId.DISABLE_EVENTS) }
}

@Suppress("unused")
val candyCrushRemoveRatingPromptsPatch = patch(
    name = "Remove rating prompts",
    description = "Removes prompts asking to rate Candy Crush Saga after completing a level. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CANDY_CRUSH)
    category(CATEGORY_UI)
    dependsOn(candyCrushSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute { markCandyCrushFeatureApplied(CandyCrushFeatureId.REMOVE_RATING_PROMPTS) }
}

// ---------------------------------------------------------------------------
// 8. Disable Notifications
// ---------------------------------------------------------------------------
@Suppress("unused")
val candyCrushDisableNotificationsPatch = patch(
    name = "Disable notifications",
    description = "Stops game reminders and removes the POST_NOTIFICATIONS permission prompt. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CANDY_CRUSH)
    category(CATEGORY_UI)
    dependsOn(candyCrushSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCandyCrushFeatureApplied(CandyCrushFeatureId.DISABLE_NOTIFICATIONS)

        for (fp in listOf(CcEnableNotificationFingerprint, CcScheduleLocalNotificationFingerprint)) {
            fp.methodOrNull?.let { m ->
                if (ccLocalRegs(m) >= 1) {
                    val orig = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isDisableNotificationsActive()Z
                            move-result v0
                            if-eqz v0, :cc_allow_notif
                            return-void
                        """.trimIndent(),
                        ExternalLabel("cc_allow_notif", orig),
                    )
                }
            }
        }

        document("AndroidManifest.xml").use { doc ->
            val perms = doc.getElementsByTagName("uses-permission")
            val drop = mutableListOf<Element>()
            for (i in 0 until perms.length) {
                val el = perms.item(i) as Element
                if (el.getAttribute("android:name") == "android.permission.POST_NOTIFICATIONS") drop += el
            }
            drop.forEach { it.parentNode?.removeChild(it) }
        }
    }
}

// ---------------------------------------------------------------------------
// 9. Parked App for Android Auto
// ---------------------------------------------------------------------------
@Suppress("unused")
val candyCrushParkedAndroidAutoPatch = patch(
    name = "Parked app for Android Auto",
    description = "Lists Candy Crush Saga on Android Auto while parked (Android 15+ with Unknown Sources enabled in Android Auto developer settings).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CANDY_CRUSH)
    category(CATEGORY_SYSTEM)
    dependsOn(candyCrushSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCandyCrushFeatureApplied(CandyCrushFeatureId.PARKED_ANDROID_AUTO)
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:appCategory", "game")
            val filters = doc.getElementsByTagName("intent-filter")
            for (i in 0 until filters.length) {
                val flt = filters.item(i) as Element
                var hasMain = false
                var hasLauncher = false
                var hasCar = false
                val actions = flt.getElementsByTagName("action")
                for (a in 0 until actions.length) {
                    if ((actions.item(a) as Element).getAttribute("android:name") == "android.intent.action.MAIN") hasMain = true
                }
                val cats = flt.getElementsByTagName("category")
                for (c in 0 until cats.length) {
                    val cn = (cats.item(c) as Element).getAttribute("android:name")
                    if (cn == "android.intent.category.LAUNCHER") hasLauncher = true
                    if (cn == "android.intent.category.CAR_LAUNCHER") hasCar = true
                }
                if (hasMain && hasLauncher && !hasCar) {
                    flt.appendChild(doc.createElement("category").apply {
                        setAttribute("android:name", "android.intent.category.CAR_LAUNCHER")
                    })
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 10. OLED Night Dimmer
// ---------------------------------------------------------------------------
@Suppress("unused")
val candyCrushNightDimmerPatch = patch(
    name = "OLED Night Dimmer",
    description = "Adds an adjustable warm amber eye-protection screen dimmer (0–65%) inside the Candy Crush X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CANDY_CRUSH)
    category(CATEGORY_UI)
    dependsOn(candyCrushSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute { markCandyCrushFeatureApplied(CandyCrushFeatureId.OLED_NIGHT_DIMMER) }
}

// ---------------------------------------------------------------------------
// 11. Custom App Name
// ---------------------------------------------------------------------------
@Suppress("unused")
val candyCrushCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the launcher display name of Candy Crush Saga.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CANDY_CRUSH)
    category(CATEGORY_SYSTEM)
    dependsOn(candyCrushSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "Candy Crush X0R",
        title = "Custom app name",
        description = "Launcher display name (default: Candy Crush X0R).",
    )

    execute {
        markCandyCrushFeatureApplied(CandyCrushFeatureId.CUSTOM_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "Candy Crush X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// ---------------------------------------------------------------------------
// 12. Change Package Name (Side-by-Side Clone)
// ---------------------------------------------------------------------------
@Suppress("unused")
val candyCrushChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Installs Candy Crush X0R alongside official Candy Crush Saga by rewriting package name, provider authorities, and custom permissions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CANDY_CRUSH)
    category(CATEGORY_SYSTEM)
    dependsOn(candyCrushSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "com.king.candycrushsaga.x0r",
        title = "Clone package name",
        description = "Unique Android package name for side-by-side install (default: com.king.candycrushsaga.x0r).",
    )

    execute {
        markCandyCrushFeatureApplied(CandyCrushFeatureId.CHANGE_PACKAGE_NAME)
        val target = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() } ?: "com.king.candycrushsaga.x0r"
        if (!CC_PKG_REGEX.matches(target)) {
            throw PatchException("Invalid clonePackageName: '$target'")
        }
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val origPkg = manifest.getAttribute("package")
            if (origPkg.isNullOrEmpty() || origPkg == target) return@use
            manifest.setAttribute("package", target)

            for (tag in listOf("application", "activity", "activity-alias", "service", "receiver", "provider")) {
                val list = doc.getElementsByTagName(tag)
                for (i in 0 until list.length) {
                    val el = list.item(i) as Element
                    val n = el.getAttribute("android:name")
                    if (n.startsWith(".")) el.setAttribute("android:name", origPkg + n)
                    val ta = el.getAttribute("android:targetActivity")
                    if (ta.startsWith(".")) el.setAttribute("android:targetActivity", origPkg + ta)
                }
            }

            val suffix = target.substringAfterLast('.')
            fun rewriteAttrs(el: Element) {
                val attrs = el.attributes
                for (i in 0 until attrs.length) {
                    val attr = attrs.item(i) as Attr
                    val name = attr.name
                    val value = attr.value
                    if (name == "android:authorities") {
                        attr.value = value.split(";").joinToString(";") { part ->
                            when {
                                part.contains(origPkg) -> part.replace(origPkg, target)
                                !part.endsWith(".$suffix") -> "$part.$suffix"
                                else -> part
                            }
                        }
                    } else if ((name == "android:name" || name == "android:permission" || name == "android:readPermission" || name == "android:writePermission") &&
                        (value.startsWith("$origPkg.permission.") || value.startsWith("$origPkg.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"))
                    ) {
                        attr.value = value.replaceFirst(origPkg, target)
                    }
                }
                val children = el.childNodes
                for (i in 0 until children.length) {
                    val c = children.item(i)
                    if (c is Element) rewriteAttrs(c)
                }
            }
            rewriteAttrs(manifest)
        }
    }
}
