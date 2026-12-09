// patches/src/main/kotlin/app/zaxor/patches/brave/privacy/BravePrivacyAndTelemetryPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Brave Privacy & Telemetry patches (8 verified patches)
// Portions derived from kveld9/kveld-morphe-patches, heval99/Heval-Morphe-Patches & beepboopmachine/brave-patches (GPL-3.0).

package app.zaxor.patches.brave.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.brave.settings.braveSettingsMenuPatch
import app.zaxor.patches.brave.shared.BraveConstants.CATEGORY_PRIVACY
import app.zaxor.patches.brave.shared.BraveConstants.COMPATIBILITY_BRAVE_ALL
import app.zaxor.patches.brave.shared.BraveConstants.EXTENSION_PREFIX
import app.zaxor.patches.brave.shared.BraveConstants.HOOKS_CLASS
import app.zaxor.patches.brave.shared.BraveFeatureId
import app.zaxor.patches.brave.shared.braveLocalRegisterCount
import app.zaxor.patches.brave.shared.braveMethodRef
import app.zaxor.patches.brave.shared.hookBraveEarlyReturnBool
import app.zaxor.patches.brave.shared.hookBraveEarlyReturnNull
import app.zaxor.patches.brave.shared.hookBraveEarlyReturnVoid
import app.zaxor.patches.brave.shared.markBraveFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.w3c.dom.Element

private const val LOCAL_STATE_PREFS_CLASS = "Lorg/chromium/chrome/browser/prefs/LocalStatePrefs;"
private const val PREF_SERVICE_CLASS = "Lorg/chromium/components/prefs/PrefService;"

// Strip-only permission sets (NEVER added; strictly removed from AndroidManifest.xml on user opt-in)
private val STRIP_INVASIVE_PKG_VISIBILITY = setOf("android.permission.QUERY_ALL_PACKAGES")
private val STRIP_ADVERTISING_ATTRIBUTION = setOf("android.permission.ACCESS_ADSERVICES_ATTRIBUTION")
private val STRIP_PROMOTED_NOTIFICATIONS = setOf("android.permission.POST_PROMOTED_NOTIFICATIONS")
private val STRIP_XR_HARDWARE = setOf(
    "android.permission.HAND_TRACKING",
    "android.permission.SCENE_UNDERSTANDING_FINE",
)
private val STRIP_PARTNER_EXTRAS = setOf("com.chrome.permission.DEVICE_EXTRAS")
private val STRIP_AICORE_BINDING = setOf("com.google.android.apps.aicore.service.BIND_SERVICE")
private val STRIP_LOCATION = setOf(
    "android.permission.ACCESS_COARSE_LOCATION",
    "android.permission.ACCESS_FINE_LOCATION",
)
private val STRIP_INSTALL_REFERRER = setOf("com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE")

private fun removeManifestPermissions(manifest: org.w3c.dom.Document, targets: Set<String>): Int {
    var removed = 0
    for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
        val nodes = manifest.getElementsByTagName(tag)
        val drop = mutableListOf<Element>()
        for (i in 0 until nodes.length) {
            val el = nodes.item(i) as? Element ?: continue
            val name = el.getAttribute("android:name").ifEmpty { el.getAttribute("name") }
            if (name in targets) drop += el
        }
        for (el in drop) {
            el.parentNode?.removeChild(el)
            removed++
        }
    }
    return removed
}

