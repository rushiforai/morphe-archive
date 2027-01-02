/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/LocketHookEngine.kt
// Kotlin / Morphe Patcher 2.7 / Native 2.6.x DEX hook engine for Locket

package app.zaxor.patches.locket.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.shared.LocketConstants.APP_CLASS_TYPE
import app.zaxor.patches.locket.shared.LocketConstants.HOOKS_CLASS
import app.zaxor.patches.shared.isParamIntact
import app.zaxor.patches.shared.isParamIntactBefore
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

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
    val onCreate = checkNotNull(resolveLocketAppOnCreate()) { "LocketApplication.onCreate() not found" }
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
    val onCreate = checkNotNull(resolveLocketAppOnCreate()) { "LocketApplication.onCreate() not found" }
    val impl = checkNotNull(onCreate.implementation) { "Missing Locket startup code" }
    val localCount = impl.registerCount - onCreate.parameterTypes.size - 1
    check(localCount >= 1) { "No local register for Locket feature registration" }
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

internal fun BytecodePatchContext.installNimbusAdShieldHook() {
    val found = nimbusInitFingerprint.methodOrNull ?: return
    val cls = mutableClassDefByOrNull(found.definingClass) ?: return
    cls.methods
        .firstOrNull { it.name == found.name && it.parameterTypes == found.parameterTypes }
        ?.injectVoidGuard("shouldBlockAds")
}

private val goldEntitlementEnumFingerprint = Fingerprint(
    name = "<clinit>",
    returnType = "V",
    strings = listOf("app_icon_picker", "longer_video", "unlimited_friends"),
)

internal fun BytecodePatchContext.installGoldEntitlementHook() {
    val enumType = goldEntitlementEnumFingerprint.methodOrNull?.definingClass ?: return
    classDefForEach { cls ->
        val hasTargetMethod = cls.methods.any { m ->
            m.returnType == "Z" && m.parameterTypes.map { it.toString() } == listOf(enumType)
        }
        val hasInit = cls.methods.any { m ->
            m.name == "<init>" && m.parameterTypes.size == 10 &&
                m.parameterTypes[0].toString() == "Z" &&
                m.parameterTypes[1].toString() == "Ljava/util/Map;"
        }
        if (hasTargetMethod && hasInit) {
            val mutable = mutableClassDefBy(cls.type)
            val checkMethod = mutable.methods.first { m ->
                m.returnType == "Z" && m.parameterTypes.map { it.toString() } == listOf(enumType)
            }
            if (checkMethod.instructions.none {
                    val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == HOOKS_CLASS && ref.name == "resolveGoldBoolean"
                }
            ) {
                val returnIndices = checkMethod.instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN }
                    .map { it.index }
                    .asReversed()
                for (retIdx in returnIndices) {
                    val reg = (checkMethod.instructions.elementAt(retIdx) as OneRegisterInstruction).registerA
                    checkMethod.addInstructions(
                        retIdx,
                        """
                            invoke-static {v$reg}, $HOOKS_CLASS->resolveGoldBoolean(Z)Z
                            move-result v$reg
                        """.trimIndent(),
                    )
                }
            }
            val ctor = mutable.methods.first { m ->
                m.name == "<init>" && m.parameterTypes.size == 10 &&
                    m.parameterTypes[0].toString() == "Z"
            }
            if (ctor.instructions.take(4).none {
                    val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == HOOKS_CLASS && ref.name == "resolveGoldBoolean"
                }
            ) {
                ctor.addInstructions(0,
                    """
                        invoke-static {p1}, $HOOKS_CLASS->resolveGoldBoolean(Z)Z
                        move-result p1
                    """.trimIndent(),
                )
            }
            installGoldExtraHooks(checkMethod, ctor, mutable.methods.firstOrNull { it.returnType != "Z" && it.parameterTypes.map { p -> p.toString() } == listOf(enumType) })
        }
    }
}

private val goldBadgeStateFingerprint = Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Ljava/lang/Boolean;", "Ljava/lang/Boolean;"),
    custom = { _, classDef ->
        classDef.methods.any { m ->
            m.returnType == classDef.type &&
                m.parameterTypes.map { it.toString() } == listOf(
                    classDef.type,
                    "Ljava/lang/Boolean;",
                    "Ljava/lang/Boolean;",
                    "I",
                )
        }
    },
)

internal fun BytecodePatchContext.installGoldBadgeHook() {
    val method = goldBadgeStateFingerprint.methodOrNull ?: return
    if (method.instructions.any {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == HOOKS_CLASS && ref.name == "resolveGoldBadgeState"
        }
    ) return
    method.addInstructions(
        0,
        """
            invoke-static {p1, p2}, $HOOKS_CLASS->resolveGoldBadgeState(Ljava/lang/Boolean;Ljava/lang/Boolean;)Ljava/lang/Boolean;
            move-result-object p1
        """.trimIndent(),
    )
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

internal val jpegEncodingPolicy = bytecodePatch {
    dependsOn(locketAuroraHubPatch)
    execute { installJpegCompressionAndExifHook() }
}

private fun BytecodePatchContext.installJpegCompressionAndExifHook() {
    val compressParams = listOf("Landroid/graphics/Bitmap\$CompressFormat;", "I", "Ljava/io/OutputStream;")
    val targets = mutableListOf<MethodReference>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (m in classDef.methods) {
            val insns = m.implementation?.instructions ?: continue
            val hits = insns.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == BITMAP_TYPE && ref.name == "compress" && ref.returnType == "Z" && ref.parameterTypes == compressParams
            }
            if (hits) targets += m
        }
    }
    if (targets.isEmpty()) throw PatchException("Locket bitmap compression calls were not found")
    for (target in targets) {
        val method = mutableClassDefByOrNull(target.definingClass)?.methods?.singleOrNull {
            it.name == target.name && it.parameterTypes == target.parameterTypes && it.returnType == target.returnType
        } ?: throw PatchException("Locket bitmap compression caller is missing or ambiguous")
        val insns = method.implementation?.instructions?.toList()
            ?: throw PatchException("Locket bitmap compression caller has no code")
        for (i in insns.indices.reversed()) {
            val ins = insns[i]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.definingClass != BITMAP_TYPE || ref.name != "compress" || ref.returnType != "Z" || ref.parameterTypes != compressParams) continue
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
                else -> throw PatchException("Unexpected bitmap compression opcode ${ins.opcode}")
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
    val targets = mutableListOf<MethodReference>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (m in classDef.methods) {
            val insns = m.implementation?.instructions ?: continue
            val hits = insns.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == NOTIF_MANAGER_TYPE && ref.name == "notify" && ref.returnType == "V" &&
                    (ref.parameterTypes == twoArg || ref.parameterTypes == threeArg)
            }
            if (hits) targets += m
        }
    }
    if (targets.isEmpty()) throw PatchException("Locket notification delivery calls were not found")
    for (target in targets) {
        val method = mutableClassDefByOrNull(target.definingClass)?.methods?.singleOrNull {
            it.name == target.name && it.parameterTypes == target.parameterTypes && it.returnType == target.returnType
        } ?: throw PatchException("Locket notification caller is missing or ambiguous")
        val insns = method.implementation?.instructions?.toList()
            ?: throw PatchException("Locket notification caller has no code")
        for (i in insns.indices.reversed()) {
            val ins = insns[i]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.definingClass != NOTIF_MANAGER_TYPE || ref.name != "notify" || ref.returnType != "V") continue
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
                else -> throw PatchException("Unexpected notification call opcode ${ins.opcode}")
            }
        }
    }
}

