// patches/src/main/kotlin/app/zaxor/patches/facebook/system/FacebookSystemSupersetPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 4 Wave M System & Appearance Superset patches for Facebook X0R
// Adapted from SysAdminDoc/HushFacebook (GPL-3.0) with zero hardcoded Redex class names.

package app.zaxor.patches.facebook.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_SYSTEM
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.SUPERSET_HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.currentFacebookState
import app.zaxor.patches.facebook.shared.fbLocalRegisterCount
import app.zaxor.patches.facebook.shared.fbMethodRef
import app.zaxor.patches.facebook.shared.fbParamRegisterName
import app.zaxor.patches.facebook.shared.findMutableFbMethod
import app.zaxor.patches.facebook.shared.formatStaticInvokeCall
import app.zaxor.patches.facebook.shared.isClassDefFromZaxor
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import app.zaxor.patches.facebook.shared.methodContainsString
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Element

// ==================== 1. Turn Off Haptics ====================

@Suppress("unused")
val facebookTurnOffHapticsPatch = patch(
    name = "Turn off haptics",
    description = "Silences Facebook's in-app View haptic feedback and Vibrator effect pulses while preserving system keyboard and phone vibrations.",
    default = false,
) {
    category(CATEGORY_SYSTEM)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val viewDesc = "Landroid/view/View;"
        val vibDesc = "Landroid/os/Vibrator;"
        val effDesc = "Landroid/os/VibrationEffect;"
        val attrDesc = "Landroid/os/VibrationAttributes;"

        fun rewriteTarget(insn: Instruction): String? {
            if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
            val ref = insn.fbMethodRef() ?: return null
            val sig = ref.name + ref.parameterTypes.joinToString("", "(", ")") + ref.returnType
            return when (ref.definingClass) {
                viewDesc -> when (sig) {
                    "performHapticFeedback(I)Z" -> "$SUPERSET_HOOKS_CLASS->performHapticFeedback(${viewDesc}I)Z"
                    "performHapticFeedback(II)Z" -> "$SUPERSET_HOOKS_CLASS->performHapticFeedback(${viewDesc}II)Z"
                    else -> null
                }
                vibDesc -> when (sig) {
                    "vibrate($effDesc)V" -> "$SUPERSET_HOOKS_CLASS->vibrateEffect($vibDesc$effDesc)V"
                    "vibrate($effDesc$attrDesc)V" -> "$SUPERSET_HOOKS_CLASS->vibrateEffectWithAttributes($vibDesc${effDesc}Ljava/lang/Object;)V"
                    else -> null
                }
                else -> null
            }
        }

        val owners = linkedSetOf<String>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.methods.any { m -> m.implementation?.instructions?.any { rewriteTarget(it) != null } == true }) {
                owners += cd.type
            }
        }

        var viewCount = 0
        var vibCount = 0
        for (type in owners) {
            val mutClass = mutableClassDefBy(type)
            for (m in mutClass.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val sites = insns.withIndex().mapNotNull { (idx, insn) ->
                    rewriteTarget(insn)?.let { Triple(idx, insn, it) }
                }
                for ((idx, insn, targetSig) in sites.asReversed()) {
                    val call = formatStaticInvokeCall(insn, targetSig)
                        ?: throw PatchException("Facebook Turn Off Haptics: Unsupported haptic invoke form in $type->${m.name}.")
                    m.replaceInstruction(idx, call)
                    if (targetSig.contains("vibrateEffect")) vibCount++ else viewCount++
                }
            }
        }

        if (viewCount == 0) throw PatchException("Facebook Turn Off Haptics: Found 0 View.performHapticFeedback sites.")
        if (vibCount == 0) throw PatchException("Facebook Turn Off Haptics: Found 0 Vibrator.vibrate(VibrationEffect) sites.")

        markFacebookFeatureApplied(FacebookFeatureId.TURN_OFF_HAPTICS)
    }
}

