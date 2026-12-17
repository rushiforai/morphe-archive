/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/reddit/shared/RedditHookEngine.kt

package app.zaxor.patches.reddit.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.zaxor.patches.reddit.shared.RedditConstants.APP_CLASS
import app.zaxor.patches.reddit.shared.RedditConstants.HOOKS_CLASS
import app.zaxor.patches.shared.injectSafeFeatureMarker
import app.zaxor.patches.shared.injectSafePostSuperOnCreateInterceptor
import app.zaxor.patches.shared.injectSafeVoidGuardAtEntry
import app.zaxor.patches.shared.isParamIntactBefore
import app.zaxor.patches.shared.parameterRegisterSlotCount
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SHARE_PERMISSION_REQUESTER_CLASS =
    "Lcom/reddit/sharing/custom/model/ShareScreenPermissionRequester;"

private fun MutableMethod.redditLocalCount(): Int {
    val impl = implementation ?: return 0
    return (impl.registerCount - this.parameterRegisterSlotCount()).coerceAtLeast(0)
}

private fun MutableMethod.redditSmaliReg(rawReg: Int): String {
    val locals = redditLocalCount()
    return if (rawReg < locals) "v$rawReg" else "p${rawReg - locals}"
}

private fun MutableMethod.callsHooksMethod(methodName: String): Boolean =
    implementation?.instructions?.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == HOOKS_CLASS && ref.name == methodName
    } == true

internal fun BytecodePatchContext.ensureRedditAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (onCreate.callsHooksMethod("onApplicationCreate")) return
    onCreate.addInstructions(
        0,
        "invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V",
    )
}

internal fun BytecodePatchContext.markRedditFeatureApplied(featureId: String) {
    injectSafeFeatureMarker(APP_CLASS, HOOKS_CLASS, "markFeatureApplied", featureId)
}

internal fun BytecodePatchContext.ensureRedditBrowserHook() {
    for (clsName in listOf("Lcom/reddit/webembed/browser/WebBrowserActivity;")) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        if (onCreate.callsHooksMethod("interceptInAppBrowser") ||
            onCreate.callsHooksMethod("interceptInAppBrowserVoid")
        ) {
            continue
        }
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptInAppBrowser",
            "zaxor_rd_allow_iab",
            "interceptInAppBrowserVoid",
        )
    }
}

internal fun BytecodePatchContext.ensureRedditSdkTelemetryAndAdShieldHook() {
    val sdkTargets = linkedMapOf(
        "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf("logEvent", "setCurrentScreen"),
        "Lcom/appsflyer/AppsFlyerLib;" to setOf("logEvent", "start", "logAdRevenue"),
    )
    classDefForEach { cd ->
        if (!AccessFlags.ABSTRACT.isSet(cd.accessFlags) &&
            !AccessFlags.INTERFACE.isSet(cd.accessFlags) &&
            cd.superclass == "Lcom/appsflyer/AppsFlyerLib;"
        ) {
            sdkTargets[cd.type] = setOf("logEvent", "start", "logAdRevenue")
        }
    }
    for ((clsName, methodNames) in sdkTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name !in methodNames || m.returnType != "V" || m.implementation == null) continue
            if (m.callsHooksMethod("shouldSuppressTelemetry")) continue
            val lbl = "zaxor_rd_allow_" + (clsName.hashCode() xor m.name.hashCode()).and(0xFFFF)
            m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSuppressTelemetry", lbl)
        }
    }
}