private val cameraSettingsFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("android_camera_selfie_setting_enabled", "android_camera_quality_setting_enabled"),
)

internal fun BytecodePatchContext.installLocketUiFlags() {
    // Chỉ nhận hàm đọc chuỗi được cả hai cài đặt camera gọi, không phụ thuộc tên lớp R8.
    val calls = cameraSettingsFingerprint.method.instructions.toList()
    val readers = calls.zipWithNext().mapNotNull { (literal, call) ->
        val key = ((literal as? ReferenceInstruction)?.reference as? StringReference)?.string
        if (key != "android_camera_selfie_setting_enabled" && key != "android_camera_quality_setting_enabled") {
            return@mapNotNull null
        }
        val ref = (call as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
        if (call.opcode != Opcode.INVOKE_VIRTUAL || ref.parameterTypes != listOf("Ljava/lang/String;") ||
            ref.returnType != "Ljava/lang/String;" ||
            (call as FiveRegisterInstruction).registerD != (literal as OneRegisterInstruction).registerA
        ) return@mapNotNull null
        key to ref
    }
    check(readers.map { it.first }.distinct().size == 2) { "Locket camera configuration readers not found" }
    val reader = readers.map { it.second }.distinct().single()
    val method = mutableClassDefBy(reader.definingClass).methods.single {
        it.name == reader.name && it.parameterTypes == reader.parameterTypes && it.returnType == reader.returnType
    }
    val body = method.instructions.toList()
    check(body.any {
        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == "Ljava/util/Map;" && ref.name == "get"
    })
    val end = body.indices.single { body[it].opcode == Opcode.RETURN_OBJECT }
    val result = (body[end] as OneRegisterInstruction).registerA
    val key = checkNotNull(method.implementation).registerCount - 1
    check(method.isParamIntact(1)) { "Locket display setting key clobbered before return" }
    check(result != key && key <= 15 && result <= 15)
    method.addInstructions(
        end,
        """
            invoke-static {v$key, v$result}, $HOOKS_CLASS->resolveUiFlag(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$result
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.installMainActivityInputHook() {
    val cls = mutableClassDefBy(MAIN_ACTIVITY_TYPE)
    val event = "Landroid/view/KeyEvent;"
    val hook = "invoke-static/range {p0 .. p1}, $HOOKS_CLASS->onDispatchKeyEvent(Landroid/app/Activity;$event)Z"
    val method = cls.methods.firstOrNull {
        it.name == "dispatchKeyEvent" && it.parameterTypes == listOf(event) && it.returnType == "Z"
    }
    if (method == null) {
        // Bản 688 kế thừa hàm này. Chỉ ghi đè ở MainActivity và giữ đường đi mặc định.
        val parent = checkNotNull(cls.superclass)
        val override = ImmutableMethod(
            cls.type, "dispatchKeyEvent", listOf(ImmutableMethodParameter(event, null, null)),
            "Z", AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(3),
        ).toMutable()
        override.addInstructions(
            0,
            """
                $hook
                move-result v0
                if-nez v0, :kx_key_done
                invoke-super {p0, p1}, $parent->dispatchKeyEvent($event)Z
                move-result v0
                :kx_key_done
                return v0
            """.trimIndent(),
        )
        cls.methods.add(override)
        return
    }
    if (method.instructions.any {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == HOOKS_CLASS && ref.name == "onDispatchKeyEvent"
        }
    ) return
    check(checkNotNull(method.implementation).registerCount >= 3) { "No local for dispatchKeyEvent" }
    method.addInstructionsWithLabels(
        0,
        """
            $hook
            move-result v0
            if-eqz v0, :kx_key_pass
            return v0
        """.trimIndent(),
        ExternalLabel("kx_key_pass", method.instructions.first()),
    )
}

private val profileContent = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("profile-avatar", "username-banner"),
)

internal fun BytecodePatchContext.installProfileEntry() {
    profileContent.method.addInstructions(0, "invoke-static {}, $HOOKS_CLASS->onProfileContent()V")
}

private const val WIDGET_MANAGER = "Landroid/appwidget/AppWidgetManager;"
private const val REMOTE_VIEWS = "Landroid/widget/RemoteViews;"

private fun MethodReference.isWidgetUpdate() = definingClass == WIDGET_MANAGER &&
    name == "updateAppWidget" && parameterTypes == listOf("I", REMOTE_VIEWS) && returnType == "V"

internal fun BytecodePatchContext.installWidgetUpdates() {
    val targets = mutableListOf<Triple<String, String, List<CharSequence>>>()
    classDefForEach { cls ->
        if (!cls.type.startsWith("Lapp/zaxor/")) {
            for (method in cls.methods) {
                if (method.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.isWidgetUpdate() == true
                    } == true
                ) targets += Triple(cls.type, method.name, method.parameterTypes)
            }
        }
    }
    var count = 0
    for ((owner, name, params) in targets.distinct()) {
        val methods = mutableClassDefBy(owner).methods.filter { it.name == name && it.parameterTypes == params }
        for (method in methods) {
            val instructions = method.implementation?.instructions?.toList() ?: continue
            for ((i, ins) in instructions.withIndex()) {
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (!ref.isWidgetUpdate()) continue
                val call = when (ins.opcode) {
                    Opcode.INVOKE_VIRTUAL -> with(ins as FiveRegisterInstruction) {
                        "invoke-static {v$registerC, v$registerD, v$registerE}"
                    }
                    Opcode.INVOKE_VIRTUAL_RANGE -> with(ins as RegisterRangeInstruction) {
                        "invoke-static/range {v$startRegister .. v${startRegister + 2}}"
                    }
                    else -> continue
                }
                method.replaceInstruction(i, "$call, $HOOKS_CLASS->updateWidget(${WIDGET_MANAGER}I$REMOTE_VIEWS)V")
                count++
            }
        }
    }
    check(count > 0) { "No Locket widget updates found" }
}

private const val WIDGET_BITMAP = "Landroid/graphics/Bitmap;"
private val widgetBitmapComposer = Fingerprint(
    returnType = REMOTE_VIEWS,
    strings = listOf("PLAY", "9+"),
)

internal fun BytecodePatchContext.installWidgetImageStyling() {
    val method = widgetBitmapComposer.method
    val instructions = method.instructions.toList()
    val sites = instructions.indices.filter { index ->
        val ref = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == REMOTE_VIEWS && ref.name == "setImageViewBitmap" &&
            ref.parameterTypes == listOf("I", WIDGET_BITMAP) && ref.returnType == "V"
    }
    check(sites.size == 1) { "Expected one Locket widget bitmap assignment, found ${sites.size}" }
    val index = sites.single()
    val instruction = instructions[index]
    val call = when (instruction.opcode) {
        Opcode.INVOKE_VIRTUAL -> with(instruction as FiveRegisterInstruction) {
            "invoke-static {v$registerC, v$registerD, v$registerE}"
        }
        Opcode.INVOKE_VIRTUAL_RANGE -> with(instruction as RegisterRangeInstruction) {
            "invoke-static/range {v$startRegister .. v${startRegister + 2}}"
        }
        else -> throw PatchException("Unexpected widget bitmap invoke: ${instruction.opcode}")
    }
    method.replaceInstruction(index, "$call, $HOOKS_CLASS->setStyledWidgetBitmap(${REMOTE_VIEWS}I$WIDGET_BITMAP)V")

}

private const val WIDGET_OPTIONS = "Landroid/os/Bundle;"

internal fun BytecodePatchContext.installWidgetFrameScope() {
    val bitmapComposer = widgetBitmapComposer.method
    val renderer = mutableClassDefBy(bitmapComposer.definingClass).methods.single { candidate ->
        candidate.returnType == REMOTE_VIEWS && candidate.parameterTypes.firstOrNull() == WIDGET_OPTIONS &&
            !AccessFlags.STATIC.isSet(candidate.accessFlags) && candidate.implementation?.instructions?.any { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.definingClass == bitmapComposer.definingClass &&
                    ref.name == bitmapComposer.name && ref.parameterTypes == bitmapComposer.parameterTypes &&
                    ref.returnType == bitmapComposer.returnType
            } == true
    }
    for ((index, instruction) in renderer.instructions.toList().withIndex().reversed()) {
        if (instruction.opcode == Opcode.RETURN_OBJECT) {
            renderer.addInstructions(index, "invoke-static {}, $HOOKS_CLASS->leaveWidgetRender()V")
        }
    }
    renderer.addInstructions(0, "invoke-static/range {p1 .. p1}, $HOOKS_CLASS->enterWidgetRender($WIDGET_OPTIONS)V")

    val targets = mutableSetOf<Triple<String, String, List<CharSequence>>>()
    classDefForEach { cls ->
        if (!cls.type.startsWith("Lapp/zaxor/")) {
            for (method in cls.methods) {
                if (method.implementation?.instructions?.any { it.isWidgetOptionsRead() } == true) {
                    targets += Triple(cls.type, method.name, method.parameterTypes)
                }
            }
        }
    }
    var count = 0
    for ((owner, name, params) in targets) {
        for (method in mutableClassDefBy(owner).methods.filter { it.name == name && it.parameterTypes == params }) {
            for ((index, instruction) in method.instructions.toList().withIndex()) {
                if (!instruction.isWidgetOptionsRead()) continue
                val invoke = when (instruction.opcode) {
                    Opcode.INVOKE_VIRTUAL -> with(instruction as FiveRegisterInstruction) {
                        "invoke-static {v$registerC, v$registerD}"
                    }
                    Opcode.INVOKE_VIRTUAL_RANGE -> with(instruction as RegisterRangeInstruction) {
                        "invoke-static/range {v$startRegister .. v${startRegister + 1}}"
                    }
                    else -> throw PatchException("Unexpected getAppWidgetOptions invoke: ${instruction.opcode}")
                }
                method.replaceInstruction(index, "$invoke, $HOOKS_CLASS->widgetOptionsWithId(${WIDGET_MANAGER}I)$WIDGET_OPTIONS")
                count++
            }
        }
    }
    check(count == 2) { "Expected two Locket widget options reads, found $count" }
}

private fun Instruction.isWidgetOptionsRead(): Boolean {
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.definingClass == WIDGET_MANAGER && ref.name == "getAppWidgetOptions" &&
        ref.parameterTypes == listOf("I") && ref.returnType == WIDGET_OPTIONS
}

private val viewMomentFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("markMomentAsViewed"),
)

private val markReadFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("markAsRead"),
)

internal fun BytecodePatchContext.installViewReceiptHook() =
    viewMomentFingerprint.method.guardMomentViewReport()

internal fun MutableMethod.guardMomentViewReport() {
    val body = instructions.toList()
    val name = body.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "markMomentAsViewed"
    }
    val request = body.subList(0, name).indexOfLast { it.opcode == Opcode.NEW_INSTANCE }
    // The serializer load just before the request object frees its register, so it is safe to borrow.
    val start = request - 1
    check(start >= 0 && body[start].opcode == Opcode.SGET_OBJECT) { "Unexpected Locket view request code" }
    val register = (body[start] as OneRegisterInstruction).registerA
    addInstructionsWithLabels(
        start,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->hideMomentView(Ljava/lang/Object;)Z
            move-result v$register
            if-eqz v$register, :kx_report_view
            sget-object v$register, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            return-object v$register
        """.trimIndent(),
        ExternalLabel("kx_report_view", instructions.elementAt(start)),
    )
}

internal fun BytecodePatchContext.installReadReceiptHooks() =
    markReadFingerprint.method.filterReadReceipts()

internal fun MutableMethod.filterReadReceipts() {
    val command = parameterTypes.first().toString()

    // Outgoing messages carry the sender's own receipt choice.
    val flag = instructions.withIndex().single { (_, ins) ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == command && ref.parameterTypes.isEmpty() && ref.returnType == "Z"
    }.index + 1
    val flagRegister = (instructions.elementAt(flag) as OneRegisterInstruction).registerA
    addInstructions(
        flag + 1,
        """
            invoke-static {v$flagRegister}, $HOOKS_CLASS->readReceiptFlag(Z)Z
            move-result v$flagRegister
        """.trimIndent(),
    )

    // The read request is encoded to JSON and handed to the named server call.
    val call = instructions.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "markAsRead"
    } + 1
    val bodyRegister = (instructions.elementAt(call) as FiveRegisterInstruction).registerE
    addInstructions(
        call,
        """
            invoke-static {v$bodyRegister}, $HOOKS_CLASS->readReceiptBody(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$bodyRegister
        """.trimIndent(),
    )
}

