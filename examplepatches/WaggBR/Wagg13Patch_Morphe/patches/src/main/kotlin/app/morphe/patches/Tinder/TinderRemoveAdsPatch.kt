package app.morphe.patches.tinder.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch
import app.morphe.patches.tinder.findClassesByToStringPrefix
import app.morphe.patches.tinder.tinderTelegramLinkPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/**
 * Port 17.46.1 (análise estática). Na 17.44.0 havia 4 ganchos por nome R8 (`CardStackAdsConfig`,
 * `ObserveNimbusRecsAdsEnabledImpl`, `adsrecs/internal/rule/{b,c}`); na 17.46.1 essas classes não existem.
 *
 * O modelo `AdRec` é achado por `toString()` ("AdRec{id="). Os injetores do deck são os métodos
 * suspend (...)Object que CONSTROEM um `AdRec` e devolvem Boolean (`Lip;->c`, `Llo;->c` nesta build,
 * 2 métodos). Retornamos `false` ("não inseriu anúncio") logo na entrada.
 * `CardStackAdsConfig` (flag shouldShowAds) não existe mais na 17.46.1; se existir em outra build, também é tratada.
 */
private const val RETURN_FALSE_BOXED = """
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
    return-object v0
"""

@Suppress("unused")
val tinderRemoveAdsPatch = bytecodePatch(
    name = "Tinder Remove Ads",
    description = "Removes the ads shown between profiles in the swipe deck.",
    default = true,
) {
    compatibleWith(TinderCompatibility.TINDER_17_46_1)
    dependsOn(spoofSignaturePatch)
    dependsOn(tinderTelegramLinkPatch)

    execute {
        val adRec = findClassesByToStringPrefix("AdRec{id=").singleOrNull()
            ?: error("Tinder: não achei (ou achei mais de um) modelo AdRec")

        var hooked = 0
        classDefForEach { classDef ->
            if (classDef.type == adRec.type) return@classDefForEach
            classDef.methods.forEach { m ->
                val impl = m.implementation ?: return@forEach
                if (m.returnType != "Ljava/lang/Object;") return@forEach
                if (m.parameterTypes.lastOrNull()?.toString() != "Lkotlin/coroutines/jvm/internal/ContinuationImpl;") return@forEach
                val refs = impl.instructions.mapNotNull {
                    (it as? ReferenceInstruction)?.reference?.toString()?.let { r -> it.opcode to r }
                }
                val buildsAdRec = refs.any { (op, r) -> op == Opcode.NEW_INSTANCE && r == adRec.type }
                val returnsBoolean = refs.any { (_, r) -> r.startsWith("Ljava/lang/Boolean;->") }
                if (buildsAdRec && returnsBoolean) {
                    mutableClassDefBy(classDef).methods
                        .first { it.name == m.name && it.parameterTypes == m.parameterTypes }
                        .addInstructions(0, RETURN_FALSE_BOXED)
                    hooked++
                }
            }
        }
        check(hooked >= 1) { "Tinder: nenhum injetor de AdRec encontrado" }

        // Build antiga/futura: flag shouldShowAds no construtor (ausente na 17.46.1).
        findClassesByToStringPrefix("CardStackAdsConfig(shouldShowAds=").singleOrNull()?.let { cfg ->
            mutableClassDefBy(cfg).methods.firstOrNull {
                it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == "Z" &&
                    it.parameterTypes.none { p -> p.toString() == "Lkotlin/jvm/internal/DefaultConstructorMarker;" }
            }?.addInstructions(0, "const/4 p1, 0x0")
        }
    }
}
