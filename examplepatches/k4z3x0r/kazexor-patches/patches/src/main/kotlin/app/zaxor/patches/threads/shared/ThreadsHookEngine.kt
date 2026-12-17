/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/threads/shared/ThreadsHookEngine.kt
// Kotlin / Morphe Patcher / Safe zero-clobber bytecode hook helpers for Threads 459.0.0.50.69

package app.zaxor.patches.threads.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.shared.availableLocalScratchRegisters
import app.zaxor.patches.shared.injectSafeBooleanOverrideAtEntry
import app.zaxor.patches.shared.injectSafeFeatureMarker
import app.zaxor.patches.shared.injectSafePostSuperOnCreateInterceptor
import app.zaxor.patches.shared.injectSafeVoidGuardAtEntry
import app.zaxor.patches.threads.shared.ThreadsConstants.APP_CLASS
import app.zaxor.patches.threads.shared.ThreadsConstants.EXTENSION_PREFIX
import app.zaxor.patches.threads.shared.ThreadsConstants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val THREADS_BROWSER_ACTIVITIES = listOf(
    "Lcom/instagram/barcelona/inappbrowser/fragments/ThreadsBrowserLiteActivity;",
    "Lcom/instagram/inappbrowser/fragments/BrowserLiteInMainProcessIGActivity;",
    "Lcom/instagram/business/instantexperiences/ui/InstantExperiencesBrowserActivity;",
    "Lcom/instagram/fxcal/browser/FxChromeCustomTabsActivity;",
    "Lcom/instagram/inappbrowser/actions/BrowserActionActivity;",
    "Lcom/fbpay/customtabs/CustomTabsActivity;",
    "Lcom/facebook/browser/lite/BrowserLiteActivity;",
    "Lcom/facebook/browser/lite/BrowserLiteInMainProcessActivity;",
    "Lcom/instagram/inappbrowser/activities/IgInAppBrowserActivity;",
)

private val THREADS_ANALYTICS2_CLASSES = listOf(
    "Lcom/facebook/analytics2/logger/legacy/uploader/AlarmBasedUploadService;",
    "Lcom/facebook/analytics2/logger/legacy/uploader/LollipopUploadService;",
    "Lcom/facebook/analytics2/logger/service/LollipopUploadSafeService;",
    "Lcom/facebook/analytics2/logger/GooglePlayUploadService;",
    "Lcom/facebook/analytics2/fabric/onefabric/FFAlarmUploadJobService;",
)

private val THREADS_XANALYTICS_CLASSES = listOf(
    "Lcom/facebook/xanalytics/XAnalyticsAdapterHolder;",
    "Lcom/facebook/xanalytics/XAnalyticsHolder;",
    "Lcom/facebook/cameracore/mediapipeline/services/analyticslogger/implementation/AnalyticsLoggerImpl;",
)

private const val LOCATION_PLUGIN_CLASS = "Lcom/instagram/location/impl/LocationPluginImpl;"
private const val TIGON_REQUEST_BUILDER = "Lcom/facebook/tigon/iface/TigonRequestBuilder;"
private const val XAV_PROMO_ACTIVITY =
    "Lcom/facebook/oxygen/preloads/integration/install/ig4a/xavfullscreen/XavFbInstallVariantActivity;"

internal fun BytecodePatchContext.ensureThreadsAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    val insns = onCreate.implementation!!.instructions.toList()
    if (insns.any { it.toString().contains("ThreadsHooks;->onApplicationCreate") }) return
    val superIdx = insns.indexOfFirst { ins ->
        (ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE) &&
            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.name == onCreate.name
    }
    val insertAt = if (superIdx >= 0) superIdx + 1 else 0
    onCreate.addInstructions(
        insertAt,
        "invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V",
    )
}

internal fun BytecodePatchContext.markThreadsFeatureApplied(featureId: String) {
    injectSafeFeatureMarker(APP_CLASS, HOOKS_CLASS, "markFeatureApplied", featureId)
}

internal fun BytecodePatchContext.ensureThreadsBrowserHook() {
    for (clsName in THREADS_BROWSER_ACTIVITIES) {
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
            "interceptInAppBrowser",
            "zaxor_th_allow_iab",
            "interceptInAppBrowserVoid",
        )
    }
}

