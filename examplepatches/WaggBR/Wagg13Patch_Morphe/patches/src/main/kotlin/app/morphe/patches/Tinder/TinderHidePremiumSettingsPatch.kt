package app.morphe.patches.tinder.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Port para 17.46.1 (análise estática; ver docs/tinder-notes.md).
 *
 * Estado dos cards de Configurações (`Lxl60;` na 17.46.1), campos em ordem de declaração:
 *   a,b,c: Z (cards Platinum/Gold/Plus) | d: "Get Super Likes" | e: "Get Boosts" |
 *   f: Z Incognito | g: Z Passport | h,i: I | j: Z | k: I
 * Ele é consumido pela view clássica (`RevenueSettingsPurchaseView.a(estado)`), pelo observer (`Liyz`)
 * e pelo composable `Lswg0;->k`. Em vez de reconstruir o estado (o construtor tem 11 parâmetros e o
 * método não tem registradores sobrando), trocamos a LEITURA nos consumidores:
 *  - d/e: `iget-object vX, estado, d` vira `sget-object vX, <valor "none">`, onde "none" é o 1º `sget-object`
 *    logo depois do iget (a comparação `equals` que esconde o card);
 *  - f/g: `iget-boolean` vira `const/4 vX, 0`.
 * Nomes de classe/campo são descobertos em tempo de patch a partir do parâmetro da view.
 */
private object RevenuePurchaseViewUpdateFingerprint : Fingerprint(
    definingClass = "Lcom/tinder/feature/revenuesettingspurchase/internal/RevenueSettingsPurchaseView;",
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString().let {
                it.startsWith("L") && !it.startsWith("Lkotlin/") && !it.startsWith("Landroid/")
            }
    },
)

/**
 * "Incognito" (Tinder Plus) em "Control My Visibility". `DiscoverySettingsView.<h>(estado, SettingsActivity)`
 * preenche a SEGUNDA FeatureRow; escondemos essa linha ("Standard", a PRIMEIRA, fica).
 * Pontos de ancoragem sem ofuscação: `FeatureRowPosition.SECOND` e o cast para `FeatureRow`.
 */
private object DiscoveryIncognitoRowFingerprint : Fingerprint(
    definingClass = "Lcom/tinder/settingsplugindiscovery/discovery/ui/DiscoverySettingsView;",
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.parameterTypes[1].toString() == "Lcom/tinder/settings/activity/SettingsActivity;"
    },
)

private const val FEATURE_ROW = "Lcom/tinder/settingsuiwidget/FeatureRow;"
private const val ROW_POSITION_SECOND = "Lcom/tinder/settingsuiwidget/FeatureRowPosition;->SECOND"

