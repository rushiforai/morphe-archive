/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/ConfirmBeforeLikePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room Confirm before Like 👍 guard

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.WAVE6_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureMessengerLifecycleHooked
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val CAPABILITIES_TYPE = "Lcom/facebook/xapp/messaging/capability/vector/Capabilities;"
private const val COMPOSER_EVENT_TYPE = "Lcom/facebook/xapp/messaging/composer/event/ComposerEvent;"
private const val HOTLIKE_EVENT_TYPE = "Lcom/facebook/xapp/messaging/composer/hotlike/event/HotLikeSendEvent;"
private const val DEFAULT_HOTLIKE_ANCHOR = "DEFAULT_HOT_LIKE_EMOJI_STRING"
private const val EMOJI_SIZE_CONVERTER_ANCHOR = "emojiSizeConverter"

private fun String.dexToJava(): String = removePrefix("L").removeSuffix(";").replace('/', '.')

@Suppress("unused")
val confirmBeforeLikePatch = bytecodePatch(
    name = "Confirm before quick reaction (Like 👍)",
    description = "Shows a confirmation dialog before sending accidental Hot Like / thumbs-up quick reactions in chats. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.CONFIRM_BEFORE_LIKE)

        var busClsType = ""
        var busMethodName = ""
        var busMethodId = ""
        var pluginClsType = ""
        var pluginMethodName = ""
        var pluginMethodId = ""

        // 1. Structurally locate the composer static event dispatcher from the HotLike launcher method
        classDefForEach { cls ->
            if (busClsType.isNotEmpty() || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                if (DEFAULT_HOTLIKE_ANCHOR !in m.stringConstants()) continue
                for (ins in impl.instructions) {
                    if (ins.opcode != Opcode.INVOKE_STATIC && ins.opcode != Opcode.INVOKE_STATIC_RANGE) continue
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.returnType == "V" &&
                        ref.parameterTypes.size == 2 &&
                        ref.parameterTypes[1].toString() == COMPOSER_EVENT_TYPE &&
                        !ref.definingClass.startsWith(EXTENSION_PREFIX)
                    ) {
                        val targetCls = classDefByOrNull(ref.definingClass) ?: continue
                        val targetMethod = targetCls.methods.firstOrNull { tm ->
                            AccessFlags.STATIC.isSet(tm.accessFlags) &&
                                tm.name == ref.name &&
                                tm.returnType == "V" &&
                                tm.parameterTypes.map { it.toString() } == ref.parameterTypes.map { it.toString() } &&
                                tm.implementation != null &&
                                tm.localRegisterCount() >= 1
                        } ?: continue
                        busClsType = targetCls.type
                        busMethodName = targetMethod.name
                        busMethodId = targetMethod.hookId()
                        break
                    }
                }
            }
        }

        // 2. Structurally locate the HotLike sender plugin (handles HotLikeSendEvent + emojiSizeConverter)
        classDefForEach { cls ->
            if (pluginClsType.isNotEmpty() || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null || m.returnType != "V") continue
                if (m.localRegisterCount() < 1) continue
                val pts = m.parameterTypes.map { it.toString() }
                if (pts.size != 4 || pts[0] != CAPABILITIES_TYPE || pts[3] != COMPOSER_EVENT_TYPE) continue
                val strs = m.stringConstants()
                if (EMOJI_SIZE_CONVERTER_ANCHOR !in strs) continue
                val checksHotLike = m.implementation!!.instructions.any { ins ->
                    ins.opcode == Opcode.INSTANCE_OF &&
                        ((ins as ReferenceInstruction).reference as? TypeReference)?.type == HOTLIKE_EVENT_TYPE
                }
                if (checksHotLike) {
                    pluginClsType = cls.type
                    pluginMethodName = m.name
                    pluginMethodId = m.hookId()
                    break
                }
            }
        }

        var hooked = 0
        if (busClsType.isNotEmpty()) {
            val m = mutableClassDefBy(busClsType).methods.first { it.hookId() == busMethodId }
            val p0 = m.parameterRegister(0)
            val p1 = m.parameterRegister(1)
            if (p1 == p0 + 1) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range {v$p0 .. v$p1}, $WAVE6_CLASS->shouldInterceptHotLikeBus(Ljava/lang/Object;Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :proceed_hotlike_bus
                        return-void
                    """.trimIndent(),
                    ExternalLabel("proceed_hotlike_bus", m.getInstruction(0)),
                )
                hooked++
            }
        }

        if (pluginClsType.isNotEmpty()) {
            val m = mutableClassDefBy(pluginClsType).methods.first { it.hookId() == pluginMethodId }
            val p0 = m.parameterRegister(0)
            val p4 = m.parameterRegister(4)
            if (p4 == p0 + 4) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range {v$p0 .. v$p4}, $WAVE6_CLASS->shouldInterceptHotLikePlugin(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :proceed_hotlike_plugin
                        return-void
                    """.trimIndent(),
                    ExternalLabel("proceed_hotlike_plugin", m.getInstruction(0)),
                )
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("Messenger confirmBeforeLike: Could not locate HotLikeSendEvent dispatcher or sender plugin")
        }

        val onCreate = ensureMessengerLifecycleHooked()
        if (onCreate.localRegisterCount() >= 1) {
            val busJava = if (busClsType.isNotEmpty()) busClsType.dexToJava() else ""
            val spec = "$busJava|$busMethodName|$pluginMethodName"
            onCreate.addInstructions(
                0,
                """
                    const-string v0, "$spec"
                    invoke-static {v0}, $WAVE6_CLASS->configureHotLikeTargets(Ljava/lang/String;)V
                """.trimIndent(),
            )
        }
    }
}
