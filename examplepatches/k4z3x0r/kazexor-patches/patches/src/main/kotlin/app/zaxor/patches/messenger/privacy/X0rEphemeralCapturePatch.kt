/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/X0rEphemeralCapturePatch.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room Ephemeral View-Once screen capture unlock & stealth screenshot guard

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.WAVE7_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.shared.isParamRegisterClobbered
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val THREAD_SCREENSHOT_DETECTOR =
    "Lcom/facebook/messaging/screenshotdetection/ThreadScreenshotDetector;"
private const val QUICKSILVER_SCREENSHOT_DETECTOR =
    "Lcom/facebook/quicksilver/screenshot/QuicksilverScreenshotDetector;"
private const val SCREENSHOT_CONTENT_OBSERVER =
    "Lcom/facebook/screenshot/ScreenshotContentObserver;"
private const val SCREEN_RECORD_CONTENT_OBSERVER =
    "Lcom/facebook/screenshot/ScreenRecordContentObserver;"
private const val EPHEMERAL_VIEWER_FRAGMENT =
    "Lcom/facebook/messaging/media/ephemeralmedia/viewer/EphemeralMediaViewerFragment;"
private const val MEDIA_VIEW_FRAGMENT =
    "Lcom/facebook/messaging/media/viewer/fragment/mediaview/MediaViewFragment;"
private const val EPHEMERAL_MEDIA_STATE =
    "Lcom/facebook/messaging/model/attachment/EphemeralMediaState;"
private const val THREAD_KEY_CLASS =
    "Lcom/facebook/messaging/model/threadkey/ThreadKey;"
private const val UPDATE_EPHEMERAL_REPO_COROUTINE =
    "Lcom/facebook/xapp/messaging/composer/broadcast/sdk/sender/viewonce/repo/UpdateEphemeralMediaStateRepository\$updateEphemeralMediaState\$1;"
private const val UPDATE_EPHEMERAL_REMOTE_DS =
    "Lcom/facebook/xapp/messaging/composer/broadcast/sdk/sender/viewonce/repo/remote/UpdateEphemeralMediaStateRemoteDataSource;"