// ==================== 2. Use System Emoji ====================

@Suppress("unused")
val facebookUseSystemEmojiPatch = patch(
    name = "Use the phone's emoji",
    description = "Renders text and chat emoji using your device's system emoji font instead of Meta's bundled typeface and remote big-emoji PNGs.",
    default = false,
) {
    category(CATEGORY_SYSTEM)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val forceSystemFlag = "fb.e2e.force_system_emoji_font"
        val providerMarker = "FacebookEmojiTypefaceProviderImpl"
        val remoteBase = "https://www.facebook.com/images/mobileemoji"
        val typefaceDesc = "Landroid/graphics/Typeface;"
        val stringDesc = "Ljava/lang/String;"

        val providers = mutableListOf<Method>()
        val urlMakers = mutableListOf<Method>()

        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null) continue
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == typefaceDesc &&
                    methodContainsString(m, forceSystemFlag) &&
                    methodContainsString(m, providerMarker)
                ) {
                    providers += m
                }
                val params = m.parameterTypes.map { it.toString() }
                if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == stringDesc &&
                    params.size == 4 &&
                    params[0] == stringDesc &&
                    params[2] == stringDesc &&
                    params[3] == "I" &&
                    methodContainsString(m, remoteBase)
                ) {
                    urlMakers += m
                }
            }
        }

        val provider = providers.singleOrNull()
            ?: throw PatchException("Facebook Use System Emoji: Expected 1 emoji typeface provider, found ${providers.size}.")
        val urlMaker = urlMakers.singleOrNull()
            ?: throw PatchException("Facebook Use System Emoji: Expected 1 remote emoji URL maker, found ${urlMakers.size}.")

        val mutProvider = findMutableFbMethod(provider)
        if (mutProvider.fbLocalRegisterCount() < 1) {
            throw PatchException("Facebook Use System Emoji: Typeface provider lacks 1 local register.")
        }
        val firstProv = mutProvider.getInstruction(0)
        mutProvider.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $SUPERSET_HOOKS_CLASS->systemEmojiTypeface()$typefaceDesc
                move-result-object v0
                if-eqz v0, :zaxor_emoji_meta
                return-object v0
            """.trimIndent(),
            ExternalLabel("zaxor_emoji_meta", firstProv),
        )

        val mutMaker = findMutableFbMethod(urlMaker)
        if (mutMaker.fbLocalRegisterCount() < 1) {
            throw PatchException("Facebook Use System Emoji: URL maker lacks 1 local register.")
        }
        val firstMaker = mutMaker.getInstruction(0)
        mutMaker.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $SUPERSET_HOOKS_CLASS->skipRemoteEmojiUrl()Z
                move-result v0
                if-eqz v0, :zaxor_emoji_url_meta
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
            ExternalLabel("zaxor_emoji_url_meta", firstMaker),
        )

        markFacebookFeatureApplied(FacebookFeatureId.USE_SYSTEM_EMOJI)
    }
}

// ==================== 3. Stop Update Prompts ====================

@Suppress("unused")
val facebookStopUpdatePromptsPatch = patch(
    name = "Stop update prompts",
    description = "Blocks Facebook's in-app update prompts, Meta App Manager force-sync pushes, and chat app_max_version update nags.",
    default = true,
) {
    category(CATEGORY_SYSTEM)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val ctxFilterDesc = "Lcom/facebook/quickpromotion/model/QuickPromotionDefinition\$ContextualFilter;"
        val promoDefDesc = "Lcom/facebook/quickpromotion/model/QuickPromotionDefinition;"
        val dispatcherDesc = "Lcom/facebook/messaging/quickpromotion/filter/QPFilterDispatcher;"
        val evalParams = listOf(
            "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/Long;",
            "Ljava/lang/Double;", "Ljava/lang/Boolean;", "Ljava/util/Map;",
        )

        val cellularFilters = mutableListOf<Method>()
        val ownershipFilters = mutableListOf<Method>()
        val forceSyncHandlers = mutableListOf<Method>()

        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || AccessFlags.STATIC.isSet(m.accessFlags)) continue
                val params = m.parameterTypes.map { it.toString() }
                if (m.returnType == "Z" && params == listOf(ctxFilterDesc, promoDefDesc)) {
                    if (methodContainsString(m, "latest_version_available") &&
                        methodContainsString(m, "com.facebook.oxygen.appmanager.updatesovercellular.UpdatesOverCellularProvider")
                    ) {
                        cellularFilters += m
                    }
                    if (methodContainsString(m, "update_ownership_needed") &&
                        methodContainsString(m, "com.facebook.oxygen.appmanager.updateownership.UpdateOwnershipProvider")
                    ) {
                        ownershipFilters += m
                    }
                } else if (m.returnType == "V" &&
                    params.size == 6 &&
                    params[0] == "Landroid/content/Context;" &&
                    params[1] == "Lcom/facebook/auth/usersession/FbUserSession;" &&
                    params[2] == "Lcom/facebook/push/constants/PushProperty;" &&
                    params[5] == "Lcom/facebook/pushlite/model/PushInfraMetaData;" &&
                    methodContainsString(m, "AppManager doesn't support forceSync") &&
                    methodContainsString(m, "oxygen_preloads_force_sync_success")
                ) {
                    forceSyncHandlers += m
                }
            }
        }

        val cellular = cellularFilters.singleOrNull()
            ?: throw PatchException("Facebook Stop Update Prompts: Expected 1 cellular update filter, found ${cellularFilters.size}.")
        val ownership = ownershipFilters.singleOrNull()
            ?: throw PatchException("Facebook Stop Update Prompts: Expected 1 ownership update filter, found ${ownershipFilters.size}.")
        val forceSync = forceSyncHandlers.singleOrNull()
            ?: throw PatchException("Facebook Stop Update Prompts: Expected 1 AppManager force-sync handler, found ${forceSyncHandlers.size}.")
        val evaluator = classDefByOrNull(dispatcherDesc)?.methods?.singleOrNull { m ->
            m.name == "evaluateQPFilter" &&
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "I" &&
                m.implementation != null &&
                m.parameterTypes.map { it.toString() } == evalParams &&
                methodContainsString(m, "app_max_version")
        } ?: throw PatchException("Facebook Stop Update Prompts: Expected 1 QPFilterDispatcher.evaluateQPFilter.")

        for (filter in listOf(cellular, ownership)) {
            val mut = findMutableFbMethod(filter)
            if (mut.fbLocalRegisterCount() < 1) {
                throw PatchException("Facebook Stop Update Prompts: ${mut.definingClass}->${mut.name} lacks 1 local register.")
            }
            val first = mut.getInstruction(0)
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $SUPERSET_HOOKS_CLASS->blockUpdatePrompt()Z
                    move-result v0
                    if-eqz v0, :zaxor_upd_allow
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_upd_allow", first),
            )
        }

        val mutSync = findMutableFbMethod(forceSync)
        if (mutSync.fbLocalRegisterCount() < 1) {
            throw PatchException("Facebook Stop Update Prompts: Force-sync handler lacks 1 local register.")
        }
        val firstSync = mutSync.getInstruction(0)
        mutSync.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $SUPERSET_HOOKS_CLASS->blockUpdatePrompt()Z
                move-result v0
                if-eqz v0, :zaxor_sync_allow
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_sync_allow", firstSync),
        )

        val mutEval = findMutableFbMethod(evaluator)
        if (mutEval.fbLocalRegisterCount() < 1) {
            throw PatchException("Facebook Stop Update Prompts: evaluateQPFilter lacks 1 local register.")
        }
        val filterNameReg = mutEval.fbParamRegisterName(0)
        val firstEval = mutEval.getInstruction(0)
        mutEval.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { $filterNameReg .. $filterNameReg }, $SUPERSET_HOOKS_CLASS->blockVersionCeilingFilter(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :zaxor_eval_allow
                const/4 v0, 0x2
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_eval_allow", firstEval),
        )

        markFacebookFeatureApplied(FacebookFeatureId.STOP_UPDATE_PROMPTS)
    }
}

// ==================== 4. Disable Play Store Updates ====================

private val disablePlayStoreUpdatesResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.getElementsByTagName("manifest").item(0) as? Element
                ?: throw PatchException("Facebook Disable Play Store Updates: Missing <manifest> element.")
            val raw = manifest.getAttribute("android:versionCode").toIntOrNull()
                ?: throw PatchException("Facebook Disable Play Store Updates: Missing integer android:versionCode.")
            currentFacebookState().originalVersionCode = raw
            manifest.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
        }
    }
}

@Suppress("unused")
val facebookDisablePlayStoreUpdatesPatch = patch(
    name = "Disable Play Store updates",
    description = "Raises manifest versionCode to Int.MAX_VALUE so Google Play never offers conflicting updates while restoring the real versionCode inside Facebook (opt-in).",
    default = false,
) {
    category(CATEGORY_SYSTEM)
    dependsOn(facebookSettingsMenuPatch, disablePlayStoreUpdatesResourcePatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        markFacebookFeatureApplied(FacebookFeatureId.DISABLE_PLAY_STORE_UPDATES)
    }

    finalize {
        val origCode = currentFacebookState().originalVersionCode
        if (origCode <= 0) {
            throw PatchException("Facebook Disable Play Store Updates: Original android:versionCode was not captured.")
        }

        val stub = mutableClassDefBy(SUPERSET_HOOKS_CLASS).methods.singleOrNull {
            it.name == "originalVersionCode" && it.returnType == "I" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("Facebook Disable Play Store Updates: Missing originalVersionCode()I stub.")
        stub.addInstructions(
            0,
            """
                const v0, $origCode
                return v0
            """.trimIndent(),
        )

        val vcField = "Landroid/content/pm/PackageInfo;->versionCode:I"
        val longVcSig = "Landroid/content/pm/PackageInfo;->getLongVersionCode()J"
        val getRealInt = "$SUPERSET_HOOKS_CLASS->getRealVersionCode(Landroid/content/pm/PackageInfo;)I"
        val getRealLong = "$SUPERSET_HOOKS_CLASS->getRealLongVersionCode(Landroid/content/pm/PackageInfo;)J"

        val readerTypes = linkedSetOf<String>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            val hits = cd.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.IGET && (insn as ReferenceInstruction).reference.toString() == vcField) ||
                        ((insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                            (insn as ReferenceInstruction).reference.toString() == longVcSig)
                } == true
            }
            if (hits) readerTypes += cd.type
        }

        for (type in readerTypes) {
            val mutClass = mutableClassDefBy(type)
            for (m in mutClass.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (idx in insns.indices.reversed()) {
                    val insn = insns[idx]
                    if (insn.opcode == Opcode.IGET && (insn as ReferenceInstruction).reference.toString() == vcField) {
                        val read = insn as TwoRegisterInstruction
                        m.addInstruction(idx + 1, "move-result v${read.registerA}")
                        m.replaceInstruction(
                            idx,
                            "invoke-static/range { v${read.registerB} .. v${read.registerB} }, $getRealInt",
                        )
                    } else if ((insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        (insn as ReferenceInstruction).reference.toString() == longVcSig &&
                        insns.getOrNull(idx + 1)?.opcode == Opcode.MOVE_RESULT_WIDE
                    ) {
                        val reg = when (insn) {
                            is FiveRegisterInstruction -> insn.registerC
                            is RegisterRangeInstruction -> insn.startRegister
                            else -> continue
                        }
                        m.replaceInstruction(idx, "invoke-static/range { v$reg .. v$reg }, $getRealLong")
                    }
                }
            }
        }
    }
}