private val historyPlayerFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("bufferForPlaybackAfterRebufferMs"),
    custom = { method, _ -> method.implementation?.instructions?.any { it.isVolumeCall() } == true },
)

private fun Instruction.isVolumeCall(): Boolean {
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return opcode == Opcode.INVOKE_VIRTUAL && ref.returnType == "V" && ref.parameterTypes.map { it.toString() } == listOf("F")
}

internal fun BytecodePatchContext.installHistoryVideoSoundHook() =
    historyPlayerFingerprint.method.filterHistoryVideoVolume()

internal fun MutableMethod.filterHistoryVideoVolume() {
    val call = instructions.withIndex().single { it.value.isVolumeCall() }
    val register = (call.value as FiveRegisterInstruction).registerD
    addInstructions(
        call.index,
        """
            invoke-static {v$register}, $HOOKS_CLASS->historyVideoVolume(F)F
            move-result v$register
        """.trimIndent(),
    )
}

private val newSendOperationFingerprint = Fingerprint(
    name = "<init>",
    returnType = "V",
    custom = { method, _ ->
        val types = method.parameterTypes.map { it.toString() }
        types.size > 20 && types.take(6).all { it == "Ljava/lang/String;" } &&
            types.subList(6, 9) == listOf("J", "Ljava/util/List;", "Z") && types.takeLast(2) == listOf("I", "I")
    },
)