@Suppress("unused")
val x0rEphemeralCapturePatch = bytecodePatch(
    name = "Ephemeral capture & stealth screenshot shield",
    description = "Unlocks screen capture, unlimited View-Once replay, and automatic X0R Vault archiving on View Once / ephemeral media while suppressing Android 14+ and legacy screenshot detection alerts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_EPHEMERAL_CAPTURE)
        var hooks = 0

        // 1. Suppress Android 14+ Activity.registerScreenCaptureCallback registration structurally
        classDefForEach { cls ->
            val hasReg = cls.methods.any { m ->
                m.returnType == "V" &&
                    m.implementation?.instructions?.any { ins ->
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                        ref?.name == "registerScreenCaptureCallback" &&
                            ref.definingClass == "Landroid/app/Activity;"
                    } == true
            }
            if (hasReg) {
                val mCls = mutableClassDefBy(cls.type)
                mCls.methods.filter { m ->
                    m.returnType == "V" &&
                        m.implementation?.instructions?.any { ins ->
                            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                            ref?.name == "registerScreenCaptureCallback" &&
                                ref.definingClass == "Landroid/app/Activity;"
                        } == true
                }.forEach { m ->
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $WAVE7_CLASS->shouldSuppressCaptureNotice()Z
                            move-result v0
                            if-eqz v0, :zaxor_allow_cap_reg
                            return-void
                            :zaxor_allow_cap_reg
                            nop
                        """.trimIndent(),
                    )
                    hooks++
                }
            }
        }

        // 2. Suppress ThreadScreenshotDetector, QuicksilverScreenshotDetector & ContentObserver screenshot alerts
        listOf(
            THREAD_SCREENSHOT_DETECTOR,
            QUICKSILVER_SCREENSHOT_DETECTOR,
            SCREENSHOT_CONTENT_OBSERVER,
            SCREEN_RECORD_CONTENT_OBSERVER,
        ).forEach { desc ->
            mutableClassDefByOrNull(desc)?.methods?.filter { m ->
                !AccessFlags.CONSTRUCTOR.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.implementation != null &&
                    (m.parameterTypes.isEmpty() || m.name == "onChange")
            }?.forEach { m ->
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $WAVE7_CLASS->shouldSuppressCaptureNotice()Z
                        move-result v0
                        if-eqz v0, :zaxor_allow_det
                        return-void
                        :zaxor_allow_det
                        nop
                    """.trimIndent(),
                )
                hooks++
            }
        }

        // 3. Structurally intercept EVERY non-payment Window.setFlags / addFlags / setAttributes call site
        //    (even when FLAG_SECURE is passed via helper params, combined bitmasks, or LayoutParams.flags)
        //    and Android 13+ Activity.setRecentsScreenshotEnabled, immediately clearing FLAG_SECURE when
        //    X0R Ephemeral Capture is active (while respecting SECURE_CHAT and MessengerAppLock).
        classDefForEach { cls ->
            if (cls.type.startsWith(app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX)) return@classDefForEach
            if (cls.type.contains("payments", ignoreCase = true) || cls.type.contains("CardForm")) return@classDefForEach
            val matchingIds = cls.methods.filter { m ->
                val insns = m.implementation?.instructions ?: return@filter false
                insns.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    (
                        ref?.definingClass == "Landroid/view/Window;" &&
                            (ref.name == "setFlags" || ref.name == "addFlags" || ref.name == "setAttributes")
                        ) || (
                        ref?.definingClass == "Landroid/app/Activity;" &&
                            ref.name == "setRecentsScreenshotEnabled"
                        )
                }
            }.map { it.name + it.parameterTypes.joinToString("") + it.returnType }
            if (matchingIds.isEmpty()) return@classDefForEach

            val mCls = mutableClassDefBy(cls.type)
            for (m in mCls.methods) {
                val sig = m.name + m.parameterTypes.joinToString("") + m.returnType
                if (sig !in matchingIds) continue
                val insns = m.implementation!!.instructions.toList()
                val callIndices = insns.indices.filter { idx ->
                    val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
                    (
                        ref?.definingClass == "Landroid/view/Window;" &&
                            (ref.name == "setFlags" || ref.name == "addFlags" || ref.name == "setAttributes")
                        ) || (
                        ref?.definingClass == "Landroid/app/Activity;" &&
                            ref.name == "setRecentsScreenshotEnabled"
                        )
                }.sortedDescending()
                for (idx in callIndices) {
                    val callIns = insns[idx]
                    val ref = (callIns as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val targetReg = when (callIns) {
                        is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction -> callIns.registerC
                        is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction -> callIns.startRegister
                        else -> -1
                    }
                    if (targetReg >= 0) {
                        if (ref.definingClass == "Landroid/view/Window;") {
                            m.addInstructions(
                                idx + 1,
                                "invoke-static/range {v$targetReg .. v$targetReg}, $WAVE7_CLASS->clearEphemeralSecureFlag(Landroid/view/Window;)V",
                            )
                        } else {
                            m.addInstructions(
                                idx + 1,
                                "invoke-static/range {v$targetReg .. v$targetReg}, $WAVE7_CLASS->restoreRecentsScreenshotIfAllowed(Landroid/app/Activity;)V",
                            )
                        }
                        hooks++
                    }
                }
            }
        }

        // 4. Unlimited View-Once Replay (Local/Msys): structurally block methods that transition
        //    EphemeralMediaState (SEEN/EXPIRED) for a ThreadKey when X0R Ephemeral Capture is active.
        classDefForEach { cls ->
            if (cls.type.startsWith(app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX)) return@classDefForEach
            if (cls.type == EPHEMERAL_MEDIA_STATE) return@classDefForEach
            val matchingSigs = cls.methods.filter { m ->
                !AccessFlags.CONSTRUCTOR.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.implementation != null &&
                    m.parameterTypes.any { it.toString() == EPHEMERAL_MEDIA_STATE } &&
                    m.parameterTypes.any { it.toString() == THREAD_KEY_CLASS }
            }.map { it.name + it.parameterTypes.joinToString("") + it.returnType }
            if (matchingSigs.isEmpty()) return@classDefForEach
            val mCls = mutableClassDefBy(cls.type)
            for (m in mCls.methods) {
                val sig = m.name + m.parameterTypes.joinToString("") + m.returnType
                if (sig !in matchingSigs) continue
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $WAVE7_CLASS->shouldPreventViewOnceExpire()Z
                        move-result v0
                        if-eqz v0, :zaxor_allow_ephemeral_state
                        return-void
                        :zaxor_allow_ephemeral_state
                        nop
                    """.trimIndent(),
                )
                hooks++
            }
        }

        // 5. Unlimited View-Once Replay (Remote GraphQL): block UpdateEphemeralMediaStateMutation
        //    so Meta's server never marks the View-Once photo/video as SEEN/EXPIRED.
        mutableClassDefByOrNull(UPDATE_EPHEMERAL_REPO_COROUTINE)?.methods
            ?.firstOrNull { it.name == "invokeSuspend" && it.returnType == "Ljava/lang/Object;" && it.implementation != null }
            ?.let { m ->
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $WAVE7_CLASS->shouldPreventViewOnceExpire()Z
                        move-result v0
                        if-eqz v0, :zaxor_allow_vo_repo
                        invoke-static {}, $WAVE7_CLASS->kotlinUnitOrNull()Ljava/lang/Object;
                        move-result-object v0
                        return-object v0
                        :zaxor_allow_vo_repo
                        nop
                    """.trimIndent(),
                )
                hooks++
            }

        mutableClassDefByOrNull(UPDATE_EPHEMERAL_REMOTE_DS)?.methods
            ?.filter {
                !AccessFlags.CONSTRUCTOR.isSet(it.accessFlags) &&
                    it.returnType == "Ljava/lang/Object;" &&
                    it.parameterTypes.size >= 2 &&
                    it.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                    it.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                    it.implementation != null
            }?.forEach { m ->
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $WAVE7_CLASS->shouldPreventViewOnceExpire()Z
                        move-result v0
                        if-eqz v0, :zaxor_allow_vo_remote
                        invoke-static {}, $WAVE7_CLASS->kotlinUnitOrNull()Ljava/lang/Object;
                        move-result-object v0
                        return-object v0
                        :zaxor_allow_vo_remote
                        nop
                    """.trimIndent(),
                )
                hooks++
            }

        // 6. Unlimited View-Once Replay (E2EE Armadillo / Msys SdkViewOnceActionSendBinder):
        //    Structurally intercept any void method emitting "openedViewOnceMessage: type=VIEW_ONCE_ACTION otid="
        //    or tagged "SdkViewOnceActionSendBinder" so opening a View-Once photo/video in E2EE or standard
        //    threads NEVER sends VIEW_ONCE_ACTION to Msys/server — keeping the message permanently replayable!
        classDefForEach { cls ->
            if (cls.type.startsWith(app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX)) return@classDefForEach
            val matchingSigs = cls.methods.filter { m ->
                !AccessFlags.CONSTRUCTOR.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.implementation?.instructions?.any { ins ->
                        val ref = (ins as? ReferenceInstruction)?.reference
                        ref is com.android.tools.smali.dexlib2.iface.reference.StringReference &&
                            (ref.string == "SdkViewOnceActionSendBinder" ||
                                ref.string.startsWith("openedViewOnceMessage: type=VIEW_ONCE_ACTION"))
                    } == true
            }.map { it.name + it.parameterTypes.joinToString("") + it.returnType }
            if (matchingSigs.isEmpty()) return@classDefForEach
            val mCls = mutableClassDefBy(cls.type)
            for (m in mCls.methods) {
                val sig = m.name + m.parameterTypes.joinToString("") + m.returnType
                if (sig !in matchingSigs) continue
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $WAVE7_CLASS->shouldPreventViewOnceExpire()Z
                        move-result v0
                        if-eqz v0, :zaxor_allow_vo_action
                        return-void
                        :zaxor_allow_vo_action
                        nop
                    """.trimIndent(),
                )
                hooks++
            }
        }

        // 7. Auto-Archive opened View-Once media into X0R Vault from BOTH EphemeralMediaViewerFragment
        //    and MediaViewFragment (when arguments contain is_view_once_message=true on 590 E2EE).
        mutableClassDefByOrNull(EPHEMERAL_VIEWER_FRAGMENT)?.methods
            ?.firstOrNull { it.name == "onResume" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null }
            ?.let { m ->
                m.addInstructions(
                    0,
                    "invoke-static {p0}, $WAVE7_CLASS->captureEphemeralViewerToVault(Ljava/lang/Object;)V",
                )
                hooks++
            }

        mutableClassDefByOrNull(MEDIA_VIEW_FRAGMENT)?.methods
            ?.firstOrNull { it.name == "onResume" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null }
            ?.let { m ->
                m.addInstructions(
                    0,
                    "invoke-static {p0}, $WAVE7_CLASS->captureMediaViewIfViewOnce(Ljava/lang/Object;)V",
                )
                hooks++
            }

        if (hooks == 0) {
            throw PatchException("X0R Ephemeral capture: no screenshot detection or ephemeral viewer hooks matched on 590")
        }
    }
}
