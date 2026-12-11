// Version-agnostic MediaBox/BizBox fingerprint inspired by Nezumi-2711/morphe-patches (GPL-3.0).
package io.github.segfawlt.zalo.patches.messages

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.segfawlt.zalo.patches.shared.Constants.COMPATIBILITY_ZALO
import io.github.segfawlt.zalo.patches.tweaks.tweaksUiPatch

private const val TWEAKS_CLASS = "Lcom/zing/zalo/patch/ZaloTweaks;"
private const val ZSTYLE_OA_UID = "364948542"

internal val messagesListBuilderFingerprint = Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        literal(3),
        literal(4),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "BizBox"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "MediaBox"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "add"),
    ),
)

internal val messagesListRebuildFingerprint = Fingerprint(
    classFingerprint = messagesListBuilderFingerprint,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string("REBUILD_TAB_MSG_ITEM")),
)

@Suppress("unused")
val hideZStylePatch = patch(
    name = "Hide zStyle OA",
    description = "Allows hiding the zStyle Official Account from the Messages list.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(tweaksUiPatch)

    execute {
        if (messagesListBuilderFingerprint.matchAll(1..1).size != 1) {
            throw PatchException("Expected unique MessagesListBuilder fingerprint match")
        }
        val legClass = mutableClassDefBy(messagesListBuilderFingerprint.classDef.type)

        // Skip zStyle OA thread right after self-UID guard in the Messages list builder.
        val aMethod = legClass.methods.singleOrNull { m ->
            m.returnType == "V" &&
                m.parameters.map { it.type } == listOf("Ljava/util/ArrayList;", "Z") &&
                m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.SGET_OBJECT &&
                        ((insn as? ReferenceInstruction)?.reference as? FieldReference)
                            ?.let { it.definingClass == "Lcom/zing/zalocore/CoreUtility;" && it.type == "Ljava/lang/String;" } == true
                } == true
        } ?: throw PatchException("Missing ${legClass.type}->(Ljava/util/ArrayList;Z)V with CoreUtility guard")

        val aInsns = aMethod.instructions
        val selfGuardMatches = aInsns.indices.filter { idx ->
            if (idx + 3 >= aInsns.size) return@filter false
            val sget = aInsns[idx]
            if (sget.opcode != Opcode.SGET_OBJECT || sget !is ReferenceInstruction) return@filter false
            val fRef = sget.reference as? FieldReference ?: return@filter false
            if (fRef.definingClass != "Lcom/zing/zalocore/CoreUtility;" || fRef.type != "Ljava/lang/String;") {
                return@filter false
            }

            val eq = aInsns[idx + 1] as? ReferenceInstruction ?: return@filter false
            val mRef = eq.reference as? MethodReference ?: return@filter false
            if (mRef.name != "equals") return@filter false

            aInsns[idx + 2].opcode == Opcode.MOVE_RESULT &&
                aInsns[idx + 3].opcode == Opcode.IF_NEZ
        }
        if (selfGuardMatches.size != 1) {
            throw PatchException(
                "Expected 1 CoreUtility self-UID guard in ${legClass.type}->${aMethod.name}, found ${selfGuardMatches.size}"
            )
        }
        val sgetIdx = selfGuardMatches.single()
        val tmpReg = "v${(aMethod.getInstruction(sgetIdx) as OneRegisterInstruction).registerA}"
        val uidReg = "v${(aMethod.getInstruction(sgetIdx + 1) as FiveRegisterInstruction).registerC}"
        val ifNezInsn = aMethod.getInstruction(sgetIdx + 3) as BuilderInstruction21t
        val cond5Target = ifNezInsn.target.location.instruction
            ?: throw PatchException("Missing :cond_5 target instruction in ${legClass.type}->${aMethod.name}")

        aMethod.addInstructionsWithLabels(
            sgetIdx + 4,
            """
                invoke-static {}, $TWEAKS_CLASS->hideZStyle()Z
                move-result $tmpReg
                if-eqz $tmpReg, :tweaks_keep_zstyle
                const-string $tmpReg, "$ZSTYLE_OA_UID"
                invoke-virtual {$uidReg, $tmpReg}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result $tmpReg
                if-nez $tmpReg, :tweaks_skip_zstyle
            """.trimIndent(),
            ExternalLabel("tweaks_keep_zstyle", aMethod.getInstruction(sgetIdx + 4)),
            ExternalLabel("tweaks_skip_zstyle", cond5Target),
        )

        val tweaksCls = mutableClassDefBy(TWEAKS_CLASS)
        val activeMethod = tweaksCls.methods.singleOrNull { m ->
            m.name == "isZStylePatchActive" && m.parameters.isEmpty() && m.returnType == "Z"
        } ?: throw PatchException("Missing $TWEAKS_CLASS->isZStylePatchActive()Z")
        activeMethod.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}

