package app.morphe.patches.tinder.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/**
 * Composable do seletor de mídia do perfil. A opção de IA ("Use AI to find photos for your
 * profile quickly", string `media_source_photo_selector_description`) só é desenhada quando um
 * booleano do modelo (1º parâmetro) é true. Forçamos false.
 *
 * 17.44.0: `Lei30;->b(Lf50;, ...)`, flag `Lf50;->b:Z` (fingerprint abaixo, comportamento inalterado).
 * 17.46.1: o R8 renomeou tudo (`Lsc5;->b(Lmn0;, ...)`, flag `Lmn0;->b:Z`), então ali o método é
 * achado pelo resource id da string e o gate é o último `iget-boolean` antes dele
 * (verificado por análise estática: índice 155 de 188, literal 0x7f141220 no índice 163).
 */
private object MediaSourceSheetFingerprint : Fingerprint(
    definingClass = "Lei30;",
    name = "b",
    returnType = "V",
    parameters = listOf(
        "Lf50;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lxll;",
        "Lm76;",
        "I",
    ),
)

private const val AI_STRING = "media_source_photo_selector_description"

@Suppress("unused")
val tinderHideAiFeaturesPatch = bytecodePatch(
    name = "Tinder Hide AI Features",
    description = "Hides Tinder's AI photo suggestions entry in the profile media picker.",
    default = true,
) {
    compatibleWith(TinderCompatibility.TINDER, TinderCompatibility.TINDER_17_46_1)
    dependsOn(spoofSignaturePatch)

    execute {
        val legacy = MediaSourceSheetFingerprint.methodOrNull
        if (legacy != null) {
            legacy.apply {
                val instructions = implementation!!.instructions.toList()
                val index = instructions.indexOfFirst { instruction ->
                    (instruction as? ReferenceInstruction)?.reference?.toString() == "Lf50;->b:Z"
                }
                check(index >= 0) { "Tinder AI photo option flag was not found" }
                val register = (instructions[index] as OneRegisterInstruction).registerA
                replaceInstruction(index, "const/4 v$register, 0x0")
            }
            return@execute
        }

        val stringId = resourceId(ResourceType.STRING, AI_STRING).toInt()
        val hits = mutableListOf<Pair<String, Int>>() // "classe->método(assinatura)" -> índice do literal
        val owners = mutableListOf<Triple<com.android.tools.smali.dexlib2.iface.ClassDef, String, List<CharSequence>>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { m ->
                val impl = m.implementation ?: return@forEach
                val i = impl.instructions.indexOfFirst {
                    (it as? NarrowLiteralInstruction)?.narrowLiteral == stringId
                }
                if (i >= 0) {
                    hits += "${classDef.type}->${m.name}" to i
                    owners += Triple(classDef, m.name, m.parameterTypes)
                }
            }
        }
        check(hits.size == 1) { "esperava 1 método com $AI_STRING, achei ${hits.size}: $hits" }

        val (classDef, name, params) = owners.single()
        val mutable = mutableClassDefBy(classDef).methods.first {
            it.name == name && it.parameterTypes == params
        }
        val instructions = mutable.implementation!!.instructions.toList()
        val literalIndex = hits.single().second
        val flagIndex = (literalIndex - 1 downTo 0).firstOrNull { instructions[it].opcode == Opcode.IGET_BOOLEAN }
            ?: error("Tinder AI photo option flag was not found")
        val register = (instructions[flagIndex] as OneRegisterInstruction).registerA
        check(register <= 15) { "registrador v$register não cabe em const/4" }
        mutable.replaceInstruction(flagIndex, "const/4 v$register, 0x0")
    }
}