internal fun BytecodePatchContext.ensureThreadsCrossAppPromoHook() {
    val cls = mutableClassDefByOrNull(XAV_PROMO_ACTIVITY) ?: return
    val onCreate = cls.methods.firstOrNull {
        it.name == "onCreate" &&
            it.returnType == "V" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
            it.implementation != null
    } ?: return
    onCreate.injectSafePostSuperOnCreateInterceptor(
        HOOKS_CLASS,
        "interceptCrossAppPromo",
        "zaxor_th_allow_xav",
        "interceptCrossAppPromoVoid",
    )
}

internal fun BytecodePatchContext.ensureThreadsTelemetryHook() {
    for (xType in THREADS_XANALYTICS_CLASSES) {
        val cls = mutableClassDefByOrNull(xType) ?: continue
        for (m in cls.methods) {
            if ((m.name == "flush" || m.name == "logEvent" || m.name == "logRealtimeEvent" ||
                    m.name == "logCounter" || m.name == "logRawEvent" || m.name == "logSessionEvent") &&
                m.returnType == "V"
            ) {
                m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSuppressTelemetry", "zaxor_th_allow_xana")
            }
        }
    }

    for (svcType in THREADS_ANALYTICS2_CLASSES) {
        val cls = mutableClassDefByOrNull(svcType) ?: continue
        for (m in cls.methods) {
            if ((m.name == "onCreate" || m.name == "onReceive") && m.returnType == "V") {
                m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSuppressTelemetry", "zaxor_th_allow_ana2")
            } else if (m.name == "onStartJob" && m.returnType == "Z") {
                m.injectSafeBooleanOverrideAtEntry(HOOKS_CLASS, "shouldSuppressTelemetry", false, "zaxor_th_allow_ana2_job")
            }
        }
    }
}