@Suppress("unused")
val hideMediaAndBusinessBoxPatch = patch(
    name = "Hide Media Box & Business Box",
    description = "Allows hiding Media Box and Business Box from the Messages list.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(tweaksUiPatch)

    execute {
        if (messagesListBuilderFingerprint.matchAll(1..1).size != 1) {
            throw PatchException("Expected unique MessagesListBuilder fingerprint match")
        }
        val dMethod = messagesListBuilderFingerprint.method
        val dInsns = dMethod.instructions
        fun findIfEqForLiteral(literalValue: Int): Int {
            val matches = dInsns.indices.filter { idx ->
                val cur = dInsns[idx]
                if (cur.opcode != Opcode.IF_EQ) return@filter false
                val prevConst = (idx - 1 downTo maxOf(0, idx - 6)).firstOrNull { j ->
                    val insn = dInsns[j]
                    insn.opcode == Opcode.CONST_4 &&
                        (insn as OneRegisterInstruction).registerA == 0 &&
                        (insn as NarrowLiteralInstruction).narrowLiteral == literalValue
                }
                prevConst != null
            }
            if (matches.size != 1) {
                throw PatchException("Expected 1 if-eq for literal $literalValue in ${dMethod.definingClass}->${dMethod.name}, found ${matches.size}")
            }
            return matches.single()
        }

        val mediaIfEqIdx = findIfEqForLiteral(3)
        val bizIfEqIdx = findIfEqForLiteral(4)
        check(mediaIfEqIdx < bizIfEqIdx) {
            "Unexpected order of MediaBox/BizBox checks in ${dMethod.definingClass}->${dMethod.name}: $mediaIfEqIdx, $bizIfEqIdx"
        }

        // Patch in reverse index order.
        dMethod.addInstructionsWithLabels(
            bizIfEqIdx,
            """
                invoke-static {}, $TWEAKS_CLASS->hideBizBox()Z
                move-result v0
                if-nez v0, :tweaks_skip_bizbox
                const/4 v0, 0x4
            """.trimIndent(),
            ExternalLabel("tweaks_skip_bizbox", dMethod.getInstruction(bizIfEqIdx + 1)),
        )

        dMethod.addInstructionsWithLabels(
            mediaIfEqIdx,
            """
                invoke-static {}, $TWEAKS_CLASS->hideMediaBox()Z
                move-result v0
                if-nez v0, :tweaks_skip_mediabox
                const/4 v0, 0x3
            """.trimIndent(),
            ExternalLabel("tweaks_skip_mediabox", dMethod.getInstruction(mediaIfEqIdx + 1)),
        )

        val tweaksCls = mutableClassDefBy(TWEAKS_CLASS)
        val activeMethod = tweaksCls.methods.singleOrNull { m ->
            m.name == "isMediaAndBizBoxPatchActive" && m.parameters.isEmpty() && m.returnType == "Z"
        } ?: throw PatchException("Missing $TWEAKS_CLASS->isMediaAndBizBoxPatchActive()Z")
        activeMethod.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
