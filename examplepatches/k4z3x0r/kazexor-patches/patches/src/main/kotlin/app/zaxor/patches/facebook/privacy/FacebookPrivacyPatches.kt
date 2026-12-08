// patches/src/main/kotlin/app/zaxor/patches/facebook/privacy/FacebookPrivacyPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 5 Verified Zero-Stub Privacy & Anti-Tracking patches for Facebook X0R

package app.zaxor.patches.facebook.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants.ATTRIBUTION_PROVIDER_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.BROWSER_LITE_DI_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.BROWSER_LITE_ORIG_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_PRIVACY
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.LIVE_SHARE_DIALOG_MODEL_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.SCREENSHOT_OBSERVER_DESC
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.fbLocalRegisterCount
import app.zaxor.patches.facebook.shared.fbMethodRef
import app.zaxor.patches.facebook.shared.findMutableFbMethod
import app.zaxor.patches.facebook.shared.formatStaticInvokeCall
import app.zaxor.patches.facebook.shared.isClassDefFromZaxor
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import app.zaxor.patches.facebook.shared.methodContainsString
import app.zaxor.patches.facebook.shared.neuterFacebookClassVoidMethods
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private val AD_TELEMETRY_CLASSES = listOf(
    "Lcom/facebook/ads/screenshot/AdsScreenshotController;",
    "Lcom/facebook/feed/platformads/AppInstallTrackerScheduler;",
    "Lcom/facebook/feed/platformads/AppInstallService;",
    "Lcom/facebook/attribution/LatStatusJob;",
    "Lcom/facebook/privacysandbox/PrivacySandboxCapabilitiesChecker;",
    "Lcom/facebook/privacysandbox/protectedaudience/TestPACustomAudienceAppJob;",
)

private val AD_ID_SENDER_MARKERS = listOf(
    "ReportAdvertiserIDMutation",
    "app_new_install",
    "https://www.facebook.com/privacy_sandbox/mobile/register/source?tracking_data=",
)

private val PROVIDER_QUERY_PARAMS = listOf(
    "Landroid/net/Uri;",
    "[Ljava/lang/String;",
    "Ljava/lang/String;",
    "[Ljava/lang/String;",
    "Ljava/lang/String;",
)

// 1. Block ad telemetry & Advertising ID
@Suppress("unused")
val facebookBlockAdTelemetryPatch = patch(
    name = "Block ad telemetry & Advertising ID",
    description = "Stops AdsScreenshotController, AppInstallTracker, LatStatusJob, PrivacySandbox jobs, ad-ID mutation senders, and returns a null row from AttributionIdProvider.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var neutered = 0
        for (desc in AD_TELEMETRY_CLASSES) {
            neutered += neuterFacebookClassVoidMethods(desc, "blockAdTelemetry")
        }
        if (neutered == 0) {
            throw PatchException("Facebook Block Ad Telemetry: None of the verified ad telemetry classes matched.")
        }

        // Neuter single-match Advertising ID void senders
        for (marker in AD_ID_SENDER_MARKERS) {
            val matches = mutableListOf<Method>()
            classDefForEach { cd ->
                if (isClassDefFromZaxor(cd)) return@classDefForEach
                for (m in cd.methods) {
                    if (m.returnType == "V" && m.implementation != null && methodContainsString(m, marker)) {
                        matches += m
                    }
                }
            }
            val single = matches.singleOrNull() ?: continue
            val mut = findMutableFbMethod(single)
            if (mut.fbLocalRegisterCount() >= 1) {
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $HOOKS_CLASS->blockAdTelemetry()Z
                        move-result v0
                        if-eqz v0, :zaxor_orig_adid
                        return-void
                    """.trimIndent(),
                    ExternalLabel("zaxor_orig_adid", first),
                )
            }
        }

        // Return a clean single row of nulls from AttributionIdProvider$Impl.query when active
        classDefByOrNull(ATTRIBUTION_PROVIDER_DESC)?.let { cd ->
            val q = cd.methods.singleOrNull {
                it.returnType == "Landroid/database/Cursor;" &&
                    it.parameterTypes.map { p -> p.toString() } == PROVIDER_QUERY_PARAMS &&
                    it.implementation != null
            }
            if (q != null && q.fbLocalRegisterCount() >= 3) {
                val mut = findMutableFbMethod(q)
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $HOOKS_CLASS->blockAdTelemetry()Z
                        move-result v0
                        if-eqz v0, :zaxor_orig_attr_query
                        const-string v0, "aid"
                        const-string v1, "androidid"
                        const-string v2, "limit_tracking"
                        filled-new-array { v0, v1, v2 }, [Ljava/lang/String;
                        move-result-object v0
                        new-instance v1, Landroid/database/MatrixCursor;
                        invoke-direct { v1, v0 }, Landroid/database/MatrixCursor;-><init>([Ljava/lang/String;)V
                        const/4 v0, 0x0
                        filled-new-array { v0, v0, v0 }, [Ljava/lang/Object;
                        move-result-object v0
                        invoke-virtual { v1, v0 }, Landroid/database/MatrixCursor;->addRow([Ljava/lang/Object;)V
                        return-object v1
                    """.trimIndent(),
                    ExternalLabel("zaxor_orig_attr_query", first),
                )
            }
        }

        markFacebookFeatureApplied(FacebookFeatureId.BLOCK_AD_TELEMETRY)
    }
}

