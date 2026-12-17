/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/gold/UnlockLocketGoldPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor Locket Gold entitlement policy

package app.zaxor.patches.locket.gold

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.locket.misc.remoteConfigExplorerPatch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketPolicyKernel
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.guardBooleanReturnEarly
import app.zaxor.patches.locket.shared.guardObjectReturnStaticOrEmptyList
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.localRegisterCount
import app.zaxor.patches.locket.shared.queueBundleMutations
import app.zaxor.patches.locket.shared.smaliRegisterName
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val NATIVE_223_CONFIG_BRIDGE_CLASS = "Lapp/zaxor/extension/locket/LocketNative223ConfigBridge;"

private val goldAccessToStringFingerprint = Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("GoldAccess(resolved="),
)

private val goldBadgeRequestSerializerFingerprint = Fingerprint(
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("com.locket.api.generated.GoldBadgeRequest"),
)

private val goldBadgeSwitchStateToStringFingerprint = Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("GoldBadgeSwitchState(server="),
)

private val accountMenuProfileToStringFingerprint = Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("AccountMenuProfile(<redacted>)"),
)

private val hitFriendLimitFingerprint = Fingerprint(
    returnType = "Z",
    strings = listOf("hit_friend_limit"),
)

private val videoRecordingMaxDurationParserFingerprint = Fingerprint(
    returnType = "J",
    strings = listOf("android_camera_video_recording", "maximum_duration"),
)

private val nativeVideoTranscodeBitrateFingerprint = Fingerprint(
    strings = listOf("video/avc", "Not a video MIME type: %s"),
)

/**
 * Dual-architecture Locket Gold entitlement policy (fixes #83):
 * - React Native 1.247.3 (Hermes HBC v96): guards `androidGoldSubscriptionOverride` and
 *   `GoldSubscriptionWatcher` behind `RNFBConfigModule` and merges Gold `feature_gates`
 *   (`video`, `longer_video`, `custom_widget_frames`, `app_icon_picker`, `camera_theme`) via
 *   `LocketRemoteConfigStore` (`UniversalFirebaseConfigModule` + `FirebaseRemoteConfig`).
 * - Native Kotlin 2.2.3+: guards `GoldAccess` status checks, `hit_friend_limit`, and
 *   `LocketNative223ConfigBridge`.
 */
