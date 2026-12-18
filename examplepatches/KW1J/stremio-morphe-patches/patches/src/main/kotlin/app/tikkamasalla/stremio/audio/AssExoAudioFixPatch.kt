package app.tikkamasalla.stremio.audio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.tikkamasalla.stremio.introskip.Constants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val CONTEXT = "Landroid/content/Context;"
private const val SETTINGS = "Lcom/stremio/core/types/profile/Profile\$Settings;"

/**
 * The ExoPlayer engine's constructor (a02.<init> on 2.7.1): reads the "prefs_experimental_libass" switch and
 * builds the player from the Stream and the profile Settings.
 */
object ExoEngineCtorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf(CONTEXT, "Lcom/stremio/core/types/resource/Stream;", SETTINGS),
    strings = listOf("prefs_experimental_libass"),
)

private fun Instruction.typeRef(): String? =
    ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

private fun Instruction.ctxCtorOf(): String? {
    if (opcode != Opcode.INVOKE_DIRECT) return null
    val ref = (this as ReferenceInstruction).reference as? MethodReference ?: return null
    if (ref.name != "<init>" || ref.parameterTypes.map { it.toString() } != listOf(CONTEXT)) return null
    return ref.definingClass
}

private fun Instruction.registers(): List<Int> {
    val out = mutableListOf<Int>()
    if (this is OneRegisterInstruction) out += registerA
    if (this is TwoRegisterInstruction) out += registerB
    if (this is ThreeRegisterInstruction) out += registerC
    if (this is FiveRegisterInstruction) {
        out += listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    }
    if (this is RegisterRangeInstruction) out += (startRegister until startRegister + registerCount)
    return out
}