internal fun BytecodePatchContext.ensureThreadsLocationPrivacyHook() {
    val cls = mutableClassDefByOrNull(LOCATION_PLUGIN_CLASS) ?: return
    for (m in cls.methods) {
        if (m.name != "getLastLocation" || m.returnType != "Landroid/location/Location;") continue
        val impl = m.implementation ?: continue
        if (m.availableLocalScratchRegisters() < 1) continue
        if (impl.instructions.any { it.toString().contains("ThreadsHooks;->shouldSuppressPreciseLocation") }) continue
        m.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $HOOKS_CLASS->shouldSuppressPreciseLocation()Z
                move-result v0
                if-eqz v0, :zaxor_th_allow_loc
                const/4 v0, 0x0
                return-object v0
                :zaxor_th_allow_loc
                nop
            """.trimIndent(),
        )
    }
}

internal fun BytecodePatchContext.ensureThreadsTigonFilterHook() {
    val cls = mutableClassDefByOrNull(TIGON_REQUEST_BUILDER) ?: return
    val ctor = cls.methods.firstOrNull {
        it.name == "<init>" &&
            it.returnType == "V" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
            it.implementation != null
    } ?: return
    val impl = ctor.implementation!!
    if (impl.registerCount !in 3..255) return
    if (impl.instructions.any { it.toString().contains("ThreadsHooks;->filterTigonUrl") }) return
    ctor.addInstructions(
        0,
        """
            invoke-static/range {p2 .. p2}, $HOOKS_CLASS->filterTigonUrl(Ljava/lang/String;)Ljava/lang/String;
            move-result-object p2
        """.trimIndent(),
    )
}

private data class ThreadsSdkCallRedirect(
    val ownerClass: String,
    val methodName: String,
    val parameterTypes: List<String>,
    val returnType: String,
    val staticBridge: String,
    val isStaticSource: Boolean = false,
)

private fun BytecodePatchContext.redirectThreadsSdkCalls(redirects: List<ThreadsSdkCallRedirect>): Int {
    if (redirects.isEmpty()) return 0
    val rulesByName = redirects.groupBy { it.methodName }
    val candidateTypes = mutableListOf<String>()

    fun matchesRule(rule: ThreadsSdkCallRedirect, ref: MethodReference, isStaticInsn: Boolean): Boolean {
        if (rule.isStaticSource != isStaticInsn) return false
        if (ref.name != rule.methodName || ref.returnType != rule.returnType) return false
        if (ref.parameterTypes.size != rule.parameterTypes.size) return false
        if (!ref.parameterTypes.zip(rule.parameterTypes).all { (a, b) -> a.toString() == b }) return false
        return ref.definingClass == rule.ownerClass
    }

    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val hit = cls.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                val op = insn.opcode
                val isVirt = op == Opcode.INVOKE_VIRTUAL || op == Opcode.INVOKE_VIRTUAL_RANGE ||
                    op == Opcode.INVOKE_INTERFACE || op == Opcode.INVOKE_INTERFACE_RANGE
                val isStat = op == Opcode.INVOKE_STATIC || op == Opcode.INVOKE_STATIC_RANGE
                if (!isVirt && !isStat) return@any false
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                rulesByName[ref.name]?.any { matchesRule(it, ref, isStat) } == true
            } == true
        }
        if (hit) candidateTypes.add(cls.type)
    }

    var total = 0
    for (type in candidateTypes) {
        val mCls = mutableClassDefBy(type)
        for (m in mCls.methods) {
            val impl = m.implementation ?: continue
            val insns = impl.instructions.toList()
            for (i in insns.indices.reversed()) {
                val insn = insns[i]
                val op = insn.opcode
                val isVirt = op == Opcode.INVOKE_VIRTUAL || op == Opcode.INVOKE_VIRTUAL_RANGE ||
                    op == Opcode.INVOKE_INTERFACE || op == Opcode.INVOKE_INTERFACE_RANGE
                val isStat = op == Opcode.INVOKE_STATIC || op == Opcode.INVOKE_STATIC_RANGE
                if (!isVirt && !isStat) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                val target = rulesByName[ref.name]?.firstOrNull { matchesRule(it, ref, isStat) } ?: continue
                val replacement = formatStaticBridgeInsn(insn, target.staticBridge) ?: continue
                m.replaceInstruction(i, replacement)
                total++
            }
        }
    }
    return total
}

private fun formatStaticBridgeInsn(insn: Instruction, staticBridge: String): String? = when (insn) {
    is FiveRegisterInstruction -> {
        val regs = listOf(
            insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG,
        ).take(insn.registerCount).joinToString(", ") { "v$it" }
        "invoke-static { $regs }, $staticBridge"
    }
    is RegisterRangeInstruction -> {
        val start = insn.startRegister
        val end = start + insn.registerCount - 1
        "invoke-static/range { v$start .. v$end }, $staticBridge"
    }
    else -> null
}

internal fun BytecodePatchContext.ensureThreadsAdIdHook() {
    val cls = mutableClassDefByOrNull("Lcom/google/android/gms/ads/identifier/AdvertisingIdClient;") ?: return
    for (m in cls.methods) {
        if (m.returnType == "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;" &&
            m.implementation != null &&
            m.availableLocalScratchRegisters() >= 1 &&
            !m.implementation!!.instructions.any { it.toString().contains("shouldSuppressAdvertisingId") }
        ) {
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldSuppressAdvertisingId()Z
                    move-result v0
                    if-eqz v0, :zaxor_th_allow_adid
                    const/4 v0, 0x0
                    return-object v0
                    :zaxor_th_allow_adid
                    nop
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureThreadsScreenshotHook() {
    val cls = mutableClassDefByOrNull("Lcom/instagram/barcelona/feed/post/ui/screenshotomit/ScreenshotSkipScreenshotInvoker;")
    if (cls != null) {
        for (m in cls.methods) {
            if (m.name == "markSkipScreenshot" && m.returnType == "Z" && m.implementation != null) {
                m.injectSafeBooleanOverrideAtEntry(
                    HOOKS_CLASS,
                    "shouldBlockScreenshotDetection",
                    false,
                    "zaxor_th_allow_ss_omit",
                )
            }
        }
    }
    redirectThreadsSdkCalls(
        listOf(
            ThreadsSdkCallRedirect(
                ownerClass = "Landroid/app/Activity;",
                methodName = "registerScreenCaptureCallback",
                parameterTypes = listOf("Ljava/util/concurrent/Executor;", "Landroid/app/Activity\$ScreenCaptureCallback;"),
                returnType = "V",
                staticBridge = "$HOOKS_CLASS->interceptRegisterScreenCaptureCallback(Landroid/app/Activity;Ljava/util/concurrent/Executor;Ljava/lang/Object;)V",
            ),
        ),
    )
}

internal fun BytecodePatchContext.ensureThreadsRecentSearchHook() {
    val cls = mutableClassDefByOrNull("Lcom/instagram/search/typeahead/data/RecentSearchDataSource;") ?: return
    for (m in cls.methods) {
        if (m.name == "A03" && m.returnType == "V" && m.implementation != null) {
            m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldBlockRecentSearch", "zaxor_th_allow_rs")
        }
    }
}

internal fun BytecodePatchContext.ensureThreadsVideoPlaybackHook() {
    val cls = mutableClassDefByOrNull("Lcom/instagram/autoplay/models/AutoplayWhichVideosLoopingTop;")
    if (cls != null) {
        val m = cls.methods.firstOrNull {
            it.name == "chooseNextVideoToPlay" &&
                it.returnType == "Lcom/instagram/autoplay/models/AutoplayWhichVideoMetadata;" &&
                it.implementation != null
        }
        if (m != null && m.availableLocalScratchRegisters() >= 1 &&
            !m.implementation!!.instructions.any { it.toString().contains("shouldDisableVideoAutoplay") }
        ) {
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldDisableVideoAutoplay()Z
                    move-result v0
                    if-eqz v0, :zaxor_th_allow_autoplay
                    const/4 v0, 0x0
                    return-object v0
                    :zaxor_th_allow_autoplay
                    nop
                """.trimIndent(),
            )
        }
    }
    redirectThreadsSdkCalls(
        listOf(
            ThreadsSdkCallRedirect(
                ownerClass = "Landroid/media/MediaPlayer;",
                methodName = "setLooping",
                parameterTypes = listOf("Z"),
                returnType = "V",
                staticBridge = "$HOOKS_CLASS->interceptMediaPlayerSetLooping(Landroid/media/MediaPlayer;Z)V",
            ),
        ),
    )
}

