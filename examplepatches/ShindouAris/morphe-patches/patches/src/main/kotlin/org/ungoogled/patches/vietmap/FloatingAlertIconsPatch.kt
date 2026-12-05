package org.ungoogled.patches.vietmap

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val CACHE = "Lorg/ungoogled/vietmap/FloatingAlertIcons;"
private const val FACTORY = "Landroid/graphics/BitmapFactory;"
private const val BITMAP = "Landroid/graphics/Bitmap;"
private const val OPTIONS = "Landroid/graphics/BitmapFactory\$Options;"

@Suppress("unused")
val vietmapFloatingAlertIconsPatch = bytecodePatch(
    name = "VIETMAP LIVE Cache Floating Alert Icons",
    description = "Reuses decoded alert icons across updates and layouts of the phone's floating window. " +
        "Vietmap Live Pro or Plus account required.",
    default = false,
) {
    compatibleWith(vietmapCompatibility)
    dependsOn(vietmapExtensionPatch)

    execute {
        // In 3.4.5 the upcoming-alert icon uses u.e. The other four methods draw the sticky alerts
        // for the horizontal, square, vertical and Ultra layouts.
        val alertDrawers = listOf("u" to "e", "c" to "m", "m" to "m", "t" to "m", "s" to "E")
        for ((owner, name) in alertDrawers) {
            val noOptions = owner == "u" || owner == "s"
            val methodParams = if (owner == "u") listOf("Ljava/lang/String;", "I") else listOf("Ljava/util/List;")
            val decodeParams = if (noOptions) listOf("[B", "I", "I") else listOf("[B", "I", "I", OPTIONS)
            val method = mutableClassDefBy("Lua/$owner;").methods.singleOrNull {
                it.name == name && it.parameterTypes.map(CharSequence::toString) == methodParams && it.returnType == "V"
            } ?: throw PatchException("Missing VIETMAP LIVE floating alert drawer ua.$owner.$name")
            val instructions = method.implementation?.instructions
                ?: throw PatchException("Missing implementation for ua.$owner.$name")
            val index = instructions.indices.singleOrNull { i ->
                val call = instructions[i] as? Instruction35c
                val ref = call?.reference as? MethodReference
                call?.opcode == Opcode.INVOKE_STATIC && ref?.definingClass == FACTORY &&
                    ref.name == "decodeByteArray" && ref.returnType == BITMAP &&
                    ref.parameterTypes.map(CharSequence::toString) == decodeParams
            } ?: throw PatchException("Unexpected bitmap decode in VIETMAP LIVE ua.$owner.$name")
            val call = instructions[index] as Instruction35c
            if (!noOptions) {
                val create = instructions.getOrNull(index - 2) as? Instruction21c
                val constructor = instructions.getOrNull(index - 1) as? Instruction35c
                val reference = constructor?.reference as? MethodReference
                if (create?.opcode != Opcode.NEW_INSTANCE || (create.reference as? TypeReference)?.type != OPTIONS ||
                    create.registerA != call.registerF || constructor?.opcode != Opcode.INVOKE_DIRECT ||
                    constructor.registerC != call.registerF || reference?.definingClass != OPTIONS ||
                    reference.name != "<init>" || reference.parameterTypes.isNotEmpty()
                ) throw PatchException("Unexpected bitmap options in VIETMAP LIVE ua.$owner.$name")
            }
            method.replaceInstruction(index, BuilderInstruction35c(
                call.opcode, call.registerCount, call.registerC, call.registerD, call.registerE,
                call.registerF, call.registerG, ImmutableMethodReference(CACHE, "decode", decodeParams, BITMAP),
            ))
        }
    }
}
