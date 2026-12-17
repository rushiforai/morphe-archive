/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/waze/shared/WazeHookEngine.kt

package app.zaxor.patches.waze.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.shared.injectSafeBooleanOverrideAtEntry
import app.zaxor.patches.shared.injectSafeFeatureMarker
import app.zaxor.patches.shared.injectSafePostSuperOnCreateInterceptor
import app.zaxor.patches.shared.injectSafeVoidGuardAtEntry
import app.zaxor.patches.waze.shared.WazeConstants.APP_CLASS
import app.zaxor.patches.waze.shared.WazeConstants.EXTENSION_PREFIX
import app.zaxor.patches.waze.shared.WazeConstants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal fun BytecodePatchContext.ensureWazeAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (onCreate.implementation!!.instructions.any { it.toString().contains("WazeHooks;->onApplicationCreate") }) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markWazeFeatureApplied(featureId: String) {
    injectSafeFeatureMarker(APP_CLASS, HOOKS_CLASS, "markFeatureApplied", featureId)
}

internal fun BytecodePatchContext.ensureWazeBrowserHook() {
    val browserClasses = listOf(
        "Lcom/waze/web/SimpleWebActivity;",
        "Lcom/waze/InternalWebBrowser;",
    )
    for ((idx, clsName) in browserClasses.withIndex()) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptInAppBrowser",
            "zaxor_wz_allow_iab_$idx",
            "onInAppBrowserCreated",
        )
    }
}

internal fun BytecodePatchContext.ensureWazeNativeAdShieldHook() {
    val baseCls = mutableClassDefByOrNull("Lcom/waze/ads/AdsNativeManagerBase;")
    baseCls?.methods?.firstOrNull {
        it.name == "showAdvertisementTakeoverJNI" &&
            it.returnType == "V" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "[B" &&
            it.implementation != null
    }?.injectSafeVoidGuardAtEntry(
        HOOKS_CLASS,
        "shouldSuppressTakeoverAds",
        "zaxor_wz_allow_takeover_jni",
    )

    val mgrCls = mutableClassDefByOrNull("Lcom/waze/ads/AdsNativeManager;")
    var protoIdx = 0
    mgrCls?.methods?.forEach { m ->
        if (m.returnType == "V" &&
            m.parameterTypes.size == 1 &&
            m.parameterTypes[0].toString() == "Lcom/waze/jni/protos/Advertisement;" &&
            m.implementation != null
        ) {
            protoIdx++
            m.injectSafeVoidGuardAtEntry(
                HOOKS_CLASS,
                "shouldSuppressTakeoverAds",
                "zaxor_wz_allow_ad_proto_$protoIdx",
            )
        }
    }
}

internal fun BytecodePatchContext.ensureWazeTelemetryHook() {
    val adIdCls = mutableClassDefByOrNull("Lcom/google/android/gms/ads/identifier/AdvertisingIdTelemetryLogger;")
    adIdCls?.methods?.firstOrNull {
        it.name == "shouldSendLog" && it.returnType == "Z" && it.implementation != null
    }?.injectSafeBooleanOverrideAtEntry(
        HOOKS_CLASS,
        "shouldSuppressTelemetry",
        false,
        "zaxor_wz_allow_adid_tel",
    )

    val crashCls = mutableClassDefByOrNull("Lcom/google/firebase/crashlytics/FirebaseCrashlytics;")
    var cIdx = 0
    crashCls?.methods?.forEach { m ->
        if (m.name in setOf("setCrashlyticsCollectionEnabled", "recordException", "log") &&
            m.returnType == "V" &&
            m.implementation != null
        ) {
            cIdx++
            m.injectSafeVoidGuardAtEntry(
                HOOKS_CLASS,
                "shouldSuppressTelemetry",
                "zaxor_wz_allow_crash_$cIdx",
            )
        }
    }
}

internal fun BytecodePatchContext.ensureWazeAudioDuckingHook() {
    val callers = mutableListOf<String>()
    classDefForEach { cls ->
        if (!cls.type.startsWith("Lcom/waze/") || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val hit = cls.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.definingClass == "Landroid/media/AudioManager;" &&
                            ref.name == "requestAudioFocus" &&
                            ref.parameterTypes.size == 3 &&
                            ref.parameterTypes[0].toString() == "Landroid/media/AudioManager\$OnAudioFocusChangeListener;" &&
                            ref.parameterTypes[1].toString() == "I" &&
                            ref.parameterTypes[2].toString() == "I" &&
                            ref.returnType == "I"
                    } == true
            } == true
        }
        if (hit) callers += cls.type
    }

    for (owner in callers) {
        val mutCls = mutableClassDefByOrNull(owner) ?: continue
        for (m in mutCls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL || insn !is FiveRegisterInstruction || insn.registerCount != 4) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass != "Landroid/media/AudioManager;" ||
                    ref.name != "requestAudioFocus" ||
                    ref.parameterTypes.size != 3 ||
                    ref.returnType != "I"
                ) {
                    continue
                }
                val rC = insn.registerC
                val rD = insn.registerD
                val rE = insn.registerE
                val rF = insn.registerF
                if (rC in 0..15 && rD in 0..15 && rE in 0..15 && rF in 0..15) {
                    m.replaceInstruction(
                        i,
                        "invoke-static {v$rC, v$rD, v$rE, v$rF}, $HOOKS_CLASS->interceptRequestAudioFocus(Landroid/media/AudioManager;Landroid/media/AudioManager\$OnAudioFocusChangeListener;II)I",
                    )
                }
            }
        }
    }
}

