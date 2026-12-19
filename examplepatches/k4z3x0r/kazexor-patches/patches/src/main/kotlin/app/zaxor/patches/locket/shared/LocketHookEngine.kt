/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/LocketHookEngine.kt
// Kotlin / Morphe Patcher 2.7 / Independent Native 2.6.0 DEX hook engine for Locket

package app.zaxor.patches.locket.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.locket.shared.LocketConstants.APP_CLASS_TYPE
import app.zaxor.patches.locket.shared.LocketConstants.HOOKS_CLASS
import app.zaxor.patches.locket.shared.LocketConstants.ORIGINAL_RELEASE_SHA1
import app.zaxor.patches.locket.shared.LocketConstants.PACKAGE_LOCKET
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val HEADER_CERT = "X-Android-Cert"
private const val HEADER_PKG = "X-Android-Package"
private const val URL_CONN_TYPE = "Ljava/net/URLConnection;"
private const val MEDIA_SOUND_TYPE = "Landroid/media/MediaActionSound;"
private const val BITMAP_TYPE = "Landroid/graphics/Bitmap;"
private const val VIEW_TYPE = "Landroid/view/View;"
private const val NOTIF_MANAGER_TYPE = "Landroid/app/NotificationManager;"
private const val MAIN_ACTIVITY_TYPE = "Lcom/locket/app/MainActivity;"

private val nimbusInitFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf("Nimbus not initialized"),
)

internal fun BytecodePatchContext.resolveLocketAppOnCreate(): MutableMethod? {
    val cls = mutableClassDefByOrNull(APP_CLASS_TYPE) ?: return null
    return cls.methods.firstOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() }
}

private fun MutableMethod.indexAfterSuperOnCreate(): Int {
    val insns = implementation?.instructions ?: return 0
    for (i in insns.indices) {
        val ins = insns[i]
        if (ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE) {
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            if (ref?.name == "onCreate") return i + 1
        }
    }
    return 0
}

internal fun BytecodePatchContext.ensureLocketBootHook() {
    val onCreate = resolveLocketAppOnCreate() ?: return
    val already = onCreate.instructions.any { ins ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == HOOKS_CLASS && ref.name == "onApplicationCreate"
    }
    if (already) return
    onCreate.addInstructions(
        onCreate.indexAfterSuperOnCreate(),
        "invoke-static {p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/content/Context;)V",
    )
}