internal fun BytecodePatchContext.installPrivateUploadHook() =
    newSendOperationFingerprint.method.forcePrivateUpload()

/**
 * The defaulting constructor of a new send operation forwards to the full one and passes a literal
 * `false` for self-only. Registers below are offsets from that call's receiver.
 */
internal fun MutableMethod.forcePrivateUpload() {
    val call = instructions.withIndex().single { (_, instruction) ->
        instruction.opcode == Opcode.INVOKE_DIRECT_RANGE &&
            ((instruction as ReferenceInstruction).reference as MethodReference).definingClass == definingClass
    }
    val types = ((call.value as ReferenceInstruction).reference as MethodReference).parameterTypes.map { it.toString() }
    check(types.subList(6, 10) == listOf("J", "Ljava/util/List;", "Z", "Z") && types[19] == "Ljava/lang/Long;") {
        "Send operation constructor changed"
    }
    val start = (call.value as RegisterRangeInstruction).startRegister
    val list = start + 9
    val selfOnly = start + 10
    val all = start + 11
    val group = start + 23
    val joinedAt = start + 24
    check(types[21].startsWith("L") && types[22] == "Ljava/lang/Long;") { "Send operation group fields changed" }
    addInstructions(
        call.index,
        """
            invoke-static/range {v$list .. v$list}, $HOOKS_CLASS->privateUploadRecipients(Ljava/util/List;)Ljava/util/List;
            move-result-object v$list
            invoke-static/range {v$selfOnly .. v$selfOnly}, $HOOKS_CLASS->privateUploadSelfOnly(Z)Z
            move-result v$selfOnly
            invoke-static/range {v$all .. v$all}, $HOOKS_CLASS->privateUploadAllSelected(Z)Z
            move-result v$all
            invoke-static/range {v$group .. v$group}, $HOOKS_CLASS->privateUploadGroup(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$group
            check-cast v$group, ${types[21]}
            invoke-static/range {v$joinedAt .. v$joinedAt}, $HOOKS_CLASS->privateUploadGroup(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$joinedAt
            check-cast v$joinedAt, Ljava/lang/Long;
        """.trimIndent(),
    )
}

private fun toStringWith(prefix: String) =
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", strings = listOf(prefix))

internal fun BytecodePatchContext.installDefaultBackCameraHook() {
    fun constructor(prefix: String, vararg types: String) =
        mutableClassDefBy(toStringWith(prefix).method.definingClass).methods.single { method ->
            method.name == "<init>" && method.parameterTypes.map { it.toString() } == types.toList()
        }
    constructor("EffectiveCameraSettings(openToSelfie=", "Z", "Z").filterOpenToSelfie()
    constructor("CameraStartupSnapshot(accountRef=", "Ljava/lang/String;", "Ljava/lang/Boolean;", "Ljava/lang/Boolean;")
        .filterStartupSelfie()
}

internal fun MutableMethod.filterOpenToSelfie() = addInstructions(
    0,
    """
        invoke-static {p1}, $HOOKS_CLASS->openToSelfie(Z)Z
        move-result p1
    """.trimIndent(),
)

internal fun MutableMethod.filterStartupSelfie() = addInstructions(
    0,
    """
        invoke-static {p2}, $HOOKS_CLASS->startupSelfie(Ljava/lang/Boolean;)Ljava/lang/Boolean;
        move-result-object p2
    """.trimIndent(),
)

private fun Instruction.calls(owner: String, name: String): Boolean {
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.definingClass == owner && ref.name == name
}

internal fun BytecodePatchContext.installTimeCaptionHook() {
    val formatter = Fingerprint(
        returnType = "Ljava/lang/String;",
        custom = { method, _ ->
            val code = method.implementation?.instructions
            method.parameterTypes.size == 1 && code != null &&
                code.any { it.calls("Ljava/time/Instant;", "ofEpochMilli") } &&
                code.any { it.calls("Landroid/text/format/DateFormat;", "is24HourFormat") }
        },
    ).method
    formatter.filterTimeCaption()
}

/** Shifts the captured instant and decorates the finished text. Safe to call once per switch. */
internal fun MutableMethod.filterTimeCaption() {
    if (instructions.any { it.calls(HOOKS_CLASS, "captionInstant") }) return
    instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }.toList()
        .asReversed()
        .forEach { index ->
            val text = (instructions.elementAt(index) as OneRegisterInstruction).registerA
            addInstructions(
                index,
                """
                    invoke-static/range {v$text .. v$text}, $HOOKS_CLASS->timeCaption(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$text
                """.trimIndent(),
            )
        }
    val made = instructions.withIndex().single { it.value.calls("Ljava/time/Instant;", "ofEpochMilli") }.index
    val instant = (instructions.elementAt(made + 1) as OneRegisterInstruction).registerA
    addInstructions(
        made + 2,
        """
            invoke-static/range {v$instant .. v$instant}, $HOOKS_CLASS->captionInstant(Ljava/time/Instant;)Ljava/time/Instant;
            move-result-object v$instant
        """.trimIndent(),
    )
}

private val captionCoordinatesSerializerFingerprint = Fingerprint(
    name = "<clinit>",
    returnType = "V",
    strings = listOf("com.locket.api.generated.CaptionCoordinates"),
)