// 2. Block screenshot & recording detection
@Suppress("unused")
val facebookBlockScreenshotDetectionPatch = patch(
    name = "Block screenshot & recording detection",
    description = "Blocks Facebook's shared ScreenshotContentObserver and Android 14/15 screen-capture & screen-recording callbacks app-wide (API 26-safe).",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = 0
        val observerClass = classDefByOrNull(SCREENSHOT_OBSERVER_DESC)
        if (observerClass != null) {
            val onChange = observerClass.methods.singleOrNull {
                it.name == "onChange" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Z", "Landroid/net/Uri;") &&
                    it.implementation != null
            }
            if (onChange != null && onChange.fbLocalRegisterCount() >= 1) {
                val mut = findMutableFbMethod(onChange)
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $HOOKS_CLASS->blockScreenshotDetection()Z
                        move-result v0
                        if-eqz v0, :zaxor_orig_ss_obs
                        return-void
                    """.trimIndent(),
                    ExternalLabel("zaxor_orig_ss_obs", first),
                )
                hooked++
            }
        }

        // Reroute Android 14/15 capture & recording callbacks outside Zaxor classes (API-26-safe Object param!)
        val owners = linkedSetOf<String>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            val hasCall = cd.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val ref = insn.fbMethodRef()
                    ref != null && (
                        ref.name == "registerScreenCaptureCallback" ||
                            (ref.definingClass == "Landroid/view/WindowManager;" &&
                                (ref.name == "addScreenRecordingCallback" || ref.name == "removeScreenRecordingCallback"))
                        )
                } == true
            }
            if (hasCall) owners += cd.type
        }
        for (ownerType in owners) {
            val mutOwner = mutableClassDefBy(ownerType)
            for (m in mutOwner.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val sites = insns.withIndex().mapNotNull { (idx, insn) ->
                    val ref = insn.fbMethodRef() ?: return@mapNotNull null
                    val target = when {
                        ref.name == "registerScreenCaptureCallback" &&
                            ref.returnType == "V" &&
                            ref.parameterTypes.map { it.toString() } == listOf(
                                "Ljava/util/concurrent/Executor;",
                                "Landroid/app/Activity\$ScreenCaptureCallback;",
                            ) &&
                            (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) ->
                            "$HOOKS_CLASS->registerScreenCaptureCallback(Landroid/app/Activity;Ljava/util/concurrent/Executor;Ljava/lang/Object;)V"

                        ref.definingClass == "Landroid/view/WindowManager;" &&
                            ref.name == "addScreenRecordingCallback" &&
                            ref.returnType == "I" &&
                            ref.parameterTypes.map { it.toString() } == listOf(
                                "Ljava/util/concurrent/Executor;",
                                "Ljava/util/function/Consumer;",
                            ) &&
                            (insn.opcode == Opcode.INVOKE_INTERFACE || insn.opcode == Opcode.INVOKE_INTERFACE_RANGE) ->
                            "$HOOKS_CLASS->addScreenRecordingCallback(Landroid/view/WindowManager;Ljava/util/concurrent/Executor;Ljava/util/function/Consumer;)I"

                        ref.definingClass == "Landroid/view/WindowManager;" &&
                            ref.name == "removeScreenRecordingCallback" &&
                            ref.returnType == "V" &&
                            ref.parameterTypes.map { it.toString() } == listOf("Ljava/util/function/Consumer;") &&
                            (insn.opcode == Opcode.INVOKE_INTERFACE || insn.opcode == Opcode.INVOKE_INTERFACE_RANGE) ->
                            "$HOOKS_CLASS->removeScreenRecordingCallback(Landroid/view/WindowManager;Ljava/util/function/Consumer;)V"

                        else -> null
                    }
                    target?.let { Triple(idx, insn, it) }
                }
                for ((idx, insn, sig) in sites.asReversed()) {
                    val call = formatStaticInvokeCall(insn, sig) ?: continue
                    m.replaceInstruction(idx, call)
                    hooked++
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Facebook Block Screenshot Detection: No screenshot/recording callback sites matched.")
        }

        markFacebookFeatureApplied(FacebookFeatureId.BLOCK_SCREENSHOT_DETECTION)
    }
}

// 3. Sanitize shared links (strip tracking)
@Suppress("unused")
val facebookSanitizeSharingLinksPatch = patch(
    name = "Sanitize shared links (strip tracking)",
    description = "Unwraps l.facebook.com redirects and strips mibextid, extid, sfnsn, fbclid, and utm_* tracking parameters from copied or shared links.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val sanitizeTargets = linkedSetOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.returnType != "Ljava/lang/String;" || m.implementation == null) continue
                val params = m.parameterTypes.map { it.toString() }
                val isExternalTracker = params.size == 6 &&
                    params[0] == "Lcom/facebook/auth/usersession/FbUserSession;" &&
                    params[5] == "Z" &&
                    methodContainsString(m, "ExternalShareTracker")
                val isSfnsnAppender = AccessFlags.STATIC.isSet(m.accessFlags) &&
                    params == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
                    methodContainsString(m, "sfnsn")
                val isLiveShare = cd.type == LIVE_SHARE_DIALOG_MODEL_DESC &&
                    params.isEmpty() &&
                    methodContainsString(m, "sfnsn")
                if (isExternalTracker || isSfnsnAppender || isLiveShare) {
                    sanitizeTargets += m
                }
            }
        }

        var hookedReturns = 0
        for (stock in sanitizeTargets) {
            val mut = findMutableFbMethod(stock)
            hookedReturns += sanitizeStringReturns(mut)
        }
        if (hookedReturns == 0) {
            throw PatchException("Facebook Sanitize Sharing Links: No share URL builder methods matched.")
        }

        markFacebookFeatureApplied(FacebookFeatureId.SANITIZE_SHARING_LINKS)
    }
}

/**
 * Branch-target-safe return sanitizer: replaces `return-object vR` at `idx` with `invoke-static/range`
 * and re-emits `move-result-object` + `return-object` after it so any branch jumping to `idx` enters our hook!
 */
private fun sanitizeStringReturns(method: MutableMethod): Int {
    val insns = method.instructions.toList()
    val retSites = insns.withIndex().filter { (_, i) -> i.opcode == Opcode.RETURN_OBJECT }
    for ((idx, insn) in retSites.asReversed()) {
        val reg = (insn as OneRegisterInstruction).registerA
        method.replaceInstruction(
            idx,
            "invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->sanitizeSharedUrl(Ljava/lang/String;)Ljava/lang/String;",
        )
        method.addInstruction(idx + 1, "move-result-object v$reg")
        method.addInstruction(idx + 2, "return-object v$reg")
    }
    return retSites.size
}

// 4. Open web links in external browser
@Suppress("unused")
val facebookOpenLinksExternallyPatch = patch(
    name = "Open web links in external browser",
    description = "Redirects external web links launched in BrowserLiteDIActivity & BrowserLiteActivity directly to Android's default browser with tracking removed.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val browserDescs = listOf(BROWSER_LITE_DI_DESC, BROWSER_LITE_ORIG_DESC)
        var hooked = 0
        for (desc in browserDescs) {
            val cd = classDefByOrNull(desc) ?: continue
            val mut = mutableClassDefBy(cd.type)
            val onCreate = mut.methods.singleOrNull {
                it.name == "onCreate" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/os/Bundle;") &&
                    it.implementation != null
            }
            if (onCreate != null && hookBrowserRedirect(onCreate, intentFromActivity = true)) hooked++

            val onNewIntent = mut.methods.singleOrNull {
                it.name == "onNewIntent" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Intent;") &&
                    it.implementation != null
            }
            if (onNewIntent != null && hookBrowserRedirect(onNewIntent, intentFromActivity = false)) hooked++
        }
        if (hooked == 0) {
            throw PatchException("Facebook Open Links Externally: No BrowserLite activity lifecycle methods were hooked.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.OPEN_LINKS_EXTERNALLY)
    }
}

private fun collectTouchedRegisters(insns: List<Instruction>): Set<Int> {
    val used = hashSetOf<Int>()
    for (insn in insns) {
        when (insn) {
            is ThreeRegisterInstruction -> {
                used += insn.registerA; used += insn.registerA + 1
                used += insn.registerB; used += insn.registerB + 1
                used += insn.registerC; used += insn.registerC + 1
            }
            is TwoRegisterInstruction -> {
                used += insn.registerA; used += insn.registerA + 1
                used += insn.registerB; used += insn.registerB + 1
            }
            is OneRegisterInstruction -> {
                used += insn.registerA; used += insn.registerA + 1
            }
            is FiveRegisterInstruction -> {
                val regs = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                for (r in regs.take(insn.registerCount)) used += r
            }
            is RegisterRangeInstruction -> {
                for (r in insn.startRegister until (insn.startRegister + insn.registerCount)) used += r
            }
        }
    }
    return used
}

private fun hookBrowserRedirect(method: MutableMethod, intentFromActivity: Boolean): Boolean {
    val insns = method.instructions.toList()
    val superIdx = insns.indexOfFirst { insn ->
        (insn.opcode == Opcode.INVOKE_SUPER || insn.opcode == Opcode.INVOKE_SUPER_RANGE) &&
            insn.fbMethodRef()?.name == method.name
    }
    if (superIdx < 0) return false
    val locals = method.fbLocalRegisterCount()
    if (locals < 1) return false

    val injectIdx = superIdx + 1
    if (injectIdx >= insns.size) return false

    val touchedBefore = collectTouchedRegisters(insns.take(superIdx + 1))
    val freeReg = (0 until minOf(locals, 256)).firstOrNull { it !in touchedBefore }
        ?: if (insns[injectIdx].opcode == Opcode.RETURN_VOID) 0 else return false

    val firstAfter = method.getInstruction(injectIdx)
    if (intentFromActivity) {
        method.addInstructionsWithLabels(
            injectIdx,
            """
                invoke-static/range { p0 .. p0 }, $HOOKS_CLASS->redirectExternalBrowser(Landroid/app/Activity;)Z
                move-result v$freeReg
                if-eqz v$freeReg, :zaxor_browser_stay
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_browser_stay", firstAfter),
        )
    } else {
        method.addInstructionsWithLabels(
            injectIdx,
            """
                invoke-static/range { p0 .. p1 }, $HOOKS_CLASS->redirectExternalBrowser(Landroid/app/Activity;Landroid/content/Intent;)Z
                move-result v$freeReg
                if-eqz v$freeReg, :zaxor_browser_stay_new
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_browser_stay_new", firstAfter),
        )
    }
    return true
}

// 5. Allow screenshots on restricted screens (1-for-1 IPUT replacement, zero VerifyError risk)
@Suppress("unused")
val facebookAllowScreenshotsPatch = patch(
    name = "Allow screenshots on restricted screens",
    description = "Clears Facebook-imposed FLAG_SECURE window restrictions when enabled (never overrides your own X0R Recents Shield, opt-in).",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val windowDesc = "Landroid/view/Window;"
        val lpDesc = "Landroid/view/WindowManager\$LayoutParams;"
        val owners = linkedSetOf<String>()

        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            val hits = cd.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val mref = insn.fbMethodRef()
                    val isWinCall = mref != null && mref.definingClass == windowDesc && mref.returnType == "V" &&
                        (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ((mref.name == "addFlags" && mref.parameterTypes.map { it.toString() } == listOf("I")) ||
                            (mref.name == "setFlags" && mref.parameterTypes.map { it.toString() } == listOf("I", "I")))
                    val fref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    val isLpWrite = insn.opcode == Opcode.IPUT &&
                        fref != null && fref.definingClass == lpDesc && fref.name == "flags" && fref.type == "I"
                    isWinCall || isLpWrite
                } == true
            }
            if (hits) owners += cd.type
        }

        var hooked = 0
        for (ownerType in owners) {
            val mutOwner = mutableClassDefBy(ownerType)
            for (m in mutOwner.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val sites = insns.withIndex().mapNotNull { (idx, insn) ->
                    val mref = insn.fbMethodRef()
                    if (mref != null && mref.definingClass == windowDesc && mref.returnType == "V" &&
                        (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE)
                    ) {
                        val sig = when (mref.name + mref.parameterTypes.joinToString("", "(", ")")) {
                            "addFlags(I)" -> "$HOOKS_CLASS->addWindowFlags(${windowDesc}I)V"
                            "setFlags(II)" -> "$HOOKS_CLASS->setWindowFlags(${windowDesc}II)V"
                            else -> null
                        }
                        if (sig != null) return@mapNotNull Triple(idx, insn, sig)
                    }
                    val fref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    if (insn.opcode == Opcode.IPUT && fref != null && fref.definingClass == lpDesc &&
                        fref.name == "flags" && fref.type == "I"
                    ) {
                        return@mapNotNull Triple(idx, insn, "IPUT_LP_FLAGS")
                    }
                    null
                }
                for ((idx, insn, action) in sites.asReversed()) {
                    if (action == "IPUT_LP_FLAGS") {
                        val write = insn as TwoRegisterInstruction
                        // 1-for-1 replacement: preserves vA type & branch targets with zero VerifyError risk
                        m.replaceInstruction(
                            idx,
                            "invoke-static { v${write.registerB}, v${write.registerA} }, $HOOKS_CLASS->setLayoutParamsFlags(${lpDesc}I)V",
                        )
                        hooked++
                    } else {
                        val call = formatStaticInvokeCall(insn, action) ?: continue
                        m.replaceInstruction(idx, call)
                        hooked++
                    }
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Facebook Allow Screenshots: No Window flag or LayoutParams.flags sites matched.")
        }

        markFacebookFeatureApplied(FacebookFeatureId.ALLOW_SCREENSHOTS)
    }
}
