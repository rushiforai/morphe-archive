/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/facebook/shared/FacebookHookEngine.kt
// Kotlin / Morphe Patcher / Safe zero-clobber bytecode hook helpers for Facebook 590.1.0.55.111

package app.zaxor.patches.facebook.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.facebook.shared.FacebookConstants.ANALYTICS_LOGGER_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.APP_BADGING_INITIALIZER
import app.zaxor.patches.facebook.shared.FacebookConstants.APP_BADGING_INITIALIZER_LEGACY
import app.zaxor.patches.facebook.shared.FacebookConstants.APP_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.AUDIENCE_NETWORK_ACTIVITY
import app.zaxor.patches.facebook.shared.FacebookConstants.AUDIENCE_NETWORK_EXPORTED_ACTIVITY
import app.zaxor.patches.facebook.shared.FacebookConstants.BROWSER_LITE_ACTIVITY
import app.zaxor.patches.facebook.shared.FacebookConstants.BROWSER_LITE_DI_ACTIVITY
import app.zaxor.patches.facebook.shared.FacebookConstants.BROWSER_LITE_DI_TRANSPARENT_ACTIVITY
import app.zaxor.patches.facebook.shared.FacebookConstants.BROWSER_LITE_SHEET_ACTIVITY
import app.zaxor.patches.facebook.shared.FacebookConstants.DEFAULT_FALCO_ACS_PROVIDER
import app.zaxor.patches.facebook.shared.FacebookConstants.EXTENSION_PREFIX
import app.zaxor.patches.facebook.shared.FacebookConstants.FB_USER_SESSION
import app.zaxor.patches.facebook.shared.FacebookConstants.HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.TIGON_REQUEST_BUILDER
import app.zaxor.patches.shared.injectSafeBooleanOverrideAtEntry
import app.zaxor.patches.shared.injectSafeFeatureMarker
import app.zaxor.patches.shared.injectSafePostSuperOnCreateInterceptor
import app.zaxor.patches.shared.injectSafeVoidGuardAtEntry
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val ANALYTICS2_UPLOAD_CLASSES = listOf(
    "Lcom/facebook/analytics2/logger/legacy/uploader/AlarmBasedUploadService;",
    "Lcom/facebook/analytics2/logger/legacy/uploader/LollipopUploadService;",
    "Lcom/facebook/analytics2/logger/service/LollipopUploadSafeService;",
    "Lcom/facebook/analytics2/logger/GooglePlayUploadService;",
    "Lcom/facebook/analytics2/logger/legacy/uploader/HighPriUploadRetryReceiver;",
)

private val XANALYTICS_CONCRETE_CLASSES = listOf(
    "Lcom/facebook/xanalytics/XAnalyticsNative;",
    "Lcom/facebook/xanalytics/XAnalyticsAdapterHolder;",
)

private val SCREENSHOT_DETECTOR_CLASSES = listOf(
    "Lcom/facebook/fbreact/marketplace/FBMarketplaceScreenshotDetectorModule;",
    "Lcom/facebook/ads/AdsScreenshotDetector;",
    "Lcom/facebook/screenshotdetection/FeedScreenshotDetector;",
    "Lcom/facebook/screenshotlogging/detector/ScreenshotLoggingScreenshotDetector;",
)

internal fun BytecodePatchContext.ensureFacebookAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: return
    val insns = onCreate.implementation!!.instructions.toList()
    if (insns.any { it.toString().contains("FacebookHooks;->onApplicationCreate") }) return
    val superIdx = insns.indexOfFirst { ins ->
        (ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE) &&
            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onCreate"
    }
    val insertAt = if (superIdx >= 0) superIdx + 1 else 0
    onCreate.addInstructions(
        insertAt,
        "invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V",
    )
}

internal fun BytecodePatchContext.markFacebookFeatureApplied(featureId: String) {
    injectSafeFeatureMarker(APP_CLASS, HOOKS_CLASS, "markFeatureApplied", featureId)
}

internal fun BytecodePatchContext.ensureBrowserLiteHook() {
    val browserClasses = listOf(
        BROWSER_LITE_ACTIVITY,
        BROWSER_LITE_SHEET_ACTIVITY,
        BROWSER_LITE_DI_ACTIVITY,
        BROWSER_LITE_DI_TRANSPARENT_ACTIVITY,
    )
    for (clsName in browserClasses) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" &&
                it.returnType == "V" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptBrowserLite",
            "zaxor_fb_allow_iab",
            "interceptBrowserLiteVoid",
        )
    }
}