private fun Instruction.field(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference

/**
 * Stock bug: with "SSA / ASS Subtitles" (experimental libass) on, ExoPlayer gets its renderers from a plain
 * DefaultRenderersFactory (extension mode OFF) instead of the FFmpeg NextRenderersFactory it built a few
 * lines earlier. Audio the device cannot decode in hardware (DTS, DTS-HD, TrueHD on most phones) then has
 * no renderer: no sound and no audio-track button. This swaps that plain factory for a NextRenderersFactory
 * configured exactly like the stock one (decoder fallback on, extension mode = prefer device when hardware
 * decoding is on, else prefer FFmpeg; same third flag).
 */
@Suppress("unused")
val assExoAudioFixPatch = bytecodePatch(
    name = "Fix ExoPlayer audio with ASS subtitles",
    description = "Keeps the FFmpeg audio/video decoders in ExoPlayer when the experimental " +
        "\"SSA / ASS Subtitles\" option is on, so DTS / TrueHD audio is no longer silent.",
    default = true,
) {
    compatibleWith(Constants.STREMIO_COMPATIBILITY)

    execute {
        val method = ExoEngineCtorFingerprint.method
        val insns = method.implementation!!.instructions.toList()

        // 1. The stock NextRenderersFactory: new-instance vX, F ; invoke-direct {vX, ctx}, Base-><init>(Context)
        //    with F != Base, followed by its four config writes.
        val nextIdx = insns.indices.singleOrNull { i ->
            insns[i].opcode == Opcode.NEW_INSTANCE && i + 1 < insns.size &&
                insns[i + 1].ctxCtorOf().let { base -> base != null && base != insns[i].typeRef() }
        } ?: throw PatchException("NextRenderersFactory construction not found")
        val nextType = insns[nextIdx].typeRef()!!
        val baseType = insns[nextIdx + 1].ctxCtorOf()!!
        val fx = (insns[nextIdx] as OneRegisterInstruction).registerA

        val c0 = insns[nextIdx + 2]; val c1 = insns[nextIdx + 3]; val c2 = insns[nextIdx + 4]; val c3 = insns[nextIdx + 5]
        val ok = c0.opcode == Opcode.IPUT_BOOLEAN && (c0 as TwoRegisterInstruction).registerB == fx &&
            c1.opcode == Opcode.IPUT && (c1 as TwoRegisterInstruction).registerB == fx &&
            c2.opcode == Opcode.IGET_OBJECT && (c2 as TwoRegisterInstruction).registerB == fx &&
            c3.opcode == Opcode.IPUT && (c3 as TwoRegisterInstruction).registerB == (c2 as OneRegisterInstruction).registerA &&
            listOf(c0, c1, c2).all { it.field()?.definingClass == baseType }
        if (!ok) throw PatchException("NextRenderersFactory config shape changed")
        val fallbackField = c0.field()!!
        val modeField = c1.field()!!
        val subField = c2.field()!!
        val subFlagField = c3.field()!!
        if (fallbackField.type != "Z" || modeField.type != "I" || subFlagField.type != "I") {
            throw PatchException("NextRenderersFactory field types changed")
        }

        // Mode must come from Settings.getHardwareDecoding() as in stock (1 = prefer device, 2 = prefer FFmpeg).
        val readsHw = insns.any {
            val r = (it as? ReferenceInstruction)?.reference as? MethodReference
            r != null && r.definingClass == SETTINGS && r.name == "getHardwareDecoding"
        }
        if (!readsHw) throw PatchException("getHardwareDecoding not read in the engine constructor")

        // 2. The libass branch: new-instance vR, Base ; invoke-direct {vR, ctx}, Base-><init>(Context). Exactly one.
        val plain = insns.indices.filter { i ->
            insns[i].opcode == Opcode.NEW_INSTANCE && insns[i].typeRef() == baseType &&
                i + 1 < insns.size && insns[i + 1].ctxCtorOf() == baseType &&
                (insns[i + 1] as FiveRegisterInstruction).registerC == (insns[i] as OneRegisterInstruction).registerA
        }
        if (plain.size != 1) throw PatchException("expected one plain renderers factory, found ${plain.size}")
        val at = plain[0]
        val r = (insns[at] as OneRegisterInstruction).registerA
        if (r > 15) throw PatchException("factory register v$r out of 4-bit range")

        // Scratch registers: the two highest locals below the parameters (v14/v15 on 2.7.1), which the
        // constructor never reads after this point. Checked: no read of them later in the method.
        val impl = method.implementation!!
        val firstParam = impl.registerCount - 4 // this + 3 params
        val s1 = firstParam - 2
        val s2 = firstParam - 1
        if (s1 > 15 || s2 > 15 || r == s1 || r == s2) throw PatchException("scratch registers unusable")
        // Strict: the scratch registers must not appear at all after the factory (2.7.1: last use at 0x00da).
        val usedLater = insns.drop(at).any { ins -> ins.registers().any { it == s1 || it == s2 } }
        if (usedLater) throw PatchException("scratch registers are used after the factory")
        // The sub-flag value register is the same constant 1 the fallback flag uses.
        if ((c3 as OneRegisterInstruction).registerA != (c0 as OneRegisterInstruction).registerA) {
            throw PatchException("NextRenderersFactory sub flag is not the constant 1")
        }

        method.replaceInstruction(at, "new-instance v$r, $nextType")
        method.addInstructions(
            at + 2,
            """
                const/4 v$s1, 0x1
                iput-boolean v$s1, v$r, $baseType->${fallbackField.name}:Z
                invoke-virtual/range {p3 .. p3}, $SETTINGS->getHardwareDecoding()Z
                move-result v$s2
                xor-int/lit8 v$s2, v$s2, 0x1
                add-int/lit8 v$s2, v$s2, 0x1
                iput v$s2, v$r, $baseType->${modeField.name}:I
                iget-object v$s2, v$r, $baseType->${subField.name}:${subField.type}
                iput v$s1, v$s2, ${subFlagField.definingClass}->${subFlagField.name}:I
            """.trimIndent(),
        )
    }
}