internal fun BytecodePatchContext.installWeatherLocationHook() {
    val serializer = mutableClassDefBy(captionCoordinatesSerializerFingerprint.method.definingClass)
    val record = serializer.methods.firstNotNullOf { method ->
        method.implementation?.instructions?.firstNotNullOfOrNull { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                it.name == "<init>" && it.parameterTypes.map { type -> type.toString() } == listOf("I", "D", "D")
            }
        }
    }.definingClass
    mutableClassDefBy(record).methods.single { method ->
        method.name == "<init>" && method.parameterTypes.map { it.toString() } == listOf("D", "D")
    }.filterCoordinates()
}

internal fun MutableMethod.filterCoordinates() = addInstructions(
    0,
    """
        invoke-static {p1, p2}, $HOOKS_CLASS->captionLatitude(D)D
        move-result-wide p1
        invoke-static {p3, p4}, $HOOKS_CLASS->captionLongitude(D)D
        move-result-wide p3
    """.trimIndent(),
)

internal fun BytecodePatchContext.installUploadNoticeHook() {
    val operation = mutableClassDefBy(newSendOperationFingerprint.method.definingClass)
    operation.methods.single { method ->
        val types = method.parameterTypes.map { it.toString() }
        method.name == "<init>" && types.size > 20 && types.first() == "Ljava/lang/String;" &&
            types.subList(6, 10) == listOf("J", "Ljava/util/List;", "Z", "Z") && types.last() == "Z"
    }.reportSendStage()
}

/** The send id is the first argument; the stage is the thirteenth (p14, after the wide timestamp). */
internal fun MutableMethod.reportSendStage() {
    check(parameterTypes[12].toString().startsWith("L") && implementation!!.registerCount <= parameterTypes.size + 2) {
        "Send operation stage register changed"
    }
    addInstructions(0, "invoke-static {p1, p14}, $HOOKS_CLASS->onSendStage(Ljava/lang/String;Ljava/lang/Object;)V")
}

/** The host's only ARGB-long to Color factory: a shift plus the colour space read. */
private val colourFactoryFingerprint = Fingerprint(
    returnType = "J",
    parameters = listOf("J"),
    custom = { method, _ ->
        val code = method.implementation?.instructions?.toList()
        AccessFlags.STATIC.isSet(method.accessFlags) && code != null && code.size <= 6 &&
            code.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == 32 } &&
            code.any { it.opcode.name.startsWith("shl-long") } && code.any { it.opcode == Opcode.SGET_OBJECT }
    },
)

internal fun BytecodePatchContext.installAccentColourHook() {
    colourFactoryFingerprint.method.filterColourArgument()
}

internal fun MutableMethod.filterColourArgument() = addInstructions(
    0,
    """
        invoke-static {p0, p1}, $HOOKS_CLASS->accentColour(J)J
        move-result-wide p0
    """.trimIndent(),
)

internal fun BytecodePatchContext.installStreakDisplayHook() {
    val state = mutableClassDefBy(toStringWith("SendUiState(recipients=").method.definingClass)
    state.methods.filter { method ->
        val types = method.parameterTypes.map { it.toString() }
        method.name == "<init>" && types.size > 15 &&
            types.take(2) == listOf("Ljava/util/List;", "Ljava/util/Set;") && types[9] == "I"
    }.single().filterStreakCount()
}

internal fun MutableMethod.filterStreakCount() = addInstructions(
    0,
    """
        invoke-static/range {p10 .. p10}, $HOOKS_CLASS->streakCount(I)I
        move-result p10
    """.trimIndent(),
)

private val cameraZoomTextFingerprint = Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("CameraZoom(minimum="),
)

internal fun BytecodePatchContext.installVolumeZoomHooks() {
    val zoomType = cameraZoomTextFingerprint.method.definingClass
    val camera = Fingerprint(returnType = zoomType).method
    val cls = mutableClassDefBy(camera.definingClass)
    val setter = cls.methods.single {
        it.returnType == "V" && it.parameterTypes.map { type -> type.toString() } == listOf("F", "Z")
    }
    // The zoom setter already reaches the camera control, which also owns the flashlight.
    val torch = torchPath(setter.instructions.toList()) { control, result ->
        mutableClassDefBy(control).methods.singleOrNull {
            it.returnType == result && it.parameterTypes.map { type -> type.toString() } == listOf("Z")
        }?.name
    }
    camera.reportZoomState(listOfNotNull(setter.name, torch).joinToString(","))
    cls.methods.single { it.name == "close" && it.parameterTypes.isEmpty() }
        .addInstructions(0, "invoke-static {}, $HOOKS_CLASS->detachZoomCamera()V")
}

/**
 * Returns "field,getter,method" leading from the camera to its torch switch, or null when the zoom
 * setter no longer has that shape. [torchOn] names the control method returning the given type.
 */
internal fun torchPath(code: List<Instruction>, torchOn: (control: String, result: String) -> String?): String? {
    fun method(index: Int) = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
    val apply = code.indices.singleOrNull { i ->
        val ref = method(i)
        ref != null && ref.parameterTypes.map { it.toString() } == listOf("F") && ref.returnType.startsWith("L") &&
            !ref.returnType.startsWith("Ljava/")
    } ?: return null
    val control = method(apply)!!
    val getter = (apply - 1 downTo 0).firstOrNull { i ->
        method(i)?.let { it.parameterTypes.isEmpty() && it.returnType.startsWith("L") } == true
    }?.let { method(it) } ?: return null
    val field = code.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        .firstOrNull { it.type == getter.definingClass } ?: return null
    val torch = torchOn(control.definingClass, control.returnType) ?: return null
    return "${field.name},${getter.name},$torch"
}

/** Hands the hook the camera on entry and each computed zoom state just before it is returned. */
internal fun MutableMethod.reportZoomState(setter: String) {
    // v0 is the only local and nothing is live in it on entry.
    check(implementation!!.registerCount - parameterTypes.size - 1 >= 1) { "No local register for the zoom hook" }
    instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }.toList()
        .asReversed()
        .forEach { index ->
            val result = (instructions.elementAt(index) as OneRegisterInstruction).registerA
            addInstructions(index, "invoke-static/range {v$result .. v$result}, $HOOKS_CLASS->zoomState(Ljava/lang/Object;)V")
        }
    addInstructions(
        0,
        """
            const-string v0, "$setter"
            invoke-static {p0, v0}, $HOOKS_CLASS->attachZoomCamera(Ljava/lang/Object;Ljava/lang/String;)V
        """.trimIndent(),
    )
}

private val deletedMomentsFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("users/*/deleted_moments"),
)

internal fun BytecodePatchContext.installDeletedMomentsGuardHook() {
    deletedMomentsFingerprint.methodOrNull?.filterDeletedMomentsQuery()
}

