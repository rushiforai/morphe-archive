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
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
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
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val goldAccessToStringFingerprint = Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("GoldAccess(resolved="),
)

private val hitFriendLimitFingerprint = Fingerprint(
    returnType = "Z",
    strings = listOf("hit_friend_limit"),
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
    }
}
