/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/UseSystemEmojiPatch.kt
package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_NAV_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.indexAfterSuperCall
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LAST_MSG_SNIPPET =
    "Lcom/facebook/messaging/threadlist/plugins/core/threadsnippet/lastmessage/LastMessageSnippetImpl;"

@Suppress("unused")
val useSystemEmojiPatch = bytecodePatch(
    name = "Native Android system emoji renderer",
    description = "Renders emoji using your phone's native system emoji font instead of Meta's bundled emoji while keeping Messenger's Like thumb intact. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.USE_SYSTEM_EMOJI)

        // 1) Find FacebookEmojiTypefaceProviderImpl getter ()Landroid/graphics/Typeface;
        var getterTarget: Pair<String, String>? = null
        classDefForEach { cls ->
            if (getterTarget != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.parameterTypes.isNotEmpty() ||
                    m.returnType != "Landroid/graphics/Typeface;" || m.implementation == null
                ) continue
                if ("FacebookEmojiTypefaceProviderImpl" in m.stringConstants()) {
                    getterTarget = cls.type to m.hookId()
                    break
                }
            }
        }
        val (getterCls, getterId) = getterTarget
            ?: throw PatchException("Messenger useSystemEmoji: Missing FacebookEmojiTypefaceProviderImpl getter")

        val getter = mutableClassDefBy(getterCls).methods.first { it.hookId() == getterId }
        val getterCode = getter.implementation!!.instructions.toList()

        // 2) Locate ALL holder classes owning {Typeface, File} read in the provider (production Meta font + fallback)
        val holderTypes = getterCode.mapNotNull { ins ->
            if (ins.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
            val ref = (ins as ReferenceInstruction).reference as? FieldReference ?: return@mapNotNull null
            if (ref.type == "Landroid/graphics/Typeface;") ref.definingClass else null
        }.distinct().filter { candType ->
            val candCls = classDefByOrNull(candType) ?: return@filter false
            val fTypes = candCls.instanceFields.map { it.type }.toSet()
            fTypes == setOf("Landroid/graphics/Typeface;", "Ljava/io/File;")
        }
        for (holderType in holderTypes) {
            val holderCls = mutableClassDefBy(holderType)
            val holderCtor = holderCls.methods.firstOrNull {
                it.name == "<init>" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/graphics/Typeface;", "Ljava/io/File;") &&
                    it.implementation != null
            }
            if (holderCtor != null) {
                val fileReg = holderCtor.parameterRegister(2)
                holderCtor.addInstruction(
                    holderCtor.indexAfterSuperCall("<init>"),
                    "invoke-static/range {v$fileReg .. v$fileReg}, $APPEARANCE_NAV_CLASS->recordMetaEmojiFontFile(Ljava/io/File;)V",
                )
            }
        }

        // Hook every return-object in the Typeface getter
        val rets = getterCode.indices.filter { getterCode[it].opcode == Opcode.RETURN_OBJECT }
        if (rets.isEmpty()) {
            throw PatchException("Messenger useSystemEmoji: No return-object in emoji Typeface getter")
        }
        for (retIdx in rets.sortedDescending()) {
            val reg = (getterCode[retIdx] as OneRegisterInstruction).registerA
            getter.replaceInstruction(
                retIdx,
                "invoke-static/range {v$reg .. v$reg}, $APPEARANCE_NAV_CLASS->resolveEmojiTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;",
            )
            getter.addInstructions(
                retIdx + 1,
                """
                    move-result-object v$reg
                    return-object v$reg
                """.trimIndent(),
            )
        }

        // 3) Chat-list Like (U+F0000) fallback inside LastMessageThreadSnippet(CharSequence)
        val snippetCls = classDefByOrNull(LAST_MSG_SNIPPET)
        val snippetWrapperType = snippetCls?.methods?.flatMap { m ->
            m.implementation?.instructions?.toList().orEmpty().mapNotNull { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
                if (ref.name == "<init>" && ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/CharSequence;")) {
                    ref.definingClass
                } else null
            }
        }?.distinct()?.firstOrNull { candType ->
            val candCls = classDefByOrNull(candType) ?: return@firstOrNull false
            candCls.methods.any { m ->
                m.name == "toString" && m.stringConstants().any { it.startsWith("LastMessageThreadSnippet(text=") }
            }
        }
        if (snippetWrapperType != null) {
            val wCls = mutableClassDefBy(snippetWrapperType)
            val wCtor = wCls.methods.firstOrNull {
                it.name == "<init>" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/CharSequence;") &&
                    it.implementation != null
            }
            if (wCtor != null) {
                val textReg = wCtor.parameterRegister(1)
                wCtor.addInstructions(
                    wCtor.indexAfterSuperCall("<init>"),
                    """
                        invoke-static/range {v$textReg .. v$textReg}, $APPEARANCE_NAV_CLASS->filterEmojiSnippet(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
                        move-result-object v$textReg
                    """.trimIndent(),
                )
            }
        }
    }
}
