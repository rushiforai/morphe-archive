// patches/src/main/kotlin/app/zaxor/patches/messenger/media/OfferViewOnceEverywherePatch.kt
package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.VOICE_STORY_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val CAPABILITIES_TYPE = "Lcom/facebook/xapp/messaging/capability/vector/Capabilities;"

@Suppress("unused")
val offerViewOnceEverywherePatch = bytecodePatch(
    name = "Offer View once in every chat",
    description = "Always offers the View once toggle inside the media gallery picker across all conversations including group chats. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.OFFER_VIEW_ONCE_EVERYWHERE)

        // 1) Find the builder <init> that loads "showViewOnceToggle" into a [Ljava/lang/String; array + records BitSet prop index
        var builderType: String? = null
        var componentType: String? = null
        var propIndex = -1
        classDefForEach { cls ->
            if (builderType != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.name != "<init>" || m.parameterTypes.size != 2 || m.implementation == null) continue
                if ("showViewOnceToggle" !in m.stringConstants()) continue
                val code = m.implementation!!.instructions.toList()
                val hasBitSetField = cls.fields.any { it.type == "Ljava/util/BitSet;" }
                val hasStrArrField = cls.fields.any { it.type == "[Ljava/lang/String;" }
                if (!hasBitSetField || !hasStrArrField) continue
                // Find filled-new-array / aput-object sequence to determine exact array index of "showViewOnceToggle"
                val strIdx = code.indexOfFirst { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "showViewOnceToggle"
                }
                if (strIdx < 0) continue
                val strReg = (code[strIdx] as OneRegisterInstruction).registerA
                // Case A: filled-new-array / filled-new-array/range
                val filled = (strIdx + 1 until code.size).firstOrNull { j ->
                    code[j].opcode == Opcode.FILLED_NEW_ARRAY || code[j].opcode == Opcode.FILLED_NEW_ARRAY_RANGE
                }
                var idx = -1
                if (filled != null) {
                    idx = code[filled].invokeRegisters().indexOf(strReg)
                }
                // Case B: aput-object with preceding const index
                if (idx < 0) {
                    for (j in strIdx + 1 until minOf(code.size, strIdx + 5)) {
                        if (code[j].opcode == Opcode.APUT_OBJECT &&
                            (code[j] as? com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction)?.registerA == strReg
                        ) {
                            val idxReg = (code[j] as com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction).registerC
                            for (b in j - 1 downTo maxOf(0, j - 5)) {
                                if ((code[b] as? OneRegisterInstruction)?.registerA == idxReg &&
                                    code[b] is NarrowLiteralInstruction
                                ) {
                                    idx = (code[b] as NarrowLiteralInstruction).narrowLiteral
                                    break
                                }
                            }
                            break
                        }
                    }
                }
                if (idx >= 0) {
                    builderType = cls.type
                    componentType = m.parameterTypes[1].toString()
                    propIndex = idx
                    break
                }
            }
        }

        val bType = builderType
            ?: throw PatchException("Messenger offerViewOnceEverywhere: Could not locate showViewOnceToggle builder")
        val cType = componentType!!

        // 2) Find gallery render method taking Capabilities, allocating builderType, and setting BitSet.set(propIndex)
        var hooked = 0
        val renderTargets = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null) continue
                if (CAPABILITIES_TYPE !in m.parameterTypes.map { it.toString() }) continue
                val allocatesBuilder = m.implementation!!.instructions.any { ins ->
                    ins.opcode == Opcode.NEW_INSTANCE &&
                        ((ins as ReferenceInstruction).reference as? TypeReference)?.type == bType
                }
                if (allocatesBuilder) renderTargets.add(cls.type to m.hookId())
            }
        }
        for ((clsType, methodId) in renderTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val sites = mutableListOf<Pair<Int, Int>>()
            for (i in 0 until (code.size - 2).coerceAtLeast(0)) {
                val ins = code[i]
                if (ins.opcode != Opcode.IPUT_BOOLEAN) continue
                val field = (ins as ReferenceInstruction).reference as? FieldReference ?: continue
                if (field.definingClass != cType) continue
                val cIns = code[i + 1]
                val setIns = code[i + 2]
                if (cIns !is NarrowLiteralInstruction || cIns.narrowLiteral != propIndex) continue
                val setRef = (setIns as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (setRef.toString() == "Ljava/util/BitSet;->set(I)V") {
                    val valReg = (ins as TwoRegisterInstruction).registerA
                    if (valReg < 16) sites.add(i to valReg)
                }
            }
            for ((idx, valReg) in sites.sortedByDescending { it.first }) {
                m.addInstructions(
                    idx,
                    """
                        invoke-static {v$valReg}, $VOICE_STORY_CLASS->shouldOfferViewOnce(Z)Z
                        move-result v$valReg
                    """.trimIndent(),
                )
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("Messenger offerViewOnceEverywhere: Could not match showViewOnceToggle BitSet setter (idx=$propIndex)")
        }
    }
}
