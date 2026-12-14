/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/MessengerWaveNPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-Room Wave N: Cross-Platform Flagship Finale (8 patches -> 224 total)

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETUP
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val x0rChromeCustomTabsBridgePatch = bytecodePatch(
    name = "Chrome Custom Tabs link bridge",
    description = "Opens shared web links in Android Custom Tabs (Chrome / Brave) so you keep browser cookies and ad-blocking while returning straight to chat on Back. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CHROME_CUSTOM_TABS_BRIDGE)
    }
}

@Suppress("unused")
val x0rShoulderSurfNameMaskPatch = bytecodePatch(
    name = "Shoulder-surf contact name mask",
    description = "Masks contact display names in inbox rows and chat headers behind neutral aliases for public privacy or screen recordings. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SHOULDER_SURF_NAME_MASK)
    }
}

@Suppress("unused")
val x0rGhostEyeQuickSwitchPatch = bytecodePatch(
    name = "One-tap ghost eye switch",
    description = "Adds a one-tap quick toggle inside Messenger Aurora to switch instantly between Ghost Read (hiding Seen) and normal read receipts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_GHOST_EYE_QUICK_SWITCH)
    }
}

@Suppress("unused")
val x0rStoryAutoLoopReplayPatch = bytecodePatch(
    name = "Story auto-loop replay",
    description = "Continuously loops video Stories smoothly until you manually tap or swipe to the next Story. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_STORY_AUTO_LOOP_REPLAY)
    }
}

@Suppress("unused")
val x0rTaskerAutomationBridgePatch = bytecodePatch(
    name = "Tasker & automation broadcast bridge",
    description = "Emits opt-in local Android broadcasts for VIP messages and call events so power users can build Tasker or MacroDroid automations (Zero PII by default). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_TASKER_AUTOMATION_BRIDGE)
    }
}

@Suppress("unused")
val x0rShakeToLockShieldPatch = bytecodePatch(
    name = "Shake-to-lock emergency shield",
    description = "Uses the phone's accelerometer to trigger the privacy blur shield instantly whenever you give your device a quick shake. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SHAKE_TO_LOCK_SHIELD)
    }
}

@Suppress("unused")
val x0rChatQrVietQrBridgePatch = bytecodePatch(
    name = "Chat QR & VietQR instant bridge",
    description = "Detects VietQR banking payloads and surfaces a quick QR image bridge inside Messenger Aurora without leaving the app. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CHAT_QR_VIETQR_BRIDGE)
    }
}

@Suppress("unused")
val x0rDisguisedChatShortcutPatch = bytecodePatch(
    name = "Disguised direct-chat home shortcut",
    description = "Pins a neutral home-screen launcher shortcut (e.g. Quick Notes) that jumps directly into Messenger with custom disguise labeling. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETUP)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_DISGUISED_CHAT_SHORTCUT)
    }
}

private const val CALL_ISLAND_CLASS = "Lapp/zaxor/extension/messenger/MessengerCallIslandOverlay;"

