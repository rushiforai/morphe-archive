package app.morphe.patches.tinder

import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val ORDER_HELPER = "Lapp/morphe/extension/tinder/patches/TinderDistanceOrder;"

/**
 * Mostra a distância primeiro no card do swipe.
 *
 * Descoberta dinâmica (17.44.0 + 17.46.1, mesma âncora do kazexor-patches):
 *  1. A classe `TappyCloudConfig` é achada pelo campo `TappySource` + `toString`
 *     começando com `"TappyCloudConfig(user="`.
 *  2. O builder é o método `(List, TappyCloudConfig, ..., Function1) -> ArrayList`
 *     (único no dex). Inserimos a rotação no índice 0, sem tocar nos registradores
 *     seguintes além do par (lista, config) — `invoke-static/range` cobre os dois
 *     layouts (estático: p0/p1; instância: p1/p2).
 */
@Suppress("unused")
val tinderDistanceFirstPatch = bytecodePatch(
    name = "Tinder Distance First",
    description = "Shows profile distance before Bio and Interests.",
) {
    compatibleWith(TinderCompatibility.TINDER_BOTH)
    dependsOn(spoofSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        val cloudConfigType = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            val hasSource = cls.instanceFields.any { it.type == "Lcom/tinder/library/tappyelements/TappySource;" }
            val hasToString = cls.methods.any { m ->
                m.name == "toString" && m.parameterTypes.isEmpty() &&
                    m.implementation?.instructions?.any { insn ->
                        val str = ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
                        str?.startsWith("TappyCloudConfig(user=") == true
                    } == true
            }
            if (hasSource && hasToString) cloudConfigType += cls.type
        }
        check(cloudConfigType.size == 1) {
            "Tinder Distance First: esperava 1 TappyCloudConfig, achei ${cloudConfigType.size}: $cloudConfigType"
        }
        val configType = cloudConfigType.single()

        val builderCandidates = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            cls.methods.forEach { m ->
                if (m.returnType == "Ljava/util/ArrayList;" &&
                    m.parameterTypes.size == 4 &&
                    m.parameterTypes[0].toString() == "Ljava/util/List;" &&
                    m.parameterTypes[1].toString() == configType &&
                    m.parameterTypes[3].toString() == "Lkotlin/jvm/functions/Function1;" &&
                    m.implementation != null
                ) {
                    builderCandidates += cls.type to m.name
                }
            }
        }
        check(builderCandidates.size == 1) {
            "Tinder Distance First: esperava 1 TappyPagesBuilder, achei ${builderCandidates.size}: $builderCandidates"
        }
        val (builderType, builderMethodName) = builderCandidates.single()

        val builderMethod = mutableClassDefBy(builderType).methods.single {
            it.name == builderMethodName &&
                it.returnType == "Ljava/util/ArrayList;" &&
                it.parameterTypes.size == 4 &&
                it.parameterTypes[1].toString() == configType
        }
        val isStatic = AccessFlags.STATIC.isSet(builderMethod.accessFlags)
        val listReg = if (isStatic) "p0" else "p1"
        val cfgReg = if (isStatic) "p1" else "p2"
        builderMethod.addInstructions(
            0,
            """
                invoke-static/range { $listReg .. $cfgReg }, $ORDER_HELPER->rotateEssentialsFirst(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;
                move-result-object $listReg
            """.trimIndent(),
        )
    }
}