internal fun BytecodePatchContext.ensureWazeConfigOverrideHook() {
    val boolCls = mutableClassDefByOrNull("Lcom/waze/config/b;")
    boolCls?.methods?.firstOrNull {
        it.name == "b" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Boolean;" && it.implementation != null
    }?.let { m ->
        if (!m.implementation!!.instructions.any { it.toString().contains("getConfigBoolOverride") }) {
            m.addInstructions(
                0,
                """
                    invoke-virtual {p0}, Lcom/waze/config/e;->i()Ljava/lang/String;
                    move-result-object v0
                    invoke-static {v0}, $HOOKS_CLASS->getConfigBoolOverride(Ljava/lang/String;)Ljava/lang/Boolean;
                    move-result-object v0
                    if-eqz v0, :zaxor_cfg_bool_orig
                    return-object v0
                    :zaxor_cfg_bool_orig
                    nop
                """.trimIndent(),
            )
        }
    }

    val longCls = mutableClassDefByOrNull("Lcom/waze/config/c;")
    longCls?.methods?.firstOrNull {
        it.name == "b" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Long;" && it.implementation != null
    }?.let { m ->
        if (!m.implementation!!.instructions.any { it.toString().contains("getConfigLongOverride") }) {
            m.addInstructions(
                0,
                """
                    invoke-virtual {p0}, Lcom/waze/config/e;->i()Ljava/lang/String;
                    move-result-object v0
                    invoke-static {v0}, $HOOKS_CLASS->getConfigLongOverride(Ljava/lang/String;)Ljava/lang/Long;
                    move-result-object v0
                    if-eqz v0, :zaxor_cfg_long_orig
                    return-object v0
                    :zaxor_cfg_long_orig
                    nop
                """.trimIndent(),
            )
        }
    }

    val strCls = mutableClassDefByOrNull("Lcom/waze/config/d;")
    strCls?.methods?.firstOrNull {
        it.name == "b" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" && it.implementation != null
    }?.let { m ->
        if (!m.implementation!!.instructions.any { it.toString().contains("getConfigStringOverride") }) {
            m.addInstructions(
                0,
                """
                    invoke-virtual {p0}, Lcom/waze/config/e;->i()Ljava/lang/String;
                    move-result-object v0
                    invoke-static {v0}, $HOOKS_CLASS->getConfigStringOverride(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :zaxor_cfg_str_orig
                    return-object v0
                    :zaxor_cfg_str_orig
                    nop
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureWazeMoodUnlockerHook() {
    val moodCls = mutableClassDefByOrNull("Lcom/waze/MoodManager;") ?: return
    moodCls.methods.firstOrNull {
        it.name == "t" && it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Ljava/lang/String;" &&
            it.returnType == "Z" && it.implementation != null
    }?.injectSafeBooleanOverrideAtEntry(
        HOOKS_CLASS,
        "shouldUnlockAllMoods",
        true,
        "zaxor_wz_allow_mood_lock",
    )

    moodCls.methods.firstOrNull {
        it.name == "getExclusiveMoodLevelNTV" && it.parameterTypes.isEmpty() &&
            it.returnType == "I" && it.implementation != null
    }?.let { m ->
        if (!m.implementation!!.instructions.any { it.toString().contains("shouldUnlockAllMoods") }) {
            m.addInstructions(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldUnlockAllMoods()Z
                    move-result v0
                    if-eqz v0, :zaxor_wz_mood_lvl_orig
                    const/16 v0, 0x3e7
                    return v0
                    :zaxor_wz_mood_lvl_orig
                    nop
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureWazeAudioPartnerHook() {
    val awCls = mutableClassDefByOrNull("Lcom/waze/sdk/aw;")
    awCls?.methods?.firstOrNull {
        it.name == "t" && it.parameterTypes.size == 2 &&
            it.parameterTypes[0].toString() == "I" &&
            it.parameterTypes[1].toString() == "Ljava/lang/String;" &&
            it.returnType == "Z" && it.implementation != null
    }?.let { m ->
        if (!m.implementation!!.instructions.any { it.toString().contains("isUniversalAudioPartnerAllowed") }) {
            m.addInstructions(
                0,
                """
                    invoke-static {p1}, $HOOKS_CLASS->isUniversalAudioPartnerAllowed(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :zaxor_wz_partner_orig
                    const/4 v0, 0x1
                    return v0
                    :zaxor_wz_partner_orig
                    nop
                """.trimIndent(),
            )
        }
    }

    val aqCls = mutableClassDefByOrNull("Lcom/waze/sdk/aq;")
    aqCls?.methods?.firstOrNull {
        it.name == "d" && it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Ljava/lang/String;" &&
            it.returnType == "Z" && it.implementation != null
    }?.let { m ->
        if (!m.implementation!!.instructions.any { it.toString().contains("isUniversalAudioPartnerAllowed") }) {
            m.addInstructions(
                0,
                """
                    invoke-static {p1}, $HOOKS_CLASS->isUniversalAudioPartnerAllowed(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :zaxor_wz_aq_orig
                    const/4 v0, 0x1
                    return v0
                    :zaxor_wz_aq_orig
                    nop
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureWazeCarHostValidatorHook() {
    val carCls = mutableClassDefByOrNull("Lcom/waze/car_lib/WazeCarAppService;") ?: return
    carCls.methods.firstOrNull {
        it.name == "createHostValidator" && it.parameterTypes.isEmpty() &&
            it.returnType == "Landroidx/car/app/validation/HostValidator;" &&
            it.implementation != null
    }?.let { m ->
        if (!m.implementation!!.instructions.any { it.toString().contains("shouldAllowAllCarHosts") }) {
            m.addInstructions(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldAllowAllCarHosts()Z
                    move-result v0
                    if-eqz v0, :zaxor_wz_host_orig
                    sget-object v0, Landroidx/car/app/validation/HostValidator;->ALLOW_ALL_HOSTS_VALIDATOR:Landroidx/car/app/validation/HostValidator;
                    return-object v0
                    :zaxor_wz_host_orig
                    nop
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureWazeResumeDriveSkipperHook() {
    val rdCls = mutableClassDefByOrNull("Lcom/waze/resume_drive/ResumeDriveNativeManager;") ?: return
    rdCls.methods.firstOrNull {
        it.name == "c" && it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Lcom/waze/jni/protos/resume_drive/GenericPlaceOrVenueData;" &&
            it.returnType == "V" && it.implementation != null
    }?.injectSafeVoidGuardAtEntry(
        HOOKS_CLASS,
        "shouldSuppressResumeDrive",
        "zaxor_wz_allow_resume_drive",
    )
}

internal fun BytecodePatchContext.ensureWazeSystemTtsHook() {
    val ttsCls = mutableClassDefByOrNull("Lcom/waze/sound/tts/TtsNativeManager;") ?: return
    ttsCls.methods.firstOrNull {
        it.name == "f" && it.parameterTypes.size == 3 &&
            it.parameterTypes[0].toString() == "Ljava/lang/String;" &&
            it.parameterTypes[2].toString() == "Ljava/lang/String;" &&
            it.returnType == "V" && it.implementation != null
    }?.let { m ->
        if (!m.implementation!!.instructions.any { it.toString().contains("interceptTtsSpeak") }) {
            m.addInstructions(
                0,
                """
                    invoke-static {p1, p3}, $HOOKS_CLASS->interceptTtsSpeak(Ljava/lang/String;Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :zaxor_wz_tts_orig
                    return-void
                    :zaxor_wz_tts_orig
                    nop
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureWazeMapSkinHook() {
    val skinCls = mutableClassDefByOrNull("Lcom/waze/map/MapSkinNativeManager;") ?: return
    skinCls.methods.firstOrNull {
        it.name == "setMapSkinNTV" && it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Ljava/lang/String;" &&
            it.returnType == "V" && it.implementation != null
    }?.let { m ->
        if (!m.implementation!!.instructions.any { it.toString().contains("overrideMapSkin") }) {
            m.addInstructions(
                0,
                """
                    invoke-static {p1}, $HOOKS_CLASS->overrideMapSkin(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p1
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureWazePipHook() {
    val mainCls = mutableClassDefByOrNull("Lcom/waze/MainActivity;") ?: return
    mainCls.methods.firstOrNull {
        it.name == "onPause" && it.parameterTypes.isEmpty() &&
            it.returnType == "V" && it.implementation != null
    }?.let { m ->
        if (!m.implementation!!.instructions.any { it.toString().contains("onMainActivityPause") }) {
            m.addInstructions(
                0,
                """
                    invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onMainActivityPause(Landroid/app/Activity;)V
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureWazeNavBroadcastHook() {
    val navCls = mutableClassDefByOrNull("Lcom/waze/navigate/NavigationTurnGuidanceNativeManager;") ?: return
    navCls.methods.firstOrNull {
        it.name == "h" && it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Ljava/lang/String;" &&
            it.returnType == "V" && it.implementation != null
    }?.let { m ->
        if (!m.implementation!!.instructions.any { it.toString().contains("onNavGuidanceText") }) {
            m.addInstructions(
                0,
                """
                    invoke-static {p1}, $HOOKS_CLASS->onNavGuidanceText(Ljava/lang/String;)V
                """.trimIndent(),
            )
        }
    }
}