// 1. Block Telemetry & Crash Uploads (P3A + Stats Reporting + Crashpad + Play Referrer)
@Suppress("unused")
val braveBlockTelemetryPatch = patch(
    name = "Block telemetry & crash uploads",
    description = "Live-toggleable disabling of Brave P3A and usage-stats reporting via LocalStatePrefs, plus stripping Play install referrer and disabling Chrome minidump crash upload services (GPL-3.0 credit: kveld9/kveld-morphe-patches, heval99/Heval-Morphe-Patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_PRIVACY)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.BLOCK_TELEMETRY)

        // (a) Manifest: strip install referrer permission + disable minidump crash upload services
        document("AndroidManifest.xml").use { manifest ->
            removeManifestPermissions(manifest, STRIP_INSTALL_REFERRER)
            val app = manifest.getElementsByTagName("application").item(0) as? Element
            if (app != null) {
                val disableSet = setOf(
                    "org.chromium.chrome.browser.crash.ChromeMinidumpUploadJobService",
                    "org.chromium.chrome.browser.crash.MinidumpUploadService",
                )
                val services = app.getElementsByTagName("service")
                for (i in 0 until services.length) {
                    val svc = services.item(i) as? Element ?: continue
                    val nm = svc.getAttribute("android:name")
                    if (nm in disableSet) {
                        svc.setAttribute("android:enabled", "false")
                    }
                }
            }
        }

        // (b) Bytecode: hook LocalStatePrefs.setNativePrefsLoaded() to disable P3A & stats reporting when active
        val localStateDef = classDefByOrNull(LOCAL_STATE_PREFS_CLASS)
        val prefDef = classDefByOrNull(PREF_SERVICE_CLASS)
        if (localStateDef != null && prefDef != null) {
            val getter = localStateDef.methods.firstOrNull {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == PREF_SERVICE_CLASS && it.parameterTypes.isEmpty()
            }
            val setter = prefDef.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z")
            }
            val loaded = mutableClassDefBy(LOCAL_STATE_PREFS_CLASS).methods.firstOrNull {
                it.name == "setNativePrefsLoaded" && it.returnType == "V" && it.parameterTypes.isEmpty() && it.implementation != null
            }
            if (getter != null && setter != null && loaded != null) {
                val orig = loaded.getInstruction(0)
                if (loaded.braveLocalRegisterCount() >= 3) {
                    loaded.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $HOOKS_CLASS->isBlockTelemetryActive()Z
                            move-result v0
                            if-eqz v0, :brave_telem_done
                            invoke-static {}, ${ReferenceUtil.getReferenceString(getter)}
                            move-result-object v0
                            if-eqz v0, :brave_telem_done
                            const-string v1, "brave.p3a.enabled"
                            const/4 v2, 0x0
                            invoke-virtual { v0, v1, v2 }, ${ReferenceUtil.getReferenceString(setter)}
                            const-string v1, "brave.stats.reporting_enabled"
                            invoke-virtual { v0, v1, v2 }, ${ReferenceUtil.getReferenceString(setter)}
                        """.trimIndent(),
                        ExternalLabel("brave_telem_done", orig),
                    )
                }
            }
        }
    }
}

// 2. Strip Tracking Parameters (Clipboard + Share Sheet + ACTION_SEND)
@Suppress("unused")
val braveStripTrackingParamsPatch = patch(
    name = "Strip tracking parameters",
    description = "Live-toggleable removal of marketing, analytics, and ad tracking query parameters (utm_*, fbclid, gclid, igsh, si, etc.) from copied and shared links while preserving OAuth/login URLs (GPL-3.0 credit: heval99/Heval-Morphe-Patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_PRIVACY)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.STRIP_TRACKING_PARAMS)
        var hooked = 0

        // (a) Clipboard sink: any (ClipData)V method invoking ClipboardManager.setPrimaryClip
        val clipFp = Fingerprint(
            returnType = "V",
            parameters = listOf("Landroid/content/ClipData;"),
            custom = { method, _ ->
                method.implementation?.instructions?.any { insn ->
                    val ref = insn.braveMethodRef()
                    ref != null && ref.definingClass == "Landroid/content/ClipboardManager;" && ref.name == "setPrimaryClip"
                } == true
            },
        )
        clipFp.methodOrNull?.let { m ->
            val argReg = if (AccessFlags.STATIC.isSet(m.accessFlags)) "p0" else "p1"
            m.addInstructions(
                0,
                """
                    invoke-static/range { $argReg .. $argReg }, $HOOKS_CLASS->sanitizeClip(Landroid/content/ClipData;)Landroid/content/ClipData;
                    move-result-object $argReg
                """.trimIndent(),
            )
            hooked++
        }

        // (b) Share sheet Intent builder returning Intent and referencing org.chromium.chrome.browser.share_origin
        val shareIntentFp = Fingerprint(
            returnType = "Landroid/content/Intent;",
            filters = listOf(string("org.chromium.chrome.browser.share_origin")),
            custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
        )
        shareIntentFp.methodOrNull?.let { builder ->
            val returns = builder.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index to (it.value as OneRegisterInstruction).registerA }
            returns.asReversed().forEach { (idx, reg) ->
                builder.addInstructions(
                    idx,
                    "invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->sanitizeIntent(Landroid/content/Intent;)V",
                )
            }
            if (returns.isNotEmpty()) hooked++
        }

        // (c) Plain-text ACTION_SEND helpers
        val plainSendFp = Fingerprint(
            returnType = "V",
            parameters = listOf("L", "Ljava/lang/String;"),
            filters = listOf(
                string("android.intent.action.SEND"),
                string("text/plain"),
                string("android.intent.extra.TEXT"),
            ),
            custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
        )
        plainSendFp.matchAllOrNull()?.forEach { match ->
            match.method.addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $HOOKS_CLASS->sanitizeText(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p1
                """.trimIndent(),
            )
            hooked++
        }

        if (hooked == 0) {
            throw PatchException("Brave: Could not locate clipboard/share tracking sanitizer targets.")
        }
    }
}