internal val unlockLocketGoldPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, remoteConfigExplorerPatch)

    execute {
        LocketPolicyKernel.bindFeaturePolicy(PatchFeatureId.UNLOCK_LOCKET_GOLD)

        // React Native 1.247.3 (Hermes HBC v96) Gold subscription override & watcher guard.
        // Automatically no-ops on Native Kotlin 2.2.3+ builds where assets/index.android.bundle is absent.
        queueBundleMutations(
            "Unlock Locket Gold",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidGoldSubscriptionOverride",
                configKey = "android_gold_subscription_override",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "GoldSubscriptionWatcher",
                configKey = "android_gold_subscription_override",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_NULL,
            ),
        )

        // Native 2.2.3+ GoldAccess entitlement check hook (resolved structurally via GoldAccess.toString()).
        // Exclude Object.equals(Object)Z so Kotlin StateFlow<GoldAccess> equality diffing is never corrupted.
        // Prefer live-toggleable status resolver GoldAccess.d(GoldFeature)Status (which has >= 1 local register
        // and feeds both direct status callers AND GoldAccess.a/b/c) so Master Pause & in-app OFF toggle work live.
        goldAccessToStringFingerprint.methodOrNull?.let { goldToString ->
            val goldClass = mutableClassDefBy(goldToString.definingClass)
            val boolChecks = goldClass.methods.filter { m ->
                m.returnType == "Z" &&
                    m.name != "equals" &&
                    m.implementation != null &&
                    (
                        (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                            m.parameterTypes.size == 1 &&
                            m.parameterTypes[0].toString() != "Ljava/lang/Object;") ||
                            (AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.size == 2)
                        )
            }

            var statusGuarded = false
            val instanceCheck = boolChecks.firstOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) }
            if (instanceCheck != null) {
                val featureType = instanceCheck.parameterTypes[0].toString()
                val checkInsns = instanceCheck.instructions
                val statusCallRef = checkInsns.firstNotNullOfOrNull { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null &&
                        ref.definingClass == goldClass.type &&
                        ref.parameterTypes.size == 1 &&
                        ref.parameterTypes[0].toString() == featureType &&
                        ref.returnType.startsWith("L") &&
                        ref.returnType != "Ljava/lang/Object;" &&
                        ref.returnType != "Ljava/lang/String;"
                    ) {
                        ref
                    } else {
                        null
                    }
                }
                val enabledFieldRef = statusCallRef?.let { callRef ->
                    checkInsns.firstNotNullOfOrNull { insn ->
                        if (insn.opcode != Opcode.SGET_OBJECT) return@firstNotNullOfOrNull null
                        val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                        if (ref != null && ref.type == callRef.returnType) ref else null
                    }
                }
                if (statusCallRef != null && enabledFieldRef != null) {
                    val statusMethod = goldClass.methods.firstOrNull { m ->
                        !AccessFlags.STATIC.isSet(m.accessFlags) &&
                            m.name == statusCallRef.name &&
                            m.parameterTypes == statusCallRef.parameterTypes &&
                            m.returnType == statusCallRef.returnType &&
                            m.implementation != null &&
                            m.localRegisterCount() >= 1
                    }
                    if (statusMethod != null) {
                        statusMethod.guardObjectReturnStaticOrEmptyList(
                            PatchFeatureId.UNLOCK_LOCKET_GOLD,
                            "${enabledFieldRef.definingClass}->${enabledFieldRef.name}:${enabledFieldRef.type}",
                        )
                        statusGuarded = true
                    }
                }
            }

            if (!statusGuarded) {
                boolChecks.forEach { it.guardBooleanReturnEarly(PatchFeatureId.UNLOCK_LOCKET_GOLD, true) }
            }

            // Also resolve GoldAccess.entitled and GoldAccess.confirmed structurally from GoldAccess.toString()
            // and override them in GoldAccess's primary constructor when UNLOCK_LOCKET_GOLD is active.
            // Callers such as Camera Roll / gallery upload read GoldAccess.entitled directly after server
            // sync, which previously locked out subsequent gallery uploads after the first use.
            val toStringInsns = goldToString.implementation?.instructions?.toList().orEmpty()
            var seenEntitled = false
            var seenConfirmed = false
            var entitledFieldName: String? = null
            var confirmedFieldName: String? = null
            for (insn in toStringInsns) {
                if (insn is ReferenceInstruction) {
                    val ref = insn.reference
                    if (ref is com.android.tools.smali.dexlib2.iface.reference.StringReference) {
                        val s = ref.string
                        if (s.contains("entitled=")) seenEntitled = true
                        if (s.contains("confirmed=")) seenConfirmed = true
                    } else if (insn.opcode == Opcode.IGET_BOOLEAN && ref is FieldReference &&
                        ref.definingClass == goldClass.type && ref.type == "Z"
                    ) {
                        if (seenEntitled && entitledFieldName == null) {
                            entitledFieldName = ref.name
                        } else if (seenConfirmed && confirmedFieldName == null) {
                            confirmedFieldName = ref.name
                        }
                    }
                }
            }
            val targetBoolFields = setOfNotNull(entitledFieldName, confirmedFieldName)
            if (targetBoolFields.isNotEmpty()) {
                val primaryCtor = goldClass.methods.firstOrNull { m ->
                    m.name == "<init>" &&
                        !AccessFlags.SYNTHETIC.isSet(m.accessFlags) &&
                        m.parameterTypes.size >= 5 &&
                        m.implementation != null
                }
                if (primaryCtor != null) {
                    val ctorInsns = primaryCtor.instructions
                    val putIndices = ctorInsns.indices.filter { idx ->
                        val insn = ctorInsns[idx]
                        insn.opcode == Opcode.IPUT_BOOLEAN && run {
                            val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                            ref != null && ref.definingClass == goldClass.type && ref.name in targetBoolFields
                        }
                    }.sortedDescending()
                    for (putIdx in putIndices) {
                        val srcReg = (ctorInsns[putIdx] as? TwoRegisterInstruction)?.registerA ?: continue
                        if (srcReg in 0..15) {
                            val regName = primaryCtor.smaliRegisterName(srcReg)
                            primaryCtor.addInstructions(
                                putIdx,
                                """
                                    invoke-static {$regName}, $NATIVE_223_CONFIG_BRIDGE_CLASS->resolveGoldEntitled(Z)Z
                                    move-result $regName
                                """.trimIndent(),
                            )
                        }
                    }
                }
            }
        }

        // Native 2.2.3+ client-side friend limit check bypass.
        hitFriendLimitFingerprint.methodOrNull?.let { friendLimitMethod ->
            mutableClassDefBy(friendLimitMethod.definingClass).methods
                .firstOrNull {
                    it.name == friendLimitMethod.name &&
                        it.parameterTypes == friendLimitMethod.parameterTypes &&
                        it.returnType == "Z"
                }
                ?.guardBooleanReturnEarly(PatchFeatureId.UNLOCK_LOCKET_GOLD, false)
        }

        // Native 2.4.1+ video recording duration range-check lift (500 <= durationMs < 10001 -> < 60001):
        // Structurally scans app classes for every (const-wide 500L + cmp-long + const-wide 10001L + cmp-long)
        // validator so Remote Config parsing AND the camera video recorder start lambda both accept up to 60s.
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/zaxor/") || cls.type.startsWith("Landroidx/") ||
                cls.type.startsWith("Landroid/") || cls.type.startsWith("Ljava/") ||
                cls.type.startsWith("Lkotlin/")
            ) {
                return@classDefForEach
            }
            var needsLift = false
            for (m in cls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val insn = insns[i]
                    if ((insn.opcode == Opcode.CONST_WIDE_16 ||
                            insn.opcode == Opcode.CONST_WIDE_32 ||
                            insn.opcode == Opcode.CONST_WIDE) &&
                        insn is WideLiteralInstruction &&
                        insn.wideLiteral == 10_001L
                    ) {
                        val has500Before = (maxOf(0, i - 12) until i).any { j ->
                            val prev = insns[j]
                            (prev.opcode == Opcode.CONST_WIDE_16 ||
                                prev.opcode == Opcode.CONST_WIDE_32 ||
                                prev.opcode == Opcode.CONST_WIDE) &&
                                prev is WideLiteralInstruction &&
                                prev.wideLiteral == 500L
                        }
                        val hasCmpAfter = (i + 1 until minOf(insns.size, i + 4)).any { j ->
                            insns[j].opcode == Opcode.CMP_LONG
                        }
                        if (has500Before && hasCmpAfter) {
                            needsLift = true
                            break
                        }
                    }
                }
                if (needsLift) break
            }
            if (!needsLift) return@classDefForEach
            val mutableCls = mutableClassDefBy(cls.type)
            for (m in mutableCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val indicesToLift = mutableListOf<Pair<Int, Int>>()
                for (i in insns.indices) {
                    val insn = insns[i]
                    if ((insn.opcode == Opcode.CONST_WIDE_16 ||
                            insn.opcode == Opcode.CONST_WIDE_32 ||
                            insn.opcode == Opcode.CONST_WIDE) &&
                        insn is WideLiteralInstruction &&
                        insn is OneRegisterInstruction &&
                        insn.wideLiteral == 10_001L
                    ) {
                        val has500Before = (maxOf(0, i - 12) until i).any { j ->
                            val prev = insns[j]
                            (prev.opcode == Opcode.CONST_WIDE_16 ||
                                prev.opcode == Opcode.CONST_WIDE_32 ||
                                prev.opcode == Opcode.CONST_WIDE) &&
                                prev is WideLiteralInstruction &&
                                prev.wideLiteral == 500L
                        }
                        val hasCmpAfter = (i + 1 until minOf(insns.size, i + 4)).any { j ->
                            insns[j].opcode == Opcode.CMP_LONG
                        }
                        if (hasCmpAfter) {
                            indicesToLift.add(i to insn.registerA)
                        }
                    }
                }
                for ((idx, reg) in indicesToLift) {
                    m.replaceInstruction(idx, "const-wide/32 v$reg, 0xea61")
                }
            }
        }

        // Native 2.5.1+ CaptureState.<init>(..., UUID, Bitmap, ..., J, Z) recordingDurationMs lift -> 60s:
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/zaxor/") || cls.type.startsWith("Landroidx/") ||
                cls.type.startsWith("Landroid/") || cls.type.startsWith("Ljava/") ||
                cls.type.startsWith("Lkotlin/") || cls.type.startsWith("Lcom/google/")
            ) {
                return@classDefForEach
            }
            for (m in cls.methods) {
                if (m.name != "<init>") continue
                val p = m.parameterTypes
                if (p.size == 18 &&
                    p[10].toString() == "Ljava/util/UUID;" &&
                    p[11].toString() == "Landroid/graphics/Bitmap;" &&
                    p[16].toString() == "J" &&
                    p[17].toString() == "Z"
                ) {
                    val mut = mutableClassDefBy(cls.type).methods.firstOrNull {
                        it.name == "<init>" && it.parameterTypes == m.parameterTypes
                    } ?: continue
                    val totalRegs = mut.implementation?.registerCount ?: continue
                    val paramRegs = p.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
                    val durReg = totalRegs - paramRegs +
                        p.subList(0, 16).sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
                    val insns = mut.implementation?.instructions?.toList() ?: continue
                    val superIdx = insns.indexOfFirst { insn ->
                        (insn as? ReferenceInstruction)?.reference?.toString()?.contains("-><init>(") == true
                    }
                    if (superIdx >= 0) {
                        mut.addInstructions(
                            superIdx + 1,
                            """
                                invoke-static/range { v$durReg .. v${durReg + 1} }, $NATIVE_223_CONFIG_BRIDGE_CLASS->resolveEffectiveRecordingDurationMs(J)J
                                move-result-wide v$durReg
                            """.trimIndent(),
                        )
                    }
                }
            }
        }

        // Native 2.4.1+ video upload file-size cap lift (1 <= file.length() < 6 MiB [0x600000] -> < 32 MiB [0x2000000]):
        // Structurally scans app classes for every (const-wide 1L + cmp-long + const-wide/32 0x600000 + cmp-long)
        // validator so 15s-60s HD videos pass post-transcode preview & Firebase Storage upload cleanly.
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/zaxor/") || cls.type.startsWith("Landroidx/") ||
                cls.type.startsWith("Landroid/") || cls.type.startsWith("Ljava/") ||
                cls.type.startsWith("Lkotlin/")
            ) {
                return@classDefForEach
            }
            var needsSizeLift = false
            for (m in cls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val insn = insns[i]
                    if ((insn.opcode == Opcode.CONST_WIDE_32 || insn.opcode == Opcode.CONST_WIDE) &&
                        insn is WideLiteralInstruction &&
                        insn.wideLiteral == 0x600000L
                    ) {
                        val has1Before = (maxOf(0, i - 10) until i).any { j ->
                            val prev = insns[j]
                            (prev.opcode == Opcode.CONST_WIDE_16 ||
                                prev.opcode == Opcode.CONST_WIDE_32 ||
                                prev.opcode == Opcode.CONST_WIDE) &&
                                prev is WideLiteralInstruction &&
                                prev.wideLiteral == 1L
                        }
                        val hasCmpAfter = (i + 1 until minOf(insns.size, i + 4)).any { j ->
                            insns[j].opcode == Opcode.CMP_LONG
                        }
                        if (has1Before && hasCmpAfter) {
                            needsSizeLift = true
                            break
                        }
                    }
                }
                if (needsSizeLift) break
            }
            if (!needsSizeLift) return@classDefForEach
            val mutableCls = mutableClassDefBy(cls.type)
            for (m in mutableCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val indicesToLift = mutableListOf<Pair<Int, Int>>()
                for (i in insns.indices) {
                    val insn = insns[i]
                    if ((insn.opcode == Opcode.CONST_WIDE_32 || insn.opcode == Opcode.CONST_WIDE) &&
                        insn is WideLiteralInstruction &&
                        insn is OneRegisterInstruction &&
                        insn.wideLiteral == 0x600000L
                    ) {
                        val has1Before = (maxOf(0, i - 10) until i).any { j ->
                            val prev = insns[j]
                            (prev.opcode == Opcode.CONST_WIDE_16 ||
                                prev.opcode == Opcode.CONST_WIDE_32 ||
                                prev.opcode == Opcode.CONST_WIDE) &&
                                prev is WideLiteralInstruction &&
                                prev.wideLiteral == 1L
                        }
                        val hasCmpAfter = (i + 1 until minOf(insns.size, i + 4)).any { j ->
                            insns[j].opcode == Opcode.CMP_LONG
                        }
                        if (has1Before && hasCmpAfter) {
                            indicesToLift.add(i to insn.registerA)
                        }
                    }
                }
                for ((idx, reg) in indicesToLift) {
                    m.replaceInstruction(idx, "const-wide/32 v$reg, 0x2000000")
                }
            }
        }

        // Native 2.4.1+ Media3 adaptive long-video bitrate hook:
        // Replaces the hardcoded 4,000,000 bps (0x003d0900) VideoEncoderSettings bitrate with
        // LocketVideoHelper.resolveNativeLongVideoBitrate(durationMs) so 15s-60s clips stay < 5.5 MiB
        // and pass Firebase Storage's hard 6 MiB server rule cleanly.
        for (match in nativeVideoTranscodeBitrateFingerprint.matchAll()) {
            val transcodeMethod = match.method
            val mutableMethod = mutableClassDefBy(transcodeMethod.definingClass).methods.firstOrNull {
                it.name == transcodeMethod.name &&
                    it.parameterTypes == transcodeMethod.parameterTypes &&
                    it.returnType == transcodeMethod.returnType
            }
            val insns = mutableMethod?.implementation?.instructions?.toList()
            if (mutableMethod != null && insns != null) {
                var durationLowReg = -1
                var bitrateIdx = -1
                var bitrateReg = -1
                var fileReg = -1
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (durationLowReg < 0 &&
                        insn.opcode == Opcode.CMP_LONG &&
                        insn is ThreeRegisterInstruction &&
                        i > 0
                    ) {
                        val prev = insns[i - 1]
                        if ((prev.opcode == Opcode.CONST_WIDE_16 || prev.opcode == Opcode.CONST_WIDE_32) &&
                            prev is WideLiteralInstruction &&
                            prev.wideLiteral == 2500L &&
                            insn.registerB in 0..14
                        ) {
                            durationLowReg = insn.registerB
                        }
                    }
                    if (bitrateIdx < 0 &&
                        insn.opcode == Opcode.CONST &&
                        insn is NarrowLiteralInstruction &&
                        insn is OneRegisterInstruction &&
                        insn.narrowLiteral == 4_000_000
                    ) {
                        bitrateIdx = i
                        bitrateReg = insn.registerA
                    }
                    if (bitrateIdx >= 0 && fileReg < 0 &&
                        insn.opcode == Opcode.INVOKE_STATIC &&
                        insn is FiveRegisterInstruction &&
                        insn is ReferenceInstruction
                    ) {
                        val ref = insn.reference as? MethodReference
                        if (ref != null &&
                            ref.definingClass == "Landroid/net/Uri;" &&
                            ref.name == "fromFile" &&
                            insn.registerC in 0..15
                        ) {
                            fileReg = insn.registerC
                            break
                        }
                    }
                }
                if (durationLowReg in 0..14 && bitrateIdx >= 0 && bitrateReg in 0..255) {
                    val durationHighReg = durationLowReg + 1
                    val invokeLine = if (fileReg in 0..15) {
                        "invoke-static {v$fileReg, v$durationLowReg, v$durationHighReg}, Lapp/zaxor/extension/locket/LocketVideoHelper;->resolveNativeLongVideoBitrate(Ljava/io/File;J)I"
                    } else {
                        "invoke-static {v$durationLowReg, v$durationHighReg}, Lapp/zaxor/extension/locket/LocketVideoHelper;->resolveNativeLongVideoBitrate(J)I"
                    }
                    mutableMethod.addInstructions(
                        bitrateIdx + 1,
                        """
                            $invokeLine
                            move-result v$bitrateReg
                        """.trimIndent(),
                    )
                }
            }
        }

        // Native 2.2.3+ Gold Badge switch persistence (Issue #116):
        // (1) Resolve GoldBadgeRequest via its kotlinx.serialization descriptor, trace the suspend
        //     lambda instantiating it and its enclosing repository toggle method, and short-circuit
        //     with local persistence when UNLOCK_LOCKET_GOLD is active so the switch never reverts OFF.
        goldBadgeRequestSerializerFingerprint.methodOrNull?.let { serializerClinit ->
            val serializerCls = mutableClassDefBy(serializerClinit.definingClass)
            val requestType = serializerCls.methods.asSequence()
                .filter { m ->
                    m.name != "<clinit>" &&
                        m.returnType == "V" &&
                        m.parameterTypes.size == 2 &&
                        m.parameterTypes[1].toString() == "Ljava/lang/Object;"
                }
                .mapNotNull { it.implementation }
                .flatMap { it.instructions.asSequence() }
                .firstNotNullOfOrNull { insn ->
                    if (insn.opcode == Opcode.CHECK_CAST) {
                        val t = ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type
                        if (t != null && t != serializerCls.type &&
                            !t.startsWith("Ljava/") && !t.startsWith("Lkotlin/")
                        ) {
                            t
                        } else {
                            null
                        }
                    } else {
                        null
                    }
                }
            if (requestType != null) {
                var coroutineType: String? = null
                var repoType: String? = null
                classDefForEach { cls ->
                    if (coroutineType != null) return@classDefForEach
                    if (cls.type == serializerCls.type || cls.type == requestType ||
                        cls.type.startsWith("Lapp/zaxor/") || cls.type.startsWith("Landroidx/") ||
                        cls.type.startsWith("Landroid/") || cls.type.startsWith("Ljava/") ||
                        cls.type.startsWith("Lkotlin/")
                    ) {
                        return@classDefForEach
                    }
                    val hasRequestInstantiation = cls.methods.any { m ->
                        m.name == "invokeSuspend" && m.implementation?.instructions?.any { insn ->
                            insn.opcode == Opcode.NEW_INSTANCE &&
                                ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type == requestType
                        } == true
                    }
                    if (!hasRequestInstantiation) return@classDefForEach
                    val ctor = cls.methods.firstOrNull { m ->
                        m.name == "<init>" && m.parameterTypes.size == 4 &&
                            m.parameterTypes[2].toString() == "Z"
                    }
                    if (ctor != null) {
                        coroutineType = cls.type
                        repoType = ctor.parameterTypes[0].toString()
                    }
                }
                val resolvedCoroutine = coroutineType
                val resolvedRepo = repoType
                if (resolvedCoroutine != null && resolvedRepo != null) {
                    val repoClass = mutableClassDefBy(resolvedRepo)
                    val toggleMethod = repoClass.methods.firstOrNull { m ->
                        m.returnType == "Ljava/lang/Object;" &&
                            m.parameterTypes.size == 3 &&
                            m.parameterTypes[1].toString() == "Z" &&
                            m.implementation?.instructions?.any { insn ->
                                insn.opcode == Opcode.NEW_INSTANCE &&
                                    ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type == resolvedCoroutine
                            } == true
                    }
                    if (toggleMethod != null && toggleMethod.localRegisterCount() >= 1) {
                        val impl = toggleMethod.implementation!!
                        val enabledReg = impl.registerCount - 2 // p0=this, p1=userId, p2=enabled, p3=cont
                        if (enabledReg in 0..15) {
                            toggleMethod.addInstructionsWithLabels(
                                0,
                                """
                                    invoke-static {p2}, $NATIVE_223_CONFIG_BRIDGE_CLASS->interceptGoldBadgeToggle(Z)Ljava/lang/Boolean;
                                    move-result-object v0
                                    if-eqz v0, :zaxor_stock_gold_badge
                                    return-object v0
                                """.trimIndent(),
                                ExternalLabel("zaxor_stock_gold_badge", toggleMethod.getInstruction(0)),
                            )
                        }
                    }
                }
            }
        }

        // (2) Resolve AccountMenuProfile.goldBadgeEnabled structurally via the coroutine bridging
        //     AccountMenuProfile -> GoldBadgeSwitchState, and apply the persisted local toggle
        //     inside AccountMenuProfile.<init> so the Gold Badge stays ON across restarts (#116).
        val profileToString = accountMenuProfileToStringFingerprint.methodOrNull
        val switchStateToString = goldBadgeSwitchStateToStringFingerprint.methodOrNull
        if (profileToString != null && switchStateToString != null) {
            val profileType = profileToString.definingClass
            val switchStateType = switchStateToString.definingClass
            var goldBadgeFieldName: String? = null
            classDefForEach { cls ->
                if (goldBadgeFieldName != null) return@classDefForEach
                if (cls.type == profileType || cls.type == switchStateType ||
                    cls.type.startsWith("Lapp/zaxor/") || cls.type.startsWith("Landroidx/") ||
                    cls.type.startsWith("Landroid/") || cls.type.startsWith("Ljava/") ||
                    cls.type.startsWith("Lkotlin/")
                ) {
                    return@classDefForEach
                }
                for (m in cls.methods) {
                    val insns = m.implementation?.instructions ?: continue
                    var refsSwitchState = false
                    var profileBoolField: String? = null
                    for (insn in insns) {
                        if (insn.opcode == Opcode.CHECK_CAST || insn.opcode == Opcode.NEW_INSTANCE) {
                            val t = ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type
                            if (t == switchStateType) refsSwitchState = true
                        } else if (insn.opcode == Opcode.IGET_BOOLEAN) {
                            val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                            if (ref != null && ref.definingClass == profileType && ref.type == "Z") {
                                profileBoolField = ref.name
                            }
                        }
                    }
                    if (refsSwitchState && profileBoolField != null) {
                        goldBadgeFieldName = profileBoolField
                        break
                    }
                }
            }
            if (goldBadgeFieldName != null) {
                val profileClass = mutableClassDefBy(profileType)
                val primaryCtor = profileClass.methods.firstOrNull { m ->
                    m.name == "<init>" &&
                        !AccessFlags.SYNTHETIC.isSet(m.accessFlags) &&
                        m.implementation != null
                }
                if (primaryCtor != null) {
                    val insns = primaryCtor.instructions
                    val putIdx = insns.indexOfFirst { insn ->
                        insn.opcode == Opcode.IPUT_BOOLEAN && run {
                            val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                            ref != null && ref.definingClass == profileType && ref.name == goldBadgeFieldName
                        }
                    }
                    if (putIdx >= 0) {
                        val srcReg = (insns[putIdx] as? TwoRegisterInstruction)?.registerA
                        if (srcReg != null && srcReg in 0..15) {
                            val regName = primaryCtor.smaliRegisterName(srcReg)
                            primaryCtor.addInstructions(
                                putIdx,
                                """
                                    invoke-static {$regName}, $NATIVE_223_CONFIG_BRIDGE_CLASS->resolveLocalGoldBadgeEnabled(Z)Z
                                    move-result $regName
                                """.trimIndent(),
                            )
                        }
                    }
                }
            }
        }
    }
}