internal fun MutableMethod.filterDeletedMomentsQuery() {
    val body = instructions.toList()
    if (body.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "deletedMomentsSince" }) return
    val path = body.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "users/*/deleted_moments"
    }
    val bound = body.subList(0, path).indexOfLast {
        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == "Ljava/time/Instant;" && ref.name == "getEpochSecond"
    }
    check(bound >= 0) { "Unexpected Locket deleted moments query" }
    val register = (body[bound] as FiveRegisterInstruction).registerC
    addInstructions(
        bound,
        """
            invoke-static/range {v$register .. v$register}, $HOOKS_CLASS->deletedMomentsSince(Ljava/time/Instant;)Ljava/time/Instant;
            move-result-object v$register
        """.trimIndent(),
    )
}

private val pickerResultFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Landroid/content/Intent;", "I"),
    strings = listOf("androidx.activity.result.contract.extra.PERMISSIONS"),
)

internal fun BytecodePatchContext.installPhotoFitHook() = pickerResultFingerprint.method.filterPickedPhoto()

internal fun MutableMethod.filterPickedPhoto() {
    val body = instructions.toList()
    val end = body.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
    val cast = body.subList(0, end).indexOfLast { it.opcode == Opcode.CHECK_CAST }
    val register = (body[end] as OneRegisterInstruction).registerA
    check(
        cast >= 0 && end - cast == 1 && (body[cast] as OneRegisterInstruction).registerA == register &&
            ((body[cast] as ReferenceInstruction).reference as TypeReference).type == "Landroid/net/Uri;",
    ) { "Unexpected Locket picker result code" }
    addInstructions(
        cast + 1,
        """
            invoke-static/range {v$register .. v$register}, $HOOKS_CLASS->fitPickedPhoto(Landroid/net/Uri;)Landroid/net/Uri;
            move-result-object v$register
        """.trimIndent(),
    )
}

private const val CAPTION_CHARS = 200
private const val CAPTION_LINES = 4