// 3. Block Motion Sensors (Anti-Fingerprinting)
@Suppress("unused")
val braveBlockMotionSensorsPatch = patch(
    name = "Block motion sensors",
    description = "Live-toggleable neutralization of PlatformSensorProvider.hasSensorType and PlatformSensor.create to prevent accelerometer/gyroscope browser fingerprinting (GPL-3.0 credit: kveld9/kveld-morphe-patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_PRIVACY)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.BLOCK_MOTION_SENSORS)
        var hooked = 0

        Fingerprint(
            definingClass = "Lorg/chromium/device/sensors/PlatformSensorProvider;",
            name = "hasSensorType",
            returnType = "Z",
            parameters = listOf("I"),
        ).methodOrNull?.let { m ->
            hookBraveEarlyReturnBool(m, "isBlockMotionSensorsActive", false)
            hooked++
        }

        Fingerprint(
            definingClass = "Lorg/chromium/device/sensors/PlatformSensor;",
            name = "create",
            parameters = listOf("Lorg/chromium/device/sensors/PlatformSensorProvider;", "I", "J"),
        ).methodOrNull?.let { m ->
            hookBraveEarlyReturnNull(m, "isBlockMotionSensorsActive")
            hooked++
        }

        if (hooked == 0) {
            throw PatchException("Brave: Could not locate PlatformSensor fingerprinting targets.")
        }
    }
}

// 4. Stop Text Sharing with System (ContentCapture)
@Suppress("unused")
val braveStopContentCapturePatch = patch(
    name = "Stop text sharing with system",
    description = "Live-toggleable block on Chromium OnscreenContentProvider.shouldCapture so page text is never streamed to Android's ContentCapture service (GPL-3.0 credit: kveld9/kveld-morphe-patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_PRIVACY)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.STOP_CONTENT_CAPTURE)
        val m = Fingerprint(
            definingClass = "Lorg/chromium/components/content_capture/OnscreenContentProvider;",
            name = "shouldCapture",
            returnType = "Z",
            parameters = listOf("Ljava/lang/String;"),
        ).methodOrNull ?: throw PatchException("Brave: OnscreenContentProvider.shouldCapture(String)Z not found.")
        hookBraveEarlyReturnBool(m, "isStopContentCaptureActive", false)
    }
}