@Suppress("unused")
val x0rIosCallIslandPatch = bytecodePatch(
    name = "iOS Liquid Glass incoming call island",
    description = "Renders a sleek frosted Dynamic Island pill below the display cutout for incoming Messenger calls with real caller avatar, spring entrance, and iOS Accept / Decline buttons. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch, app.zaxor.patches.messenger.conversations.smartAutoReplyPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_IOS_CALL_ISLAND)

        val candidates = mutableListOf<Triple<String, String, List<Pair<Int, String>>>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                val insns = impl.instructions.toList()
                val hooks = mutableListOf<Pair<Int, String>>()
                for (i in insns.indices) {
                    val ins = insns[i]
                    val op = ins.opcode
                    if (op != Opcode.INVOKE_VIRTUAL && op != Opcode.INVOKE_VIRTUAL_RANGE
                        && op != Opcode.INVOKE_SUPER && op != Opcode.INVOKE_SUPER_RANGE
                    ) continue
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val name = ref.name
                    val params = ref.parameterTypes.map { it.toString() }
                    val defCls = ref.definingClass

                    val smaliHook: String? = when {
                        name == "startForeground" && ref.returnType == "V"
                                && (params == listOf("I", "Landroid/app/Notification;")
                                || params == listOf("I", "Landroid/app/Notification;", "I")) -> {
                            when (ins) {
                                is FiveRegisterInstruction ->
                                    """
                                        invoke-static {v${ins.registerC}, v${ins.registerD}, v${ins.registerE}}, $CALL_ISLAND_CLASS->onForegroundNotification(Ljava/lang/Object;ILandroid/app/Notification;)Landroid/app/Notification;
                                        move-result-object v${ins.registerE}
                                    """.trimIndent()
                                is RegisterRangeInstruction -> {
                                    val s = ins.startRegister
                                    if (s + 2 < 256) {
                                        """
                                            invoke-static/range {v$s .. v${s + 2}}, $CALL_ISLAND_CLASS->onForegroundNotification(Ljava/lang/Object;ILandroid/app/Notification;)Landroid/app/Notification;
                                            move-result-object v${s + 2}
                                        """.trimIndent()
                                    } else null
                                }
                                else -> null
                            }
                        }
                        defCls == "Landroid/app/NotificationManager;" && name == "notify" && ref.returnType == "V"
                                && params == listOf("I", "Landroid/app/Notification;") -> {
                            when (ins) {
                                is FiveRegisterInstruction ->
                                    """
                                        invoke-static {v${ins.registerD}, v${ins.registerE}}, $CALL_ISLAND_CLASS->onSystemNotification(ILandroid/app/Notification;)Landroid/app/Notification;
                                        move-result-object v${ins.registerE}
                                    """.trimIndent()
                                is RegisterRangeInstruction -> {
                                    val s = ins.startRegister
                                    if (s + 2 < 256) {
                                        """
                                            invoke-static/range {v${s + 1} .. v${s + 2}}, $CALL_ISLAND_CLASS->onSystemNotification(ILandroid/app/Notification;)Landroid/app/Notification;
                                            move-result-object v${s + 2}
                                        """.trimIndent()
                                    } else null
                                }
                                else -> null
                            }
                        }
                        defCls == "Landroid/app/NotificationManager;" && name == "notify" && ref.returnType == "V"
                                && params == listOf("Ljava/lang/String;", "I", "Landroid/app/Notification;") -> {
                            when (ins) {
                                is FiveRegisterInstruction ->
                                    """
                                        invoke-static {v${ins.registerE}, v${ins.registerF}}, $CALL_ISLAND_CLASS->onSystemNotification(ILandroid/app/Notification;)Landroid/app/Notification;
                                        move-result-object v${ins.registerF}
                                    """.trimIndent()
                                is RegisterRangeInstruction -> {
                                    val s = ins.startRegister
                                    if (s + 3 < 256) {
                                        """
                                            invoke-static/range {v${s + 2} .. v${s + 3}}, $CALL_ISLAND_CLASS->onSystemNotification(ILandroid/app/Notification;)Landroid/app/Notification;
                                            move-result-object v${s + 3}
                                        """.trimIndent()
                                    } else null
                                }
                                else -> null
                            }
                        }
                        defCls == "Landroid/app/NotificationManager;" && name == "cancel" && ref.returnType == "V"
                                && params == listOf("I") -> {
                            when (ins) {
                                is FiveRegisterInstruction ->
                                    "invoke-static {v${ins.registerD}}, $CALL_ISLAND_CLASS->onNotificationCancelled(I)V"
                                is RegisterRangeInstruction -> {
                                    val s = ins.startRegister
                                    "invoke-static/range {v${s + 1} .. v${s + 1}}, $CALL_ISLAND_CLASS->onNotificationCancelled(I)V"
                                }
                                else -> null
                            }
                        }
                        defCls == "Landroid/app/NotificationManager;" && name == "cancel" && ref.returnType == "V"
                                && params == listOf("Ljava/lang/String;", "I") -> {
                            when (ins) {
                                is FiveRegisterInstruction ->
                                    "invoke-static {v${ins.registerE}}, $CALL_ISLAND_CLASS->onNotificationCancelled(I)V"
                                is RegisterRangeInstruction -> {
                                    val s = ins.startRegister
                                    "invoke-static/range {v${s + 2} .. v${s + 2}}, $CALL_ISLAND_CLASS->onNotificationCancelled(I)V"
                                }
                                else -> null
                            }
                        }
                        name == "stopForeground" && ref.returnType == "V"
                                && (params == listOf("Z") || params == listOf("I")) -> {
                            when (ins) {
                                is FiveRegisterInstruction ->
                                    "invoke-static {v${ins.registerC}}, $CALL_ISLAND_CLASS->onForegroundStopped(Ljava/lang/Object;)V"
                                is RegisterRangeInstruction -> {
                                    val s = ins.startRegister
                                    "invoke-static/range {v$s .. v$s}, $CALL_ISLAND_CLASS->onForegroundStopped(Ljava/lang/Object;)V"
                                }
                                else -> null
                            }
                        }
                        else -> null
                    }
                    if (smaliHook != null) {
                        hooks.add(i to smaliHook)
                    }
                }
                if (hooks.isNotEmpty()) {
                    candidates.add(Triple(cls.type, m.hookId(), hooks))
                }
            }
        }

        for ((clsType, mId, hooks) in candidates) {
            val mutMethod = mutableClassDefBy(clsType).methods.firstOrNull { it.hookId() == mId } ?: continue
            for ((idx, smali) in hooks.asReversed()) {
                mutMethod.addInstructions(idx, smali)
            }
        }
    }
}