internal fun BytecodePatchContext.ensureRedditScreenshotAndShakeSilencerHook() {
    val screenshotObserverTypes = linkedSetOf<String>()
    val shakeNavTypes = linkedSetOf<String>()
    classDefForEach { cd ->
        if (cd.type.startsWith("Lcom/reddit/sharing/screenshot/") &&
            cd.superclass == "Landroid/database/ContentObserver;"
        ) {
            screenshotObserverTypes.add(cd.type)
        } else if (cd.type.startsWith("Lcom/reddit/shaketoreport/navigation/") &&
            !cd.type.contains('$') &&
            !AccessFlags.INTERFACE.isSet(cd.accessFlags)
        ) {
            shakeNavTypes.add(cd.type)
        }
    }

    for (type in screenshotObserverTypes) {
        val cls = mutableClassDefByOrNull(type) ?: continue
        for (m in cls.methods) {
            if (m.name != "onChange" || m.returnType != "V" || m.implementation == null) continue
            if (m.callsHooksMethod("shouldBlockScreenshotPopup")) continue
            m.injectSafeVoidGuardAtEntry(
                HOOKS_CLASS,
                "shouldBlockScreenshotPopup",
                "zaxor_rd_ss_${m.parameterTypes.size}",
            )
        }
    }

    mutableClassDefByOrNull("Lcom/reddit/shaketoreport/ui/ShakeToReportActivity;")?.methods?.firstOrNull {
        it.name == "onCreate" &&
            it.returnType == "V" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
            it.implementation != null
    }?.let { onCreate ->
        if (!onCreate.callsHooksMethod("interceptShakeToReportActivity") &&
            !onCreate.callsHooksMethod("interceptShakeToReportActivityVoid")
        ) {
            onCreate.injectSafePostSuperOnCreateInterceptor(
                HOOKS_CLASS,
                "interceptShakeToReportActivity",
                "zaxor_rd_allow_shake_act",
                "interceptShakeToReportActivityVoid",
            )
        }
    }

    for (type in shakeNavTypes) {
        val cls = mutableClassDefByOrNull(type) ?: continue
        for (m in cls.methods) {
            if (m.name == "<init>" || m.name == "<clinit>" || m.returnType != "V" || m.implementation == null) continue
            if (AccessFlags.STATIC.isSet(m.accessFlags) || m.callsHooksMethod("shouldSilenceShakeToReport")) continue
            val lbl = "zaxor_rd_shake_" + m.name.hashCode().and(0xFFFF)
            m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSilenceShakeToReport", lbl)
        }
    }
}