internal fun BytecodePatchContext.installCaptionLimitHook() {
    val targets = mutableListOf<Triple<String, String, List<CharSequence>>>()
    classDefForEach { cls ->
        if (cls.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (method in cls.methods) {
            val body = method.implementation?.instructions?.toList() ?: continue
            if (captionLimitSites(body) != null) targets += Triple(cls.type, method.name, method.parameterTypes)
        }
    }
    check(targets.size == 2) { "Expected 2 Locket caption validators, found ${targets.size}" }
    for ((owner, name, params) in targets) {
        mutableClassDefBy(owner).methods.single { it.name == name && it.parameterTypes == params }.raiseCaptionLimits()
    }
}

private fun captionLimitSites(body: List<Instruction>): List<Pair<Int, String>>? {
    fun Instruction.literal(value: Int) =
        (this as? NarrowLiteralInstruction)?.narrowLiteral == value && this is OneRegisterInstruction
    val chars = body.indices.filter { i ->
        i >= 2 && body[i].literal(CAPTION_CHARS) &&
            ((body[i - 2] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.definingClass == "Ljava/lang/String;" && it.name == "length"
            } == true
    }
    val lines = chars.mapNotNull { start ->
        (start + 1..minOf(start + 8, body.lastIndex)).firstOrNull { body[it].literal(CAPTION_LINES) }
    }
    if (lines.isEmpty()) return null
    return chars.map { it to "captionCharLimit" } + lines.map { it to "captionLineLimit" }
}

internal fun MutableMethod.raiseCaptionLimits() {
    val sites = checkNotNull(captionLimitSites(instructions.toList())) { "No caption limit here" }
    for ((index, hook) in sites.sortedByDescending { it.first }) {
        val register = (instructions.elementAt(index) as OneRegisterInstruction).registerA
        replaceInstruction(index, "invoke-static {}, $HOOKS_CLASS->$hook()I")
        addInstructions(index + 1, "move-result v$register")
    }
}

private val reactRequestSerializerFingerprint = Fingerprint(
    name = "<clinit>",
    returnType = "V",
    strings = listOf("com.locket.api.generated.ReactToMomentRequest", "from_memory"),
)

internal fun BytecodePatchContext.installHistoryReactionFixHook() {
    val clinit = reactRequestSerializerFingerprint.methodOrNull ?: return
    val serializerCls = mutableClassDefByOrNull(clinit.definingClass) ?: return
    val serializeMethod = serializerCls.methods.firstOrNull {
        it.name == "a" && it.parameterTypes.size == 2 && it.returnType == "V"
    } ?: return
    val checkCastType = serializeMethod.implementation?.instructions
        ?.firstOrNull { it.opcode == Opcode.CHECK_CAST }
        ?.let { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type }
        ?: return
    val reqCls = mutableClassDefByOrNull(checkCastType) ?: return
    val ctor = reqCls.methods.firstOrNull { m ->
        m.name == "<init>" && m.parameterTypes.size == 3 &&
            m.parameterTypes[1].toString() == "Ljava/lang/String;" &&
            m.parameterTypes[2].toString() == "Ljava/lang/String;"
    } ?: return
    val body = ctor.implementation?.instructions?.toList() ?: return
    if (body.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "shouldFixHistoryReactions" }) return
    // The 4th field assignment in the 3-arg constructor stores Absent into from_memory.
    val absentSgetIdx = body.indexOfFirst { it.opcode == Opcode.SGET_OBJECT }
    val absentPutIdx = if (absentSgetIdx >= 0) {
        (absentSgetIdx + 1 until body.size).firstOrNull { body[it].opcode == Opcode.IPUT_OBJECT } ?: -1
    } else -1
    if (absentSgetIdx < 0 || absentPutIdx < 0) return
    val sgetInsn = body[absentSgetIdx]
    val sgetRef = (sgetInsn as ReferenceInstruction).reference as FieldReference
    val vAbsent = (sgetInsn as OneRegisterInstruction).registerA
    val fieldType = sgetRef.type
    var presentType: String? = null
    classDefForEach { cd ->
        if (presentType == null && cd.superclass == fieldType &&
            cd.methods.any { m -> m.name == "<init>" && m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;") }
        ) {
            presentType = cd.type
        }
    }
    val pType = presentType ?: return
    val vTmp = if (vAbsent == 0) 1 else 0
    ctor.addInstructionsWithLabels(
        absentPutIdx,
        """
            invoke-static {}, $HOOKS_CLASS->shouldFixHistoryReactions()Z
            move-result v$vTmp
            if-eqz v$vTmp, :kx_keep_absent
            new-instance v$vAbsent, $pType
            sget-object v$vTmp, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            invoke-direct {v$vAbsent, v$vTmp}, $pType;-><init>(Ljava/lang/Object;)V
        """.trimIndent(),
        ExternalLabel("kx_keep_absent", ctor.instructions.elementAt(absentPutIdx)),
    )
}

private val historyPhotoFingerprint = Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("HistoryPhoto(<redacted>)"),
)

private val historyPhotoParameters = listOf(
    "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;",
    "J", "I", "Ljava/lang/String;", "Ljava/lang/String;", "Z",
)

internal fun BytecodePatchContext.installAutoSaveHook() =
    mutableClassDefBy(historyPhotoFingerprint.method.definingClass).methods.single { method ->
        method.name == "<init>" &&
            method.parameterTypes.map { it.toString() }.take(historyPhotoParameters.size) == historyPhotoParameters
    }.reportHistoryPhoto()

/** At entry every parameter is untouched, and a range call needs no free register. */
internal fun MutableMethod.reportHistoryPhoto() = addInstructions(
    0,
    "invoke-static/range {p1 .. p10}, Lapp/zaxor/extension/locket/LocketAutoSave;->historyPhoto(" +
        "Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JI" +
        "Ljava/lang/String;Ljava/lang/String;Z)V",
)

private const val MOMENTS = "Lapp/zaxor/extension/locket/LocketMoments;"
private const val OBJECT = "Ljava/lang/Object;"
private const val TEXT = "Ljava/lang/String;"
private const val FN = "Lkotlin/jvm/functions/Function0;"
private const val TAP = "Lapp/zaxor/extension/locket/LocketWidgetTap;"

private fun MutableMethod.storedFields() = instructions.mapNotNull {
    val field = (it as? ReferenceInstruction)?.reference as? FieldReference
    if (it.opcode in setOf(Opcode.IPUT, Opcode.IPUT_BOOLEAN, Opcode.IPUT_OBJECT, Opcode.IPUT_WIDE) && field?.definingClass == definingClass) field else null
}.toList()

internal fun BytecodePatchContext.installHistoryBinding() {
    val photo = mutableClassDefBy(historyPhotoFingerprint.method.definingClass).methods.single {
        it.name == "<init>" && it.parameterTypes.take(9) == historyPhotoParameters
    }.storedFields()
    check(photo.take(9).map { it.type } == historyPhotoParameters)
    val fields = listOf(0, 1, 3, 4, 7, 8, 11).joinToString(",") { photo[it].name }
    val state = mutableClassDefBy(toStringWith("HistoryState(photos=").method.definingClass).methods.single {
        it.name == "<init>" && it.parameterTypes.size == 28 && it.parameterTypes[1] == "Ljava/util/List;" &&
            it.parameterTypes[14] == TEXT
    }
    val end = state.instructions.toList().indexOfLast { it.opcode == Opcode.RETURN_VOID }
    check(state.implementation!!.registerCount == 29 && state.isParamIntactBefore(2, end) && state.isParamIntactBefore(15, end))
    state.addInstructions(end, """
        const-string v1, "$fields"
        invoke-static {p2, p15, v1}, $MOMENTS->history(Ljava/util/List;${TEXT}${TEXT})V
    """.trimIndent())
}

internal fun BytecodePatchContext.installReactions() {
    val screen = Fingerprint(strings = listOf("history zoom fade", "reaction bar collapse", "own moment activity")).method
    val model = historyPhotoFingerprint.method.definingClass
    val target = screen.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.single {
        it.name == "<init>" && it.parameterTypes.size == 6 && it.parameterTypes.take(3) == listOf("Z", "Z", model) &&
            it.parameterTypes[4] == "Lkotlin/jvm/functions/Function2;"
    }
    val cls = mutableClassDefBy(target.definingClass)
    val callback = cls.methods.single { it.parameterTypes == listOf(OBJECT, OBJECT, OBJECT) && it.returnType == OBJECT }
    val send = callback.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.single {
        it.parameterTypes == listOf(TEXT, TEXT, "D", "Z", TEXT) && it.definingClass == target.parameterTypes[3]
    }
    val ctor = cls.methods.single { it.name == "<init>" && it.parameterTypes == target.parameterTypes }
    check(ctor.implementation!!.registerCount == 7 && ctor.instructions.last().opcode == Opcode.RETURN_VOID)
    val end = ctor.instructions.count() - 1
    check((0..4).all { ctor.isParamIntactBefore(it, end) })
    ctor.addInstructions(end, """
        const-string v5, "${callback.name},${send.name}"
        invoke-static/range {p0 .. p5}, $MOMENTS->reaction(${OBJECT}ZZ${OBJECT}${OBJECT}${TEXT})V
    """.trimIndent())
}

internal fun MethodReference.isCombinedClick() = definingClass.startsWith("Landroidx/compose/foundation/") &&
    parameterTypes.size == 8 && parameterTypes.first() == returnType &&
    parameterTypes.drop(2) == listOf("Z", TEXT, FN, FN, FN, "I")

private fun BytecodePatchContext.chatRow(): MutableMethod? {
    val message = toStringWith("MessagePresentation(id=").methodOrNull?.definingClass ?: return null
    return Fingerprint(returnType = "V", custom = { method, _ ->
        method.parameterTypes.firstOrNull() == message && method.implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.isCombinedClick() == true
        } == true
    }).methodOrNull
}

private fun MutableMethod.combinedSite() = instructions.withIndex().single {
    ((it.value as? ReferenceInstruction)?.reference as? MethodReference)?.isCombinedClick() == true
}

internal fun BytecodePatchContext.installChatHold() {
    // Older supported hosts keep their read-receipt hook if the Compose row is absent.
    val row = chatRow() ?: return
    val site = row.combinedSite()
    val longPress = (site.value as? RegisterRangeInstruction)?.startRegister?.plus(4) ?: return
    val fields = mutableClassDefBy(row.parameterTypes.first().toString()).methods.singleOrNull {
        it.name == "<init>" && it.parameterTypes.size == 12 && it.parameterTypes.take(3) == listOf(TEXT, TEXT, "Z")
    }?.storedFields() ?: return
    if (fields.getOrNull(1)?.type != TEXT || !row.isParamIntactBefore(0, site.index)) return
    // The range already contains all eight arguments. Reuse the two zero temporaries and restore them.
    val code = row.instructions.toList()
    if (longPress > 255 || (code.getOrNull(site.index - 1) as? TwoRegisterInstruction)?.registerB != 15 ||
        (code.getOrNull(site.index - 2) as? TwoRegisterInstruction)?.registerB != 14) return
    row.addInstructions(site.index, """
        move-object/from16 v14, p0
        iget-object v14, v14, ${fields[1].definingClass}->${fields[1].name}:$TEXT
        move-object/from16 v15, v$longPress
        invoke-static {v14, v15}, $MOMENTS->hold($TEXT$OBJECT)$OBJECT
        move-result-object v$longPress
        check-cast v$longPress, $FN
        const/4 v14, 0x0
        const/4 v15, 0x0
    """.trimIndent())
}