// 5. Brave Privacy Permissions (Build-Time Manifest Stripper)
@Suppress("unused")
val bravePrivacyPermissionsPatch = patch(
    name = "Brave privacy permissions",
    description = "Removes advertising attribution, promoted notifications, unused XR/AR hardware, and partner extras permissions from AndroidManifest.xml while preserving safe core permissions (GPL-3.0 credit: kveld9/kveld-morphe-patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_PRIVACY)
    dependsOn(braveSettingsMenuPatch)

    val stripAdAttribution by booleanOption(
        key = "stripAdAttribution",
        default = true,
        title = "Strip advertising attribution",
        description = "Removes ACCESS_ADSERVICES_ATTRIBUTION (Privacy Sandbox attribution).",
    )
    val stripPromotedNotifs by booleanOption(
        key = "stripPromotedNotifs",
        default = true,
        title = "Strip promoted notifications",
        description = "Removes POST_PROMOTED_NOTIFICATIONS while preserving downloads & web push.",
    )
    val stripXrHardware by booleanOption(
        key = "stripXrHardware",
        default = true,
        title = "Strip unused XR/AR hardware tracking",
        description = "Removes HAND_TRACKING and SCENE_UNDERSTANDING_FINE.",
    )
    val stripPartnerExtras by booleanOption(
        key = "stripPartnerExtras",
        default = true,
        title = "Strip OEM partner extras",
        description = "Removes com.chrome.permission.DEVICE_EXTRAS.",
    )
    val stripAiCore by booleanOption(
        key = "stripAiCore",
        default = false,
        title = "Strip AICore binding",
        description = "Optionally removes Google AICore on-device AI binding permission.",
    )
    val stripLocation by booleanOption(
        key = "stripLocation",
        default = false,
        title = "Strip location permissions",
        description = "WARNING: Disables website geolocation (maps/local search).",
    )
    val stripPkgVisibility by booleanOption(
        key = "stripPkgVisibility",
        default = false,
        title = "Strip broad package visibility",
        description = "Optionally removes broad installed-package enumeration permission.",
    )

    execute {
        markBraveFeatureApplied(BraveFeatureId.PRIVACY_PERMISSIONS)
        val toRemove = mutableSetOf<String>()
        if (stripAdAttribution == true) toRemove += STRIP_ADVERTISING_ATTRIBUTION
        if (stripPromotedNotifs == true) toRemove += STRIP_PROMOTED_NOTIFICATIONS
        if (stripXrHardware == true) toRemove += STRIP_XR_HARDWARE
        if (stripPartnerExtras == true) toRemove += STRIP_PARTNER_EXTRAS
        if (stripAiCore == true) toRemove += STRIP_AICORE_BINDING
        if (stripLocation == true) toRemove += STRIP_LOCATION
        if (stripPkgVisibility == true) toRemove += STRIP_INVASIVE_PKG_VISIBILITY

        if (toRemove.isNotEmpty()) {
            document("AndroidManifest.xml").use { manifest ->
                removeManifestPermissions(manifest, toRemove)
            }
        }
    }
}