internal fun BytecodePatchContext.ensureRedditMediaAndShareHook() {
    val sharingTypes = linkedSetOf<String>()
    val shareUrlFactoryTypes = linkedSetOf<String>()
    classDefForEach { cd ->
        if (!cd.type.startsWith("Lcom/reddit/sharing/")) return@classDefForEach
        if (cd.type.startsWith("Lcom/reddit/sharing/custom/url/")) {
            shareUrlFactoryTypes.add(cd.type)
        }
        val touchesTarget = cd.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                when (val ref = (insn as? ReferenceInstruction)?.reference) {
                    is FieldReference ->
                        insn.opcode == Opcode.SGET_OBJECT &&
                            ref.definingClass == SHARE_PERMISSION_REQUESTER_CLASS &&
                            (ref.name == "DownloadWatermarkedImage" || ref.name == "CopyWatermarkedImage")
                    is MethodReference ->
                        (ref.definingClass == "Landroid/content/Intent;" && ref.name == "createChooser") ||
                            (ref.definingClass == "Landroid/content/ClipboardManager;" && ref.name == "setPrimaryClip")
                    else -> false
                }
            } == true
        }
        if (touchesTarget) {
            sharingTypes.add(cd.type)
        }
    }

    for (type in sharingTypes) {
        val cls = mutableClassDefByOrNull(type) ?: continue
        for (m in cls.methods) {
            if (m.implementation == null) continue
            if (!m.callsHooksMethod("resolveSharePermissionRequester")) {
                val sgetSites = m.instructions.withIndex().filter { (_, insn) ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    insn.opcode == Opcode.SGET_OBJECT &&
                        insn is OneRegisterInstruction &&
                        ref != null &&
                        ref.definingClass == SHARE_PERMISSION_REQUESTER_CLASS &&
                        (ref.name == "DownloadWatermarkedImage" || ref.name == "CopyWatermarkedImage")
                }.asReversed()
                for ((idx, insn) in sgetSites) {
                    val rawReg = (insn as OneRegisterInstruction).registerA
                    val regName = m.redditSmaliReg(rawReg)
                    val invokeLine = if (rawReg <= 15) {
                        "invoke-static {$regName}, $HOOKS_CLASS->resolveSharePermissionRequester(Ljava/lang/Object;)Ljava/lang/Object;"
                    } else {
                        "invoke-static/range {$regName .. $regName}, $HOOKS_CLASS->resolveSharePermissionRequester(Ljava/lang/Object;)Ljava/lang/Object;"
                    }
                    m.addInstructions(
                        idx + 1,
                        """
                            $invokeLine
                            move-result-object $regName
                            check-cast $regName, $SHARE_PERMISSION_REQUESTER_CLASS
                        """.trimIndent(),
                    )
                }
            }

            if (!m.callsHooksMethod("sanitizeOutgoingShareIntent")) {
                val chooserSites = m.instructions.withIndex().mapNotNull { (idx, insn) ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
                    if ((insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        ref.definingClass == "Landroid/content/Intent;" &&
                        ref.name == "createChooser" &&
                        ref.parameterTypes.isNotEmpty() &&
                        ref.parameterTypes[0].toString() == "Landroid/content/Intent;"
                    ) {
                        val rawReg = when (insn) {
                            is FiveRegisterInstruction -> insn.registerC
                            is RegisterRangeInstruction -> insn.startRegister
                            else -> return@mapNotNull null
                        }
                        idx to rawReg
                    } else {
                        null
                    }
                }.asReversed()
                for ((idx, rawReg) in chooserSites) {
                    val regName = m.redditSmaliReg(rawReg)
                    val invokeLine = if (rawReg <= 15) {
                        "invoke-static {$regName}, $HOOKS_CLASS->sanitizeOutgoingShareIntent(Landroid/content/Intent;)V"
                    } else {
                        "invoke-static/range {$regName .. $regName}, $HOOKS_CLASS->sanitizeOutgoingShareIntent(Landroid/content/Intent;)V"
                    }
                    m.addInstructions(idx, invokeLine)
                }
            }

            if (!m.callsHooksMethod("sanitizeOutgoingClipData")) {
                val clipSites = m.instructions.withIndex().mapNotNull { (idx, insn) ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
                    if ((insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ref.definingClass == "Landroid/content/ClipboardManager;" &&
                        ref.name == "setPrimaryClip" &&
                        ref.parameterTypes.size == 1 &&
                        ref.parameterTypes[0].toString() == "Landroid/content/ClipData;"
                    ) {
                        val rawReg = when (insn) {
                            is FiveRegisterInstruction -> insn.registerD
                            is RegisterRangeInstruction -> insn.startRegister + 1
                            else -> return@mapNotNull null
                        }
                        idx to rawReg
                    } else {
                        null
                    }
                }.asReversed()
                for ((idx, rawReg) in clipSites) {
                    val regName = m.redditSmaliReg(rawReg)
                    val invokeLine = if (rawReg <= 15) {
                        "invoke-static {$regName}, $HOOKS_CLASS->sanitizeOutgoingClipData(Landroid/content/ClipData;)Landroid/content/ClipData;"
                    } else {
                        "invoke-static/range {$regName .. $regName}, $HOOKS_CLASS->sanitizeOutgoingClipData(Landroid/content/ClipData;)Landroid/content/ClipData;"
                    }
                    m.addInstructions(
                        idx,
                        """
                            $invokeLine
                            move-result-object $regName
                        """.trimIndent(),
                    )
                }
            }
        }
    }

    for (type in shareUrlFactoryTypes) {
        val cls = mutableClassDefByOrNull(type) ?: continue
        for (m in cls.methods) {
            if (m.implementation == null) continue
            if (m.returnType != "Ljava/lang/Object;" && m.returnType != "Ljava/lang/String;") continue
            if (m.callsHooksMethod("filterShareResultObject")) continue
            val retSites = m.instructions.withIndex().filter { (_, insn) ->
                insn.opcode == Opcode.RETURN_OBJECT && insn is OneRegisterInstruction
            }.asReversed()
            for ((idx, insn) in retSites) {
                val rawReg = (insn as OneRegisterInstruction).registerA
                val regName = m.redditSmaliReg(rawReg)
                val checkCastLine = if (m.returnType == "Ljava/lang/String;") {
                    "\ncheck-cast $regName, Ljava/lang/String;"
                } else {
                    ""
                }
                val invokeLine = if (rawReg <= 15) {
                    "invoke-static {$regName}, $HOOKS_CLASS->filterShareResultObject(Ljava/lang/Object;)Ljava/lang/Object;"
                } else {
                    "invoke-static/range {$regName .. $regName}, $HOOKS_CLASS->filterShareResultObject(Ljava/lang/Object;)Ljava/lang/Object;"
                }
                m.addInstructions(
                    idx,
                    "$invokeLine\nmove-result-object $regName$checkCastLine",
                )
            }
        }
    }
}

internal fun BytecodePatchContext.ensureRedditFeedAndCommentFilterHook() {
    val feedAdComposableTypes = linkedSetOf<String>()
    classDefForEach { cd ->
        if (cd.type.startsWith("Lcom/reddit/ads/impl/feeds/composables/") && !cd.type.contains('$')) {
            feedAdComposableTypes.add(cd.type)
        }
    }
    for (type in feedAdComposableTypes) {
        val cls = mutableClassDefByOrNull(type) ?: continue
        for (m in cls.methods) {
            if (m.name == "<init>" || m.name == "<clinit>" || m.returnType != "V" || m.implementation == null) continue
            if (m.parameterTypes.size < 2 || m.parameterTypes.last().toString() != "I") continue
            if (m.callsHooksMethod("shouldHidePromotedAds")) continue
            val lbl = "zaxor_rd_ad_comp_" + (type.hashCode() xor m.name.hashCode()).and(0xFFFF)
            m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldHidePromotedAds", lbl)
        }
    }

    mutableClassDefByOrNull("Lcom/reddit/domain/model/Link;")?.methods?.firstOrNull { m ->
        m.name == "isBlankAd" && m.parameterTypes.isEmpty() && m.returnType == "Z" && m.implementation != null
    }?.let { isBlankAd ->
        if (!isBlankAd.callsHooksMethod("resolveLinkShouldSuppressAsBlank")) {
            val thisRawReg = isBlankAd.redditLocalCount()
            if (thisRawReg <= 15) {
                val retSites = isBlankAd.instructions.withIndex().filter { (idx, insn) ->
                    insn.opcode == Opcode.RETURN &&
                        insn is OneRegisterInstruction &&
                        insn.registerA <= 15 &&
                        isBlankAd.isParamIntactBefore(0, idx)
                }.asReversed()
                for ((idx, insn) in retSites) {
                    val retName = isBlankAd.redditSmaliReg((insn as OneRegisterInstruction).registerA)
                    isBlankAd.addInstructions(
                        idx,
                        """
                            invoke-static {p0, $retName}, $HOOKS_CLASS->resolveLinkShouldSuppressAsBlank(Ljava/lang/Object;Z)Z
                            move-result $retName
                        """.trimIndent(),
                    )
                }
            }
        }
    }

    mutableClassDefByOrNull("Lcom/reddit/domain/model/Comment;")?.methods?.firstOrNull { m ->
        m.name == "getCollapsed" && m.parameterTypes.isEmpty() && m.returnType == "Z" && m.implementation != null
    }?.let { getCollapsed ->
        if (!getCollapsed.callsHooksMethod("resolveCommentCollapsed")) {
            val thisRawReg = getCollapsed.redditLocalCount()
            if (thisRawReg <= 15) {
                val retSites = getCollapsed.instructions.withIndex().filter { (idx, insn) ->
                    insn.opcode == Opcode.RETURN &&
                        insn is OneRegisterInstruction &&
                        insn.registerA <= 15 &&
                        getCollapsed.isParamIntactBefore(0, idx)
                }.asReversed()
                for ((idx, insn) in retSites) {
                    val retName = getCollapsed.redditSmaliReg((insn as OneRegisterInstruction).registerA)
                    getCollapsed.addInstructions(
                        idx,
                        """
                            invoke-static {p0, $retName}, $HOOKS_CLASS->resolveCommentCollapsed(Ljava/lang/Object;Z)Z
                            move-result $retName
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}

internal fun BytecodePatchContext.ensureRedditExtendedModelAndFeedHooks() {
    mutableClassDefByOrNull("Lcom/reddit/domain/model/Link;")?.methods?.firstOrNull { m ->
        m.name == "getViewCount" && m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/Long;" && m.implementation != null
    }?.let { getViewCount ->
        if (!getViewCount.callsHooksMethod("resolveLinkViewCount")) {
            val retSites = getViewCount.instructions.withIndex().filter { (_, insn) ->
                insn.opcode == Opcode.RETURN_OBJECT && insn is OneRegisterInstruction
            }.asReversed()
            for ((idx, insn) in retSites) {
                val rawReg = (insn as OneRegisterInstruction).registerA
                val regName = getViewCount.redditSmaliReg(rawReg)
                val invokeLine = if (rawReg <= 15) {
                    "invoke-static {$regName}, $HOOKS_CLASS->resolveLinkViewCount(Ljava/lang/Long;)Ljava/lang/Long;"
                } else {
                    "invoke-static/range {$regName .. $regName}, $HOOKS_CLASS->resolveLinkViewCount(Ljava/lang/Long;)Ljava/lang/Long;"
                }
                getViewCount.addInstructions(
                    idx,
                    """
                        $invokeLine
                        move-result-object $regName
                    """.trimIndent(),
                )
            }
        }
    }

    mutableClassDefByOrNull("Lcom/reddit/domain/model/Comment;")?.methods?.firstOrNull { m ->
        m.name == "getBody" && m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/String;" && m.implementation != null
    }?.let { getBody ->
        if (!getBody.callsHooksMethod("cacheAndResolveCommentBody")) {
            val thisRawReg = getBody.redditLocalCount()
            if (thisRawReg <= 15) {
                val retSites = getBody.instructions.withIndex().filter { (idx, insn) ->
                    insn.opcode == Opcode.RETURN_OBJECT &&
                        insn is OneRegisterInstruction &&
                        insn.registerA <= 15 &&
                        getBody.isParamIntactBefore(0, idx)
                }.asReversed()
                for ((idx, insn) in retSites) {
                    val retName = getBody.redditSmaliReg((insn as OneRegisterInstruction).registerA)
                    getBody.addInstructions(
                        idx,
                        """
                            invoke-static {p0, $retName}, $HOOKS_CLASS->cacheAndResolveCommentBody(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                            move-result-object $retName
                        """.trimIndent(),
                    )
                }
            }
        }
    }

    mutableClassDefByOrNull("Lcom/reddit/startup/homefeed/HomeFeedBackgroundFetchInitializer;")?.methods?.firstOrNull { m ->
        m.name == "d" && m.parameterTypes.size == 2 && m.returnType == "Ljava/lang/Object;" && m.implementation != null
    }?.let { initAsync ->
        if (!initAsync.callsHooksMethod("shouldBlockFeedAutoRefresh")) {
            val unitSget = initAsync.instructions.firstOrNull { insn ->
                insn.opcode == Opcode.SGET_OBJECT &&
                    (insn as? ReferenceInstruction)?.reference?.let { ref ->
                        ref is FieldReference && ref.definingClass == "Lkotlin/Unit;"
                    } == true
            }
            val unitFieldRef = (unitSget as? ReferenceInstruction)?.reference as? FieldReference
            if (unitFieldRef != null && initAsync.redditLocalCount() >= 1) {
                initAsync.addInstructions(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->shouldBlockFeedAutoRefresh()Z
                        move-result v0
                        if-eqz v0, :zaxor_rd_allow_bg_fetch
                        sget-object v0, ${unitFieldRef.definingClass}->${unitFieldRef.name}:${unitFieldRef.type}
                        return-object v0
                        :zaxor_rd_allow_bg_fetch
                        nop
                    """.trimIndent(),
                )
            }
        }
    }
}
