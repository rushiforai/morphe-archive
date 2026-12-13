/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/HideTypingIndicatorPatch.kt
// Kotlin / Morphe Patcher 2.7 / Hide typing indicator across standard + E2EE MSYS chats

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.injectRuntimeGuard
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.redexOriginalName
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags

private const val TYPING_MAILBOX_STRING = "setTypingIndicatorForThreadWithThreadIdentifier"

internal object SendTypingIndicatorFingerprint : Fingerprint(
    name = "run",
    returnType = "V",
    parameters = listOf(),
    custom = { _, classDef ->
        classDef.redexOriginalName() == "ConversationTypingContext\$sendActiveStateRunnable\$1"
    },
)

@Suppress("unused")
val hideTypingIndicatorPatch = bytecodePatch(
    name = "Stealth typing status blocker",
    description = "Prevents others from seeing 'Typing...' in both regular and E2EE MSYS conversations. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_TYPING_INDICATOR)

        var hooked = 0

        // 1) Standard chats typing runnable
        SendTypingIndicatorFingerprint.methodOrNull?.let { m ->
            m.injectRuntimeGuard("shouldHideTyping", "return-void")
            hooked++
        }

        // 2) E2EE MSYS mailbox typing indicator dispatch
        val msysTargets = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (method in cls.methods) {
                if (method.implementation == null) continue
                if (TYPING_MAILBOX_STRING in method.stringConstants()) {
                    msysTargets.add(cls.type to method.hookId())
                }
            }
        }

        for ((clsType, methodId) in msysTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val boolIndices = m.parameterTypes.withIndex()
                .filter { it.value.toString() == "Z" }
                .map { it.index }
            if (boolIndices.size == 1) {
                val pIdx = if (AccessFlags.STATIC.isSet(m.accessFlags)) boolIndices[0] else boolIndices[0] + 1
                val reg = m.parameterRegister(pIdx)
                m.addInstructions(
                    0,
                    """
                        invoke-static/range {v$reg .. v$reg}, $RUNTIME_CLASS->outgoingTyping(Z)Z
                        move-result v$reg
                    """.trimIndent(),
                )
                hooked++
            } else if (m.returnType == "V") {
                m.injectRuntimeGuard("shouldHideTyping", "return-void")
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("Messenger hideTypingIndicator: Could not locate typing indicator hooks")
        }
    }
}