// 6. Allow Incognito Screenshots (Opt-In Structural FLAG_SECURE Remover)
@Suppress("unused")
val braveAllowIncognitoScreenshotsPatch = patch(
    name = "Allow incognito screenshots",
    description = "Opt-in structural removal of FLAG_SECURE (0x2000) restrictions on Incognito tabs so screenshots and recents previews work in Incognito mode (GPL-3.0 credit: beepboopmachine/brave-patches).",
    default = false,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_PRIVACY)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.ALLOW_INCOGNITO_SCREENSHOTS)
        var rewritten = 0

        // Structural scan: find methods that load 0x2000 (FLAG_SECURE) and invoke Window.addFlags(I)V
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.type.startsWith("Landroid/") || cls.type.startsWith("Landroidx/")) return@classDefForEach
            val matching = cls.methods.filter { m ->
                val insns = m.implementation?.instructions?.toList() ?: return@filter false
                val hasFlagSecure = insns.any { it is NarrowLiteralInstruction && it.narrowLiteral == 0x2000 }
                val hasAddFlags = insns.any {
                    it.opcode == Opcode.INVOKE_VIRTUAL &&
                        it.braveMethodRef()?.let { r -> r.definingClass == "Landroid/view/Window;" && r.name == "addFlags" } == true
                }
                hasFlagSecure && hasAddFlags && m.parameterTypes.isEmpty() && m.returnType == "V"
            }
            if (matching.isEmpty()) return@classDefForEach
            val mutCls = mutableClassDefBy(cls.type)
            for (origM in matching) {
                val mutM = mutCls.methods.single {
                    it.name == origM.name && it.parameterTypes == origM.parameterTypes && it.returnType == origM.returnType
                }
                val insns = mutM.instructions.toList()
                for (idx in insns.indices) {
                    val insn = insns[idx]
                    val ref = insn.braveMethodRef()
                    if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction &&
                        ref?.definingClass == "Landroid/view/Window;" && ref.name == "addFlags"
                    ) {
                        mutM.replaceInstruction(
                            idx,
                            "invoke-virtual { v${insn.registerC}, v${insn.registerD} }, Landroid/view/Window;->clearFlags(I)V",
                        )
                        rewritten++
                    }
                }
            }
        }

        if (rewritten == 0) {
            throw PatchException("Brave: Could not locate Incognito Window.addFlags(FLAG_SECURE) call sites.")
        }
    }
}

// 7. Privacy Recents Shield (Opt-In Normal-Task FLAG_SECURE via Aurora Window Controller)
@Suppress("unused")
val bravePrivacyRecentsShieldPatch = patch(
    name = "Privacy recents shield",
    description = "Live-toggleable FLAG_SECURE privacy shield hiding Brave thumbnails in the Android Recents task switcher.",
    default = false,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_PRIVACY)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.PRIVACY_RECENTS_SHIELD)
    }
}

// 8. Stop Promo Notifications (Tips Scheduler + Rewards Onboarding + Retention Publisher)
@Suppress("unused")
val braveStopPromoNotificationsPatch = patch(
    name = "Stop promo notifications",
    description = "Live-toggleable block on Chromium tips scheduler, Brave Rewards onboarding reminders, and retention marketing notification publishers (GPL-3.0 credit: kveld9/kveld-morphe-patches, heval99/Heval-Morphe-Patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_PRIVACY)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.STOP_PROMO_NOTIFICATIONS)
        var hooked = 0

        Fingerprint(
            definingClass = "Lorg/chromium/chrome/browser/notifications/scheduler/NotificationSchedulerTask;",
            name = "schedule",
            returnType = "V",
            parameters = listOf("J", "J"),
        ).methodOrNull?.let { m ->
            hookBraveEarlyReturnVoid(m, "isStopPromoNotificationsActive")
            hooked++
        }

        Fingerprint(
            definingClass = "Lorg/chromium/chrome/browser/dialogs/BraveAdsSignupDialog;",
            name = "enqueueOnboardingNotificationNative",
            returnType = "V",
            parameters = emptyList(),
        ).methodOrNull?.let { m ->
            hookBraveEarlyReturnVoid(m, "isStopPromoNotificationsActive")
            hooked++
        }

        Fingerprint(
            definingClass = "Lorg/chromium/chrome/browser/notifications/retention/RetentionNotificationPublisher;",
            name = "onReceive",
            returnType = "V",
            parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
        ).methodOrNull?.let { m ->
            hookBraveEarlyReturnVoid(m, "isStopPromoNotificationsActive")
            hooked++
        }

        if (hooked == 0) {
            throw PatchException("Brave: Could not locate promotional notification scheduler targets.")
        }
    }
}
