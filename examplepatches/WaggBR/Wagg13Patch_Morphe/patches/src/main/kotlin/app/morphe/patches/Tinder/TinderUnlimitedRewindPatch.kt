package app.morphe.patches.tinder.rewind

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch
import app.morphe.patches.tinder.findMethodsReferencing
import app.morphe.patches.tinder.mutable
import app.morphe.patches.tinder.requireMethodWithLiterals
import app.morphe.patches.tinder.tinderTelegramLinkPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Port 17.46.1 (análise estática). Âncora: o único método (fora de `<clinit>`/`$values`) que lê
 * `AdsToggle.REWARDED_VIDEO_BEFORE_PAYWALL` é o use case do rewind: `Lyd40;->a(Lkj20;, ContinuationImpl)`.
 * Na 17.44.0 existia `usecase.a.b(swipe)`; agora o rewind real está inlinado dentro dele como:
 *   iget-object vX, this, <campo>          (repositório/ação)
 *   invoke-virtual {vX, swipe}, <ação>(Swipe)Result
 *   move-result-object vX
 *   invoke-static {vX}, <executa>(Result)V
 * Reaproveitamos exatamente essa sequência (refs copiadas do próprio método) e retornamos Unit,
 * pulando as checagens de limite/paywall/vídeo recompensado.
 */
private const val REWIND_ANCHOR = "AdsToggle;->REWARDED_VIDEO_BEFORE_PAYWALL"

@Suppress("unused")
val tinderUnlimitedRewindPatch = bytecodePatch(
    name = "Tinder Unlimited Rewind",
    description = "Lets you rewind without the limit or paywall check.",
    default = true,
) {
    compatibleWith(TinderCompatibility.TINDER_17_46_1)
    dependsOn(spoofSignaturePatch)
    dependsOn(tinderTelegramLinkPatch)

    execute {
        // --- Rewind ilimitado ---
        val hits = findMethodsReferencing(REWIND_ANCHOR) { classDef, method ->
            method.name != "<clinit>" && method.name != "\$values" &&
                !classDef.type.endsWith("/AdsToggle;") &&
                method.parameterTypes.size == 2 &&
                method.parameterTypes[1].toString() == "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
        }
        check(hits.size == 1) { "rewind: esperava 1 método ancorado em $REWIND_ANCHOR, achei ${hits.size}" }
        val rewind = mutable(hits.single())
        val swipeType = rewind.parameterTypes[0].toString()

        val ins = rewind.implementation!!.instructions.toList()
        val callIdx = ins.indices.first { i ->
            val a = ins[i]
            val ref = (a as? ReferenceInstruction)?.reference as? MethodReference
            a.opcode == Opcode.INVOKE_VIRTUAL && ref != null &&
                ref.parameterTypes.map { it.toString() } == listOf(swipeType) &&
                ref.returnType.startsWith("L") && ref.returnType != "Ljava/lang/Object;" &&
                ins.getOrNull(i - 1)?.opcode == Opcode.IGET_OBJECT &&
                ins.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                ins.getOrNull(i + 2)?.opcode == Opcode.INVOKE_STATIC &&
                ((ins[i + 2] as ReferenceInstruction).reference as MethodReference).let {
                    it.parameterTypes.map { p -> p.toString() } == listOf(ref.returnType) && it.returnType == "V"
                }
        }
        val fieldRef = (ins[callIdx - 1] as ReferenceInstruction).reference.toString()
        val actionRef = (ins[callIdx] as ReferenceInstruction).reference.toString()
        val runRef = (ins[callIdx + 2] as ReferenceInstruction).reference.toString()
        val unitRef = ins.firstNotNullOf { i ->
            (i as? ReferenceInstruction)?.reference?.toString()?.takeIf {
                i.opcode == Opcode.SGET_OBJECT && it.startsWith("Lkotlin/Unit;->")
            }
        }

        rewind.addInstructions(
            0,
            """
                iget-object v0, p0, $fieldRef
                invoke-virtual {v0, p1}, $actionRef
                move-result-object v0
                invoke-static {v0}, $runRef
                sget-object v0, $unitRef
                return-object v0
            """,
        )

        // --- Watermark de versão (silencioso: não derruba o patch se falhar) ---
        runCatching {
            val versionStringId = resourceId(ResourceType.STRING, "app_info_version").toInt()
            val ctor = requireMethodWithLiterals("version text", versionStringId) { _, m ->
                m.name == "<init>" && m.parameterTypes.size == 2 &&
                    m.parameterTypes[1].toString() == "Landroid/content/res/Resources;"
            }
            val code = ctor.implementation!!.instructions.toList()
            val getStringIdx = code.indexOfFirst {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    (it as ReferenceInstruction).reference.toString() ==
                    "Landroid/content/res/Resources;->getString(I[Ljava/lang/Object;)Ljava/lang/String;"
            }
            check(getStringIdx > 0)
            val result = (code[getStringIdx + 1] as OneRegisterInstruction).registerA
            // registrador do id (const vX, id) está morto depois do getString: serve de scratch
            val scratch = (code[getStringIdx] as FiveRegisterInstruction).registerD
            check(result <= 15 && scratch <= 15 && scratch != result)
            ctor.addInstructions(
                getStringIdx + 2,
                """
                    const-string v$scratch, " - MOD by @Wagg13 - Morphe"
                    invoke-virtual {v$result, v$scratch}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$result
                """,
            )
        }
    }
}