internal fun BytecodePatchContext.ensureFacebookTelemetryHook() {
    mutableClassDefByOrNull(ANALYTICS_LOGGER_CLASS)?.let { cls ->
        for (m in cls.methods) {
            if ((m.name == "logRawEvent" || m.name == "logSessionEvent") && m.returnType == "V") {
                m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSuppressTelemetry", "zaxor_fb_allow_log")
            }
        }
    }

    mutableClassDefByOrNull(DEFAULT_FALCO_ACS_PROVIDER)?.let { cls ->
        for (m in cls.methods) {
            if (m.name == "init" && m.returnType == "V") {
                m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSuppressTelemetry", "zaxor_fb_allow_falco_init")
            } else if (m.name == "isACSEnabled" && m.returnType == "Z") {
                m.injectSafeBooleanOverrideAtEntry(HOOKS_CLASS, "shouldSuppressTelemetry", false, "zaxor_fb_allow_falco_acs")
            }
        }
    }

    for (svcType in ANALYTICS2_UPLOAD_CLASSES) {
        val cls = mutableClassDefByOrNull(svcType) ?: continue
        for (m in cls.methods) {
            if ((m.name == "onCreate" || m.name == "onReceive") && m.returnType == "V") {
                m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSuppressTelemetry", "zaxor_fb_allow_ana2")
            } else if (m.name == "onStartJob" && m.returnType == "Z") {
                m.injectSafeBooleanOverrideAtEntry(HOOKS_CLASS, "shouldSuppressTelemetry", false, "zaxor_fb_allow_ana2_job")
            }
        }
    }

    for (xType in XANALYTICS_CONCRETE_CLASSES) {
        val cls = mutableClassDefByOrNull(xType) ?: continue
        for (m in cls.methods) {
            if ((m.name == "logEvent" || m.name == "logRealtimeEvent" || m.name == "flush") && m.returnType == "V") {
                m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSuppressTelemetry", "zaxor_fb_allow_xana")
            }
        }
    }

    for (audAct in listOf(AUDIENCE_NETWORK_EXPORTED_ACTIVITY, AUDIENCE_NETWORK_ACTIVITY)) {
        val cls = mutableClassDefByOrNull(audAct) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" &&
                it.returnType == "V" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptAudienceNetwork",
            "zaxor_fb_allow_audnet",
            "interceptAudienceNetworkVoid",
        )
    }
}

internal fun BytecodePatchContext.ensureFacebookScreenshotShieldHook() {
    for (detType in SCREENSHOT_DETECTOR_CLASSES) {
        val cls = mutableClassDefByOrNull(detType) ?: continue
        for (m in cls.methods) {
            if (m.name != "<init>" && m.name != "<clinit>" && m.returnType == "V") {
                m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldBlockScreenshotDetector", "zaxor_fb_allow_ss")
            }
        }
    }
}

internal fun BytecodePatchContext.ensureFacebookBadgeSyncHook() {
    for (badgerClsName in listOf(APP_BADGING_INITIALIZER, APP_BADGING_INITIALIZER_LEGACY)) {
        val cls = mutableClassDefByOrNull(badgerClsName) ?: continue
        for (m in cls.methods) {
            val impl = m.implementation ?: continue
            val params = m.parameterTypes.map { it.toString() }
            if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                params == listOf(FB_USER_SESSION, "I") &&
                impl.registerCount in 3..255
            ) {
                if (impl.instructions.any { it.toString().contains("FacebookHooks;->filterLauncherBadgeCount") }) continue
                m.addInstructions(
                    0,
                    """
                        invoke-static/range {p2 .. p2}, $HOOKS_CLASS->filterLauncherBadgeCount(I)I
                        move-result p2
                    """.trimIndent(),
                )
            } else if (!AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" && params.isEmpty()) {
                m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSilenceLauncherBadges", "zaxor_fb_allow_badge_init")
            }
        }
    }

    val vivoBadgerClasses = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX) || cls.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (m in cls.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
            if (m.returnType == "Lcom/facebook/common/util/TriState;" &&
                m.parameterTypes.map { it.toString() } == listOf(FB_USER_SESSION, "I")
            ) {
                val strs = m.implementation!!.instructions.mapNotNull { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string
                }.toSet()
                if ("vivo_badging" in strs && "notificationNum" in strs && "packageName" in strs && "className" in strs) {
                    vivoBadgerClasses += cls.type
                }
            }
        }
    }

    for (clsType in vivoBadgerClasses) {
        val mutCls = mutableClassDefByOrNull(clsType) ?: continue
        for (m in mutCls.methods) {
            val impl = m.implementation ?: continue
            if (AccessFlags.STATIC.isSet(m.accessFlags) || impl.registerCount !in 3..255) continue
            if (m.returnType != "Lcom/facebook/common/util/TriState;" ||
                m.parameterTypes.map { it.toString() } != listOf(FB_USER_SESSION, "I")
            ) {
                continue
            }
            if (impl.instructions.any { it.toString().contains("FacebookHooks;->filterLauncherBadgeCount") }) continue
            m.addInstructions(
                0,
                """
                    invoke-static/range {p2 .. p2}, $HOOKS_CLASS->filterLauncherBadgeCount(I)I
                    move-result p2
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureFacebookTigonFilterHook() {
    val cls = mutableClassDefByOrNull(TIGON_REQUEST_BUILDER) ?: return
    val ctor = cls.methods.firstOrNull {
        it.name == "<init>" &&
            it.returnType == "V" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
            it.implementation != null
    } ?: return
    val impl = ctor.implementation!!
    if (impl.registerCount !in 3..255) return
    if (impl.instructions.any { it.toString().contains("FacebookHooks;->filterTigonUrl") }) return
    ctor.addInstructions(
        0,
        """
            invoke-static/range {p2 .. p2}, $HOOKS_CLASS->filterTigonUrl(Ljava/lang/String;)Ljava/lang/String;
            move-result-object p2
        """.trimIndent(),
    )
}