@Suppress("unused")
val tinderHidePremiumSettingsPatch = bytecodePatch(
    name = "Tinder Hide Premium Settings",
    description = "Removes the paid Settings entries (Get Super Likes, Get Boosts, Incognito, Passport Mode) " +
        "and the Incognito option from Control My Visibility.",
    default = true,
) {
    compatibleWith(TinderCompatibility.TINDER_17_46_1)
    dependsOn(spoofSignaturePatch)

    execute {
        // ---------- 1) estado dos cards ----------
        val stateType = RevenuePurchaseViewUpdateFingerprint.method.parameterTypes.single().toString()

        var stateClass: ClassDef? = null
        classDefForEach { if (it.type == stateType) stateClass = it }
        val fields = checkNotNull(stateClass) { "classe de estado $stateType não encontrada" }
            .instanceFields.toList()
        // Falha alto se o layout mudar, em vez de zerar o campo errado.
        val shape = fields.joinToString("") { if (it.type == "Z") "Z" else if (it.type == "I") "I" else "L" }
        check(shape == "ZZZLLZZIIZI") { "layout inesperado do estado $stateType: $shape" }
        val none = setOf(fields[3].name, fields[4].name) // d, e
        val flags = setOf(fields[5].name, fields[6].name) // f, g

        fun isStateField(ref: Any?, names: Set<String>) =
            ref is FieldReference && ref.definingClass == stateType && ref.name in names

        class Hit(val classDef: ClassDef, val methodName: String, val params: List<CharSequence>, val index: Int, val smali: String)
        val hits = mutableListOf<Hit>()
        classDefForEach { classDef ->
            if (classDef.type == stateType) return@classDefForEach // equals/hashCode/toString/copy leem tudo
            classDef.methods.forEach { m ->
                val list = m.implementation?.instructions?.toList() ?: return@forEach
                list.forEachIndexed { i, ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference
                    val reg = (ins as? OneRegisterInstruction)?.registerA ?: return@forEachIndexed
                    when {
                        ins.opcode == Opcode.IGET_OBJECT && isStateField(ref, none) -> {
                            val next = list.getOrNull(i + 1)
                            val noneRef = (next as? ReferenceInstruction)?.reference
                            if (next?.opcode == Opcode.SGET_OBJECT && noneRef is FieldReference) {
                                hits += Hit(classDef, m.name, m.parameterTypes, i,
                                    "sget-object v$reg, ${noneRef.definingClass}->${noneRef.name}:${noneRef.type}")
                            }
                        }
                        ins.opcode == Opcode.IGET_BOOLEAN && isStateField(ref, flags) -> {
                            check(reg <= 15) { "v$reg não cabe em const/4" }
                            hits += Hit(classDef, m.name, m.parameterTypes, i, "const/4 v$reg, 0x0")
                        }
                    }
                }
            }
        }
        // Esperado: 2 (view clássica d/e) + consumidores f/g + composable. Menos de 4 = algo mudou.
        check(hits.size >= 4) { "poucos consumidores do estado de Configurações: ${hits.size}" }
        hits.forEach { h ->
            mutableClassDefBy(h.classDef).methods
                .first { it.name == h.methodName && it.parameterTypes == h.params }
                .replaceInstruction(h.index, h.smali)
        }

        // ---------- 2) Incognito em Control My Visibility ----------
        DiscoveryIncognitoRowFingerprint.method.apply {
            val list = implementation!!.instructions.toList()
            val secondIdx = list.indexOfFirst {
                it.opcode == Opcode.SGET_OBJECT &&
                    (it as ReferenceInstruction).reference.toString().startsWith(ROW_POSITION_SECOND)
            }
            check(secondIdx >= 0) { "FeatureRowPosition.SECOND não encontrado" }

            val tmpA = (list[secondIdx] as OneRegisterInstruction).registerA // sobrescrito logo depois
            val bindingIget = list[secondIdx + 1]
            check(bindingIget.opcode == Opcode.IGET_OBJECT) { "esperava iget-object do binding" }
            val tmpB = (bindingIget as OneRegisterInstruction).registerA // idem
            val viewReg = (bindingIget as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerB
            val bindingRef = (bindingIget as ReferenceInstruction).reference as FieldReference

            // 1º iget-object seguido de check-cast FeatureRow no binding = case SECOND (verificado: Lcpg;->f).
            val rowIdx = list.indices.first { i ->
                val ins = list[i]
                ins.opcode == Opcode.IGET_OBJECT &&
                    ((ins as ReferenceInstruction).reference as? FieldReference)?.definingClass == bindingRef.type &&
                    list.getOrNull(i + 1)?.let { n ->
                        n.opcode == Opcode.CHECK_CAST && (n as ReferenceInstruction).reference.toString() == FEATURE_ROW
                    } == true
            }
            val rowRef = (list[rowIdx] as ReferenceInstruction).reference as FieldReference
            check(tmpA <= 15 && tmpB <= 15 && viewReg <= 15) { "registradores fora do alcance" }

            addInstructions(
                secondIdx,
                """
                    iget-object v$tmpA, v$viewReg, ${bindingRef.definingClass}->${bindingRef.name}:${bindingRef.type}
                    iget-object v$tmpA, v$tmpA, ${rowRef.definingClass}->${rowRef.name}:${rowRef.type}
                    check-cast v$tmpA, Landroid/view/View;
                    const/16 v$tmpB, 0x8
                    invoke-virtual {v$tmpA, v$tmpB}, Landroid/view/View;->setVisibility(I)V
                """,
            )
        }
    }
}