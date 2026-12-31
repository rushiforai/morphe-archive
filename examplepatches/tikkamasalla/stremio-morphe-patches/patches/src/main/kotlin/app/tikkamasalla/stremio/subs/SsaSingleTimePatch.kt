package app.tikkamasalla.stremio.subs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.tikkamasalla.stremio.introskip.Constants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/** Media3 SsaParser.parse(byte[], int, int, OutputOptions, Consumer): one ASS/SSA sample into timed cues. */
object SsaParseFingerprint : Fingerprint(
    definingClass = "Landroidx/media3/extractor/text/ssa/SsaParser;",
    name = "parse",
    returnType = "V",
    parameters = listOf(
        "[B", "I", "I",
        "Landroidx/media3/extractor/text/SubtitleParser\$OutputOptions;",
        "Landroidx/media3/common/util/Consumer;",
    ),
)

/**
 * A styled subtitle sample whose start equals its end leaves a single time entry, and Media3 threw on it, which
 * ended the whole playback. The entry is skipped instead. Nothing is caught: a moved throw fails the patch.
 */
val ssaSingleTimePatch = bytecodePatch(
    name = "Skip broken styled subtitle lines",
    description = "A styled (ASS/SSA) subtitle entry with a single time is skipped instead of stopping the video.",
    default = true,
) {
    compatibleWith(Constants.STREMIO_COMPATIBILITY)

    execute {
        val allClasses = mutableListOf<ClassDef>()
        classDefForEach { allClasses += it }

        // 1. Unobfuscated Media3 (TV 1.6.12..1.14.1, phone 2.4.0) first; otherwise find the
        //    R8-obfuscated SsaParser.parse([B, I, I, OutputOptions, Consumer)V (phone 2.5.0/2.7.1).
        val method: MutableMethod = SsaParseFingerprint.originalMethodOrNull?.let { SsaParseFingerprint.method } ?: run {
            var foundCls: String? = null
            var foundName: String? = null
            var foundParams: List<String>? = null
            outer@ for (cls in allClasses) {
                var hasSsaTag = false
                var hasDialogue = false
                for (m in cls.methods) {
                    val impl = m.implementation ?: continue
                    for (ins in impl.instructions) {
                        val s = ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
                        if (s == "SsaParser") hasSsaTag = true
                        else if (s == "Dialogue:" || s.contains("Skipping dialogue line with fewer columns")) hasDialogue = true
                    }
                }
                if (!hasSsaTag || !hasDialogue) continue
                for (m in cls.methods) {
                    val ps = m.parameterTypes.map { it.toString() }
                    if (m.returnType == "V" && ps.size == 5
                        && ps[0] == "[B" && ps[1] == "I" && ps[2] == "I"
                        && ps[3].startsWith("L") && ps[4].startsWith("L")
                    ) {
                        foundCls = cls.type
                        foundName = m.name
                        foundParams = ps
                        break@outer
                    }
                }
            }
            val targetType = foundCls ?: throw PatchException("SsaParser.parse not found")
            mutableClassDefBy(targetType).methods.single {
                it.name == foundName && it.returnType == "V" && it.parameterTypes.map { p -> p.toString() } == foundParams
            }
        }

        val byType = lazy { allClasses.associateBy { it.type } }
        fun isOutlinedIllegalStateThrow(ref: MethodReference): Boolean {
            if (ref.returnType != "V" || ref.parameterTypes.isNotEmpty()) return false
            val cls = byType.value[ref.definingClass] ?: return false
            val m = cls.methods.firstOrNull {
                it.name == ref.name && it.returnType == "V" && it.parameterTypes.isEmpty()
            } ?: return false
            val insns = m.implementation?.instructions?.toList() ?: return false
            if (insns.size != 3) return false
            return insns[0].opcode == Opcode.NEW_INSTANCE
                && ((insns[0] as? ReferenceInstruction)?.reference as? TypeReference)?.type == "Ljava/lang/IllegalStateException;"
                && insns[2].opcode == Opcode.THROW
        }

        val code = method.instructions.toList()
        fun find(what: String, test: (Int) -> Boolean) =
            code.indices.singleOrNull(test) ?: throw PatchException("SsaParser.parse: $what not found")

        // The loop's own skip branch: isEmpty, move-result, if-eqz, if-eqz, then the register moves and goto.
        val empty = find("the empty-entry test") { i ->
            i + 4 < code.size
                && ((code[i] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == "Ljava/util/List;" && it.name == "isEmpty" && it.returnType == "Z"
                } == true
                && code[i + 2].opcode == Opcode.IF_EQZ
                && code[i + 3].opcode == Opcode.IF_EQZ
        }
        val skip = empty + 4

        // Inline `new IllegalStateException(); throw;` (unobfuscated) OR R8-outlined helper `invoke-static ok6.h()V`.
        val inlineThrown = code.indices.singleOrNull {
            it > 0 && it + 2 < code.size
                && ((code[it] as? ReferenceInstruction)?.reference as? TypeReference)?.type == "Ljava/lang/IllegalStateException;"
                && code[it].opcode == Opcode.NEW_INSTANCE
                && code[it + 2].opcode == Opcode.THROW
                && !code[it - 1].opcode.canContinue()
        }
        val thrown = inlineThrown ?: find("the one IllegalStateException throw") { i ->
            i > 0 && code[i].opcode == Opcode.INVOKE_STATIC
                && !code[i - 1].opcode.canContinue()
                && ((code[i] as? ReferenceInstruction)?.reference as? MethodReference)?.let(::isOutlinedIllegalStateThrow) == true
        }
        val jump = find("the one branch to the throw") { (code[it] as? BuilderOffsetInstruction)?.target?.location?.index == thrown }
        if (code[jump].opcode != Opcode.IF_EQ || code[skip - 2].opcode != Opcode.IF_EQZ || code[skip - 1].opcode != Opcode.IF_EQZ) {
            throw PatchException("SsaParser.parse: the loop has another shape")
        }

        val branch = code[jump] as TwoRegisterInstruction
        method.addInstructionsWithLabels(
            jump,
            "if-eq v${branch.registerA}, v${branch.registerB}, :skip",
            ExternalLabel("skip", code[skip]),
        )
        method.removeInstruction(jump + 1)
        if (inlineThrown != null) {
            method.removeInstructions(inlineThrown, 3)
        }
    }
}