internal fun BytecodePatchContext.markLocketFeatureApplied(featureId: String) {
    ensureLocketBootHook()
    val onCreate = resolveLocketAppOnCreate() ?: return
    val impl = onCreate.implementation ?: return
    val localCount = impl.registerCount - onCreate.parameterTypes.size - 1
    if (localCount < 1) return
    val already = onCreate.instructions.any { ins ->
        ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == featureId
    }
    if (already) return
    onCreate.addInstructions(
        onCreate.indexAfterSuperOnCreate(),
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $HOOKS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun MutableMethod.injectVoidGuard(booleanHookMethod: String) {
    val impl = implementation ?: return
    val localCount = impl.registerCount - parameterTypes.size - if (accessFlags and 0x8 != 0) 0 else 1
    if (localCount < 1) return
    val firstInsn = instructions.firstOrNull() ?: return
    val already = instructions.take(4).any { ins ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == HOOKS_CLASS && ref.name == booleanHookMethod
    }
    if (already) return
    addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$booleanHookMethod()Z
            move-result v0
            if-eqz v0, :kx_continue
            return-void
        """.trimIndent(),
        ExternalLabel("kx_continue", firstInsn),
    )
}

internal fun BytecodePatchContext.installFirebaseReleaseCertBridge(certSha1: String = ORIGINAL_RELEASE_SHA1) {
    val targetMethods = linkedSetOf<Pair<String, String>>()
    classDefForEach { classDef ->
        for (method in classDef.methods) {
            val insns = method.implementation?.instructions ?: continue
            var hasHeader = false
            var hasUrlConn = false
            for (ins in insns) {
                val ref = (ins as? ReferenceInstruction)?.reference
                if (ref is StringReference && (ref.string == HEADER_CERT || ref.string == HEADER_PKG)) {
                    hasHeader = true
                } else if (ref is MethodReference &&
                    ref.definingClass == URL_CONN_TYPE &&
                    (ref.name == "setRequestProperty" || ref.name == "addRequestProperty") &&
                    ref.parameterTypes.size == 2
                ) {
                    hasUrlConn = true
                }
            }
            if (hasHeader && hasUrlConn) {
                targetMethods += classDef.type to method.name
            }
        }
    }

    for ((ownerType, methodName) in targetMethods) {
        val mutableClass = mutableClassDefBy(ownerType)
        for (method in mutableClass.methods) {
            if (method.name != methodName) continue
            val insns = method.implementation?.instructions?.toList() ?: continue
            val replacements = mutableListOf<Triple<Int, Int, String>>()
            for (i in insns.indices) {
                val key = ((insns[i] as? ReferenceInstruction)?.reference as? StringReference)?.string
                val desired = when (key) {
                    HEADER_CERT -> certSha1
                    HEADER_PKG -> PACKAGE_LOCKET
                    else -> continue
                }
                for (j in (i + 1) until minOf(i + 8, insns.size)) {
                    val call = insns[j]
                    val ref = (call as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.definingClass == URL_CONN_TYPE &&
                        (ref.name == "setRequestProperty" || ref.name == "addRequestProperty") &&
                        ref.parameterTypes.size == 2
                    ) {
                        val valueReg = when (call.opcode) {
                            Opcode.INVOKE_VIRTUAL -> (call as FiveRegisterInstruction).registerE
                            Opcode.INVOKE_VIRTUAL_RANGE -> (call as RegisterRangeInstruction).startRegister + 2
                            else -> -1
                        }
                        if (valueReg in 0..255) {
                            replacements += Triple(j, valueReg, desired)
                        }
                        break
                    }
                }
            }
            for ((idx, reg, value) in replacements.sortedByDescending { it.first }) {
                method.addInstructions(idx, """const-string v$reg, "$value"""")
            }
        }
    }
}

internal fun BytecodePatchContext.installNimbusAdShieldHook() {
    val found = nimbusInitFingerprint.methodOrNull ?: return
    val cls = mutableClassDefByOrNull(found.definingClass) ?: return
    cls.methods
        .firstOrNull { it.name == found.name && it.parameterTypes == found.parameterTypes }
        ?.injectVoidGuard("shouldBlockAds")
}

internal fun BytecodePatchContext.installTelemetryShieldHooks() {
    val targets = listOf(
        "Lcom/appsflyer/AppsFlyerLib;" to "start",
        "Lio/sentry/android/core/SentryAndroid;" to "init",
        "Lcom/locket/platform/analytics/a;" to "a",
    )
    for ((clsType, methodName) in targets) {
        val cls = mutableClassDefByOrNull(clsType) ?: continue
        for (m in cls.methods) {
            if (m.name == methodName && m.returnType == "V") {
                m.injectVoidGuard("shouldBlockTelemetry")
            }
        }
    }
}

internal fun BytecodePatchContext.installOkHttpPinningBypassHook() {
    val cls = mutableClassDefByOrNull("Lokhttp3/CertificatePinner;") ?: return
    for (m in cls.methods) {
        if (m.name == "check" && m.returnType == "V") {
            m.injectVoidGuard("shouldBypassSslPinning")
        }
    }
}

internal fun BytecodePatchContext.installSilentShutterMediaSoundHook() {
    val targets = mutableListOf<Triple<String, String, List<CharSequence>>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (m in classDef.methods) {
            val insns = m.implementation?.instructions ?: continue
            val usesSound = insns.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == MEDIA_SOUND_TYPE && ref.name == "play" && ref.parameterTypes == listOf("I")
            }
            if (usesSound) {
                targets += Triple(classDef.type, m.name, m.parameterTypes)
            }
        }
    }
    for ((clsType, mName, params) in targets) {
        val cls = mutableClassDefByOrNull(clsType) ?: continue
        val method = cls.methods.firstOrNull { it.name == mName && it.parameterTypes == params } ?: continue
        val insns = method.implementation?.instructions?.toList() ?: continue
        for (i in insns.indices.reversed()) {
            val ins = insns[i]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.definingClass != MEDIA_SOUND_TYPE || ref.name != "play" || ref.parameterTypes != listOf("I")) continue
            when (ins.opcode) {
                Opcode.INVOKE_VIRTUAL -> {
                    val five = ins as FiveRegisterInstruction
                    method.replaceInstruction(
                        i,
                        "invoke-static {v${five.registerC}, v${five.registerD}}, $HOOKS_CLASS->playMediaSoundIfAllowed(Landroid/media/MediaActionSound;I)V",
                    )
                }
                Opcode.INVOKE_VIRTUAL_RANGE -> {
                    val range = ins as RegisterRangeInstruction
                    val endReg = range.startRegister + range.registerCount - 1
                    method.replaceInstruction(
                        i,
                        "invoke-static/range {v${range.startRegister} .. v$endReg}, $HOOKS_CLASS->playMediaSoundIfAllowed(Landroid/media/MediaActionSound;I)V",
                    )
                }
                else -> Unit
            }
        }
    }
}

internal fun BytecodePatchContext.installJpegCompressionAndExifHook() {
    val compressParams = listOf("Landroid/graphics/Bitmap\$CompressFormat;", "I", "Ljava/io/OutputStream;")
    val targets = mutableListOf<Triple<String, String, List<CharSequence>>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (m in classDef.methods) {
            val insns = m.implementation?.instructions ?: continue
            val hits = insns.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == BITMAP_TYPE && ref.name == "compress" && ref.parameterTypes == compressParams
            }
            if (hits) targets += Triple(classDef.type, m.name, m.parameterTypes)
        }
    }
    for ((clsType, mName, params) in targets) {
        val cls = mutableClassDefByOrNull(clsType) ?: continue
        val method = cls.methods.firstOrNull { it.name == mName && it.parameterTypes == params } ?: continue
        val insns = method.implementation?.instructions?.toList() ?: continue
        for (i in insns.indices.reversed()) {
            val ins = insns[i]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.definingClass != BITMAP_TYPE || ref.name != "compress" || ref.parameterTypes != compressParams) continue
            when (ins.opcode) {
                Opcode.INVOKE_VIRTUAL -> {
                    val f = ins as FiveRegisterInstruction
                    method.replaceInstruction(
                        i,
                        "invoke-static {v${f.registerC}, v${f.registerD}, v${f.registerE}, v${f.registerF}}, " +
                            "$HOOKS_CLASS->compressBitmapWithPolicy(Landroid/graphics/Bitmap;Landroid/graphics/Bitmap\$CompressFormat;ILjava/io/OutputStream;)Z",
                    )
                }
                Opcode.INVOKE_VIRTUAL_RANGE -> {
                    val r = ins as RegisterRangeInstruction
                    val endReg = r.startRegister + r.registerCount - 1
                    method.replaceInstruction(
                        i,
                        "invoke-static/range {v${r.startRegister} .. v$endReg}, " +
                            "$HOOKS_CLASS->compressBitmapWithPolicy(Landroid/graphics/Bitmap;Landroid/graphics/Bitmap\$CompressFormat;ILjava/io/OutputStream;)Z",
                    )
                }
                else -> Unit
            }
        }
    }
}

internal fun BytecodePatchContext.installHapticsMuteHook() {
    val targets = mutableListOf<Triple<String, String, List<CharSequence>>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (m in classDef.methods) {
            val insns = m.implementation?.instructions ?: continue
            val hits = insns.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == VIEW_TYPE && ref.name == "performHapticFeedback" &&
                    (ref.parameterTypes == listOf("I") || ref.parameterTypes == listOf("I", "I"))
            }
            if (hits) targets += Triple(classDef.type, m.name, m.parameterTypes)
        }
    }
    for ((clsType, mName, params) in targets) {
        val cls = mutableClassDefByOrNull(clsType) ?: continue
        val method = cls.methods.firstOrNull { it.name == mName && it.parameterTypes == params } ?: continue
        val insns = method.implementation?.instructions?.toList() ?: continue
        for (i in insns.indices.reversed()) {
            val ins = insns[i]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.definingClass != VIEW_TYPE || ref.name != "performHapticFeedback") continue
            val oneArg = ref.parameterTypes == listOf("I")
            val twoArg = ref.parameterTypes == listOf("I", "I")
            if (!oneArg && !twoArg) continue
            val sig = if (oneArg) "(Landroid/view/View;I)Z" else "(Landroid/view/View;II)Z"
            when (ins.opcode) {
                Opcode.INVOKE_VIRTUAL -> {
                    val f = ins as FiveRegisterInstruction
                    val regs = if (oneArg) "v${f.registerC}, v${f.registerD}" else "v${f.registerC}, v${f.registerD}, v${f.registerE}"
                    method.replaceInstruction(i, "invoke-static {$regs}, $HOOKS_CLASS->performHapticIfAllowed$sig")
                }
                Opcode.INVOKE_VIRTUAL_RANGE -> {
                    val r = ins as RegisterRangeInstruction
                    val endReg = r.startRegister + r.registerCount - 1
                    method.replaceInstruction(i, "invoke-static/range {v${r.startRegister} .. v$endReg}, $HOOKS_CLASS->performHapticIfAllowed$sig")
                }
                else -> Unit
            }
        }
    }
}

internal fun BytecodePatchContext.installNotificationPrivacyHook() {
    val twoArg = listOf("I", "Landroid/app/Notification;")
    val threeArg = listOf("Ljava/lang/String;", "I", "Landroid/app/Notification;")
    val targets = mutableListOf<Triple<String, String, List<CharSequence>>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (m in classDef.methods) {
            val insns = m.implementation?.instructions ?: continue
            val hits = insns.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == NOTIF_MANAGER_TYPE && ref.name == "notify" &&
                    (ref.parameterTypes == twoArg || ref.parameterTypes == threeArg)
            }
            if (hits) targets += Triple(classDef.type, m.name, m.parameterTypes)
        }
    }
    for ((clsType, mName, params) in targets) {
        val cls = mutableClassDefByOrNull(clsType) ?: continue
        val method = cls.methods.firstOrNull { it.name == mName && it.parameterTypes == params } ?: continue
        val insns = method.implementation?.instructions?.toList() ?: continue
        for (i in insns.indices.reversed()) {
            val ins = insns[i]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.definingClass != NOTIF_MANAGER_TYPE || ref.name != "notify") continue
            val isTwo = ref.parameterTypes == twoArg
            val isThree = ref.parameterTypes == threeArg
            if (!isTwo && !isThree) continue
            val sig = if (isTwo) {
                "(Landroid/app/NotificationManager;ILandroid/app/Notification;)V"
            } else {
                "(Landroid/app/NotificationManager;Ljava/lang/String;ILandroid/app/Notification;)V"
            }
            when (ins.opcode) {
                Opcode.INVOKE_VIRTUAL -> {
                    val f = ins as FiveRegisterInstruction
                    val regs = if (isTwo) {
                        "v${f.registerC}, v${f.registerD}, v${f.registerE}"
                    } else {
                        "v${f.registerC}, v${f.registerD}, v${f.registerE}, v${f.registerF}"
                    }
                    method.replaceInstruction(i, "invoke-static {$regs}, $HOOKS_CLASS->notifyFiltered$sig")
                }
                Opcode.INVOKE_VIRTUAL_RANGE -> {
                    val r = ins as RegisterRangeInstruction
                    val endReg = r.startRegister + r.registerCount - 1
                    method.replaceInstruction(i, "invoke-static/range {v${r.startRegister} .. v$endReg}, $HOOKS_CLASS->notifyFiltered$sig")
                }
                else -> Unit
            }
        }
    }
}

internal fun BytecodePatchContext.installMainActivityInputHook() {
    val cls = mutableClassDefByOrNull(MAIN_ACTIVITY_TYPE) ?: return
    cls.methods.firstOrNull {
        it.name == "dispatchKeyEvent" && it.parameterTypes == listOf("Landroid/view/KeyEvent;") && it.returnType == "Z"
    }?.let { m ->
        val impl = m.implementation ?: return@let
        val localCount = impl.registerCount - 2
        val first = m.instructions.firstOrNull() ?: return@let
        val already = m.instructions.take(4).any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onDispatchKeyEvent"
        }
        if (localCount >= 1 && !already) {
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {p0, p1}, $HOOKS_CLASS->onDispatchKeyEvent(Landroid/app/Activity;Landroid/view/KeyEvent;)Z
                    move-result v0
                    if-eqz v0, :kx_key_pass
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("kx_key_pass", first),
            )
        }
    }
}