internal fun BytecodePatchContext.ensureThreadsResignedIntegrityHook() {
    redirectThreadsSdkCalls(
        listOf(
            ThreadsSdkCallRedirect(
                ownerClass = "Landroid/content/pm/PackageManager;",
                methodName = "getPackageInfo",
                parameterTypes = listOf("Ljava/lang/String;", "I"),
                returnType = "Landroid/content/pm/PackageInfo;",
                staticBridge = "$HOOKS_CLASS->interceptGetPackageInfo(Landroid/content/pm/PackageManager;Ljava/lang/String;I)Landroid/content/pm/PackageInfo;",
            ),
        ),
    )
}

internal fun BytecodePatchContext.ensureThreadsSimRegionHook() {
    redirectThreadsSdkCalls(
        listOf(
            ThreadsSdkCallRedirect(
                ownerClass = "Landroid/telephony/TelephonyManager;",
                methodName = "getSimCountryIso",
                parameterTypes = emptyList(),
                returnType = "Ljava/lang/String;",
                staticBridge = "$HOOKS_CLASS->interceptSimCountryIso(Landroid/telephony/TelephonyManager;)Ljava/lang/String;",
            ),
            ThreadsSdkCallRedirect(
                ownerClass = "Landroid/telephony/TelephonyManager;",
                methodName = "getNetworkCountryIso",
                parameterTypes = emptyList(),
                returnType = "Ljava/lang/String;",
                staticBridge = "$HOOKS_CLASS->interceptNetworkCountryIso(Landroid/telephony/TelephonyManager;)Ljava/lang/String;",
            ),
            ThreadsSdkCallRedirect(
                ownerClass = "Landroid/telephony/TelephonyManager;",
                methodName = "getSimOperator",
                parameterTypes = emptyList(),
                returnType = "Ljava/lang/String;",
                staticBridge = "$HOOKS_CLASS->interceptSimOperator(Landroid/telephony/TelephonyManager;)Ljava/lang/String;",
            ),
        ),
    )
}

internal fun BytecodePatchContext.ensureThreadsShareChooserHook() {
    redirectThreadsSdkCalls(
        listOf(
            ThreadsSdkCallRedirect(
                ownerClass = "Landroid/content/Intent;",
                methodName = "createChooser",
                parameterTypes = listOf("Landroid/content/Intent;", "Ljava/lang/CharSequence;"),
                returnType = "Landroid/content/Intent;",
                staticBridge = "$HOOKS_CLASS->interceptCreateChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;",
                isStaticSource = true,
            ),
            ThreadsSdkCallRedirect(
                ownerClass = "Landroid/content/Intent;",
                methodName = "createChooser",
                parameterTypes = listOf("Landroid/content/Intent;", "Ljava/lang/CharSequence;", "Landroid/content/IntentSender;"),
                returnType = "Landroid/content/Intent;",
                staticBridge = "$HOOKS_CLASS->interceptCreateChooserWithSender(Landroid/content/Intent;Ljava/lang/CharSequence;Landroid/content/IntentSender;)Landroid/content/Intent;",
                isStaticSource = true,
            ),
        ),
    )
}