internal fun BytecodePatchContext.installPhotoGesture() {
    val click = (checkNotNull(chatRow()).combinedSite().value as ReferenceInstruction).reference as MethodReference
    val card = Fingerprint(strings = listOf("history-card-photo", "photo zoom")).method
    val code = card.instructions.toList()
    val tag = code.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "history-card-photo" }
    val after = tag + 3
    check(tag >= 0 && card.isParamIntactBefore(0, after) && card.parameterTypes.first() == historyPhotoFingerprint.method.definingClass)
    check(code[after - 1].opcode == Opcode.MOVE_RESULT_OBJECT && code[after].opcode == Opcode.CONST_4 &&
        code[after + 2].opcode == Opcode.MOVE_RESULT_OBJECT)
    val result = (code[after - 1] as OneRegisterInstruction).registerA
    val tmp = (code[after] as OneRegisterInstruction).registerA
    val spare = (code[after + 2] as OneRegisterInstruction).registerA
    val next = code[after + 1] as FiveRegisterInstruction
    check(next.registerCount == 2 && spare !in listOf(next.registerC, next.registerD) && maxOf(result, tmp, spare) < 16)
    val owner = click.definingClass.drop(1).dropLast(1).replace('/', '.')
    card.addInstructions(after, """
        move-object/from16 v$tmp, p0
        const-string v$spare, "$owner,${click.name}"
        invoke-static {v$result, v$tmp, v$spare}, $MOMENTS->photo($OBJECT$OBJECT$TEXT)$OBJECT
        move-result-object v$result
        check-cast v$result, ${click.returnType}
    """.trimIndent())
}

internal fun BytecodePatchContext.installWidgetBinding() {
    val record = mutableClassDefBy(toStringWith("MomentRecord(<redacted>)").method.definingClass).methods.single {
        it.name == "<init>" && it.parameterTypes.take(4) == listOf("I", TEXT, TEXT, TEXT)
    }
    record.addInstructions(0, "invoke-static/range {p2 .. p3}, $TAP->owner($TEXT$TEXT)V")
    val content = toStringWith("WidgetView(<redacted>)").method.definingClass
    val id = mutableClassDefBy(content).methods.single { it.name == "<init>" }.storedFields().first()
    val render = widgetBitmapComposer.method
    val code = render.instructions.toList()
    val read = code.indices.single { code[it].opcode == Opcode.IGET_OBJECT &&
        ((code[it] as ReferenceInstruction).reference as FieldReference).type == content }
    val click = code.indices.single { code[it].calls(REMOTE_VIEWS, "setOnClickPendingIntent") }
    val call = code[click] as FiveRegisterInstruction
    check(id.type == TEXT && read < click && code[read + 1].opcode == Opcode.IGET_OBJECT &&
        code[click + 1].opcode == Opcode.RETURN_OBJECT && (code[click + 1] as OneRegisterInstruction).registerA == call.registerC)
    val model = (code[read] as OneRegisterInstruction).registerA
    val tmp = (code[read + 1] as OneRegisterInstruction).registerA
    render.replaceInstruction(click, "invoke-static {v${call.registerC}, v${call.registerD}, v${call.registerE}}, " +
        "$TAP->bind(${REMOTE_VIEWS}ILandroid/app/PendingIntent;)$REMOTE_VIEWS")
    render.addInstructions(click + 1, "move-result-object v${call.registerC}")
    render.addInstructions(read + 1, """
        const-string v$tmp, "${id.name}"
        invoke-static {v$model, v$tmp}, $TAP->content($OBJECT$TEXT)V
    """.trimIndent())
}

private fun installGoldExtraHooks(
    checkMethod: MutableMethod,
    ctor: MutableMethod,
    statusMethod: MutableMethod?,
) {
    if (ctor.instructions.take(8).none {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == HOOKS_CLASS && ref.name == "resolveGoldBoolean" &&
                it.toString().contains("p3")
        }
    ) {
        ctor.addInstructions(
            0,
            """
                invoke-static {p3}, $HOOKS_CLASS->resolveGoldBoolean(Z)Z
                move-result p3
                invoke-static {p4}, $HOOKS_CLASS->resolveGoldBoolean(Z)Z
                move-result p4
                invoke-static {p7, p8}, $HOOKS_CLASS->resolveGoldVideoDurationMs(J)J
                move-result-wide p7
            """.trimIndent(),
        )
    }
    statusMethod ?: return
    val entitledField = checkMethod.instructions.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? FieldReference)
            ?.takeIf { ref -> ref.type == statusMethod.returnType }
    }.firstOrNull() ?: return
    if (statusMethod.instructions.take(6).none {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == HOOKS_CLASS && ref.name == "resolveGoldBoolean"
        }
    ) {
        statusMethod.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-static {v0}, $HOOKS_CLASS->resolveGoldBoolean(Z)Z
                move-result v0
                if-eqz v0, :kx_gold_orig
                sget-object v0, ${entitledField.definingClass}->${entitledField.name}:${entitledField.type}
                return-object v0
                :kx_gold_orig
                nop
            """.trimIndent(),
        )
    }
}

private val unsendWindowFingerprint = Fingerprint(
    returnType = "Z",
    custom = { method, _ ->
        val body = method.implementation?.instructions
        method.parameterTypes.size == 2 &&
            method.parameterTypes[1].toString() == TEXT &&
            body != null &&
            body.any { it.calls("Ljava/lang/System;", "currentTimeMillis") } &&
            body.any { it.calls("Lkotlin/jvm/internal/Intrinsics;", "b") } &&
            body.any { (it as? WideLiteralInstruction)?.wideLiteral == 86400000L }
    },
)

/** Extends the 24-hour chat unsend window so any own message remains unsendable. */
internal fun BytecodePatchContext.installUnsendWindowHook() {
    val method = unsendWindowFingerprint.methodOrNull ?: return
    val body = method.instructions.toList()
    if (body.any { it.calls(HOOKS_CLASS, "resolveUnsendWindowMs") }) return
    val idx = body.indexOfFirst { (it as? WideLiteralInstruction)?.wideLiteral == 86400000L }
    if (idx < 0) return
    val reg = (body[idx] as? OneRegisterInstruction)?.registerA ?: return
    if (reg > 14) return
    method.addInstructions(
        idx + 1,
        """
            invoke-static {v$reg, v${reg + 1}}, $HOOKS_CLASS->resolveUnsendWindowMs(J)J
            move-result-wide v$reg
        """.trimIndent(),
    )
}
